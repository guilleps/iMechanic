package com.imechanic.back_project.auth.service.impl;

import com.imechanic.back_project.auth.config.AuthTokenProperties;
import com.imechanic.back_project.auth.controller.request.ActivateAccountRequest;
import com.imechanic.back_project.auth.controller.request.ChangePasswordRequest;
import com.imechanic.back_project.auth.controller.request.ConfirmAccountRequest;
import com.imechanic.back_project.auth.controller.request.EmailRequest;
import com.imechanic.back_project.auth.controller.request.LoginRequest;
import com.imechanic.back_project.auth.controller.request.ResetPasswordRequest;
import com.imechanic.back_project.auth.controller.response.AuthSessionResponse;
import com.imechanic.back_project.auth.controller.response.CurrentUserResponse;
import com.imechanic.back_project.auth.entity.UserAccount;
import com.imechanic.back_project.auth.entity.UserSession;
import com.imechanic.back_project.auth.enumeration.AccountStatus;
import com.imechanic.back_project.auth.enumeration.AccountTokenPurpose;
import com.imechanic.back_project.auth.event.AccountEmailRequestedEvent;
import com.imechanic.back_project.auth.repository.UserAccountRepository;
import com.imechanic.back_project.auth.security.AccountPrincipal;
import com.imechanic.back_project.auth.service.AccountProfile;
import com.imechanic.back_project.auth.service.AccountProfiles;
import com.imechanic.back_project.auth.service.AccountTokenService;
import com.imechanic.back_project.auth.service.AuthResult;
import com.imechanic.back_project.auth.service.AuthService;
import com.imechanic.back_project.auth.service.ClientInfo;
import com.imechanic.back_project.auth.service.OpenedSession;
import com.imechanic.back_project.auth.service.SessionService;
import com.imechanic.back_project.common.exception.InvalidRequestException;
import com.imechanic.back_project.common.exception.ResourceNotFoundException;
import com.imechanic.back_project.common.security.AuthenticatedUser;
import com.imechanic.back_project.common.security.InvalidTokenException;
import com.imechanic.back_project.common.security.IssuedToken;
import com.imechanic.back_project.common.security.JwtProperties;
import com.imechanic.back_project.common.security.LoginAttemptService;
import com.imechanic.back_project.common.security.TokenService;
import com.imechanic.back_project.common.util.Texts;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserAccountRepository accountRepository;
    private final AccountTokenService accountTokenService;
    private final SessionService sessionService;
    private final AccountProfiles accountProfiles;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final LoginAttemptService loginAttemptService;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationEventPublisher eventPublisher;
    private final AuthTokenProperties tokenProperties;
    private final JwtProperties jwtProperties;
    private final Clock clock;

    @Override
    @Transactional
    public AuthResult login(LoginRequest request, ClientInfo client) {
        String email = Texts.normalizeEmail(request.email());
        loginAttemptService.ensureAllowed(email);

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));
        } catch (AuthenticationException e) {
            loginAttemptService.loginFailed(email);
            log.info("Inicio de sesión fallido para {}: {}", email, e.getClass().getSimpleName());
            throw e;
        }
        loginAttemptService.loginSucceeded(email);

        AccountPrincipal principal = (AccountPrincipal) authentication.getPrincipal();
        return startSession(getAccount(principal.id()), client, "Inicio de sesión");
    }

    @Override
    @Transactional(noRollbackFor = InvalidTokenException.class)
    public AuthResult refresh(String refreshToken) {
        OpenedSession opened = sessionService.rotate(refreshToken);
        UserAccount account = opened.session().getUser();
        log.debug("Sesión {} renovada para user={}", opened.session().getId(), account.getId());
        return issue(account, accountProfiles.of(account), opened);
    }

    @Override
    @Transactional
    public void logout(AuthenticatedUser user, String refreshToken) {
        if (user != null) {
            sessionService.revoke(user.sessionId());
            log.info("Cierre de sesión: user={} {} sesión {}", user.userId(), user.role(), user.sessionId());
        }
        if (refreshToken != null) {
            sessionService.revokeByRefreshToken(refreshToken);
        }
    }

    @Override
    @Transactional
    public AuthResult confirm(ConfirmAccountRequest request, ClientInfo client) {
        UserAccount account = accountTokenService.consume(request.token(), AccountTokenPurpose.EMAIL_CONFIRMATION);
        account.confirmEmail();
        ensureActive(account);
        return startSession(account, client, "Correo confirmado");
    }

    @Override
    @Transactional
    public AuthResult activate(ActivateAccountRequest request, ClientInfo client) {
        UserAccount account = accountTokenService.consume(request.token(), AccountTokenPurpose.INVITATION);
        account.setPasswordFromEmailLink(passwordEncoder.encode(request.password()));
        ensureActive(account);
        return startSession(account, client, "Invitación aceptada");
    }

    @Override
    @Transactional
    public void resendConfirmation(EmailRequest request) {
        accountRepository.findByEmail(Texts.normalizeEmail(request.email()))
                .filter(account -> account.getStatus() == AccountStatus.PENDING)
                .ifPresent(account -> {
                    // Registro propio: confirmar el correo. Invitación sin aceptar: reenviar la invitación.
                    AccountTokenPurpose purpose = account.hasPassword()
                            ? AccountTokenPurpose.EMAIL_CONFIRMATION
                            : AccountTokenPurpose.INVITATION;
                    if (cooldownElapsed(account, purpose)) {
                        AccountProfile profile = accountProfiles.of(account);
                        publish(account, purpose, profile.firstName(), profile.workshopName());
                    }
                });
    }

    @Override
    @Transactional
    public void forgotPassword(EmailRequest request) {
        accountRepository.findByEmail(Texts.normalizeEmail(request.email()))
                .filter(account -> account.getStatus() != AccountStatus.DISABLED)
                .filter(account -> cooldownElapsed(account, AccountTokenPurpose.PASSWORD_RESET))
                .ifPresent(account -> publish(account, AccountTokenPurpose.PASSWORD_RESET,
                        accountProfiles.of(account).firstName(), null));
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        UserAccount account = accountTokenService.consume(request.token(), AccountTokenPurpose.PASSWORD_RESET);
        // El enlace llegó a su correo: también sirve como confirmación si la cuenta estaba pendiente.
        account.setPasswordFromEmailLink(passwordEncoder.encode(request.password()));
        sessionService.revokeAll(account.getId());
        log.info("Contraseña restablecida por correo: user={} {}; se cerraron todas sus sesiones",
                account.getId(), account.getRole());
    }

    @Override
    @Transactional(readOnly = true)
    public CurrentUserResponse me(AuthenticatedUser user) {
        UserAccount account = getAccount(user.userId());
        return new CurrentUserResponse(account.getId(), account.getEmail(), account.getRole(), account.getStatus(),
                accountProfiles.of(account));
    }

    @Override
    @Transactional
    public void changePassword(AuthenticatedUser user, ChangePasswordRequest request) {
        UserAccount account = getAccount(user.userId());
        if (!passwordEncoder.matches(request.currentPassword(), account.getPasswordHash())) {
            throw new InvalidRequestException("La contraseña actual no es correcta.");
        }
        account.changePassword(passwordEncoder.encode(request.newPassword()));
        sessionService.revokeAllExcept(account.getId(), user.sessionId());
        log.info("Contraseña cambiada: user={} {}; se cerraron sus otras sesiones", account.getId(), account.getRole());
    }

    private AuthResult startSession(UserAccount account, ClientInfo client, String reason) {
        AccountProfile profile = accountProfiles.of(account);
        OpenedSession opened = sessionService.open(account, client);
        log.info("{}: user={} {} ({}){} abrió la sesión {} desde {}", reason, account.getId(),
                account.getRole(), account.getEmail(),
                profile.workshopId() != null ? " taller=" + profile.workshopId() : "",
                opened.session().getId(), client.ipAddress());
        return issue(account, profile, opened);
    }

    private AuthResult issue(UserAccount account, AccountProfile profile, OpenedSession opened) {
        UserSession session = opened.session();
        AuthenticatedUser user = new AuthenticatedUser(account.getId(), account.getEmail(), account.getRole(),
                profile.workshopId(), profile.profileId(), session.getId());
        IssuedToken accessToken = tokenService.issue(user);
        AuthSessionResponse body = new AuthSessionResponse(account.getId(), account.getEmail(), account.getRole(),
                profile, accessToken.expiresAt(), session.getExpiresAt());
        return new AuthResult(body, accessToken.value(), jwtProperties.accessExpiration(), opened.refreshToken(),
                Duration.between(clock.instant(), session.getExpiresAt()));
    }

    /** Un enlace válido no reactiva una cuenta que el taller desactivó. */
    private static void ensureActive(UserAccount account) {
        if (account.getStatus() == AccountStatus.DISABLED) {
            throw new LockedException("Cuenta desactivada");
        }
    }

    /** Evita usar los reenvíos para llenar la bandeja de alguien. */
    private boolean cooldownElapsed(UserAccount account, AccountTokenPurpose purpose) {
        Instant now = clock.instant();
        return accountTokenService.lastIssuedAt(account.getId(), purpose)
                .map(last -> !now.isBefore(last.plus(tokenProperties.resendCooldown())))
                .orElse(true);
    }

    private void publish(UserAccount account, AccountTokenPurpose purpose, String recipientName,
                         String workshopName) {
        String token = accountTokenService.issue(account, purpose);
        log.info("Se solicitó el correo {} para user={} {}", purpose, account.getId(), account.getRole());
        eventPublisher.publishEvent(new AccountEmailRequestedEvent(purpose, account.getEmail(), recipientName,
                workshopName, account.getRole(), token, tokenProperties.validityOf(purpose)));
    }

    private UserAccount getAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("La cuenta no existe."));
    }
}

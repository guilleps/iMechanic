package com.imechanic.back_project.auth.service.impl;

import com.imechanic.back_project.auth.config.AuthTokenProperties;
import com.imechanic.back_project.auth.entity.UserAccount;
import com.imechanic.back_project.auth.enumeration.AccountTokenPurpose;
import com.imechanic.back_project.auth.event.AccountEmailRequestedEvent;
import com.imechanic.back_project.auth.repository.UserAccountRepository;
import com.imechanic.back_project.auth.service.AccountService;
import com.imechanic.back_project.auth.service.AccountTokenService;
import com.imechanic.back_project.auth.service.SessionService;
import com.imechanic.back_project.common.exception.BusinessRuleException;
import com.imechanic.back_project.common.exception.EmailAlreadyRegisteredException;
import com.imechanic.back_project.common.security.Role;
import com.imechanic.back_project.common.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final AccountTokenService accountTokenService;
    private final SessionService sessionService;
    private final ApplicationEventPublisher eventPublisher;
    private final AuthTokenProperties tokenProperties;
    private final Clock clock;

    @Override
    @Transactional
    public UserAccount registerWithPassword(String email, String rawPassword, Role role) {
        String normalized = Texts.normalizeEmail(email);
        Optional<UserAccount> existing = repository.findByEmail(normalized);
        if (existing.isPresent()) {
            UserAccount account = existing.get();
            // Un taller lo registró como cliente y aún no activó la cuenta: se registra sobre esa misma cuenta.
            // Hasta confirmar el correo no puede entrar, así que nadie más puede apropiarse de ella.
            if (role == Role.CUSTOMER && account.getRole() == Role.CUSTOMER && account.isInvitationPending()) {
                account.setPendingPassword(passwordEncoder.encode(rawPassword));
                return account;
            }
            throw new EmailAlreadyRegisteredException();
        }
        return repository.save(UserAccount.register(normalized, passwordEncoder.encode(rawPassword), role));
    }

    @Override
    @Transactional
    public UserAccount invite(String email, Role role) {
        String normalized = Texts.normalizeEmail(email);
        if (repository.existsByEmail(normalized)) {
            throw new EmailAlreadyRegisteredException();
        }
        return repository.save(UserAccount.invite(normalized, role));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<UserAccount> findByEmail(String email) {
        return repository.findByEmail(Texts.normalizeEmail(email));
    }

    @Override
    @Transactional
    public void sendConfirmation(UserAccount account, String recipientName) {
        publish(account, AccountTokenPurpose.EMAIL_CONFIRMATION, recipientName, null);
    }

    @Override
    @Transactional
    public void sendInvitation(UserAccount account, String recipientName, String workshopName) {
        publish(account, AccountTokenPurpose.INVITATION, recipientName, workshopName);
    }

    @Override
    @Transactional
    public void resendInvitation(UserAccount account, String recipientName, String workshopName) {
        if (!account.isInvitationPending()) {
            throw new BusinessRuleException("Esta persona ya activó su cuenta.");
        }
        Instant now = clock.instant();
        boolean recentlySent = accountTokenService.lastIssuedAt(account.getId(), AccountTokenPurpose.INVITATION)
                .map(last -> now.isBefore(last.plus(tokenProperties.resendCooldown())))
                .orElse(false);
        if (recentlySent) {
            throw new BusinessRuleException("Acabamos de enviar una invitación. Espera un momento antes de reenviarla.");
        }
        sendInvitation(account, recipientName, workshopName);
    }

    @Override
    @Transactional
    public void changeInvitationEmail(UserAccount account, String newEmail, String recipientName,
                                      String workshopName) {
        if (!account.isInvitationPending()) {
            throw new BusinessRuleException("La persona ya creó su contraseña; su correo solo lo puede cambiar ella.");
        }
        String normalized = Texts.normalizeEmail(newEmail);
        if (normalized.equals(account.getEmail())) {
            resendInvitation(account, recipientName, workshopName);
            return;
        }
        if (repository.existsByEmail(normalized)) {
            throw new EmailAlreadyRegisteredException();
        }
        account.changeInvitedEmail(normalized);
        // Emitir un enlace nuevo invalida el que se envió al correo anterior
        sendInvitation(account, recipientName, workshopName);
    }

    @Override
    @Transactional
    public void disable(UserAccount account) {
        account.disable();
        sessionService.revokeAll(account.getId());
    }

    @Override
    @Transactional
    public void enable(UserAccount account) {
        account.enable();
    }

    @Override
    @Transactional
    public void delete(UserAccount account) {
        // Los enlaces y las sesiones se borran en cascada (ON DELETE CASCADE)
        repository.delete(account);
    }

    /** Genera el enlace y avisa al listener, que envía el correo tras el commit. */
    private void publish(UserAccount account, AccountTokenPurpose purpose, String recipientName,
                         String workshopName) {
        String token = accountTokenService.issue(account, purpose);
        eventPublisher.publishEvent(new AccountEmailRequestedEvent(purpose, account.getEmail(), recipientName,
                workshopName, account.getRole(), token, tokenProperties.validityOf(purpose)));
    }
}

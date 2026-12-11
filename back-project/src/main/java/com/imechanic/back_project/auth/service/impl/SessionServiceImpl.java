package com.imechanic.back_project.auth.service.impl;

import com.imechanic.back_project.auth.config.SessionProperties;
import com.imechanic.back_project.auth.entity.UserAccount;
import com.imechanic.back_project.auth.entity.UserSession;
import com.imechanic.back_project.auth.enumeration.AccountStatus;
import com.imechanic.back_project.auth.repository.UserSessionRepository;
import com.imechanic.back_project.auth.service.ClientInfo;
import com.imechanic.back_project.auth.service.OpenedSession;
import com.imechanic.back_project.auth.service.SessionService;
import com.imechanic.back_project.common.security.InvalidTokenException;
import com.imechanic.back_project.common.util.SecureTokens;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SessionServiceImpl implements SessionService {

    private final UserSessionRepository repository;
    private final SessionProperties properties;
    private final Clock clock;

    @Override
    @Transactional
    public OpenedSession open(UserAccount account, ClientInfo client) {
        String refreshToken = SecureTokens.generate();
        Instant now = clock.instant();
        UserSession session = repository.save(UserSession.open(account, SecureTokens.sha256(refreshToken), now,
                now.plus(properties.refreshExpiration()), client.userAgent(), client.ipAddress()));
        return new OpenedSession(session, refreshToken);
    }

    @Override
    @Transactional(noRollbackFor = InvalidTokenException.class)
    public OpenedSession rotate(String refreshToken) {
        String hash = SecureTokens.sha256(refreshToken);
        Instant now = clock.instant();
        Optional<UserSession> current = repository.findByTokenHash(hash);
        if (current.isEmpty()) {
            detectReuse(hash, now);
            throw new InvalidTokenException("Tu sesión no es válida. Inicia sesión de nuevo.");
        }
        UserSession session = current.get();
        if (!session.isActive(now)) {
            throw new InvalidTokenException("Tu sesión expiró. Inicia sesión de nuevo.");
        }
        if (session.getUser().getStatus() != AccountStatus.ACTIVE) {
            session.revoke(now);
            throw new InvalidTokenException("Tu cuenta ya no está activa.");
        }
        String newToken = SecureTokens.generate();
        session.rotate(SecureTokens.sha256(newToken), now, now.plus(properties.refreshExpiration()));
        return new OpenedSession(session, newToken);
    }

    /**
     * Un refresh token ya rotado volvió a usarse. Dentro del margen de gracia suelen ser dos pestañas
     * renovando a la vez; después, alguien copió el token: se cierra la sesión para ambos.
     */
    private void detectReuse(String hash, Instant now) {
        repository.findByPreviousTokenHash(hash).ifPresent(session -> {
            if (now.isAfter(session.getRotatedAt().plus(properties.reuseGrace())) && session.isActive(now)) {
                session.revoke(now);
                log.warn("Reutilización de un refresh token: se cerró la sesión {}", session.getId());
            }
        });
    }

    @Override
    @Transactional
    public void revoke(Long sessionId) {
        repository.findById(sessionId).ifPresent(session -> session.revoke(clock.instant()));
    }

    @Override
    @Transactional
    public void revokeByRefreshToken(String refreshToken) {
        repository.findByTokenHash(SecureTokens.sha256(refreshToken))
                .ifPresent(session -> session.revoke(clock.instant()));
    }

    @Override
    @Transactional
    public void revokeAll(Long userId) {
        repository.revokeAll(userId, clock.instant());
    }

    @Override
    @Transactional
    public void revokeAllExcept(Long userId, Long sessionId) {
        repository.revokeAllExcept(userId, sessionId, clock.instant());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isActive(Long sessionId, Long userId) {
        return repository.isActive(sessionId, userId, clock.instant(), AccountStatus.ACTIVE);
    }
}

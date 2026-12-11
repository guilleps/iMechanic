package com.imechanic.back_project.auth.service.impl;

import com.imechanic.back_project.auth.config.AuthTokenProperties;
import com.imechanic.back_project.auth.entity.AccountToken;
import com.imechanic.back_project.auth.entity.UserAccount;
import com.imechanic.back_project.auth.enumeration.AccountTokenPurpose;
import com.imechanic.back_project.auth.repository.AccountTokenRepository;
import com.imechanic.back_project.auth.service.AccountTokenService;
import com.imechanic.back_project.common.exception.InvalidAccountTokenException;
import com.imechanic.back_project.common.util.SecureTokens;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AccountTokenServiceImpl implements AccountTokenService {

    private final AccountTokenRepository repository;
    private final AuthTokenProperties properties;
    private final Clock clock;

    @Override
    @Transactional
    public String issue(UserAccount account, AccountTokenPurpose purpose) {
        // Solo vale el último enlace enviado. Se borran por id y no con un DELETE por rango:
        // en MySQL ese DELETE bloquea huecos del índice y, con varios registros a la vez, provoca deadlocks.
        List<AccountToken> previous = repository.findAllByUserIdAndPurposeAndUsedAtIsNull(account.getId(), purpose);
        if (!previous.isEmpty()) {
            repository.deleteAllInBatch(previous);
        }
        String rawToken = SecureTokens.generate();
        Instant now = clock.instant();
        repository.save(new AccountToken(account, purpose, SecureTokens.sha256(rawToken), now,
                now.plus(properties.validityOf(purpose))));
        return rawToken;
    }

    @Override
    @Transactional(noRollbackFor = InvalidAccountTokenException.class)
    public UserAccount consume(String rawToken, AccountTokenPurpose purpose) {
        AccountToken token = repository.findByTokenHashAndPurpose(SecureTokens.sha256(rawToken.trim()), purpose)
                .filter(t -> !t.isUsed())
                .orElseThrow(InvalidAccountTokenException::invalid);
        Instant now = clock.instant();
        if (token.isExpired(now)) {
            throw InvalidAccountTokenException.expired();
        }
        token.markUsed(now);
        return token.getUser();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Instant> lastIssuedAt(Long userId, AccountTokenPurpose purpose) {
        return repository.findTopByUserIdAndPurposeOrderByCreatedAtDesc(userId, purpose)
                .map(AccountToken::getCreatedAt);
    }
}

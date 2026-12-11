package com.imechanic.back_project.auth.job;

import com.imechanic.back_project.auth.repository.AccountTokenRepository;
import com.imechanic.back_project.auth.repository.UserSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

/** Borra sesiones y enlaces que ya no sirven (vencidos, usados o cerrados hace más de un día). */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthCleanupJob {

    static final Duration RETENTION = Duration.ofDays(1);

    private final UserSessionRepository sessionRepository;
    private final AccountTokenRepository tokenRepository;
    private final Clock clock;

    @Scheduled(cron = "${app.maintenance.cleanup-cron:0 30 3 * * *}")
    @Transactional
    public void cleanup() {
        Instant cutoff = clock.instant().minus(RETENTION);
        int sessions = sessionRepository.deleteStale(cutoff);
        int tokens = tokenRepository.deleteStale(cutoff);
        log.info("Limpieza: {} sesiones y {} enlaces eliminados", sessions, tokens);
    }
}

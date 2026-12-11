package com.imechanic.back_project.auth.repository;

import com.imechanic.back_project.auth.entity.UserSession;
import com.imechanic.back_project.auth.enumeration.AccountStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {

    /** Bloquea la fila: dos renovaciones simultáneas con el mismo token se atienden de a una. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = "user")
    Optional<UserSession> findByTokenHash(String tokenHash);

    Optional<UserSession> findByPreviousTokenHash(String previousTokenHash);

    /** Se consulta en cada petición autenticada: sesión abierta, vigente y cuenta activa. */
    @Query("""
            select count(s) > 0 from UserSession s
            where s.id = :sessionId and s.user.id = :userId and s.revokedAt is null
              and s.expiresAt > :now and s.user.status = :status""")
    boolean isActive(@Param("sessionId") Long sessionId, @Param("userId") Long userId, @Param("now") Instant now,
                     @Param("status") AccountStatus status);

    @Modifying
    @Query("update UserSession s set s.revokedAt = :now where s.user.id = :userId and s.revokedAt is null")
    int revokeAll(@Param("userId") Long userId, @Param("now") Instant now);

    @Modifying
    @Query("""
            update UserSession s set s.revokedAt = :now
            where s.user.id = :userId and s.id <> :keepId and s.revokedAt is null""")
    int revokeAllExcept(@Param("userId") Long userId, @Param("keepId") Long keepId, @Param("now") Instant now);

    @Modifying
    @Query("delete from UserSession s where s.expiresAt < :cutoff or s.revokedAt < :cutoff")
    int deleteStale(@Param("cutoff") Instant cutoff);
}

package com.imechanic.back_project.auth.repository;

import com.imechanic.back_project.auth.entity.AccountToken;
import com.imechanic.back_project.auth.enumeration.AccountTokenPurpose;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface AccountTokenRepository extends JpaRepository<AccountToken, Long> {

    @EntityGraph(attributePaths = "user")
    Optional<AccountToken> findByTokenHashAndPurpose(String tokenHash, AccountTokenPurpose purpose);

    Optional<AccountToken> findTopByUserIdAndPurposeOrderByCreatedAtDesc(Long userId, AccountTokenPurpose purpose);

    List<AccountToken> findAllByUserIdAndPurposeAndUsedAtIsNull(Long userId, AccountTokenPurpose purpose);

    /** Enlaces usados o vencidos antes del corte: ya no sirven para nada. */
    @Modifying
    @Query("delete from AccountToken t where t.expiresAt < :cutoff or t.usedAt < :cutoff")
    int deleteStale(@Param("cutoff") Instant cutoff);
}

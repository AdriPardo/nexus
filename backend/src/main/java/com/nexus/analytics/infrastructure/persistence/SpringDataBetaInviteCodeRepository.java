package com.nexus.analytics.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataBetaInviteCodeRepository extends JpaRepository<BetaInviteCodeJpaEntity, UUID> {

    @Query("select c from BetaInviteCodeJpaEntity c where upper(c.code) = upper(:code)")
    Optional<BetaInviteCodeJpaEntity> findByCodeNormalized(@Param("code") String code);
}

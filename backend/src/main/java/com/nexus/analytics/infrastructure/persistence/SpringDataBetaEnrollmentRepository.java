package com.nexus.analytics.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataBetaEnrollmentRepository extends JpaRepository<BetaEnrollmentJpaEntity, UUID> {

    Optional<BetaEnrollmentJpaEntity> findByUserId(UUID userId);
}

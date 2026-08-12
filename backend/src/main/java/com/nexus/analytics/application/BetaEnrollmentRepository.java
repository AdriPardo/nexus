package com.nexus.analytics.application;

import com.nexus.analytics.domain.BetaEnrollment;

import java.util.Optional;
import java.util.UUID;

public interface BetaEnrollmentRepository {

    BetaEnrollment save(BetaEnrollment enrollment);

    Optional<BetaEnrollment> findByUserId(UUID userId);
}

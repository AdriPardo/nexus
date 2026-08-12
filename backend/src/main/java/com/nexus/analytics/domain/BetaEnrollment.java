package com.nexus.analytics.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record BetaEnrollment(
    UUID id,
    UUID userId,
    UUID inviteCodeId,
    BetaEnrollmentSource source,
    OffsetDateTime enrolledAt
) {
}

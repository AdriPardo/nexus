package com.nexus.identity.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Session(
    UUID id,
    UUID userId,
    String refreshTokenHash,
    String deviceId,
    String deviceName,
    OffsetDateTime createdAt,
    OffsetDateTime lastUsedAt,
    OffsetDateTime expiresAt,
    OffsetDateTime revokedAt
) {

    public boolean isActiveAt(OffsetDateTime now) {
        return revokedAt == null && expiresAt.isAfter(now);
    }
}

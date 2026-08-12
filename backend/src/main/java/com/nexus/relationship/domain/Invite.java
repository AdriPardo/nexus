package com.nexus.relationship.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Invite(
    UUID id,
    InviteType type,
    UUID targetId,
    String token,
    UUID createdBy,
    OffsetDateTime expiresAt,
    int maxUses,
    int currentUses,
    InviteStatus status,
    OffsetDateTime createdAt
) {

    public boolean isUsableAt(OffsetDateTime now) {
        return status == InviteStatus.ACTIVE
            && expiresAt.isAfter(now)
            && currentUses < maxUses;
    }
}

package com.nexus.analytics.domain;

import com.nexus.shared.domain.DomainException;
import org.springframework.http.HttpStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record BetaInviteCode(
    UUID id,
    String code,
    int maxUses,
    int usedCount,
    OffsetDateTime expiresAt,
    BetaInviteCodeStatus status,
    OffsetDateTime createdAt
) {

    public BetaInviteCode redeem(OffsetDateTime now) {
        if (status != BetaInviteCodeStatus.ACTIVE) {
            throw new DomainException("BETA_CODE_INACTIVE", "Invite code is not active", HttpStatus.BAD_REQUEST);
        }
        if (expiresAt != null && !expiresAt.isAfter(now)) {
            throw new DomainException("BETA_CODE_EXPIRED", "Invite code has expired", HttpStatus.BAD_REQUEST);
        }
        if (usedCount >= maxUses) {
            throw new DomainException("BETA_CODE_EXHAUSTED", "Invite code has no remaining uses", HttpStatus.BAD_REQUEST);
        }
        return new BetaInviteCode(id, code, maxUses, usedCount + 1, expiresAt, status, createdAt);
    }
}

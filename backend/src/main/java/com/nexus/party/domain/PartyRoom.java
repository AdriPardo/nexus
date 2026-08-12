package com.nexus.party.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PartyRoom(
    UUID id,
    UUID hostUserId,
    String name,
    String code,
    PartyRoomStatus status,
    OffsetDateTime expiresAt,
    OffsetDateTime createdAt
) {

    public boolean isExpiredAt(OffsetDateTime now) {
        return expiresAt.isBefore(now) || status == PartyRoomStatus.EXPIRED;
    }
}

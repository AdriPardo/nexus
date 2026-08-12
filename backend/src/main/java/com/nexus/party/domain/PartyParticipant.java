package com.nexus.party.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record PartyParticipant(
    UUID id,
    UUID roomId,
    UUID userId,
    UUID guestId,
    String displayName,
    OffsetDateTime joinedAt
) {

    public boolean isGuest() {
        return guestId != null;
    }
}

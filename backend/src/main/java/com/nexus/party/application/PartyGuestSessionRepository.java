package com.nexus.party.application;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface PartyGuestSessionRepository {

    void save(UUID sessionId, UUID roomId, UUID participantId, String tokenHash, OffsetDateTime expiresAt, OffsetDateTime createdAt);

    Optional<GuestSessionRecord> findByTokenHash(String tokenHash);

    record GuestSessionRecord(
        UUID id,
        UUID roomId,
        UUID participantId,
        String tokenHash,
        OffsetDateTime expiresAt
    ) {
    }
}

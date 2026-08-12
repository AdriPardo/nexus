package com.nexus.game.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record GameParticipant(
    UUID id,
    UUID gameSessionId,
    UUID userId,
    UUID partyParticipantId,
    String displayName,
    OffsetDateTime joinedAt
) {
}

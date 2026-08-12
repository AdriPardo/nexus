package com.nexus.game.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record GameRound(
    UUID id,
    UUID gameSessionId,
    int roundNumber,
    UUID promptId,
    GameRoundStatus status,
    OffsetDateTime startedAt,
    OffsetDateTime revealedAt,
    String resolutionData,
    String revealData,
    int version
) {
}

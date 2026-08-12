package com.nexus.game.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Answer(
    UUID id,
    UUID roundId,
    UUID promptId,
    UUID participantId,
    ResponseType responseType,
    String responseData,
    OffsetDateTime submittedAt
) {
}

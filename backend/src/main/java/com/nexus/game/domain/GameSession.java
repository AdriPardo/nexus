package com.nexus.game.domain;

import com.nexus.content.domain.ContextType;

import java.time.OffsetDateTime;
import java.util.UUID;

public record GameSession(
    UUID id,
    ContextType contextType,
    UUID contextId,
    GameMode gameMode,
    UUID packId,
    GameSessionStatus status,
    OffsetDateTime startedAt,
    OffsetDateTime finishedAt,
    UUID createdBy,
    OffsetDateTime createdAt
) {
}

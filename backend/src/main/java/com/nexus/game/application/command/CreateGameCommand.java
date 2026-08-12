package com.nexus.game.application.command;

import com.nexus.content.domain.ContextType;
import com.nexus.game.domain.GameMode;

import java.util.List;
import java.util.UUID;

public record CreateGameCommand(
    UUID createdBy,
    ContextType contextType,
    UUID contextId,
    GameMode gameMode,
    UUID packId,
    List<UUID> participantUserIds
) {
}

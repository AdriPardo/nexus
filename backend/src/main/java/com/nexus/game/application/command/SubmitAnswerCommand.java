package com.nexus.game.application.command;

import com.nexus.game.domain.ResponseType;
import com.nexus.shared.infrastructure.security.SecurityActor.GameActor;

import java.util.UUID;

public record SubmitAnswerCommand(
    GameActor actor,
    UUID gameSessionId,
    ResponseType responseType,
    String responseData
) {
}

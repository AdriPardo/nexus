package com.nexus.game.application;

import com.nexus.game.domain.Answer;
import com.nexus.game.domain.GameParticipant;
import com.nexus.game.domain.GameRound;
import com.nexus.game.domain.GameSession;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GameSessionRepository {

    GameSession save(GameSession session);

    Optional<GameSession> findById(UUID sessionId);
}

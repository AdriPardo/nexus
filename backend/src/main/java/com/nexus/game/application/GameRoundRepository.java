package com.nexus.game.application;

import com.nexus.game.domain.GameRound;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GameRoundRepository {

    GameRound save(GameRound round);

    Optional<GameRound> findById(UUID roundId);

    Optional<GameRound> findCurrentBySessionId(UUID sessionId);

    List<GameRound> findBySessionId(UUID sessionId);
}

package com.nexus.game.domain.mode;

import com.nexus.game.domain.GameMode;
import com.nexus.shared.domain.DomainException;
import org.springframework.http.HttpStatus;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class GameModeResolver {

    private final Map<GameMode, GameModeStrategy> strategies;

    public GameModeResolver(List<GameModeStrategy> strategyList) {
        this.strategies = new EnumMap<>(GameMode.class);
        for (GameModeStrategy strategy : strategyList) {
            strategies.put(strategy.mode(), strategy);
        }
    }

    public GameModeStrategy resolve(GameMode mode) {
        GameModeStrategy strategy = strategies.get(mode);
        if (strategy == null) {
            throw new DomainException("UNSUPPORTED_GAME_MODE", "Game mode is not supported", HttpStatus.BAD_REQUEST);
        }
        return strategy;
    }
}

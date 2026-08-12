package com.nexus.game.domain.resolution;

import com.nexus.content.domain.Prompt;
import com.nexus.game.domain.Answer;
import com.nexus.game.domain.GameMode;
import com.nexus.game.domain.GameParticipant;
import com.nexus.game.domain.mode.GameModeResolver;

import java.util.List;

public class GameResolutionEngine {

    private final GameModeResolver gameModeResolver;

    public GameResolutionEngine(GameModeResolver gameModeResolver) {
        this.gameModeResolver = gameModeResolver;
    }

    public ResolutionResult resolve(
        GameMode gameMode,
        Prompt prompt,
        List<GameParticipant> participants,
        List<Answer> answers
    ) {
        return gameModeResolver.resolve(gameMode).resolve(prompt, participants, answers);
    }
}

package com.nexus.game.domain.mode;

import com.nexus.content.domain.Prompt;
import com.nexus.game.domain.Answer;
import com.nexus.game.domain.GameMode;
import com.nexus.game.domain.GameParticipant;
import com.nexus.game.domain.resolution.ResolutionResult;

import java.util.List;

public interface GameModeStrategy {

    GameMode mode();

    ResolutionResult resolve(Prompt prompt, List<GameParticipant> participants, List<Answer> answers);
}

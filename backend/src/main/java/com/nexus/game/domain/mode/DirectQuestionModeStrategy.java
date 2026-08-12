package com.nexus.game.domain.mode;

import com.nexus.content.domain.Prompt;
import com.nexus.game.domain.Answer;
import com.nexus.game.domain.AnswerPayload;
import com.nexus.game.domain.GameMode;
import com.nexus.game.domain.GameParticipant;
import com.nexus.game.domain.resolution.ResolutionItem;
import com.nexus.game.domain.resolution.ResolutionResult;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class DirectQuestionModeStrategy implements GameModeStrategy {

    @Override
    public GameMode mode() {
        return GameMode.DIRECT_QUESTION;
    }

    @Override
    public ResolutionResult resolve(Prompt prompt, List<GameParticipant> participants, List<Answer> answers) {
        Map<UUID, Integer> scores = new HashMap<>();
        List<ResolutionItem> items = new ArrayList<>();

        for (Answer answer : answers) {
            scores.putIfAbsent(answer.participantId(), 0);
            items.add(new ResolutionItem(
                "ANSWER",
                Map.of(
                    "participantId", answer.participantId().toString(),
                    "value", AnswerPayload.text(answer.responseData())
                )
            ));
        }

        return new ResolutionResult(scores, items);
    }
}

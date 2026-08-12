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

public class PredictionModeStrategy implements GameModeStrategy {

    @Override
    public GameMode mode() {
        return GameMode.PREDICTION;
    }

    @Override
    public ResolutionResult resolve(Prompt prompt, List<GameParticipant> participants, List<Answer> answers) {
        UUID targetParticipantId = participants.getFirst().id();
        String targetAnswer = null;
        Map<UUID, Integer> scores = new HashMap<>();
        List<ResolutionItem> items = new ArrayList<>();

        for (Answer answer : answers) {
            if (answer.participantId().equals(targetParticipantId)) {
                targetAnswer = AnswerPayload.text(answer.responseData());
                scores.put(answer.participantId(), 0);
                continue;
            }

            String prediction = AnswerPayload.text(answer.responseData());
            boolean correct = targetAnswer != null && targetAnswer.equals(prediction);
            scores.put(answer.participantId(), correct ? 100 : 0);
            items.add(new ResolutionItem(
                "PREDICTION",
                Map.of(
                    "participantId", answer.participantId().toString(),
                    "prediction", prediction,
                    "correct", correct
                )
            ));
        }

        items.addFirst(new ResolutionItem(
            "TARGET_ANSWER",
            Map.of(
                "participantId", targetParticipantId.toString(),
                "value", targetAnswer == null ? "" : targetAnswer
            )
        ));

        return new ResolutionResult(scores, items);
    }
}

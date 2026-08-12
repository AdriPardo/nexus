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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SecretMatchModeStrategy implements GameModeStrategy {

    @Override
    public GameMode mode() {
        return GameMode.SECRET_MATCH;
    }

    @Override
    public ResolutionResult resolve(Prompt prompt, List<GameParticipant> participants, List<Answer> answers) {
        Map<UUID, Set<String>> selections = new HashMap<>();
        for (Answer answer : answers) {
            selections.put(answer.participantId(), new HashSet<>(AnswerPayload.values(answer.responseData())));
        }

        Set<String> mutualMatches = new HashSet<>();
        if (participants.size() == 2) {
            UUID first = participants.get(0).id();
            UUID second = participants.get(1).id();
            Set<String> firstSelections = selections.getOrDefault(first, Set.of());
            Set<String> secondSelections = selections.getOrDefault(second, Set.of());
            for (String value : firstSelections) {
                if (secondSelections.contains(value)) {
                    mutualMatches.add(value);
                }
            }
        } else {
            Map<String, Integer> counts = new HashMap<>();
            for (Set<String> participantSelections : selections.values()) {
                for (String value : participantSelections) {
                    counts.merge(value, 1, Integer::sum);
                }
            }
            counts.forEach((value, count) -> {
                if (count >= 2) {
                    mutualMatches.add(value);
                }
            });
        }

        Map<UUID, Integer> scores = new HashMap<>();
        for (GameParticipant participant : participants) {
            scores.put(participant.id(), mutualMatches.isEmpty() ? 0 : 50);
        }

        List<ResolutionItem> items = new ArrayList<>();
        items.add(new ResolutionItem(
            "SECRET_MATCH",
            Map.of("matches", new ArrayList<>(mutualMatches))
        ));

        return new ResolutionResult(scores, items);
    }
}

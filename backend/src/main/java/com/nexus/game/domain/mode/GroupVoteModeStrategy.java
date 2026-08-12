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

public class GroupVoteModeStrategy implements GameModeStrategy {

    @Override
    public GameMode mode() {
        return GameMode.GROUP_VOTE;
    }

    @Override
    public ResolutionResult resolve(Prompt prompt, List<GameParticipant> participants, List<Answer> answers) {
        Map<UUID, Integer> voteCounts = new HashMap<>();
        for (GameParticipant participant : participants) {
            voteCounts.put(participant.id(), 0);
        }

        for (Answer answer : answers) {
            UUID votedParticipantId = AnswerPayload.userId(answer.responseData());
            voteCounts.merge(votedParticipantId, 1, Integer::sum);
        }

        int totalVotes = voteCounts.values().stream().mapToInt(Integer::intValue).sum();
        List<ResolutionItem> items = new ArrayList<>();
        Map<UUID, Integer> scores = new HashMap<>();

        for (GameParticipant participant : participants) {
            int votes = voteCounts.getOrDefault(participant.id(), 0);
            int percentage = totalVotes == 0 ? 0 : (votes * 100) / totalVotes;
            scores.put(participant.id(), votes * 10);
            items.add(new ResolutionItem(
                "VOTE_RESULT",
                Map.of(
                    "participantId", participant.id().toString(),
                    "displayName", participant.displayName(),
                    "votes", votes,
                    "percentage", percentage
                )
            ));
        }

        return new ResolutionResult(scores, items);
    }
}

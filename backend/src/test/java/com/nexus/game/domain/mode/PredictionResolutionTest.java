package com.nexus.game.domain.mode;

import com.nexus.content.domain.ContentCategory;
import com.nexus.content.domain.ContentRating;
import com.nexus.content.domain.Prompt;
import com.nexus.content.domain.PromptStatus;
import com.nexus.content.domain.PromptType;
import com.nexus.game.domain.Answer;
import com.nexus.game.domain.GameParticipant;
import com.nexus.game.domain.ResponseType;
import com.nexus.game.domain.resolution.ResolutionResult;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class PredictionResolutionTest {

    private final PredictionModeStrategy strategy = new PredictionModeStrategy();

    @Test
    void scoresCorrectPredictions() {
        UUID targetId = UUID.randomUUID();
        UUID predictorId = UUID.randomUUID();

        ResolutionResult result = strategy.resolve(
            prompt(),
            List.of(participant(targetId, "Laura"), participant(predictorId, "Adrian")),
            List.of(
                answer(targetId, "{\"value\":\"Travel for a year\"}"),
                answer(predictorId, "{\"value\":\"Travel for a year\"}")
            )
        );

        assertThat(result.scores().get(predictorId)).isEqualTo(100);
        assertThat(result.items()).anyMatch(item -> "PREDICTION".equals(item.type()) && Boolean.TRUE.equals(item.data().get("correct")));
    }

    private Prompt prompt() {
        return new Prompt(
            UUID.randomUUID(),
            PromptType.PREDICTION,
            ContentCategory.KNOWLEDGE,
            "What would Laura choose?",
            false,
            2,
            8,
            ContentRating.GENERAL,
            "{}",
            PromptStatus.ACTIVE,
            OffsetDateTime.now()
        );
    }

    private GameParticipant participant(UUID id, String name) {
        return new GameParticipant(id, UUID.randomUUID(), UUID.randomUUID(), null, name, OffsetDateTime.now());
    }

    private Answer answer(UUID participantId, String payload) {
        return new Answer(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            participantId,
            ResponseType.TEXT,
            payload,
            OffsetDateTime.now()
        );
    }
}

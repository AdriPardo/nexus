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

class SecretMatchResolutionTest {

    private final SecretMatchModeStrategy strategy = new SecretMatchModeStrategy();

    @Test
    void revealsOnlyMutualMatches() {
        UUID adrianId = UUID.randomUUID();
        UUID paulaId = UUID.randomUUID();

        ResolutionResult result = strategy.resolve(
            prompt(),
            List.of(participant(adrianId, "Adrian"), participant(paulaId, "Paula")),
            List.of(
                answer(adrianId, "{\"values\":[\"Paris\",\"Tokyo\",\"New York\"]}"),
                answer(paulaId, "{\"values\":[\"Tokyo\",\"Rome\",\"New York\"]}")
            )
        );

        @SuppressWarnings("unchecked")
        List<String> matches = (List<String>) result.items().getFirst().data().get("matches");

        assertThat(matches).containsExactlyInAnyOrder("Tokyo", "New York");
    }

    private Prompt prompt() {
        return new Prompt(
            UUID.randomUUID(),
            PromptType.SECRET_MATCH,
            ContentCategory.SPICY,
            "Choose options",
            true,
            2,
            2,
            ContentRating.ADULT,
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
            ResponseType.MULTIPLE_CHOICE,
            payload,
            OffsetDateTime.now()
        );
    }
}

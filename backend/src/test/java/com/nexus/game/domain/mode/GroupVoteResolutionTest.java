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

class GroupVoteResolutionTest {

    private final GroupVoteModeStrategy strategy = new GroupVoteModeStrategy();

    @Test
    void aggregatesVotePercentagesWithoutIndividualBallots() {
        UUID adrianId = UUID.randomUUID();
        UUID lauraId = UUID.randomUUID();
        UUID carlosId = UUID.randomUUID();

        ResolutionResult result = strategy.resolve(
            prompt(),
            List.of(
                participant(adrianId, "Adrian"),
                participant(lauraId, "Laura"),
                participant(carlosId, "Carlos")
            ),
            List.of(
                answer(adrianId, lauraId),
                answer(lauraId, lauraId),
                answer(carlosId, adrianId)
            )
        );

        assertThat(result.items()).hasSize(3);
        assertThat(result.items()).allMatch(item -> !item.data().containsKey("voterId"));
        assertThat(result.items()).anyMatch(item -> "Laura".equals(item.data().get("displayName")) && item.data().get("percentage").equals(66));
    }

    private Prompt prompt() {
        return new Prompt(
            UUID.randomUUID(),
            PromptType.GROUP_VOTE,
            ContentCategory.FUN,
            "Who is most likely to miss a flight?",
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

    private Answer answer(UUID participantId, UUID votedParticipantId) {
        return new Answer(
            UUID.randomUUID(),
            UUID.randomUUID(),
            UUID.randomUUID(),
            participantId,
            ResponseType.USER_SELECTION,
            "{\"userId\":\"" + votedParticipantId + "\"}",
            OffsetDateTime.now()
        );
    }
}

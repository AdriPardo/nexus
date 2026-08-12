package com.nexus.game.domain.resolution;

import com.nexus.game.domain.GameMode;
import com.nexus.game.domain.GameRoundStatus;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class RevealEngineTest {

    private final RevealEngine revealEngine = new RevealEngine();

    @Test
    void returnsEmptyRevealBeforeRevealPhase() {
        RevealResult reveal = revealEngine.buildReveal(
            GameMode.DIRECT_QUESTION,
            GameRoundStatus.ANSWERING,
            new ResolutionResult(Map.of(), List.of())
        );

        assertThat(reveal.items()).isEmpty();
    }

    @Test
    void exposesResolutionItemsDuringReveal() {
        RevealResult reveal = revealEngine.buildReveal(
            GameMode.DIRECT_QUESTION,
            GameRoundStatus.READY_TO_REVEAL,
            new ResolutionResult(
                Map.of(),
                List.of(new ResolutionItem("ANSWER", Map.of("value", "Tokyo")))
            )
        );

        assertThat(reveal.items()).hasSize(1);
        assertThat(reveal.items().getFirst().data()).containsEntry("value", "Tokyo");
    }
}

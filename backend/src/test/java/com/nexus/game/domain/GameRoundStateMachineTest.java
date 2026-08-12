package com.nexus.game.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GameRoundStateMachineTest {

    @Test
    void transitionsFromWaitingToAnswering() {
        assertThat(GameRoundStateMachine.startRound(GameRoundStatus.WAITING)).isEqualTo(GameRoundStatus.ANSWERING);
    }

    @Test
    void transitionsFromAnsweringToReadyToReveal() {
        assertThat(GameRoundStateMachine.markReadyToReveal(GameRoundStatus.ANSWERING))
            .isEqualTo(GameRoundStatus.READY_TO_REVEAL);
    }

    @Test
    void transitionsFromReadyToRevealToRevealed() {
        assertThat(GameRoundStateMachine.reveal(GameRoundStatus.READY_TO_REVEAL)).isEqualTo(GameRoundStatus.REVEALED);
    }

    @Test
    void rejectsInvalidTransition() {
        assertThatThrownBy(() -> GameRoundStateMachine.reveal(GameRoundStatus.ANSWERING))
            .hasMessageContaining("Cannot transition round");
    }
}

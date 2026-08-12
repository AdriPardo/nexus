package com.nexus.game.domain;

import com.nexus.shared.domain.DomainException;
import org.springframework.http.HttpStatus;

public final class GameRoundStateMachine {

    private GameRoundStateMachine() {
    }

    public static GameRoundStatus startRound(GameRoundStatus current) {
        if (current != GameRoundStatus.WAITING) {
            throw invalidTransition(current, GameRoundStatus.ANSWERING);
        }
        return GameRoundStatus.ANSWERING;
    }

    public static GameRoundStatus markReadyToReveal(GameRoundStatus current) {
        if (current != GameRoundStatus.ANSWERING) {
            throw invalidTransition(current, GameRoundStatus.READY_TO_REVEAL);
        }
        return GameRoundStatus.READY_TO_REVEAL;
    }

    public static GameRoundStatus reveal(GameRoundStatus current) {
        if (current != GameRoundStatus.READY_TO_REVEAL) {
            throw invalidTransition(current, GameRoundStatus.REVEALED);
        }
        return GameRoundStatus.REVEALED;
    }

    public static GameRoundStatus skip(GameRoundStatus current) {
        if (current == GameRoundStatus.REVEALED) {
            throw invalidTransition(current, GameRoundStatus.SKIPPED);
        }
        return GameRoundStatus.SKIPPED;
    }

    private static DomainException invalidTransition(GameRoundStatus from, GameRoundStatus to) {
        return new DomainException(
            "INVALID_ROUND_TRANSITION",
            "Cannot transition round from " + from + " to " + to,
            HttpStatus.CONFLICT
        );
    }
}

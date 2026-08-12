package com.nexus.game.domain.resolution;

import com.nexus.game.domain.GameMode;
import com.nexus.game.domain.GameRoundStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RevealEngine {

    public RevealResult buildReveal(GameMode gameMode, GameRoundStatus status, ResolutionResult resolution) {
        if (status != GameRoundStatus.REVEALED && status != GameRoundStatus.READY_TO_REVEAL) {
            return new RevealResult(List.of());
        }

        List<RevealItem> items = new ArrayList<>();
        for (ResolutionItem item : resolution.items()) {
            items.add(toRevealItem(gameMode, item));
        }
        return new RevealResult(items);
    }

    private RevealItem toRevealItem(GameMode gameMode, ResolutionItem item) {
        if (gameMode == GameMode.SECRET_MATCH) {
            return new RevealItem(item.type(), Map.copyOf(item.data()));
        }
        if (gameMode == GameMode.GROUP_VOTE && "VOTE_RESULT".equals(item.type())) {
            return new RevealItem(item.type(), Map.copyOf(item.data()));
        }
        return new RevealItem(item.type(), Map.copyOf(item.data()));
    }
}

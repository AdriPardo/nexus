package com.nexus.game.domain.resolution;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public record ResolutionResult(
    Map<UUID, Integer> scores,
    List<ResolutionItem> items
) {
}

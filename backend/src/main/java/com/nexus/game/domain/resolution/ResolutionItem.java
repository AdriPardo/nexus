package com.nexus.game.domain.resolution;

import java.util.Map;

public record ResolutionItem(
    String type,
    Map<String, Object> data
) {
}

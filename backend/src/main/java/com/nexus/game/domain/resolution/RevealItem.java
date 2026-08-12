package com.nexus.game.domain.resolution;

import java.util.Map;

public record RevealItem(
    String type,
    Map<String, Object> data
) {
}

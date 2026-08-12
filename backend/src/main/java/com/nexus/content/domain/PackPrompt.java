package com.nexus.content.domain;

import java.util.UUID;

public record PackPrompt(
    UUID packId,
    UUID promptId,
    int position,
    int weight
) {
}

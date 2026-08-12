package com.nexus.content.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Prompt(
    UUID id,
    PromptType type,
    ContentCategory category,
    String text,
    boolean adultOnly,
    int minParticipants,
    int maxParticipants,
    ContentRating contentRating,
    String metadata,
    PromptStatus status,
    OffsetDateTime createdAt
) {
}

package com.nexus.content.domain;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record ContentPack(
    UUID id,
    String slug,
    String name,
    String description,
    List<ContextType> contextTypes,
    ContentRating contentRating,
    boolean premium,
    String priceProductId,
    PackStatus status,
    OffsetDateTime createdAt
) {
}

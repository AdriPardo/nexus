package com.nexus.relationship.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record Relationship(
    UUID id,
    RelationshipType type,
    RelationshipStatus status,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
}

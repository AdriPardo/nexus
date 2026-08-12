package com.nexus.relationship.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record RelationshipParticipant(
    UUID id,
    UUID relationshipId,
    UUID userId,
    OffsetDateTime joinedAt
) {
}

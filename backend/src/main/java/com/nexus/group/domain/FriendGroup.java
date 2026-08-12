package com.nexus.group.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record FriendGroup(
    UUID id,
    UUID ownerId,
    String name,
    String avatarUrl,
    GroupStatus status,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
}

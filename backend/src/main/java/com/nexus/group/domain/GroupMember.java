package com.nexus.group.domain;

import java.time.OffsetDateTime;
import java.util.UUID;

public record GroupMember(
    UUID id,
    UUID groupId,
    UUID userId,
    GroupMemberRole role,
    OffsetDateTime joinedAt
) {
}

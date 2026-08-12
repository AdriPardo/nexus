package com.nexus.user.domain;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record User(
    UUID id,
    String email,
    String username,
    String displayName,
    String avatarUrl,
    LocalDate birthDate,
    String countryCode,
    String timezone,
    UserStatus status,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt,
    OffsetDateTime lastActiveAt
) {
}

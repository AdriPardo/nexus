package com.nexus.user.application.command;

import java.time.LocalDate;
import java.util.UUID;

public record UpdateMyProfileCommand(
    UUID userId,
    String username,
    String displayName,
    String avatarUrl,
    LocalDate birthDate,
    String countryCode,
    String timezone
) {
}

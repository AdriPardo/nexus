package com.nexus.identity.application;

import java.util.UUID;

public record AuthTokens(
    UUID userId,
    UUID sessionId,
    String accessToken,
    String refreshToken
) {
}

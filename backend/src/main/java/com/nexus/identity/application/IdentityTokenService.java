package com.nexus.identity.application;

import java.util.UUID;

public interface IdentityTokenService {

    String generateAccessToken(UUID userId, UUID sessionId);

    TokenClaims parseAccessToken(String token);

    record TokenClaims(UUID userId, UUID sessionId) {
    }
}

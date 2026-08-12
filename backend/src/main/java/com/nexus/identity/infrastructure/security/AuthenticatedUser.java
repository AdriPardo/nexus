package com.nexus.identity.infrastructure.security;

import java.util.UUID;

public record AuthenticatedUser(UUID userId, UUID sessionId) {
}

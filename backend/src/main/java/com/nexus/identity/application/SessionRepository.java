package com.nexus.identity.application;

import com.nexus.identity.domain.Session;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SessionRepository {

    Session save(Session session);

    Optional<Session> findByRefreshTokenHash(String refreshTokenHash);

    List<Session> findActiveByUserId(UUID userId);
}

package com.nexus.identity.infrastructure.persistence;

import com.nexus.identity.application.SessionRepository;
import com.nexus.identity.domain.Session;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaSessionRepositoryAdapter implements SessionRepository {

    private final SpringDataUserSessionRepository repository;

    public JpaSessionRepositoryAdapter(SpringDataUserSessionRepository repository) {
        this.repository = repository;
    }

    @Override
    public Session save(Session session) {
        return toDomain(repository.save(toEntity(session)));
    }

    @Override
    public Optional<Session> findByRefreshTokenHash(String refreshTokenHash) {
        return repository.findByRefreshTokenHash(refreshTokenHash).map(this::toDomain);
    }

    @Override
    public List<Session> findActiveByUserId(UUID userId) {
        return repository.findByUserIdAndRevokedAtIsNullAndExpiresAtAfter(userId, OffsetDateTime.now())
            .stream()
            .map(this::toDomain)
            .toList();
    }

    private UserSessionJpaEntity toEntity(Session session) {
        UserSessionJpaEntity entity = new UserSessionJpaEntity();
        entity.setId(session.id());
        entity.setUserId(session.userId());
        entity.setRefreshTokenHash(session.refreshTokenHash());
        entity.setDeviceId(session.deviceId());
        entity.setDeviceName(session.deviceName());
        entity.setCreatedAt(session.createdAt());
        entity.setLastUsedAt(session.lastUsedAt());
        entity.setExpiresAt(session.expiresAt());
        entity.setRevokedAt(session.revokedAt());
        return entity;
    }

    private Session toDomain(UserSessionJpaEntity entity) {
        return new Session(
            entity.getId(),
            entity.getUserId(),
            entity.getRefreshTokenHash(),
            entity.getDeviceId(),
            entity.getDeviceName(),
            entity.getCreatedAt(),
            entity.getLastUsedAt(),
            entity.getExpiresAt(),
            entity.getRevokedAt()
        );
    }
}

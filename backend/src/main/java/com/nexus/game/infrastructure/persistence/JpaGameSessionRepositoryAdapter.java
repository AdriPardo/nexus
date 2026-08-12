package com.nexus.game.infrastructure.persistence;

import com.nexus.content.domain.ContextType;
import com.nexus.game.application.GameSessionRepository;
import com.nexus.game.domain.GameMode;
import com.nexus.game.domain.GameSession;
import com.nexus.game.domain.GameSessionStatus;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaGameSessionRepositoryAdapter implements GameSessionRepository {

    private final SpringDataGameSessionRepository repository;

    public JpaGameSessionRepositoryAdapter(SpringDataGameSessionRepository repository) {
        this.repository = repository;
    }

    @Override
    public GameSession save(GameSession session) {
        return toDomain(repository.save(toEntity(session)));
    }

    @Override
    public Optional<GameSession> findById(UUID sessionId) {
        return repository.findById(sessionId).map(this::toDomain);
    }

    private GameSessionJpaEntity toEntity(GameSession session) {
        GameSessionJpaEntity entity = new GameSessionJpaEntity();
        entity.setId(session.id());
        entity.setContextType(session.contextType().name());
        entity.setContextId(session.contextId());
        entity.setGameMode(session.gameMode().name());
        entity.setPackId(session.packId());
        entity.setStatus(session.status().name());
        entity.setStartedAt(session.startedAt());
        entity.setFinishedAt(session.finishedAt());
        entity.setCreatedBy(session.createdBy());
        entity.setCreatedAt(session.createdAt());
        return entity;
    }

    private GameSession toDomain(GameSessionJpaEntity entity) {
        return new GameSession(
            entity.getId(),
            ContextType.valueOf(entity.getContextType()),
            entity.getContextId(),
            GameMode.valueOf(entity.getGameMode()),
            entity.getPackId(),
            GameSessionStatus.valueOf(entity.getStatus()),
            entity.getStartedAt(),
            entity.getFinishedAt(),
            entity.getCreatedBy(),
            entity.getCreatedAt()
        );
    }
}

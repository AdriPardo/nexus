package com.nexus.game.infrastructure.persistence;

import com.nexus.game.application.GameRoundRepository;
import com.nexus.game.domain.GameRound;
import com.nexus.game.domain.GameRoundStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaGameRoundRepositoryAdapter implements GameRoundRepository {

    private final SpringDataGameRoundRepository repository;

    public JpaGameRoundRepositoryAdapter(SpringDataGameRoundRepository repository) {
        this.repository = repository;
    }

    @Override
    public GameRound save(GameRound round) {
        GameRoundJpaEntity existing = repository.findById(round.id()).orElse(null);
        GameRoundJpaEntity entity = toEntity(round);
        if (existing != null) {
            entity.setVersion(existing.getVersion());
        }
        return toDomain(repository.save(entity));
    }

    @Override
    public Optional<GameRound> findById(UUID roundId) {
        return repository.findById(roundId).map(this::toDomain);
    }

    @Override
    public Optional<GameRound> findCurrentBySessionId(UUID sessionId) {
        return repository.findFirstByGameSessionIdOrderByRoundNumberDesc(sessionId).map(this::toDomain);
    }

    @Override
    public List<GameRound> findBySessionId(UUID sessionId) {
        return repository.findByGameSessionIdOrderByRoundNumberDesc(sessionId).stream().map(this::toDomain).toList();
    }

    private GameRoundJpaEntity toEntity(GameRound round) {
        GameRoundJpaEntity entity = new GameRoundJpaEntity();
        entity.setId(round.id());
        entity.setGameSessionId(round.gameSessionId());
        entity.setRoundNumber(round.roundNumber());
        entity.setPromptId(round.promptId());
        entity.setStatus(round.status().name());
        entity.setStartedAt(round.startedAt());
        entity.setRevealedAt(round.revealedAt());
        entity.setResolutionData(round.resolutionData());
        entity.setRevealData(round.revealData());
        entity.setVersion(round.version());
        return entity;
    }

    private GameRound toDomain(GameRoundJpaEntity entity) {
        return new GameRound(
            entity.getId(),
            entity.getGameSessionId(),
            entity.getRoundNumber(),
            entity.getPromptId(),
            GameRoundStatus.valueOf(entity.getStatus()),
            entity.getStartedAt(),
            entity.getRevealedAt(),
            entity.getResolutionData(),
            entity.getRevealData(),
            entity.getVersion()
        );
    }
}

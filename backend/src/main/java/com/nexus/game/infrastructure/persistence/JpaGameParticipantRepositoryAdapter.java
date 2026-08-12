package com.nexus.game.infrastructure.persistence;

import com.nexus.game.application.GameParticipantRepository;
import com.nexus.game.domain.GameParticipant;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaGameParticipantRepositoryAdapter implements GameParticipantRepository {

    private final SpringDataGameParticipantRepository repository;

    public JpaGameParticipantRepositoryAdapter(SpringDataGameParticipantRepository repository) {
        this.repository = repository;
    }

    @Override
    public GameParticipant save(GameParticipant participant) {
        return toDomain(repository.save(toEntity(participant)));
    }

    @Override
    public List<GameParticipant> findBySessionId(UUID sessionId) {
        return repository.findByGameSessionId(sessionId).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<GameParticipant> findBySessionIdAndUserId(UUID sessionId, UUID userId) {
        return repository.findByGameSessionIdAndUserId(sessionId, userId).map(this::toDomain);
    }

    @Override
    public Optional<GameParticipant> findBySessionIdAndPartyParticipantId(UUID sessionId, UUID partyParticipantId) {
        return repository.findByGameSessionIdAndPartyParticipantId(sessionId, partyParticipantId).map(this::toDomain);
    }

    private GameParticipantJpaEntity toEntity(GameParticipant participant) {
        GameParticipantJpaEntity entity = new GameParticipantJpaEntity();
        entity.setId(participant.id());
        entity.setGameSessionId(participant.gameSessionId());
        entity.setUserId(participant.userId());
        entity.setPartyParticipantId(participant.partyParticipantId());
        entity.setDisplayName(participant.displayName());
        entity.setJoinedAt(participant.joinedAt());
        return entity;
    }

    private GameParticipant toDomain(GameParticipantJpaEntity entity) {
        return new GameParticipant(
            entity.getId(),
            entity.getGameSessionId(),
            entity.getUserId(),
            entity.getPartyParticipantId(),
            entity.getDisplayName(),
            entity.getJoinedAt()
        );
    }
}

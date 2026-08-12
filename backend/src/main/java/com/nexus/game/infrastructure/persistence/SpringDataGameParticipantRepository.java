package com.nexus.game.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataGameParticipantRepository extends JpaRepository<GameParticipantJpaEntity, UUID> {

    List<GameParticipantJpaEntity> findByGameSessionId(UUID gameSessionId);

    Optional<GameParticipantJpaEntity> findByGameSessionIdAndUserId(UUID gameSessionId, UUID userId);

    Optional<GameParticipantJpaEntity> findByGameSessionIdAndPartyParticipantId(UUID gameSessionId, UUID partyParticipantId);
}

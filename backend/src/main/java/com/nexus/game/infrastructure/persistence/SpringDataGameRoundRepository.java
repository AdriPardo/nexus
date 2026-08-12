package com.nexus.game.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataGameRoundRepository extends JpaRepository<GameRoundJpaEntity, UUID> {

    List<GameRoundJpaEntity> findByGameSessionIdOrderByRoundNumberDesc(UUID gameSessionId);

    Optional<GameRoundJpaEntity> findFirstByGameSessionIdOrderByRoundNumberDesc(UUID gameSessionId);
}

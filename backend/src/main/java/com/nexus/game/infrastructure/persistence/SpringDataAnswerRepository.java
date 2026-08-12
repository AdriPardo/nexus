package com.nexus.game.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataAnswerRepository extends JpaRepository<AnswerJpaEntity, UUID> {

    List<AnswerJpaEntity> findByRoundId(UUID roundId);

    Optional<AnswerJpaEntity> findByRoundIdAndParticipantId(UUID roundId, UUID participantId);

    long countByRoundId(UUID roundId);
}

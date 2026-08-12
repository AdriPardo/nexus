package com.nexus.game.application;

import com.nexus.game.domain.Answer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AnswerRepository {

    Answer save(Answer answer);

    List<Answer> findByRoundId(UUID roundId);

    Optional<Answer> findByRoundIdAndParticipantId(UUID roundId, UUID participantId);

    long countByRoundId(UUID roundId);
}

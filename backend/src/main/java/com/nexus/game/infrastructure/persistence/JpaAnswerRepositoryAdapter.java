package com.nexus.game.infrastructure.persistence;

import com.nexus.game.application.AnswerRepository;
import com.nexus.game.domain.Answer;
import com.nexus.game.domain.ResponseType;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaAnswerRepositoryAdapter implements AnswerRepository {

    private final SpringDataAnswerRepository repository;

    public JpaAnswerRepositoryAdapter(SpringDataAnswerRepository repository) {
        this.repository = repository;
    }

    @Override
    public Answer save(Answer answer) {
        return toDomain(repository.save(toEntity(answer)));
    }

    @Override
    public List<Answer> findByRoundId(UUID roundId) {
        return repository.findByRoundId(roundId).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Answer> findByRoundIdAndParticipantId(UUID roundId, UUID participantId) {
        return repository.findByRoundIdAndParticipantId(roundId, participantId).map(this::toDomain);
    }

    @Override
    public long countByRoundId(UUID roundId) {
        return repository.countByRoundId(roundId);
    }

    private AnswerJpaEntity toEntity(Answer answer) {
        AnswerJpaEntity entity = new AnswerJpaEntity();
        entity.setId(answer.id());
        entity.setRoundId(answer.roundId());
        entity.setPromptId(answer.promptId());
        entity.setParticipantId(answer.participantId());
        entity.setResponseType(answer.responseType().name());
        entity.setResponseData(answer.responseData());
        entity.setSubmittedAt(answer.submittedAt());
        return entity;
    }

    private Answer toDomain(AnswerJpaEntity entity) {
        return new Answer(
            entity.getId(),
            entity.getRoundId(),
            entity.getPromptId(),
            entity.getParticipantId(),
            ResponseType.valueOf(entity.getResponseType()),
            entity.getResponseData(),
            entity.getSubmittedAt()
        );
    }
}

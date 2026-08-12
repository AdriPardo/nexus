package com.nexus.relationship.infrastructure.persistence;

import com.nexus.relationship.application.RelationshipParticipantRepository;
import com.nexus.relationship.domain.RelationshipParticipant;
import com.nexus.relationship.domain.RelationshipStatus;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaRelationshipParticipantRepositoryAdapter implements RelationshipParticipantRepository {

    private final SpringDataRelationshipParticipantRepository repository;

    public JpaRelationshipParticipantRepositoryAdapter(SpringDataRelationshipParticipantRepository repository) {
        this.repository = repository;
    }

    @Override
    public RelationshipParticipant save(RelationshipParticipant participant) {
        return toDomain(repository.save(toEntity(participant)));
    }

    @Override
    public List<RelationshipParticipant> findByRelationshipId(UUID relationshipId) {
        return repository.findByRelationshipId(relationshipId).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<RelationshipParticipant> findByRelationshipIdAndUserId(UUID relationshipId, UUID userId) {
        return repository.findByRelationshipIdAndUserId(relationshipId, userId).map(this::toDomain);
    }

    @Override
    public List<RelationshipParticipant> findByUserIdAndRelationshipStatuses(UUID userId, List<RelationshipStatus> statuses) {
        return repository.findByUserIdAndRelationshipStatuses(userId, statuses.stream().map(Enum::name).toList())
            .stream()
            .map(this::toDomain)
            .toList();
    }

    private RelationshipParticipantJpaEntity toEntity(RelationshipParticipant participant) {
        RelationshipParticipantJpaEntity entity = new RelationshipParticipantJpaEntity();
        entity.setId(participant.id());
        entity.setRelationshipId(participant.relationshipId());
        entity.setUserId(participant.userId());
        entity.setJoinedAt(participant.joinedAt());
        return entity;
    }

    private RelationshipParticipant toDomain(RelationshipParticipantJpaEntity entity) {
        return new RelationshipParticipant(
            entity.getId(),
            entity.getRelationshipId(),
            entity.getUserId(),
            entity.getJoinedAt()
        );
    }
}

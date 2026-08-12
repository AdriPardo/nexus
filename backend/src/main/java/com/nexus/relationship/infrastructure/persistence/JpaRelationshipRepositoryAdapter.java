package com.nexus.relationship.infrastructure.persistence;

import com.nexus.relationship.application.RelationshipRepository;
import com.nexus.relationship.domain.Relationship;
import com.nexus.relationship.domain.RelationshipStatus;
import com.nexus.relationship.domain.RelationshipType;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public class JpaRelationshipRepositoryAdapter implements RelationshipRepository {

    private final SpringDataRelationshipRepository repository;

    public JpaRelationshipRepositoryAdapter(SpringDataRelationshipRepository repository) {
        this.repository = repository;
    }

    @Override
    public Relationship save(Relationship relationship) {
        return toDomain(repository.save(toEntity(relationship)));
    }

    @Override
    public Optional<Relationship> findById(UUID relationshipId) {
        return repository.findById(relationshipId).map(this::toDomain);
    }

    @Override
    public Optional<Relationship> findActiveOrPendingCoupleForUser(UUID userId) {
        return repository.findCurrentCouplesForUser(userId).stream().findFirst().map(this::toDomain);
    }

    private RelationshipJpaEntity toEntity(Relationship relationship) {
        RelationshipJpaEntity entity = new RelationshipJpaEntity();
        entity.setId(relationship.id());
        entity.setType(relationship.type().name());
        entity.setStatus(relationship.status().name());
        entity.setCreatedAt(relationship.createdAt());
        entity.setUpdatedAt(relationship.updatedAt());
        return entity;
    }

    private Relationship toDomain(RelationshipJpaEntity entity) {
        return new Relationship(
            entity.getId(),
            RelationshipType.valueOf(entity.getType()),
            RelationshipStatus.valueOf(entity.getStatus()),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
}

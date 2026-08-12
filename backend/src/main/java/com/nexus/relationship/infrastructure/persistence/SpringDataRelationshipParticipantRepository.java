package com.nexus.relationship.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataRelationshipParticipantRepository extends JpaRepository<RelationshipParticipantJpaEntity, UUID> {

    List<RelationshipParticipantJpaEntity> findByRelationshipId(UUID relationshipId);

    Optional<RelationshipParticipantJpaEntity> findByRelationshipIdAndUserId(UUID relationshipId, UUID userId);

    @Query("""
        select p from RelationshipParticipantJpaEntity p
        join RelationshipJpaEntity r on r.id = p.relationshipId
        where p.userId = :userId and r.status in :statuses
        """)
    List<RelationshipParticipantJpaEntity> findByUserIdAndRelationshipStatuses(
        @Param("userId") UUID userId,
        @Param("statuses") List<String> statuses
    );
}

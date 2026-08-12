package com.nexus.relationship.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataRelationshipRepository extends JpaRepository<RelationshipJpaEntity, UUID> {

    @Query("""
        select r from RelationshipJpaEntity r
        join RelationshipParticipantJpaEntity p on p.relationshipId = r.id
        where p.userId = :userId
          and r.type = 'COUPLE'
          and r.status in ('PENDING', 'ACTIVE')
        order by r.createdAt desc
        """)
    java.util.List<RelationshipJpaEntity> findCurrentCouplesForUser(@Param("userId") UUID userId);
}

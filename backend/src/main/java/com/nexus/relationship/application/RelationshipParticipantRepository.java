package com.nexus.relationship.application;

import com.nexus.relationship.domain.RelationshipParticipant;
import com.nexus.relationship.domain.RelationshipStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RelationshipParticipantRepository {

    RelationshipParticipant save(RelationshipParticipant participant);

    List<RelationshipParticipant> findByRelationshipId(UUID relationshipId);

    Optional<RelationshipParticipant> findByRelationshipIdAndUserId(UUID relationshipId, UUID userId);

    List<RelationshipParticipant> findByUserIdAndRelationshipStatuses(UUID userId, List<RelationshipStatus> statuses);
}

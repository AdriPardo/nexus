package com.nexus.relationship.application;

import com.nexus.relationship.domain.Relationship;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RelationshipRepository {

    Relationship save(Relationship relationship);

    Optional<Relationship> findById(UUID relationshipId);

    Optional<Relationship> findActiveOrPendingCoupleForUser(UUID userId);
}

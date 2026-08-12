package com.nexus.relationship.application;

import com.nexus.relationship.domain.CoupleRelationshipPolicy;
import com.nexus.relationship.domain.Relationship;
import com.nexus.relationship.domain.RelationshipParticipant;
import com.nexus.relationship.domain.RelationshipStatus;
import com.nexus.relationship.domain.RelationshipType;
import com.nexus.shared.domain.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class CoupleAuthorizationService {

    private final RelationshipRepository relationshipRepository;
    private final RelationshipParticipantRepository participantRepository;

    public CoupleAuthorizationService(
        RelationshipRepository relationshipRepository,
        RelationshipParticipantRepository participantRepository
    ) {
        this.relationshipRepository = relationshipRepository;
        this.participantRepository = participantRepository;
    }

    public Relationship requireParticipantAccess(UUID relationshipId, UUID userId) {
        Relationship relationship = relationshipRepository.findById(relationshipId)
            .orElseThrow(() -> new DomainException("COUPLE_NOT_FOUND", "Couple was not found", HttpStatus.NOT_FOUND));

        if (relationship.type() != RelationshipType.COUPLE || relationship.status() == RelationshipStatus.ENDED) {
            throw new DomainException("COUPLE_NOT_FOUND", "Couple was not found", HttpStatus.NOT_FOUND);
        }

        List<RelationshipParticipant> participants = participantRepository.findByRelationshipId(relationshipId);
        CoupleRelationshipPolicy.ensureParticipant(userId, participants);
        return relationship;
    }

    public void ensureActiveCoupleContext(UUID relationshipId, UUID userId) {
        Relationship relationship = requireParticipantAccess(relationshipId, userId);
        if (relationship.status() != RelationshipStatus.ACTIVE) {
            throw new DomainException("COUPLE_NOT_ACTIVE", "Couple is not active yet", HttpStatus.CONFLICT);
        }
    }
}

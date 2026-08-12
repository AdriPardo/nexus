package com.nexus.relationship.domain;

import com.nexus.shared.domain.DomainException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.UUID;

public final class CoupleRelationshipPolicy {

    public static final int COUPLE_MAX_PARTICIPANTS = 2;

    private CoupleRelationshipPolicy() {
    }

    public static void ensureCanCreate(UUID userId, List<RelationshipParticipant> existingMemberships) {
        if (!existingMemberships.isEmpty()) {
            throw new DomainException("COUPLE_ALREADY_EXISTS", "User already belongs to a couple", HttpStatus.CONFLICT);
        }
    }

    public static void ensureExactlyTwoParticipantsWhenActive(List<RelationshipParticipant> participants) {
        if (participants.size() != COUPLE_MAX_PARTICIPANTS) {
            throw new DomainException(
                "COUPLE_REQUIRES_TWO_PARTICIPANTS",
                "An active couple requires exactly two participants",
                HttpStatus.CONFLICT
            );
        }
    }

    public static void ensureParticipant(UUID userId, List<RelationshipParticipant> participants) {
        boolean allowed = participants.stream().anyMatch(participant -> participant.userId().equals(userId));
        if (!allowed) {
            throw new DomainException("COUPLE_ACCESS_DENIED", "User cannot access this couple", HttpStatus.FORBIDDEN);
        }
    }
}

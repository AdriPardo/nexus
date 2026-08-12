package com.nexus.party.domain;

import com.nexus.shared.domain.DomainException;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.UUID;

public final class PartyAccessPolicy {

    private PartyAccessPolicy() {
    }

    public static void ensureHost(UUID actorUserId, PartyRoom room) {
        if (!room.hostUserId().equals(actorUserId)) {
            throw new DomainException("PARTY_HOST_REQUIRED", "Only the party host can perform this action", HttpStatus.FORBIDDEN);
        }
    }

    public static void ensureParticipant(UUID roomId, UUID actorUserId, List<PartyParticipant> participants) {
        boolean allowed = participants.stream()
            .anyMatch(participant -> actorUserId.equals(participant.userId()));
        if (!allowed) {
            throw new DomainException("PARTY_ACCESS_DENIED", "User cannot access this party room", HttpStatus.FORBIDDEN);
        }
    }

    public static PartyParticipant requireGuestParticipant(UUID roomId, UUID participantId, List<PartyParticipant> participants) {
        return participants.stream()
            .filter(participant -> participant.id().equals(participantId))
            .filter(PartyParticipant::isGuest)
            .findFirst()
            .orElseThrow(() -> new DomainException("PARTY_GUEST_ACCESS_DENIED", "Guest cannot access this party room", HttpStatus.FORBIDDEN));
    }
}

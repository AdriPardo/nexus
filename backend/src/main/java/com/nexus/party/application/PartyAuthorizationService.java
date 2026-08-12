package com.nexus.party.application;

import com.nexus.identity.infrastructure.security.AuthenticatedUser;
import com.nexus.party.domain.PartyAccessPolicy;
import com.nexus.party.domain.PartyCodeGenerator;
import com.nexus.party.domain.PartyParticipant;
import com.nexus.party.domain.PartyRoom;
import com.nexus.party.domain.PartyRoomStatus;
import com.nexus.party.infrastructure.security.AuthenticatedGuest;
import com.nexus.party.infrastructure.security.PartyGuestTokenService;
import com.nexus.identity.application.RefreshTokenHasher;
import com.nexus.shared.application.ClockPort;
import com.nexus.shared.domain.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class PartyAuthorizationService {

    private final PartyRoomRepository partyRoomRepository;
    private final PartyParticipantRepository partyParticipantRepository;
    private final ClockPort clockPort;

    public PartyAuthorizationService(
        PartyRoomRepository partyRoomRepository,
        PartyParticipantRepository partyParticipantRepository,
        ClockPort clockPort
    ) {
        this.partyRoomRepository = partyRoomRepository;
        this.partyParticipantRepository = partyParticipantRepository;
        this.clockPort = clockPort;
    }

    public PartyRoom requireRoomAccess(UUID roomId, Authentication authentication) {
        PartyRoom room = partyRoomRepository.findById(roomId)
            .orElseThrow(() -> new DomainException("PARTY_NOT_FOUND", "Party room was not found", HttpStatus.NOT_FOUND));

        ensureRoomUsable(room);

        if (authentication != null && authentication.getPrincipal() instanceof AuthenticatedGuest guest) {
            if (!guest.roomId().equals(roomId)) {
                throw new DomainException("PARTY_GUEST_ACCESS_DENIED", "Guest cannot access this party room", HttpStatus.FORBIDDEN);
            }
            PartyAccessPolicy.requireGuestParticipant(roomId, guest.participantId(), partyParticipantRepository.findByRoomId(roomId));
            return room;
        }

        UUID userId = requireUserId(authentication);
        PartyAccessPolicy.ensureParticipant(roomId, userId, partyParticipantRepository.findByRoomId(roomId));
        return room;
    }

    public void ensureActivePartyContext(UUID roomId, UUID userId) {
        PartyRoom room = partyRoomRepository.findById(roomId)
            .orElseThrow(() -> new DomainException("PARTY_NOT_FOUND", "Party room was not found", HttpStatus.NOT_FOUND));
        ensureRoomUsable(room);
        if (room.status() != PartyRoomStatus.ACTIVE && room.status() != PartyRoomStatus.LOBBY) {
            throw new DomainException("PARTY_NOT_ACTIVE", "Party room is not active", HttpStatus.CONFLICT);
        }
        PartyAccessPolicy.ensureParticipant(roomId, userId, partyParticipantRepository.findByRoomId(roomId));
    }

    public void ensureActivePartyContext(UUID roomId, com.nexus.shared.infrastructure.security.SecurityActor.GameActor actor) {
        if (actor.userId() != null) {
            ensureActivePartyContext(roomId, actor.userId());
            return;
        }
        PartyRoom room = partyRoomRepository.findById(roomId)
            .orElseThrow(() -> new DomainException("PARTY_NOT_FOUND", "Party room was not found", HttpStatus.NOT_FOUND));
        ensureRoomUsable(room);
        if (room.status() != PartyRoomStatus.ACTIVE && room.status() != PartyRoomStatus.LOBBY) {
            throw new DomainException("PARTY_NOT_ACTIVE", "Party room is not active", HttpStatus.CONFLICT);
        }
        PartyAccessPolicy.requireGuestParticipant(roomId, actor.partyParticipantId(), partyParticipantRepository.findByRoomId(roomId));
    }

    public void ensureHost(UUID roomId, UUID userId) {
        PartyRoom room = partyRoomRepository.findById(roomId)
            .orElseThrow(() -> new DomainException("PARTY_NOT_FOUND", "Party room was not found", HttpStatus.NOT_FOUND));
        PartyAccessPolicy.ensureHost(userId, room);
    }

    private void ensureRoomUsable(PartyRoom room) {
        if (room.isExpiredAt(clockPort.now()) || room.status() == PartyRoomStatus.EXPIRED) {
            throw new DomainException("PARTY_EXPIRED", "Party room has expired", HttpStatus.GONE);
        }
    }

    private UUID requireUserId(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new DomainException("UNAUTHORIZED", "Authentication is required", HttpStatus.UNAUTHORIZED);
        }
        return user.userId();
    }
}

package com.nexus.party.application;

import com.nexus.party.domain.PartyCodeGenerator;
import com.nexus.party.domain.PartyParticipant;
import com.nexus.party.domain.PartyRoom;
import com.nexus.party.domain.PartyRoomStatus;
import com.nexus.party.infrastructure.security.PartyGuestTokenService;
import com.nexus.identity.application.RefreshTokenHasher;
import com.nexus.shared.application.AppProperties;
import com.nexus.shared.application.ClockPort;
import com.nexus.shared.domain.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Service
public class PartyApplicationService {

    private static final Duration PARTY_TTL = Duration.ofHours(6);

    private final PartyRoomRepository partyRoomRepository;
    private final PartyParticipantRepository partyParticipantRepository;
    private final PartyGuestSessionRepository partyGuestSessionRepository;
    private final PartyAuthorizationService partyAuthorizationService;
    private final PartyGuestTokenService partyGuestTokenService;
    private final RefreshTokenHasher refreshTokenHasher;
    private final AppProperties appProperties;
    private final ClockPort clockPort;

    public PartyApplicationService(
        PartyRoomRepository partyRoomRepository,
        PartyParticipantRepository partyParticipantRepository,
        PartyGuestSessionRepository partyGuestSessionRepository,
        PartyAuthorizationService partyAuthorizationService,
        PartyGuestTokenService partyGuestTokenService,
        RefreshTokenHasher refreshTokenHasher,
        AppProperties appProperties,
        ClockPort clockPort
    ) {
        this.partyRoomRepository = partyRoomRepository;
        this.partyParticipantRepository = partyParticipantRepository;
        this.partyGuestSessionRepository = partyGuestSessionRepository;
        this.partyAuthorizationService = partyAuthorizationService;
        this.partyGuestTokenService = partyGuestTokenService;
        this.refreshTokenHasher = refreshTokenHasher;
        this.appProperties = appProperties;
        this.clockPort = clockPort;
    }

    @Transactional
    public PartyView createParty(UUID hostUserId, String name) {
        var now = clockPort.now();
        PartyRoom room = partyRoomRepository.save(new PartyRoom(
            UUID.randomUUID(),
            hostUserId,
            name,
            PartyCodeGenerator.generate(6),
            PartyRoomStatus.LOBBY,
            now.plus(PARTY_TTL),
            now
        ));

        partyParticipantRepository.save(new PartyParticipant(
            UUID.randomUUID(),
            room.id(),
            hostUserId,
            null,
            "Host",
            now
        ));

        return toView(room, participants(room.id()));
    }

    @Transactional
    public JoinPartyResult joinByCode(String code, String displayName, UUID userId) {
        PartyRoom room = partyRoomRepository.findByCode(code.toUpperCase())
            .orElseThrow(() -> new DomainException("PARTY_NOT_FOUND", "Party room was not found", HttpStatus.NOT_FOUND));

        if (room.isExpiredAt(clockPort.now())) {
            throw new DomainException("PARTY_EXPIRED", "Party room has expired", HttpStatus.GONE);
        }
        if (room.status() == PartyRoomStatus.FINISHED || room.status() == PartyRoomStatus.EXPIRED) {
            throw new DomainException("PARTY_NOT_JOINABLE", "Party room is not joinable", HttpStatus.CONFLICT);
        }

        var now = clockPort.now();

        if (userId != null) {
            if (partyParticipantRepository.findByRoomIdAndUserId(room.id(), userId).isPresent()) {
                return new JoinPartyResult(toView(room, participants(room.id())), null);
            }
            partyParticipantRepository.save(new PartyParticipant(
                UUID.randomUUID(),
                room.id(),
                userId,
                null,
                displayName,
                now
            ));
            return new JoinPartyResult(toView(room, participants(room.id())), null);
        }

        UUID guestId = UUID.randomUUID();
        PartyParticipant guest = partyParticipantRepository.save(new PartyParticipant(
            UUID.randomUUID(),
            room.id(),
            null,
            guestId,
            displayName,
            now
        ));

        String guestToken = partyGuestTokenService.generate(room.id(), guest.id(), guestId);
        partyGuestSessionRepository.save(
            UUID.randomUUID(),
            room.id(),
            guest.id(),
            refreshTokenHasher.hash(guestToken),
            now.plus(Duration.ofHours(12)),
            now
        );

        return new JoinPartyResult(toView(room, participants(room.id())), guestToken);
    }

    @Transactional(readOnly = true)
    public PartyView getParty(UUID roomId, org.springframework.security.core.Authentication authentication) {
        PartyRoom room = partyAuthorizationService.requireRoomAccess(roomId, authentication);
        return toView(room, participants(room.id()));
    }

    @Transactional
    public PartyView startParty(UUID roomId, UUID hostUserId) {
        partyAuthorizationService.ensureHost(roomId, hostUserId);
        PartyRoom room = partyRoomRepository.findById(roomId)
            .orElseThrow(() -> new DomainException("PARTY_NOT_FOUND", "Party room was not found", HttpStatus.NOT_FOUND));

        if (room.status() != PartyRoomStatus.LOBBY) {
            throw new DomainException("PARTY_ALREADY_STARTED", "Party has already started", HttpStatus.CONFLICT);
        }

        PartyRoom started = partyRoomRepository.save(new PartyRoom(
            room.id(),
            room.hostUserId(),
            room.name(),
            room.code(),
            PartyRoomStatus.ACTIVE,
            room.expiresAt(),
            room.createdAt()
        ));

        return toView(started, participants(room.id()));
    }

    @Transactional
    public PartyView finishParty(UUID roomId, UUID hostUserId) {
        partyAuthorizationService.ensureHost(roomId, hostUserId);
        PartyRoom room = partyRoomRepository.findById(roomId)
            .orElseThrow(() -> new DomainException("PARTY_NOT_FOUND", "Party room was not found", HttpStatus.NOT_FOUND));

        PartyRoom finished = partyRoomRepository.save(new PartyRoom(
            room.id(),
            room.hostUserId(),
            room.name(),
            room.code(),
            PartyRoomStatus.FINISHED,
            room.expiresAt(),
            room.createdAt()
        ));

        return toView(finished, participants(room.id()));
    }

    private List<ParticipantView> participants(UUID roomId) {
        return partyParticipantRepository.findByRoomId(roomId)
            .stream()
            .map(participant -> new ParticipantView(
                participant.id(),
                participant.displayName(),
                participant.userId() != null,
                participant.joinedAt()
            ))
            .toList();
    }

    private String inviteLink(PartyRoom room) {
        return appProperties.baseUrl() + "/join/party/" + room.code();
    }

    private PartyView toView(PartyRoom room, List<ParticipantView> participants) {
        return new PartyView(
            room.id(),
            room.hostUserId(),
            room.name(),
            room.code(),
            room.status().name(),
            room.expiresAt(),
            inviteLink(room),
            participants
        );
    }

    public record PartyView(
        UUID id,
        UUID hostUserId,
        String name,
        String code,
        String status,
        java.time.OffsetDateTime expiresAt,
        String inviteLink,
        List<ParticipantView> participants
    ) {
    }

    public record ParticipantView(
        UUID id,
        String displayName,
        boolean registered,
        java.time.OffsetDateTime joinedAt
    ) {
    }

    public record JoinPartyResult(PartyView party, String guestSessionToken) {
    }
}

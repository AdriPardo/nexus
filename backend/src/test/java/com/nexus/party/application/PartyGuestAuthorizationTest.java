package com.nexus.party.application;

import com.nexus.party.domain.PartyParticipant;
import com.nexus.party.domain.PartyRoom;
import com.nexus.party.domain.PartyRoomStatus;
import com.nexus.party.infrastructure.security.AuthenticatedGuest;
import com.nexus.shared.domain.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PartyGuestAuthorizationTest {

    private PartyRoomRepository partyRoomRepository;
    private PartyParticipantRepository partyParticipantRepository;
    private PartyAuthorizationService authorizationService;

    @BeforeEach
    void setUp() {
        partyRoomRepository = mock(PartyRoomRepository.class);
        partyParticipantRepository = mock(PartyParticipantRepository.class);
        authorizationService = new PartyAuthorizationService(
            partyRoomRepository,
            partyParticipantRepository,
            () -> OffsetDateTime.parse("2026-08-12T10:00:00Z")
        );
    }

    @Test
    void guestCannotReadOtherParty() {
        UUID allowedRoomId = UUID.randomUUID();
        UUID otherRoomId = UUID.randomUUID();
        UUID participantId = UUID.randomUUID();

        when(partyRoomRepository.findById(otherRoomId)).thenReturn(Optional.of(room(otherRoomId)));
        when(partyParticipantRepository.findByRoomId(otherRoomId)).thenReturn(List.of(
            guestParticipant(otherRoomId, participantId)
        ));

        AuthenticatedGuest guest = new AuthenticatedGuest(allowedRoomId, participantId, UUID.randomUUID());
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
            guest,
            null,
            AuthorityUtils.createAuthorityList("ROLE_PARTY_GUEST")
        );

        assertThatThrownBy(() -> authorizationService.requireRoomAccess(otherRoomId, authentication))
            .isInstanceOf(DomainException.class)
            .hasMessage("Guest cannot access this party room");
    }

    private PartyRoom room(UUID id) {
        return new PartyRoom(
            id,
            UUID.randomUUID(),
            "Birthday",
            "ABC123",
            PartyRoomStatus.LOBBY,
            OffsetDateTime.parse("2026-08-12T20:00:00Z"),
            OffsetDateTime.parse("2026-08-12T09:00:00Z")
        );
    }

    private PartyParticipant guestParticipant(UUID roomId, UUID participantId) {
        return new PartyParticipant(participantId, roomId, null, UUID.randomUUID(), "Guest", OffsetDateTime.now());
    }
}

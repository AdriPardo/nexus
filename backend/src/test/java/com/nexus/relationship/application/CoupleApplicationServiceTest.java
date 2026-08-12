package com.nexus.relationship.application;

import com.nexus.relationship.domain.Invite;
import com.nexus.relationship.domain.InviteStatus;
import com.nexus.relationship.domain.InviteType;
import com.nexus.relationship.domain.Relationship;
import com.nexus.relationship.domain.RelationshipParticipant;
import com.nexus.relationship.domain.RelationshipStatus;
import com.nexus.relationship.domain.RelationshipType;
import com.nexus.shared.application.AppProperties;
import com.nexus.shared.application.ClockPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CoupleApplicationServiceTest {

    private RelationshipRepository relationshipRepository;
    private RelationshipParticipantRepository participantRepository;
    private InviteRepository inviteRepository;
    private CoupleApplicationService service;

    @BeforeEach
    void setUp() {
        relationshipRepository = mock(RelationshipRepository.class);
        participantRepository = mock(RelationshipParticipantRepository.class);
        inviteRepository = mock(InviteRepository.class);
        CoupleAuthorizationService authorizationService = new CoupleAuthorizationService(
            relationshipRepository,
            participantRepository
        );
        ClockPort clockPort = () -> OffsetDateTime.parse("2026-08-12T10:00:00Z");
        service = new CoupleApplicationService(
            relationshipRepository,
            participantRepository,
            inviteRepository,
            authorizationService,
            new AppProperties("https://app.nexus.game"),
            clockPort
        );
    }

    @Test
    void joinActivatesCoupleWithTwoParticipants() {
        UUID coupleId = UUID.randomUUID();
        UUID inviterId = UUID.randomUUID();
        UUID partnerId = UUID.randomUUID();

        Invite invite = new Invite(
            UUID.randomUUID(),
            InviteType.COUPLE,
            coupleId,
            "token123",
            inviterId,
            OffsetDateTime.parse("2026-08-13T10:00:00Z"),
            1,
            0,
            InviteStatus.ACTIVE,
            OffsetDateTime.parse("2026-08-12T10:00:00Z")
        );

        Relationship pending = new Relationship(
            coupleId,
            RelationshipType.COUPLE,
            RelationshipStatus.PENDING,
            OffsetDateTime.parse("2026-08-12T09:00:00Z"),
            OffsetDateTime.parse("2026-08-12T09:00:00Z")
        );

        when(inviteRepository.findByToken("token123")).thenReturn(Optional.of(invite));
        when(relationshipRepository.findById(coupleId)).thenReturn(Optional.of(pending));
        when(participantRepository.findByUserIdAndRelationshipStatuses(partnerId, List.of(RelationshipStatus.PENDING, RelationshipStatus.ACTIVE)))
            .thenReturn(List.of());
        when(participantRepository.findByRelationshipId(coupleId))
            .thenReturn(List.of(participant(coupleId, inviterId)))
            .thenReturn(List.of(
                participant(coupleId, inviterId),
                participant(coupleId, partnerId)
            ));
        when(participantRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(relationshipRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(inviteRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        CoupleApplicationService.CoupleView view = service.joinCouple("token123", partnerId);

        assertThat(view.status()).isEqualTo("ACTIVE");
        assertThat(view.participantUserIds()).containsExactlyInAnyOrder(inviterId, partnerId);
    }

    private RelationshipParticipant participant(UUID relationshipId, UUID userId) {
        return new RelationshipParticipant(UUID.randomUUID(), relationshipId, userId, OffsetDateTime.now());
    }
}

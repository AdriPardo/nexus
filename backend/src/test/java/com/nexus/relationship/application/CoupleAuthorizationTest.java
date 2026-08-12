package com.nexus.relationship.application;

import com.nexus.relationship.domain.Relationship;
import com.nexus.relationship.domain.RelationshipParticipant;
import com.nexus.relationship.domain.RelationshipStatus;
import com.nexus.relationship.domain.RelationshipType;
import com.nexus.shared.domain.DomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CoupleAuthorizationTest {

    private RelationshipRepository relationshipRepository;
    private RelationshipParticipantRepository participantRepository;
    private CoupleAuthorizationService authorizationService;

    @BeforeEach
    void setUp() {
        relationshipRepository = mock(RelationshipRepository.class);
        participantRepository = mock(RelationshipParticipantRepository.class);
        authorizationService = new CoupleAuthorizationService(relationshipRepository, participantRepository);
    }

    @Test
    void userCannotAccessOtherCouple() {
        UUID coupleId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID outsiderId = UUID.randomUUID();

        when(relationshipRepository.findById(coupleId)).thenReturn(Optional.of(relationship(coupleId)));
        when(participantRepository.findByRelationshipId(coupleId)).thenReturn(List.of(participant(coupleId, ownerId)));

        assertThatThrownBy(() -> authorizationService.requireParticipantAccess(coupleId, outsiderId))
            .isInstanceOf(DomainException.class)
            .hasMessage("User cannot access this couple");
    }

    @Test
    void userCannotUseInactiveCoupleContext() {
        UUID coupleId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(relationshipRepository.findById(coupleId)).thenReturn(Optional.of(new Relationship(
            coupleId,
            RelationshipType.COUPLE,
            RelationshipStatus.PENDING,
            OffsetDateTime.now(),
            OffsetDateTime.now()
        )));
        when(participantRepository.findByRelationshipId(coupleId)).thenReturn(List.of(participant(coupleId, userId)));

        assertThatThrownBy(() -> authorizationService.ensureActiveCoupleContext(coupleId, userId))
            .isInstanceOf(DomainException.class)
            .hasMessage("Couple is not active yet");
    }

    private Relationship relationship(UUID id) {
        return new Relationship(
            id,
            RelationshipType.COUPLE,
            RelationshipStatus.ACTIVE,
            OffsetDateTime.now(),
            OffsetDateTime.now()
        );
    }

    private RelationshipParticipant participant(UUID relationshipId, UUID userId) {
        return new RelationshipParticipant(UUID.randomUUID(), relationshipId, userId, OffsetDateTime.now());
    }
}

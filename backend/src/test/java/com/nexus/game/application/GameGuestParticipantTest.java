package com.nexus.game.application;

import com.nexus.game.domain.GameParticipant;
import com.nexus.shared.infrastructure.security.SecurityActor.GameActor;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class GameGuestParticipantTest {

    @Test
    void gameActorGuestUsesPartyParticipantId() {
        UUID partyParticipantId = UUID.randomUUID();
        GameActor actor = GameActor.guest(partyParticipantId);

        assertThat(actor.userId()).isNull();
        assertThat(actor.partyParticipantId()).isEqualTo(partyParticipantId);
        assertThat(actor.actorKey()).isEqualTo(partyParticipantId);
    }

    @Test
    void gameParticipantSupportsGuestOnlyMembership() {
        GameParticipant guest = new GameParticipant(
            UUID.randomUUID(),
            UUID.randomUUID(),
            null,
            UUID.randomUUID(),
            "Guest Player",
            OffsetDateTime.parse("2026-08-12T10:00:00Z")
        );

        assertThat(guest.userId()).isNull();
        assertThat(guest.partyParticipantId()).isNotNull();
    }
}

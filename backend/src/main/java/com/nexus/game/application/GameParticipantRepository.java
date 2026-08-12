package com.nexus.game.application;

import com.nexus.game.domain.GameParticipant;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GameParticipantRepository {

    GameParticipant save(GameParticipant participant);

    List<GameParticipant> findBySessionId(UUID sessionId);

    Optional<GameParticipant> findBySessionIdAndUserId(UUID sessionId, UUID userId);

    Optional<GameParticipant> findBySessionIdAndPartyParticipantId(UUID sessionId, UUID partyParticipantId);
}

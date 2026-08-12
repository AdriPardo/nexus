package com.nexus.party.application;

import com.nexus.party.domain.PartyParticipant;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PartyParticipantRepository {

    PartyParticipant save(PartyParticipant participant);

    List<PartyParticipant> findByRoomId(UUID roomId);

    Optional<PartyParticipant> findByRoomIdAndUserId(UUID roomId, UUID userId);

    Optional<PartyParticipant> findById(UUID participantId);
}

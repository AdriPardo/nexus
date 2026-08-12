package com.nexus.party.application;

import com.nexus.party.domain.PartyRoom;

import java.util.Optional;
import java.util.UUID;

public interface PartyRoomRepository {

    PartyRoom save(PartyRoom room);

    Optional<PartyRoom> findById(UUID roomId);

    Optional<PartyRoom> findByCode(String code);
}

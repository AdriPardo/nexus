package com.nexus.party.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataPartyParticipantRepository extends JpaRepository<PartyParticipantJpaEntity, UUID> {

    List<PartyParticipantJpaEntity> findByRoomId(UUID roomId);

    Optional<PartyParticipantJpaEntity> findByRoomIdAndUserId(UUID roomId, UUID userId);
}

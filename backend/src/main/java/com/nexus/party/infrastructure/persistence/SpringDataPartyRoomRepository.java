package com.nexus.party.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataPartyRoomRepository extends JpaRepository<PartyRoomJpaEntity, UUID> {

    Optional<PartyRoomJpaEntity> findByCode(String code);
}

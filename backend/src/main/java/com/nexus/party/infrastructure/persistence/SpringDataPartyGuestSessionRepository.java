package com.nexus.party.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataPartyGuestSessionRepository extends JpaRepository<PartyGuestSessionJpaEntity, UUID> {

    Optional<PartyGuestSessionJpaEntity> findByTokenHash(String tokenHash);
}

package com.nexus.relationship.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataInviteRepository extends JpaRepository<InviteJpaEntity, UUID> {

    Optional<InviteJpaEntity> findByToken(String token);

    Optional<InviteJpaEntity> findByTypeAndTargetIdAndStatus(String type, UUID targetId, String status);
}

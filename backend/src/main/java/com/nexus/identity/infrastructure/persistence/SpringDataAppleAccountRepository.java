package com.nexus.identity.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataAppleAccountRepository extends JpaRepository<AppleAccountJpaEntity, UUID> {

    Optional<AppleAccountJpaEntity> findByAppleSubject(String appleSubject);
}

package com.nexus.identity.application;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface AppleAccountRepository {

    Optional<AppleAccountRecord> findBySubject(String subject);

    AppleAccountRecord save(AppleAccountRecord account);

    record AppleAccountRecord(
        UUID id,
        UUID userId,
        String subject,
        String email,
        boolean emailVerified,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
    ) {
    }
}

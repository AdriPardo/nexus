package com.nexus.content.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpringDataPromptRepository extends JpaRepository<PromptJpaEntity, UUID> {

    Optional<PromptJpaEntity> findByIdAndStatus(UUID id, String status);
}

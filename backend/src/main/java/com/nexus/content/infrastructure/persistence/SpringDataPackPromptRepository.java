package com.nexus.content.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SpringDataPackPromptRepository extends JpaRepository<PackPromptJpaEntity, PackPromptJpaEntity.PackPromptId> {

    List<PackPromptJpaEntity> findByPackIdOrderByPositionAsc(UUID packId);
}

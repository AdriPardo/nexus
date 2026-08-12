package com.nexus.group.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataGroupRepository extends JpaRepository<GroupJpaEntity, UUID> {
}

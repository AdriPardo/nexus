package com.nexus.analytics.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SpringDataAnalyticsEventRepository extends JpaRepository<AnalyticsEventJpaEntity, UUID> {
}

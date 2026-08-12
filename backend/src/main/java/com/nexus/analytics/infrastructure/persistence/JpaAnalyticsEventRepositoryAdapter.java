package com.nexus.analytics.infrastructure.persistence;

import com.nexus.analytics.application.AnalyticsEventRepository;
import com.nexus.analytics.domain.AnalyticsEvent;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JpaAnalyticsEventRepositoryAdapter implements AnalyticsEventRepository {

    private final SpringDataAnalyticsEventRepository repository;

    public JpaAnalyticsEventRepositoryAdapter(SpringDataAnalyticsEventRepository repository) {
        this.repository = repository;
    }

    @Override
    public void saveAll(List<AnalyticsEvent> events) {
        repository.saveAll(events.stream().map(this::toEntity).toList());
    }

    private AnalyticsEventJpaEntity toEntity(AnalyticsEvent event) {
        AnalyticsEventJpaEntity entity = new AnalyticsEventJpaEntity();
        entity.setId(event.id());
        entity.setUserId(event.userId());
        entity.setEventName(event.eventName());
        entity.setProperties(event.properties());
        entity.setPlatform(event.platform());
        entity.setAppVersion(event.appVersion());
        entity.setOccurredAt(event.occurredAt());
        entity.setReceivedAt(event.receivedAt());
        return entity;
    }
}

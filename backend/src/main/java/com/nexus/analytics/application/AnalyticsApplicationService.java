package com.nexus.analytics.application;

import com.nexus.analytics.application.command.TrackAnalyticsEventsCommand;
import com.nexus.analytics.domain.AnalyticsEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AnalyticsApplicationService {

    private static final int MAX_BATCH_SIZE = 50;

    private final AnalyticsEventRepository analyticsEventRepository;

    public AnalyticsApplicationService(AnalyticsEventRepository analyticsEventRepository) {
        this.analyticsEventRepository = analyticsEventRepository;
    }

    @Transactional
    public void trackEvents(TrackAnalyticsEventsCommand command) {
        if (command.events().isEmpty()) {
            return;
        }
        if (command.events().size() > MAX_BATCH_SIZE) {
            throw new IllegalArgumentException("Analytics batch exceeds max size of " + MAX_BATCH_SIZE);
        }

        List<AnalyticsEvent> events = command.events().stream()
            .map(event -> new AnalyticsEvent(
                UUID.randomUUID(),
                command.userId(),
                event.name(),
                event.properties(),
                command.platform(),
                command.appVersion(),
                event.occurredAt(),
                command.receivedAt()
            ))
            .toList();

        analyticsEventRepository.saveAll(events);
    }
}

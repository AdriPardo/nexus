package com.nexus.analytics.application;

import com.nexus.analytics.application.command.TrackAnalyticsEventsCommand;
import com.nexus.analytics.domain.AnalyticsEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class AnalyticsApplicationServiceTest {

    private CapturingAnalyticsEventRepository repository;
    private AnalyticsApplicationService service;

    @BeforeEach
    void setUp() {
        repository = new CapturingAnalyticsEventRepository();
        service = new AnalyticsApplicationService(repository);
    }

    @Test
    void tracksBatchOfEvents() {
        UUID userId = UUID.randomUUID();
        OffsetDateTime occurredAt = OffsetDateTime.parse("2026-08-12T10:00:00Z");
        OffsetDateTime receivedAt = OffsetDateTime.parse("2026-08-12T10:00:01Z");

        service.trackEvents(new TrackAnalyticsEventsCommand(
            userId,
            List.of(
                new TrackAnalyticsEventsCommand.EventPayload("sign_in", Map.of("source", "apple"), occurredAt),
                new TrackAnalyticsEventsCommand.EventPayload("home_view", Map.of(), occurredAt.plusSeconds(1))
            ),
            "ios",
            "1.0.0",
            receivedAt
        ));

        assertThat(repository.saved).hasSize(2);
        assertThat(repository.saved.get(0).eventName()).isEqualTo("sign_in");
        assertThat(repository.saved.get(0).userId()).isEqualTo(userId);
        assertThat(repository.saved.get(0).platform()).isEqualTo("ios");
    }

    @Test
    void rejectsOversizedBatch() {
        List<TrackAnalyticsEventsCommand.EventPayload> events = new ArrayList<>();
        for (int i = 0; i < 51; i++) {
            events.add(new TrackAnalyticsEventsCommand.EventPayload(
                "event_" + i,
                Map.of(),
                OffsetDateTime.parse("2026-08-12T10:00:00Z")
            ));
        }

        assertThatThrownBy(() -> service.trackEvents(new TrackAnalyticsEventsCommand(
            UUID.randomUUID(),
            events,
            "ios",
            "1.0.0",
            OffsetDateTime.parse("2026-08-12T10:00:01Z")
        ))).isInstanceOf(IllegalArgumentException.class);
    }

    private static final class CapturingAnalyticsEventRepository implements AnalyticsEventRepository {
        private final List<AnalyticsEvent> saved = new ArrayList<>();

        @Override
        public void saveAll(List<AnalyticsEvent> events) {
            saved.addAll(events);
        }
    }
}

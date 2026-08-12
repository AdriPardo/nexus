package com.nexus.analytics.application.command;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record TrackAnalyticsEventsCommand(
    UUID userId,
    List<EventPayload> events,
    String platform,
    String appVersion,
    OffsetDateTime receivedAt
) {

    public record EventPayload(
        String name,
        Map<String, String> properties,
        OffsetDateTime occurredAt
    ) {
    }
}

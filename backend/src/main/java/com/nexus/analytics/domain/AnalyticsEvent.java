package com.nexus.analytics.domain;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record AnalyticsEvent(
    UUID id,
    UUID userId,
    String eventName,
    Map<String, String> properties,
    String platform,
    String appVersion,
    OffsetDateTime occurredAt,
    OffsetDateTime receivedAt
) {
}

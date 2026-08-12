package com.nexus.analytics.api;

import com.nexus.analytics.application.AnalyticsApplicationService;
import com.nexus.analytics.application.command.TrackAnalyticsEventsCommand;
import com.nexus.shared.infrastructure.security.SecurityActor;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

    private final AnalyticsApplicationService analyticsApplicationService;

    public AnalyticsController(AnalyticsApplicationService analyticsApplicationService) {
        this.analyticsApplicationService = analyticsApplicationService;
    }

    @PostMapping("/events")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void trackEvents(Authentication authentication, @Valid @RequestBody TrackEventsRequest request) {
        analyticsApplicationService.trackEvents(new TrackAnalyticsEventsCommand(
            SecurityActor.registeredUserId(authentication),
            request.events().stream()
                .map(event -> new TrackAnalyticsEventsCommand.EventPayload(
                    event.name(),
                    event.properties(),
                    event.occurredAt()
                ))
                .toList(),
            request.platform(),
            request.appVersion(),
            OffsetDateTime.now()
        ));
    }

    public record TrackEventsRequest(
        @NotEmpty List<EventRequest> events,
        String platform,
        String appVersion
    ) {
    }

    public record EventRequest(
        @NotBlank String name,
        @NotNull Map<String, String> properties,
        @NotNull OffsetDateTime occurredAt
    ) {
    }
}

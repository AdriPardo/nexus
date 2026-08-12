package com.nexus.analytics.application;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "nexus.beta")
public record BetaProperties(
    boolean closedBetaEnabled,
    boolean requireEnrollment
) {
    public BetaProperties {
        if (!closedBetaEnabled) {
            requireEnrollment = false;
        }
    }
}

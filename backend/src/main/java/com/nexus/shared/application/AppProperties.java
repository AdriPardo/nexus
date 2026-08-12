package com.nexus.shared.application;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "nexus.app")
public record AppProperties(
    String baseUrl
) {
    public AppProperties {
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "https://app.nexus.game";
        }
    }
}

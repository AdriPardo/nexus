package com.nexus.identity.infrastructure.apple;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "nexus.apple")
public record AppleTokenVerifierProperties(
    String issuer,
    String audience
) {
}

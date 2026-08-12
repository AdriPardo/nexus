package com.nexus;

import com.nexus.analytics.application.BetaProperties;
import com.nexus.shared.application.AppProperties;
import com.nexus.identity.application.IdentitySecurityProperties;
import com.nexus.identity.infrastructure.apple.AppleTokenVerifierProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({IdentitySecurityProperties.class, AppleTokenVerifierProperties.class, BetaProperties.class, AppProperties.class})
public class NexusConfiguration {
}

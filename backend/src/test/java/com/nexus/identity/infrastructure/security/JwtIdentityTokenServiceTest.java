package com.nexus.identity.infrastructure.security;

import com.nexus.identity.application.IdentitySecurityProperties;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class JwtIdentityTokenServiceTest {

    @Test
    void generatesAndParsesAccessToken() {
        JwtIdentityTokenService service = new JwtIdentityTokenService(properties());
        UUID userId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();

        String token = service.generateAccessToken(userId, sessionId);
        var claims = service.parseAccessToken(token);

        assertThat(claims.userId()).isEqualTo(userId);
        assertThat(claims.sessionId()).isEqualTo(sessionId);
    }

    private IdentitySecurityProperties properties() {
        return new IdentitySecurityProperties(
            new IdentitySecurityProperties.JwtProperties(
                "nexus-backend",
                Duration.ofMinutes(15),
                Duration.ofDays(30),
                "0123456789012345678901234567890123456789012345678901234567890123"
            )
        );
    }
}

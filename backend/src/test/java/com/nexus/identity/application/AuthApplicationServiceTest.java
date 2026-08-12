package com.nexus.identity.application;

import com.nexus.identity.application.command.AuthenticateWithAppleCommand;
import com.nexus.identity.application.command.RefreshSessionCommand;
import com.nexus.identity.domain.AppleIdentity;
import com.nexus.identity.domain.Session;
import com.nexus.shared.application.ClockPort;
import com.nexus.user.application.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthApplicationServiceTest {

    private AppleIdentityTokenVerifier appleIdentityTokenVerifier;
    private UserRepository userRepository;
    private AppleAccountRepository appleAccountRepository;
    private SessionRepository sessionRepository;
    private IdentityTokenService identityTokenService;
    private RefreshTokenHasher refreshTokenHasher;
    private ClockPort clockPort;
    private AuthApplicationService service;

    @BeforeEach
    void setUp() {
        appleIdentityTokenVerifier = mock(AppleIdentityTokenVerifier.class);
        userRepository = mock(UserRepository.class);
        appleAccountRepository = mock(AppleAccountRepository.class);
        sessionRepository = mock(SessionRepository.class);
        identityTokenService = mock(IdentityTokenService.class);
        refreshTokenHasher = token -> "hash-" + token;
        clockPort = () -> OffsetDateTime.parse("2026-08-12T10:00:00Z");

        service = new AuthApplicationService(
            appleIdentityTokenVerifier,
            userRepository,
            appleAccountRepository,
            sessionRepository,
            identityTokenService,
            refreshTokenHasher,
            clockPort,
            new IdentitySecurityProperties(
                new IdentitySecurityProperties.JwtProperties(
                    "nexus-backend",
                    Duration.ofMinutes(15),
                    Duration.ofDays(30),
                    "0123456789012345678901234567890123456789012345678901234567890123"
                )
            )
        );
    }

    @Test
    void createsUserAndSessionOnFirstAppleSignIn() {
        when(appleIdentityTokenVerifier.verify("apple-token"))
            .thenReturn(new AppleIdentity("apple-subject", "alice@example.com", true));
        when(appleAccountRepository.findBySubject("apple-subject")).thenReturn(Optional.empty());
        when(userRepository.findByEmail("alice@example.com")).thenReturn(Optional.empty());
        when(userRepository.findByNormalizedUsername("alice")).thenReturn(Optional.empty());
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(appleAccountRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(sessionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(identityTokenService.generateAccessToken(any(), any())).thenReturn("access-token");

        AuthTokens tokens = service.authenticateWithApple(new AuthenticateWithAppleCommand("apple-token", "device-1", "iPhone"));

        assertThat(tokens.accessToken()).isEqualTo("access-token");
        assertThat(tokens.refreshToken()).contains(".");
        assertThat(tokens.refreshToken()).doesNotContain("hash-");
        assertThat(tokens.userId()).isNotNull();
        assertThat(tokens.sessionId()).isNotNull();
    }

    @Test
    void rotatesRefreshToken() {
        UUID userId = UUID.randomUUID();
        UUID sessionId = UUID.randomUUID();
        Session currentSession = new Session(
            sessionId,
            userId,
            "hash-refresh-token",
            "device-1",
            "iPhone",
            clockPort.now().minusDays(1),
            clockPort.now().minusMinutes(10),
            clockPort.now().plusDays(20),
            null
        );

        when(sessionRepository.findByRefreshTokenHash("hash-refresh-token")).thenReturn(Optional.of(currentSession));
        when(sessionRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(identityTokenService.generateAccessToken(any(), any())).thenReturn("access-token");

        AuthTokens tokens = service.refresh(new RefreshSessionCommand("refresh-token", "device-1"));

        assertThat(tokens.accessToken()).isEqualTo("access-token");
        assertThat(tokens.sessionId()).isNotEqualTo(sessionId);
        assertThat(tokens.refreshToken()).doesNotContain("hash-");
    }
}

package com.nexus.identity.application;

import com.nexus.identity.application.command.AuthenticateWithAppleCommand;
import com.nexus.identity.application.command.LogoutCommand;
import com.nexus.identity.application.command.RefreshSessionCommand;
import com.nexus.identity.domain.AppleIdentity;
import com.nexus.identity.domain.Session;
import com.nexus.shared.application.ClockPort;
import com.nexus.shared.domain.DomainException;
import com.nexus.user.application.UserRepository;
import com.nexus.user.domain.User;
import com.nexus.user.domain.UserStatus;
import com.nexus.user.domain.UsernameNormalizer;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.UUID;

@Service
public class AuthApplicationService {

    private final AppleIdentityTokenVerifier appleIdentityTokenVerifier;
    private final UserRepository userRepository;
    private final AppleAccountRepository appleAccountRepository;
    private final SessionRepository sessionRepository;
    private final IdentityTokenService identityTokenService;
    private final RefreshTokenHasher refreshTokenHasher;
    private final ClockPort clockPort;
    private final Duration refreshTokenTtl;

    public AuthApplicationService(
        AppleIdentityTokenVerifier appleIdentityTokenVerifier,
        UserRepository userRepository,
        AppleAccountRepository appleAccountRepository,
        SessionRepository sessionRepository,
        IdentityTokenService identityTokenService,
        RefreshTokenHasher refreshTokenHasher,
        ClockPort clockPort,
        IdentitySecurityProperties identitySecurityProperties
    ) {
        this.appleIdentityTokenVerifier = appleIdentityTokenVerifier;
        this.userRepository = userRepository;
        this.appleAccountRepository = appleAccountRepository;
        this.sessionRepository = sessionRepository;
        this.identityTokenService = identityTokenService;
        this.refreshTokenHasher = refreshTokenHasher;
        this.clockPort = clockPort;
        this.refreshTokenTtl = identitySecurityProperties.jwt().refreshTokenTtl();
    }

    @Transactional
    public AuthTokens authenticateWithApple(AuthenticateWithAppleCommand command) {
        AppleIdentity appleIdentity = appleIdentityTokenVerifier.verify(command.identityToken());
        OffsetDateTime now = clockPort.now();

        User user = appleAccountRepository.findBySubject(appleIdentity.subject())
            .flatMap(account -> userRepository.findById(account.userId()))
            .orElseGet(() -> registerUser(appleIdentity, now));

        ensureUserIsActive(user);
        CreatedSession session = newSession(user.id(), command.deviceId(), command.deviceName(), now);
        return issueTokens(session);
    }

    @Transactional
    public AuthTokens refresh(RefreshSessionCommand command) {
        OffsetDateTime now = clockPort.now();
        String refreshTokenHash = refreshTokenHasher.hash(command.refreshToken());
        Session currentSession = sessionRepository.findByRefreshTokenHash(refreshTokenHash)
            .orElseThrow(() -> new DomainException("INVALID_REFRESH_TOKEN", "Refresh token is invalid", HttpStatus.UNAUTHORIZED));

        if (!currentSession.isActiveAt(now)) {
            throw new DomainException("REFRESH_TOKEN_EXPIRED", "Refresh token is expired or revoked", HttpStatus.UNAUTHORIZED);
        }

        if (!currentSession.deviceId().equals(command.deviceId())) {
            throw new DomainException("DEVICE_MISMATCH", "Refresh token does not belong to this device", HttpStatus.UNAUTHORIZED);
        }

        Session revoked = new Session(
            currentSession.id(),
            currentSession.userId(),
            currentSession.refreshTokenHash(),
            currentSession.deviceId(),
            currentSession.deviceName(),
            currentSession.createdAt(),
            now,
            currentSession.expiresAt(),
            now
        );
        sessionRepository.save(revoked);

        CreatedSession rotated = newSession(currentSession.userId(), currentSession.deviceId(), currentSession.deviceName(), now);
        return issueTokens(rotated);
    }

    @Transactional
    public void logout(LogoutCommand command) {
        if (!StringUtils.hasText(command.refreshToken())) {
            return;
        }

        OffsetDateTime now = clockPort.now();
        String refreshTokenHash = refreshTokenHasher.hash(command.refreshToken());
        sessionRepository.findByRefreshTokenHash(refreshTokenHash)
            .ifPresent(session -> sessionRepository.save(new Session(
                session.id(),
                session.userId(),
                session.refreshTokenHash(),
                session.deviceId(),
                session.deviceName(),
                session.createdAt(),
                now,
                session.expiresAt(),
                now
            )));
    }

    private User registerUser(AppleIdentity appleIdentity, OffsetDateTime now) {
        String email = appleIdentity.email();
        if (!StringUtils.hasText(email)) {
            throw new DomainException("APPLE_EMAIL_REQUIRED", "Apple identity did not provide an email", HttpStatus.BAD_REQUEST);
        }

        User user = userRepository.findByEmail(email)
            .orElseGet(() -> createUser(email, now));

        appleAccountRepository.save(new AppleAccountRepository.AppleAccountRecord(
            UUID.randomUUID(),
            user.id(),
            appleIdentity.subject(),
            appleIdentity.email(),
            appleIdentity.emailVerified(),
            now,
            now
        ));

        return user;
    }

    private User createUser(String email, OffsetDateTime now) {
        String localPart = email.substring(0, email.indexOf('@'));
        String baseUsername = UsernameNormalizer.normalize(localPart);
        String username = uniqueUsername(baseUsername);

        User user = new User(
            UUID.randomUUID(),
            email,
            username,
            localPart,
            null,
            null,
            null,
            "UTC",
            UserStatus.ACTIVE,
            now,
            now,
            now
        );
        return userRepository.save(user);
    }

    private String uniqueUsername(String baseUsername) {
        if (userRepository.findByNormalizedUsername(baseUsername).isEmpty()) {
            return baseUsername;
        }

        for (int i = 1; i <= 1000; i++) {
            String candidate = baseUsername + i;
            if (userRepository.findByNormalizedUsername(candidate).isEmpty()) {
                return candidate;
            }
        }

        throw new DomainException("USERNAME_GENERATION_FAILED", "Could not generate a unique username", HttpStatus.CONFLICT);
    }

    private void ensureUserIsActive(User user) {
        if (user.status() != UserStatus.ACTIVE) {
            throw new DomainException("USER_NOT_ACTIVE", "User account is not active", HttpStatus.FORBIDDEN);
        }
    }

    private CreatedSession newSession(UUID userId, String deviceId, String deviceName, OffsetDateTime now) {
        String refreshToken = UUID.randomUUID() + "." + UUID.randomUUID();
        Session session = new Session(
            UUID.randomUUID(),
            userId,
            refreshTokenHasher.hash(refreshToken),
            deviceId,
            deviceName,
            now,
            now,
            now.plus(refreshTokenTtl),
            null
        );
        Session saved = sessionRepository.save(session);
        return new CreatedSession(
            saved.id(),
            saved.userId(),
            saved.deviceId(),
            saved.deviceName(),
            saved.createdAt(),
            saved.lastUsedAt(),
            saved.expiresAt(),
            refreshToken
        );
    }

    private AuthTokens issueTokens(CreatedSession sessionWithPlainRefreshToken) {
        String accessToken = identityTokenService.generateAccessToken(
            sessionWithPlainRefreshToken.userId(),
            sessionWithPlainRefreshToken.id()
        );
        return new AuthTokens(
            sessionWithPlainRefreshToken.userId(),
            sessionWithPlainRefreshToken.id(),
            accessToken,
            sessionWithPlainRefreshToken.refreshToken()
        );
    }

    private record CreatedSession(
        UUID id,
        UUID userId,
        String deviceId,
        String deviceName,
        OffsetDateTime createdAt,
        OffsetDateTime lastUsedAt,
        OffsetDateTime expiresAt,
        String refreshToken
    ) {
    }
}

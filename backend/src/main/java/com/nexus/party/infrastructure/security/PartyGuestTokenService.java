package com.nexus.party.infrastructure.security;

import com.nexus.identity.application.IdentitySecurityProperties;
import com.nexus.shared.domain.DomainException;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.Duration;
import java.util.Date;
import java.util.UUID;

@Component
public class PartyGuestTokenService {

    private final IdentitySecurityProperties properties;

    public PartyGuestTokenService(IdentitySecurityProperties properties) {
        this.properties = properties;
    }

    public String generate(UUID roomId, UUID participantId, UUID guestId) {
        try {
            OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
            JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(properties.jwt().issuer())
                .subject(guestId.toString())
                .claim("type", "party_guest")
                .claim("roomId", roomId.toString())
                .claim("participantId", participantId.toString())
                .issueTime(Date.from(now.toInstant()))
                .expirationTime(Date.from(now.plus(Duration.ofHours(12)).toInstant()))
                .build();

            SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
            signedJWT.sign(new MACSigner(secretBytes()));
            return signedJWT.serialize();
        } catch (JOSEException exception) {
            throw new IllegalStateException("Could not generate guest token", exception);
        }
    }

    public GuestTokenClaims parse(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            if (!signedJWT.verify(new MACVerifier(secretBytes()))) {
                throw invalid();
            }
            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            if (!"party_guest".equals(claims.getStringClaim("type"))) {
                throw invalid();
            }
            Date expirationTime = claims.getExpirationTime();
            if (expirationTime == null || expirationTime.before(new Date())) {
                throw new DomainException("GUEST_TOKEN_EXPIRED", "Guest token is expired", HttpStatus.UNAUTHORIZED);
            }
            return new GuestTokenClaims(
                UUID.fromString(claims.getStringClaim("roomId")),
                UUID.fromString(claims.getStringClaim("participantId")),
                UUID.fromString(claims.getSubject())
            );
        } catch (ParseException | JOSEException exception) {
            throw invalid();
        }
    }

    private DomainException invalid() {
        return new DomainException("INVALID_GUEST_TOKEN", "Guest token is invalid", HttpStatus.UNAUTHORIZED);
    }

    private byte[] secretBytes() {
        return properties.jwt().secret().getBytes(StandardCharsets.UTF_8);
    }

    public record GuestTokenClaims(UUID roomId, UUID participantId, UUID guestId) {
    }
}

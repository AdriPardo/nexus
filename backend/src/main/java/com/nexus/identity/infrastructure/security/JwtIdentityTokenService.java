package com.nexus.identity.infrastructure.security;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.nexus.identity.application.IdentitySecurityProperties;
import com.nexus.identity.application.IdentityTokenService;
import com.nexus.shared.domain.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtIdentityTokenService implements IdentityTokenService {

    private final IdentitySecurityProperties properties;

    public JwtIdentityTokenService(IdentitySecurityProperties properties) {
        this.properties = properties;
    }

    @Override
    public String generateAccessToken(UUID userId, UUID sessionId) {
        try {
            OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
            JWTClaimsSet claimsSet = new JWTClaimsSet.Builder()
                .issuer(properties.jwt().issuer())
                .subject(userId.toString())
                .jwtID(sessionId.toString())
                .issueTime(Date.from(now.toInstant()))
                .expirationTime(Date.from(now.plus(properties.jwt().accessTokenTtl()).toInstant()))
                .claim("sid", sessionId.toString())
                .build();

            SignedJWT signedJWT = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claimsSet);
            signedJWT.sign(new MACSigner(secretBytes()));
            return signedJWT.serialize();
        } catch (JOSEException exception) {
            throw new IllegalStateException("Could not generate access token", exception);
        }
    }

    @Override
    public TokenClaims parseAccessToken(String token) {
        try {
            SignedJWT signedJWT = SignedJWT.parse(token);
            if (!signedJWT.verify(new MACVerifier(secretBytes()))) {
                throw new DomainException("INVALID_ACCESS_TOKEN", "Access token is invalid", HttpStatus.UNAUTHORIZED);
            }

            JWTClaimsSet claims = signedJWT.getJWTClaimsSet();
            Date expirationTime = claims.getExpirationTime();
            if (expirationTime == null || expirationTime.before(new Date())) {
                throw new DomainException("ACCESS_TOKEN_EXPIRED", "Access token is expired", HttpStatus.UNAUTHORIZED);
            }

            return new TokenClaims(
                UUID.fromString(claims.getSubject()),
                UUID.fromString(claims.getStringClaim("sid"))
            );
        } catch (ParseException | JOSEException exception) {
            throw new DomainException("INVALID_ACCESS_TOKEN", "Access token is invalid", HttpStatus.UNAUTHORIZED);
        }
    }

    private byte[] secretBytes() {
        return properties.jwt().secret().getBytes(StandardCharsets.UTF_8);
    }
}

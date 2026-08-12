package com.nexus.identity.infrastructure.apple;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.RemoteJWKSet;
import com.nimbusds.jose.proc.JWSKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;
import com.nexus.identity.application.AppleIdentityTokenVerifier;
import com.nexus.identity.domain.AppleIdentity;
import com.nexus.shared.domain.DomainException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.net.MalformedURLException;
import java.net.URL;
import java.text.ParseException;
import java.util.Date;

@Component
public class AppleJwtIdentityTokenVerifier implements AppleIdentityTokenVerifier {

    private final AppleTokenVerifierProperties properties;
    private final ConfigurableJWTProcessor<SecurityContext> jwtProcessor;

    public AppleJwtIdentityTokenVerifier(AppleTokenVerifierProperties properties) {
        this.properties = properties;
        try {
            JWKSource<SecurityContext> keySource = new RemoteJWKSet<>(new URL("https://appleid.apple.com/auth/keys"));
            JWSKeySelector<SecurityContext> keySelector = new JWSVerificationKeySelector<>(JWSAlgorithm.RS256, keySource);
            DefaultJWTProcessor<SecurityContext> processor = new DefaultJWTProcessor<>();
            processor.setJWSKeySelector(keySelector);
            this.jwtProcessor = processor;
        } catch (MalformedURLException exception) {
            throw new IllegalStateException("Apple JWK URL is invalid", exception);
        }
    }

    @Override
    public AppleIdentity verify(String identityToken) {
        try {
            JWTClaimsSet claims = jwtProcessor.process(identityToken, null);
            if (!properties.issuer().equals(claims.getIssuer())) {
                throw new DomainException("APPLE_TOKEN_INVALID_ISSUER", "Apple token issuer is invalid", HttpStatus.UNAUTHORIZED);
            }
            if (claims.getAudience() == null || !claims.getAudience().contains(properties.audience())) {
                throw new DomainException("APPLE_TOKEN_INVALID_AUDIENCE", "Apple token audience is invalid", HttpStatus.UNAUTHORIZED);
            }
            if (claims.getExpirationTime() == null || claims.getExpirationTime().before(new Date())) {
                throw new DomainException("APPLE_TOKEN_EXPIRED", "Apple token is expired", HttpStatus.UNAUTHORIZED);
            }

            String emailVerifiedClaim = stringClaim(claims, "email_verified");
            return new AppleIdentity(
                claims.getSubject(),
                stringClaim(claims, "email"),
                "true".equalsIgnoreCase(emailVerifiedClaim)
            );
        } catch (ParseException | com.nimbusds.jose.proc.BadJOSEException | com.nimbusds.jose.JOSEException exception) {
            throw new DomainException("APPLE_TOKEN_INVALID", "Apple identity token is invalid", HttpStatus.UNAUTHORIZED);
        }
    }

    private String stringClaim(JWTClaimsSet claims, String name) throws ParseException {
        Object value = claims.getClaim(name);
        return value == null ? null : String.valueOf(value);
    }
}

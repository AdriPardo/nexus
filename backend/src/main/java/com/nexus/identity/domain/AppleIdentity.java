package com.nexus.identity.domain;

public record AppleIdentity(
    String subject,
    String email,
    boolean emailVerified
) {
}

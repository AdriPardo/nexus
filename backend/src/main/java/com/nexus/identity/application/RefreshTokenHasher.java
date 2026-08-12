package com.nexus.identity.application;

public interface RefreshTokenHasher {

    String hash(String token);
}

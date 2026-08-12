package com.nexus.user.domain;

import java.text.Normalizer;
import java.util.Locale;

public final class UsernameNormalizer {

    private UsernameNormalizer() {
    }

    public static String normalize(String rawUsername) {
        String normalized = Normalizer.normalize(rawUsername == null ? "" : rawUsername, Normalizer.Form.NFKC)
            .trim()
            .toLowerCase(Locale.ROOT)
            .replaceAll("[^a-z0-9._-]", "");

        if (normalized.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty after normalization");
        }

        return normalized;
    }
}

package com.nexus.party.domain;

import java.security.SecureRandom;
import java.util.random.RandomGenerator;

public final class PartyCodeGenerator {

    private static final char[] ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".toCharArray();
    private static final RandomGenerator RANDOM = new SecureRandom();

    private PartyCodeGenerator() {
    }

    public static String generate(int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(ALPHABET[RANDOM.nextInt(ALPHABET.length)]);
        }
        return builder.toString();
    }
}

package com.hoang.hncstore_backend.core.utils;

import java.security.SecureRandom;
import java.util.UUID;

public final class UsernameUtils {
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz0123456789";
    private static final int DEFAULT_SUFFIX_LENGTH = 8;
    private static final SecureRandom RANDOM = new SecureRandom();


    public static String randomCandidate() {
        return randomCandidate(DEFAULT_SUFFIX_LENGTH);
    }

    public static String randomCandidate(int suffixLength) {
        StringBuilder sb = new StringBuilder(suffixLength);

        for (int i = 0; i < suffixLength; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }

    public static String uuidFallbackCandidate() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 10);

    }

}

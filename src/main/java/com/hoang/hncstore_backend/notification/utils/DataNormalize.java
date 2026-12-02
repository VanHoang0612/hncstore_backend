package com.hoang.hncstore_backend.notification.utils;

public class DataNormalize {
    public static String normalizePhoneNumber(String phoneNumber) {
        if (phoneNumber.startsWith("0")) {
            return "+84" + phoneNumber.substring(1).trim();
        }
        return phoneNumber.trim();
    }

    public static String normalizeIdentifier(String rawIdentifier) {
        String trimmed = rawIdentifier == null ? "" : rawIdentifier.trim();
        if (isPhoneNumber(trimmed)) {
            return DataNormalize.normalizePhoneNumber(trimmed);
        }
        return trimmed.toLowerCase();
    }

    private static boolean isPhoneNumber(String value) {
        return value.matches("^\\+?\\d[\\d\\s-]{6,}$");
    }

}

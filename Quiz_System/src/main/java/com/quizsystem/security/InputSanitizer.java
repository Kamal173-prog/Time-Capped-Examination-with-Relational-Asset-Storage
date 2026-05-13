package com.quizsystem.security;

import java.util.regex.Pattern;

public final class InputSanitizer {
    private static final Pattern CONTROL = Pattern.compile("\\p{Cntrl}");

    private InputSanitizer() {
    }

    public static String clean(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        String cleaned = CONTROL.matcher(value).replaceAll("").trim();
        if (cleaned.length() > maxLength) {
            return cleaned.substring(0, maxLength);
        }
        return cleaned;
    }

    public static String cleanEmail(String value) {
        return clean(value, 254).toLowerCase();
    }
}

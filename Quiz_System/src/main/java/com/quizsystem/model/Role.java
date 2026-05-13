package com.quizsystem.model;

import java.util.Locale;

public enum Role {
    ADMIN,
    TEACHER,
    STUDENT;

    public static Role from(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Role.valueOf(value.trim().toUpperCase(Locale.ROOT));
    }

    public String route() {
        return "/" + name().toLowerCase(Locale.ROOT);
    }
}

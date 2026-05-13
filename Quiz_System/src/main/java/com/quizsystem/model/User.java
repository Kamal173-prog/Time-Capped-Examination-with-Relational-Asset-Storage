package com.quizsystem.model;

import java.time.Instant;

public final class User {
    private final String id;
    private final String email;
    private String displayName;
    private final String passwordHash;
    private final Instant createdAt;
    private Role role;
    private boolean active;

    public User(String id, String email, String displayName, Role role, String passwordHash, boolean active, Instant createdAt) {
        this.id = id;
        this.email = email;
        this.displayName = displayName;
        this.role = role;
        this.passwordHash = passwordHash;
        this.active = active;
        this.createdAt = createdAt;
    }

    public String id() {
        return id;
    }

    public String email() {
        return email;
    }

    public String displayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public Role role() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public String passwordHash() {
        return passwordHash;
    }

    public boolean active() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Instant createdAt() {
        return createdAt;
    }
}

package com.quizsystem.model;

import java.time.Instant;

public record AuditLog(String id, Instant happenedAt, String actorUserId, String action, String details) {
}

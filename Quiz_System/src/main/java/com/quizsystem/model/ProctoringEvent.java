package com.quizsystem.model;

import java.time.Instant;

public record ProctoringEvent(String type, String details, Instant happenedAt) {
}

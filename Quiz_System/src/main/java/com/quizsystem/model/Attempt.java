package com.quizsystem.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Attempt {
    private final String id;
    private final String quizId;
    private final String studentId;
    private final Instant startedAt;
    private final int durationSeconds;
    private final int graceSeconds;
    private AttemptStatus status;
    private Instant submittedAt;
    private Map<String, String> answers = new HashMap<>();
    private final List<ProctoringEvent> proctoringEvents = new ArrayList<>();
    private int score;
    private double percentage;
    private String reviewNote;

    public Attempt(String id, String quizId, String studentId, Instant startedAt, int durationSeconds, int graceSeconds) {
        this.id = id;
        this.quizId = quizId;
        this.studentId = studentId;
        this.startedAt = startedAt;
        this.durationSeconds = durationSeconds;
        this.graceSeconds = graceSeconds;
        this.status = AttemptStatus.IN_PROGRESS;
    }

    public String id() {
        return id;
    }

    public String quizId() {
        return quizId;
    }

    public String studentId() {
        return studentId;
    }

    public Instant startedAt() {
        return startedAt;
    }

    public int durationSeconds() {
        return durationSeconds;
    }

    public int graceSeconds() {
        return graceSeconds;
    }

    public AttemptStatus status() {
        return status;
    }

    public Instant submittedAt() {
        return submittedAt;
    }

    public Map<String, String> answers() {
        return Collections.unmodifiableMap(answers);
    }

    public int score() {
        return score;
    }

    public double percentage() {
        return percentage;
    }

    public String reviewNote() {
        return reviewNote;
    }

    public List<ProctoringEvent> proctoringEvents() {
        return Collections.unmodifiableList(proctoringEvents);
    }

    public boolean hasProctoringEvents() {
        return !proctoringEvents.isEmpty();
    }

    public boolean isExpiredAt(Instant now) {
        long elapsedSeconds = now.getEpochSecond() - startedAt.getEpochSecond();
        return elapsedSeconds > (durationSeconds + graceSeconds);
    }

    public void submit(Map<String, String> answers, int score, double percentage, AttemptStatus status, String reviewNote, Instant submittedAt) {
        this.answers = new HashMap<>(answers);
        this.score = score;
        this.percentage = percentage;
        this.status = status;
        this.reviewNote = reviewNote;
        this.submittedAt = submittedAt;
    }

    public void recordProctoringEvent(String type, String details, Instant happenedAt) {
        proctoringEvents.add(new ProctoringEvent(type, details, happenedAt));
    }
}

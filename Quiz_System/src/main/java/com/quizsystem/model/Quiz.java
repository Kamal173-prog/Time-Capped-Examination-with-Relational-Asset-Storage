package com.quizsystem.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Quiz {
    private final String id;
    private final String teacherId;
    private final String title;
    private final String description;
    private final String category;
    private final Instant startsAt;
    private final Instant endsAt;
    private final int durationSeconds;
    private final TimeUpRule timeUpRule;
    private final boolean shuffleQuestions;
    private final boolean shuffleOptions;
    private final int maxAttempts;
    private final List<Question> questions;

    public Quiz(
            String id,
            String teacherId,
            String title,
            String description,
            String category,
            Instant startsAt,
            Instant endsAt,
            int durationSeconds,
            TimeUpRule timeUpRule,
            boolean shuffleQuestions,
            boolean shuffleOptions,
            int maxAttempts,
            List<Question> questions) {
        this.id = id;
        this.teacherId = teacherId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.startsAt = startsAt;
        this.endsAt = endsAt;
        this.durationSeconds = durationSeconds;
        this.timeUpRule = timeUpRule;
        this.shuffleQuestions = shuffleQuestions;
        this.shuffleOptions = shuffleOptions;
        this.maxAttempts = maxAttempts;
        this.questions = new ArrayList<>(questions);
    }

    public String id() {
        return id;
    }

    public String teacherId() {
        return teacherId;
    }

    public String title() {
        return title;
    }

    public String description() {
        return description;
    }

    public String category() {
        return category;
    }

    public Instant startsAt() {
        return startsAt;
    }

    public Instant endsAt() {
        return endsAt;
    }

    public int durationSeconds() {
        return durationSeconds;
    }

    public TimeUpRule timeUpRule() {
        return timeUpRule;
    }

    public boolean shuffleQuestions() {
        return shuffleQuestions;
    }

    public boolean shuffleOptions() {
        return shuffleOptions;
    }

    public int maxAttempts() {
        return maxAttempts;
    }

    public List<Question> questions() {
        return Collections.unmodifiableList(questions);
    }

    public boolean isAvailableAt(Instant now) {
        return !now.isBefore(startsAt) && !now.isAfter(endsAt);
    }
}

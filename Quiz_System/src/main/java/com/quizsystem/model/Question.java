package com.quizsystem.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Question {
    private final String id;
    private final QuestionType type;
    private final String prompt;
    private final List<String> options;
    private final String correctAnswer;
    private final String explanation;
    private final String assetPath;

    public Question(String id, QuestionType type, String prompt, List<String> options, String correctAnswer, String assetPath) {
        this(id, type, prompt, options, correctAnswer, defaultExplanation(type), assetPath);
    }

    public Question(String id, QuestionType type, String prompt, List<String> options, String correctAnswer, String explanation, String assetPath) {
        this.id = id;
        this.type = type;
        this.prompt = prompt;
        this.options = new ArrayList<>(options);
        this.correctAnswer = correctAnswer;
        this.explanation = explanation;
        this.assetPath = assetPath;
    }

    public String id() {
        return id;
    }

    public QuestionType type() {
        return type;
    }

    public String prompt() {
        return prompt;
    }

    public List<String> options() {
        return Collections.unmodifiableList(options);
    }

    public String correctAnswer() {
        return correctAnswer;
    }

    public String explanation() {
        return explanation;
    }

    public String assetPath() {
        return assetPath;
    }

    public boolean isAutoGradable() {
        return type == QuestionType.MCQ || type == QuestionType.TRUE_FALSE;
    }

    private static String defaultExplanation(QuestionType type) {
        if (type == QuestionType.SUBJECTIVE) {
            return "This answer needs teacher review because it is subjective.";
        }
        return "The correct answer is selected by comparing the submitted answer with the answer key.";
    }
}

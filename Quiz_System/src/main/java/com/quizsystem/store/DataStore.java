package com.quizsystem.store;

import com.quizsystem.model.Attempt;
import com.quizsystem.model.AttemptStatus;
import com.quizsystem.model.AuditLog;
import com.quizsystem.model.Question;
import com.quizsystem.model.QuestionType;
import com.quizsystem.model.Quiz;
import com.quizsystem.model.Role;
import com.quizsystem.model.TimeUpRule;
import com.quizsystem.model.User;
import com.quizsystem.security.InputSanitizer;
import com.quizsystem.security.PasswordHasher;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class DataStore {
    private static final int DEFAULT_GRACE_SECONDS = 15;

    private final PasswordHasher passwordHasher = new PasswordHasher();
    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final Map<String, Quiz> quizzes = new ConcurrentHashMap<>();
    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();
    private final List<AuditLog> auditLogs = new ArrayList<>();
    private final Set<String> categories = ConcurrentHashMap.newKeySet();
    private int globalDefaultDurationSeconds = 30 * 60;
    private final Instant bootedAt = Instant.now();

    public static DataStore seeded() {
        DataStore store = new DataStore();
        User admin = store.createUser("admin@example.com", "Admin User", Role.ADMIN, "Admin123!", "system");
        User teacher = store.createUser("teacher@example.com", "Teacher User", Role.TEACHER, "Teacher123!", "system");
        User student = store.createUser("student@example.com", "Student User", Role.STUDENT, "Student123!", "system");

        store.categories.add("CSE-AIML");
        store.categories.add("Operating Systems");
        store.categories.add("Java");

        List<Question> questions = List.of(
                new Question(UUID.randomUUID().toString(), QuestionType.MCQ,
                        "Which Java keyword prevents inheritance from a class?",
                        List.of("static", "final", "private", "sealed"), "final",
                        "The final keyword prevents a class from being subclassed, so no child class can inherit from it.", null),
                new Question(UUID.randomUUID().toString(), QuestionType.TRUE_FALSE,
                        "HTTP sessions and JWTs are both ways to represent authenticated state.",
                        List.of("True", "False"), "True",
                        "Both mechanisms let the server recognize an authenticated user across requests, although they store state differently.", null),
                new Question(UUID.randomUUID().toString(), QuestionType.SUBJECTIVE,
                        "Explain why a quiz timer must be verified on the server.",
                        List.of(), "",
                        "A teacher should confirm that the answer mentions the backend start timestamp and deadline validation.", null));
        Quiz quiz = new Quiz(
                UUID.randomUUID().toString(),
                teacher.id(),
                "Java Security Foundations",
                "A short seeded quiz covering Java, auth, and timer security.",
                "Java",
                Instant.now().minusSeconds(3600),
                Instant.now().plusSeconds(7 * 24 * 3600),
                store.globalDefaultDurationSeconds,
                TimeUpRule.AUTO_SUBMIT,
                true,
                true,
                2,
                questions);
        store.quizzes.put(quiz.id(), quiz);
        store.audit("system", "QUIZ_CREATED", "Seed quiz created for " + teacher.email());
        store.audit("system", "STUDENT_READY", "Seed student is " + student.email());
        store.audit("system", "ADMIN_READY", "Seed admin is " + admin.email());
        return store;
    }

    public User createUser(String email, String displayName, Role role, String password, String actorUserId) {
        String normalizedEmail = InputSanitizer.cleanEmail(email);
        if (users.values().stream().anyMatch(user -> user.email().equals(normalizedEmail))) {
            throw new IllegalArgumentException("Email already exists");
        }
        String safeName = InputSanitizer.clean(displayName, 120);
        if (safeName.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        User user = new User(
                UUID.randomUUID().toString(),
                normalizedEmail,
                safeName,
                role,
                passwordHasher.hash(password.toCharArray()),
                true,
                Instant.now());
        users.put(user.id(), user);
        audit(actorUserId, "USER_CREATED", role + " account created for " + normalizedEmail);
        return user;
    }

    public Optional<User> authenticate(String email, String password, Role selectedRole) {
        String normalizedEmail = InputSanitizer.cleanEmail(email);
        Optional<User> user = users.values().stream()
                .filter(candidate -> candidate.email().equals(normalizedEmail))
                .findFirst();
        if (user.isEmpty() || !user.get().active()) {
            return Optional.empty();
        }
        if (selectedRole != null && user.get().role() != selectedRole) {
            return Optional.empty();
        }
        if (!passwordHasher.verify(password.toCharArray(), user.get().passwordHash())) {
            return Optional.empty();
        }
        audit(user.get().id(), "LOGIN", user.get().role() + " logged in");
        return user;
    }

    public Optional<User> authenticateWithGoogle(String email, String displayName, String password, Role selectedRole) {
        String normalizedEmail = InputSanitizer.cleanEmail(email);
        if (!normalizedEmail.endsWith("@gmail.com") && !normalizedEmail.endsWith("@googlemail.com")) {
            throw new IllegalArgumentException("Use a Google email address");
        }
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password is required for Google account access");
        }
        Optional<User> existing = users.values().stream()
                .filter(candidate -> candidate.email().equals(normalizedEmail))
                .findFirst();
        if (existing.isPresent()) {
            User user = existing.get();
            if (!user.active()) {
                return Optional.empty();
            }
            if (selectedRole != null && user.role() != selectedRole) {
                return Optional.empty();
            }
            if (!passwordHasher.verify(password.toCharArray(), user.passwordHash())) {
                return Optional.empty();
            }
            String safeName = InputSanitizer.clean(displayName, 120);
            if (!safeName.isBlank()) {
                user.setDisplayName(safeName);
            }
            audit(user.id(), "GOOGLE_LOGIN", user.role() + " authenticated with Google email");
            return Optional.of(user);
        }

        String safeName = InputSanitizer.clean(displayName, 120);
        if (safeName.isBlank()) {
            throw new IllegalArgumentException("Name is required for Google account access");
        }
        if (selectedRole != null && selectedRole != Role.STUDENT) {
            throw new SecurityException("Google self-registration is only available for student accounts");
        }
        User user = createUser(normalizedEmail, safeName, Role.STUDENT, password, "google-self-registration");
        audit(user.id(), "GOOGLE_ACCOUNT_LINKED", "Google student account created for " + normalizedEmail);
        return Optional.of(user);
    }

    public Optional<User> userById(String userId) {
        return Optional.ofNullable(users.get(userId));
    }

    public User updateProfile(User user, String displayName) {
        String safeName = InputSanitizer.clean(displayName, 120);
        if (safeName.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        user.setDisplayName(safeName);
        audit(user.id(), "PROFILE_UPDATED", "Display name updated");
        return user;
    }

    public List<User> users() {
        return users.values().stream()
                .sorted(Comparator.comparing(User::createdAt))
                .toList();
    }

    public List<Quiz> quizzesFor(User user) {
        Instant now = Instant.now();
        return quizzes.values().stream()
                .filter(quiz -> switch (user.role()) {
                    case ADMIN -> true;
                    case TEACHER -> quiz.teacherId().equals(user.id());
                    case STUDENT -> quiz.isAvailableAt(now);
                })
                .sorted(Comparator.comparing(Quiz::startsAt))
                .toList();
    }

    public List<Quiz> publicQuizzes() {
        Instant now = Instant.now();
        return quizzes.values().stream()
                .filter(quiz -> quiz.isAvailableAt(now))
                .sorted(Comparator.comparing(Quiz::startsAt))
                .toList();
    }

    public Quiz createQuiz(
            User teacher,
            String title,
            String description,
            String category,
            int durationMinutes,
            int questionCount,
            String quizLevel,
            boolean autogenerate,
            List<Question> manualQuestions) {
        if (teacher.role() != Role.TEACHER && teacher.role() != Role.ADMIN) {
            throw new SecurityException("Only teachers and admins can create quizzes");
        }
        String safeCategory = InputSanitizer.clean(category, 80);
        if (!safeCategory.isBlank()) {
            categories.add(safeCategory);
        }
        int durationSeconds = Math.max(60, Math.min(durationMinutes * 60, 4 * 3600));
        int safeQuestionCount = Math.max(1, Math.min(questionCount, 50));
        List<Question> questions = autogenerate
                ? generatedQuestions(safeCategory.isBlank() ? "General" : safeCategory, safeQuestionCount, quizLevel)
                : manualQuestions(manualQuestions, safeQuestionCount);
        Quiz quiz = new Quiz(
                UUID.randomUUID().toString(),
                teacher.id(),
                InputSanitizer.clean(title, 140),
                InputSanitizer.clean(description, 500),
                safeCategory.isBlank() ? "General" : safeCategory,
                Instant.now().minusSeconds(60),
                Instant.now().plusSeconds(7 * 24 * 3600),
                durationSeconds,
                TimeUpRule.AUTO_SUBMIT,
                true,
                true,
                1,
                questions);
        quizzes.put(quiz.id(), quiz);
        audit(teacher.id(), "QUIZ_CREATED", quiz.title() + " with " + questions.size() + " questions");
        return quiz;
    }

    public Optional<Quiz> quizById(String quizId) {
        return Optional.ofNullable(quizzes.get(quizId));
    }

    public Attempt startAttempt(User student, String quizId) {
        if (student.role() != Role.STUDENT) {
            throw new SecurityException("Only students can start attempts");
        }
        Quiz quiz = quizzes.get(quizId);
        if (quiz == null || !quiz.isAvailableAt(Instant.now())) {
            throw new IllegalArgumentException("Quiz is not available");
        }
        long previousAttempts = attempts.values().stream()
                .filter(attempt -> attempt.quizId().equals(quizId) && attempt.studentId().equals(student.id()))
                .filter(attempt -> attempt.status() != AttemptStatus.IN_PROGRESS)
                .count();
        if (previousAttempts >= quiz.maxAttempts()) {
            throw new IllegalStateException("Maximum attempts reached");
        }
        Attempt attempt = new Attempt(UUID.randomUUID().toString(), quiz.id(), student.id(), Instant.now(), quiz.durationSeconds(), DEFAULT_GRACE_SECONDS);
        attempts.put(attempt.id(), attempt);
        audit(student.id(), "ATTEMPT_STARTED", "Quiz " + quiz.title());
        return attempt;
    }

    public Attempt recordProctoringEvent(User student, String attemptId, String eventType, String details) {
        if (student.role() != Role.STUDENT) {
            throw new SecurityException("Only students can report quiz security events");
        }
        Attempt attempt = attempts.get(attemptId);
        if (attempt == null || !attempt.studentId().equals(student.id())) {
            throw new IllegalArgumentException("Attempt not found");
        }
        if (attempt.status() != AttemptStatus.IN_PROGRESS) {
            throw new IllegalStateException("Attempt is already closed");
        }
        String safeType = InputSanitizer.clean(eventType, 80);
        String safeDetails = InputSanitizer.clean(details, 500);
        attempt.recordProctoringEvent(safeType.isBlank() ? "UNKNOWN" : safeType, safeDetails, Instant.now());
        audit(student.id(), "PROCTORING_EVENT", safeType + " during attempt " + attempt.id());
        return attempt;
    }

    public SubmissionResult submitAttempt(User student, String attemptId, Map<String, String> answers) {
        Attempt attempt = attempts.get(attemptId);
        if (attempt == null || !attempt.studentId().equals(student.id())) {
            throw new IllegalArgumentException("Attempt not found");
        }
        if (attempt.status() != AttemptStatus.IN_PROGRESS) {
            throw new IllegalStateException("Attempt already submitted");
        }
        Quiz quiz = quizzes.get(attempt.quizId());
        Instant now = Instant.now();
        if (attempt.isExpiredAt(now) && quiz.timeUpRule() == TimeUpRule.HARD_LOCK) {
            attempt.submit(Map.of(), 0, 0.0, AttemptStatus.REJECTED, "Submitted after the server-side deadline", now);
            audit(student.id(), "ATTEMPT_REJECTED", "Late submission for " + quiz.title());
            return new SubmissionResult(attempt, quiz, "Rejected: time limit exceeded");
        }

        int autoGradable = 0;
        int correct = 0;
        Map<String, String> safeAnswers = sanitizeAnswers(answers);
        for (Question question : quiz.questions()) {
            if (!question.isAutoGradable()) {
                continue;
            }
            autoGradable++;
            String answer = safeAnswers.getOrDefault(question.id(), "");
            if (question.correctAnswer().equalsIgnoreCase(answer.trim())) {
                correct++;
            }
        }
        double percentage = autoGradable == 0 ? 0.0 : (correct * 100.0) / autoGradable;
        AttemptStatus status = attempt.isExpiredAt(now) || attempt.hasProctoringEvents() ? AttemptStatus.FLAGGED : AttemptStatus.SUBMITTED;
        String note;
        if (attempt.isExpiredAt(now)) {
            note = "Submitted after deadline; answers saved for review";
        } else if (attempt.hasProctoringEvents()) {
            note = "Submitted with proctoring flags for teacher review";
        } else {
            note = "Submitted successfully";
        }
        attempt.submit(safeAnswers, correct, percentage, status, note, now);
        audit(student.id(), status == AttemptStatus.FLAGGED ? "ATTEMPT_FLAGGED" : "ATTEMPT_SUBMITTED", "Quiz " + quiz.title());
        return new SubmissionResult(attempt, quiz, note);
    }

    public List<Attempt> attemptsForUser(User user) {
        return attempts.values().stream()
                .filter(attempt -> switch (user.role()) {
                    case ADMIN -> true;
                    case TEACHER -> quizzes.get(attempt.quizId()) != null && quizzes.get(attempt.quizId()).teacherId().equals(user.id());
                    case STUDENT -> attempt.studentId().equals(user.id());
                })
                .sorted(Comparator.comparing(Attempt::startedAt).reversed())
                .toList();
    }

    public AttemptReview reviewAttempt(User viewer, String attemptId) {
        Attempt attempt = attempts.get(attemptId);
        if (attempt == null) {
            throw new IllegalArgumentException("Attempt not found");
        }
        Quiz quiz = quizzes.get(attempt.quizId());
        User student = users.get(attempt.studentId());
        if (quiz == null || student == null) {
            throw new IllegalArgumentException("Attempt is incomplete");
        }
        boolean allowed = switch (viewer.role()) {
            case ADMIN -> true;
            case TEACHER -> quiz.teacherId().equals(viewer.id());
            case STUDENT -> attempt.studentId().equals(viewer.id());
        };
        if (!allowed) {
            throw new SecurityException("Review not permitted");
        }
        if (attempt.status() == AttemptStatus.IN_PROGRESS) {
            throw new IllegalStateException("Review is available after submission");
        }

        List<QuestionReview> questions = quiz.questions().stream()
                .map(question -> {
                    String studentAnswer = attempt.answers().getOrDefault(question.id(), "");
                    boolean autoGradable = question.isAutoGradable();
                    boolean correct = autoGradable && question.correctAnswer().equalsIgnoreCase(studentAnswer.trim());
                    String correctAnswer = autoGradable ? question.correctAnswer() : "Manual review required";
                    String explanation = question.explanation();
                    return new QuestionReview(
                            question.id(),
                            question.type(),
                            question.prompt(),
                            question.options(),
                            studentAnswer,
                            correctAnswer,
                            explanation,
                            autoGradable,
                            correct);
                })
                .toList();
        return new AttemptReview(attempt, quiz, student, questions);
    }

    public List<AuditLog> auditLogs() {
        synchronized (auditLogs) {
            return auditLogs.stream()
                    .sorted(Comparator.comparing(AuditLog::happenedAt).reversed())
                    .limit(100)
                    .toList();
        }
    }

    public Set<String> categories() {
        return new HashSet<>(categories);
    }

    public void addCategory(User actor, String category) {
        if (actor.role() != Role.ADMIN) {
            throw new SecurityException("Only admins can manage categories");
        }
        categories.add(InputSanitizer.clean(category, 80));
        audit(actor.id(), "CATEGORY_CREATED", category);
    }

    public Analytics analytics() {
        long activeUsers = users.values().stream().filter(User::active).count();
        long liveQuizzes = publicQuizzes().size();
        long uptimeSeconds = Instant.now().getEpochSecond() - bootedAt.getEpochSecond();
        return new Analytics(activeUsers, liveQuizzes, attempts.size(), uptimeSeconds, globalDefaultDurationSeconds);
    }

    public void audit(String actorUserId, String action, String details) {
        synchronized (auditLogs) {
            auditLogs.add(new AuditLog(UUID.randomUUID().toString(), Instant.now(), actorUserId, action, InputSanitizer.clean(details, 500)));
        }
    }

    private static Map<String, String> sanitizeAnswers(Map<String, String> answers) {
        Map<String, String> safe = new HashMap<>();
        for (Map.Entry<String, String> entry : answers.entrySet()) {
            safe.put(InputSanitizer.clean(entry.getKey(), 80), InputSanitizer.clean(entry.getValue(), 2000));
        }
        return safe;
    }

    private static List<Question> generatedQuestions(String category, int questionCount, String quizLevel) {
        String level = normalizeQuizLevel(quizLevel);
        List<Question> templates = List.of(
                new Question("", QuestionType.MCQ,
                        levelPrompt(level, "Which practice best protects stored passwords?"),
                        List.of("Plain text storage", "Slow salted password hashing", "Base64 encoding", "Client-side masking only"),
                        "Slow salted password hashing",
                        levelExplanation(level, "Slow salted password hashing makes stolen password databases harder to crack because each password has a unique salt and an intentionally expensive verification step."), null),
                new Question("", QuestionType.TRUE_FALSE,
                        levelPrompt(level, "A quiz timer must be verified by the server before accepting a submission."),
                        List.of("True", "False"), "True",
                        levelExplanation(level, "The browser timer can be changed or paused by the user, so the server must compare current time with the recorded start time."), null),
                new Question("", QuestionType.MCQ,
                        levelPrompt(level, "What should be saved in SQL for uploaded quiz files?"),
                        List.of("Only the file path or URL", "The full executable file", "A browser cache key", "The user's password"),
                        "Only the file path or URL",
                        levelExplanation(level, "Keeping large files outside SQL reduces database bloat; the database should store metadata and the controlled storage path."), null),
                new Question("", QuestionType.MCQ,
                        levelPrompt(level, "Which control prevents students from seeing another student's files?"),
                        List.of("Role-based access checks", "Larger buttons", "A longer timer", "A public uploads folder"),
                        "Role-based access checks",
                        levelExplanation(level, "The backend must check the authenticated user's role and ownership before returning file metadata or content."), null),
                new Question("", QuestionType.TRUE_FALSE,
                        levelPrompt(level, "Teachers should be able to see class submissions for quizzes they own."),
                        List.of("True", "False"), "True",
                        levelExplanation(level, "Teacher visibility should be scoped to quizzes they own so reports remain useful without exposing unrelated classes."), null),
                new Question("", QuestionType.MCQ,
                        levelPrompt(level, "What does CSRF protection verify on a state-changing request?"),
                        List.of("A trusted request token", "Screen size", "Question count", "Browser color mode"),
                        "A trusted request token",
                        levelExplanation(level, "A CSRF token proves the request came from a page/session that the app issued, reducing forged write requests."), null),
                new Question("", QuestionType.SUBJECTIVE,
                        levelPrompt(level, "Explain one reason " + category + " quizzes need audit logs."),
                        List.of(), "",
                        levelExplanation(level, "A strong answer mentions accountability, investigation, or traceability for important system actions."), null),
                new Question("", QuestionType.MCQ,
                        levelPrompt(level, "Which timestamp matters most for server-side quiz timing?"),
                        List.of("The server start time of the attempt", "The student's local clock", "The CSS animation start", "The page title"),
                        "The server start time of the attempt",
                        levelExplanation(level, "The server start timestamp is trusted because it is recorded by the backend when the student begins the attempt."), null));

        List<Question> generated = new ArrayList<>();
        for (int index = 0; index < questionCount; index++) {
            Question template = templates.get(index % templates.size());
            String prompt = template.prompt();
            if (questionCount > templates.size()) {
                prompt = prompt + " (" + (index + 1) + ")";
            }
            generated.add(new Question(
                    UUID.randomUUID().toString(),
                    template.type(),
                    prompt,
                    template.options(),
                    template.correctAnswer(),
                    template.explanation(),
                    null));
        }
        return generated;
    }

    private static String normalizeQuizLevel(String value) {
        String cleaned = InputSanitizer.clean(value, 30).toLowerCase();
        if (cleaned.equals("eassy")) {
            return "easy";
        }
        if (cleaned.equals("easy") || cleaned.equals("medium") || cleaned.equals("hard") || cleaned.equals("extreme")) {
            return cleaned;
        }
        return "medium";
    }

    private static String levelPrompt(String level, String prompt) {
        return switch (level) {
            case "easy" -> "Easy: " + prompt;
            case "hard" -> "Hard: " + prompt + " Consider the production security tradeoff.";
            case "extreme" -> "Extreme: " + prompt + " Justify the answer as if reviewing a high-stakes exam system.";
            default -> "Medium: " + prompt;
        };
    }

    private static String levelExplanation(String level, String explanation) {
        return switch (level) {
            case "easy" -> explanation;
            case "hard" -> explanation + " At hard level, the key is connecting the answer to abuse resistance and operational safety.";
            case "extreme" -> explanation + " At extreme level, also consider failure modes, auditability, and adversarial behavior.";
            default -> explanation + " At medium level, the answer should identify both the mechanism and why it matters.";
        };
    }

    private static List<Question> manualQuestions(List<Question> manualQuestions, int questionCount) {
        if (manualQuestions == null || manualQuestions.size() != questionCount) {
            throw new IllegalArgumentException("Manual question count must match the selected quiz question count");
        }
        List<Question> normalized = new ArrayList<>();
        for (Question question : manualQuestions) {
            String prompt = InputSanitizer.clean(question.prompt(), 1000);
            if (prompt.isBlank()) {
                throw new IllegalArgumentException("Manual questions require a prompt");
            }
            List<String> options = question.options().stream()
                    .map(option -> InputSanitizer.clean(option, 300))
                    .filter(option -> !option.isBlank())
                    .toList();
            String correctAnswer = InputSanitizer.clean(question.correctAnswer(), 300);
            if ((question.type() == QuestionType.MCQ || question.type() == QuestionType.TRUE_FALSE) && !options.contains(correctAnswer)) {
                throw new IllegalArgumentException("Correct answer must match one of the options");
            }
            String explanation = InputSanitizer.clean(question.explanation(), 1000);
            if (explanation.isBlank()) {
                explanation = question.type() == QuestionType.SUBJECTIVE
                        ? "This answer needs teacher review because it is subjective."
                        : "The teacher has not added a detailed explanation yet.";
            }
            normalized.add(new Question(
                    UUID.randomUUID().toString(),
                    question.type(),
                    prompt,
                    options,
                    correctAnswer,
                    explanation,
                    null));
        }
        return normalized;
    }

    public record SubmissionResult(Attempt attempt, Quiz quiz, String message) {
    }

    public record Analytics(long activeUsers, long liveQuizzes, long attempts, long uptimeSeconds, int defaultDurationSeconds) {
    }

    public record AttemptReview(Attempt attempt, Quiz quiz, User student, List<QuestionReview> questions) {
    }

    public record QuestionReview(
            String questionId,
            QuestionType type,
            String prompt,
            List<String> options,
            String studentAnswer,
            String correctAnswer,
            String explanation,
            boolean autoGradable,
            boolean correct) {
    }
}

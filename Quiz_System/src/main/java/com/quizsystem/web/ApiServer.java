package com.quizsystem.web;

import com.quizsystem.model.Attempt;
import com.quizsystem.model.AttemptStatus;
import com.quizsystem.model.AuditLog;
import com.quizsystem.model.FileAsset;
import com.quizsystem.model.Question;
import com.quizsystem.model.QuestionType;
import com.quizsystem.model.Quiz;
import com.quizsystem.model.Role;
import com.quizsystem.model.User;
import com.quizsystem.security.InputSanitizer;
import com.quizsystem.security.SessionManager;
import com.quizsystem.store.DataStore;
import com.quizsystem.store.FileStorageService;
import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executors;

public final class ApiServer {
    private final int port;
    private final DataStore dataStore;
    private final SessionManager sessions;
    private final FileStorageService files;
    private HttpServer server;

    public ApiServer(int port, DataStore dataStore, SessionManager sessions, FileStorageService files) {
        this.port = port;
        this.dataStore = dataStore;
        this.sessions = sessions;
        this.files = files;
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", this::handle);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
    }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            addSecurityHeaders(exchange.getResponseHeaders());
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                write(exchange, 204, "application/json", "");
                return;
            }

            String method = exchange.getRequestMethod().toUpperCase(Locale.ROOT);
            String path = exchange.getRequestURI().getPath();

            if ("GET".equals(method) && ("/".equals(path) || "/admin".equals(path) || "/teacher".equals(path) || "/student".equals(path))) {
                write(exchange, 200, "text/html; charset=utf-8", Frontend.page());
                return;
            }

            if ("POST".equals(method) && "/api/login".equals(path)) {
                login(exchange);
                return;
            }
            if ("POST".equals(method) && "/api/login/google".equals(path)) {
                googleLogin(exchange);
                return;
            }
            if ("POST".equals(method) && "/api/logout".equals(path)) {
                logout(exchange);
                return;
            }
            if ("POST".equals(method) && "/api/profile".equals(path)) {
                updateProfile(exchange);
                return;
            }
            if ("POST".equals(method) && "/api/students".equals(path)) {
                createStudent(exchange);
                return;
            }
            if ("GET".equals(method) && "/api/quizzes".equals(path)) {
                listQuizzes(exchange);
                return;
            }
            if ("GET".equals(method) && "/api/dashboard".equals(path)) {
                dashboard(exchange);
                return;
            }
            if ("POST".equals(method) && "/api/quizzes".equals(path)) {
                createQuiz(exchange);
                return;
            }
            if ("POST".equals(method) && path.matches("/api/quizzes/[^/]+/start")) {
                startAttempt(exchange, path.split("/")[3]);
                return;
            }
            if ("GET".equals(method) && path.matches("/api/attempts/[^/]+/review")) {
                reviewAttempt(exchange, path.split("/")[3]);
                return;
            }
            if ("POST".equals(method) && path.matches("/api/attempts/[^/]+/submit")) {
                submitAttempt(exchange, path.split("/")[3]);
                return;
            }
            if ("POST".equals(method) && path.matches("/api/attempts/[^/]+/security-event")) {
                securityEvent(exchange, path.split("/")[3]);
                return;
            }
            if ("GET".equals(method) && "/api/admin/analytics".equals(path)) {
                analytics(exchange);
                return;
            }
            if ("GET".equals(method) && "/api/audit-logs".equals(path)) {
                auditLogs(exchange);
                return;
            }
            if ("GET".equals(method) && "/api/categories".equals(path)) {
                categories(exchange);
                return;
            }
            if ("POST".equals(method) && "/api/categories".equals(path)) {
                addCategory(exchange);
                return;
            }
            if ("POST".equals(method) && "/api/files/register".equals(path)) {
                registerFile(exchange);
                return;
            }

            json(exchange, 404, Map.of("error", "Not found"));
        } catch (SecurityException ex) {
            json(exchange, 403, Map.of("error", "Forbidden"));
        } catch (IllegalArgumentException | IllegalStateException ex) {
            json(exchange, 400, Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            ex.printStackTrace();
            json(exchange, 500, Map.of("error", "Internal server error"));
        }
    }

    private void login(HttpExchange exchange) throws IOException {
        Map<String, Object> body = Json.parseObject(readBody(exchange));
        String email = InputSanitizer.cleanEmail((String) body.get("email"));
        String password = (String) body.getOrDefault("password", "");
        Role selectedRole = null;
        Object role = body.get("role");
        if (role instanceof String value && !value.isBlank()) {
            selectedRole = Role.from(value);
        }
        Optional<User> user = dataStore.authenticate(email, password, selectedRole);
        if (user.isEmpty()) {
            json(exchange, 401, Map.of("error", "Invalid Credentials"));
            return;
        }
        SessionManager.Session session = sessions.create(user.get().id(), user.get().role());
        json(exchange, 200, Map.of(
                "token", session.token(),
                "csrfToken", session.csrfToken(),
                "role", user.get().role().name(),
                "route", user.get().role().route(),
                "displayName", user.get().displayName()));
    }

    private void googleLogin(HttpExchange exchange) throws IOException {
        Map<String, Object> body = Json.parseObject(readBody(exchange));
        String email = InputSanitizer.cleanEmail((String) body.get("email"));
        String displayName = InputSanitizer.clean((String) body.getOrDefault("displayName", ""), 120);
        String password = (String) body.getOrDefault("password", "");
        Role selectedRole = null;
        Object role = body.get("role");
        if (role instanceof String value && !value.isBlank()) {
            selectedRole = Role.from(value);
        }
        Optional<User> user = dataStore.authenticateWithGoogle(email, displayName, password, selectedRole);
        if (user.isEmpty()) {
            json(exchange, 401, Map.of("error", "Invalid Credentials"));
            return;
        }
        SessionManager.Session session = sessions.create(user.get().id(), user.get().role());
        json(exchange, 200, Map.of(
                "token", session.token(),
                "csrfToken", session.csrfToken(),
                "role", user.get().role().name(),
                "route", user.get().role().route(),
                "displayName", user.get().displayName(),
                "provider", "GOOGLE"));
    }

    private void logout(HttpExchange exchange) throws IOException {
        String token = bearerToken(exchange);
        if (token != null) {
            sessions.revoke(token);
        }
        json(exchange, 200, Map.of("ok", true));
    }

    private void updateProfile(HttpExchange exchange) throws IOException {
        AuthenticatedUser authenticated = requireAuth(exchange, Role.ADMIN, Role.TEACHER, Role.STUDENT);
        requireCsrf(exchange, authenticated.session());
        Map<String, Object> body = Json.parseObject(readBody(exchange));
        User updated = dataStore.updateProfile(authenticated.user(), (String) body.getOrDefault("displayName", ""));
        json(exchange, 200, Map.of("user", userJson(updated)));
    }

    private void createStudent(HttpExchange exchange) throws IOException {
        Map<String, Object> body = Json.parseObject(readBody(exchange));
        User student = dataStore.createUser(
                (String) body.get("email"),
                (String) body.getOrDefault("displayName", ""),
                Role.STUDENT,
                (String) body.getOrDefault("password", ""),
                "self-registration");
        json(exchange, 201, Map.of("id", student.id(), "email", student.email(), "role", student.role().name()));
    }

    private void listQuizzes(HttpExchange exchange) throws IOException {
        Optional<AuthenticatedUser> authenticated = authenticateOptional(exchange);
        List<Quiz> quizzes = authenticated.map(user -> dataStore.quizzesFor(user.user())).orElseGet(dataStore::publicQuizzes);
        json(exchange, 200, Map.of(
                "authenticated", authenticated.isPresent(),
                "quizzes", quizzes.stream().map(this::safeQuizJson).toList()));
    }

    private void dashboard(HttpExchange exchange) throws IOException {
        AuthenticatedUser authenticated = requireAuth(exchange);
        User user = authenticated.user();
        List<Attempt> attempts = dataStore.attemptsForUser(user);
        Map<String, Object> response = new HashMap<>();
        response.put("user", userJson(user));
        response.put("route", user.role().route());
        response.put("quizzes", dataStore.quizzesFor(user).stream().map(this::safeQuizJson).toList());
        response.put("attempts", attempts.stream().map(this::attemptJson).toList());

        if (user.role() == Role.ADMIN) {
            response.put("analytics", analyticsJson(dataStore.analytics()));
            response.put("users", dataStore.users().stream().map(this::userJson).toList());
            response.put("auditLogs", dataStore.auditLogs().stream().map(this::auditJson).toList());
        } else if (user.role() == Role.TEACHER) {
            response.put("reports", teacherReports(user));
        } else {
            response.put("performance", studentPerformance(user));
        }
        json(exchange, 200, response);
    }

    private void createQuiz(HttpExchange exchange) throws IOException {
        AuthenticatedUser authenticated = requireAuth(exchange, Role.ADMIN, Role.TEACHER);
        requireCsrf(exchange, authenticated.session());
        Map<String, Object> body = Json.parseObject(readBody(exchange));
        int durationMinutes = numberField(body, "durationMinutes", 30);
        int questionCount = numberField(body, "questionCount", 5);
        String creationMode = InputSanitizer.clean((String) body.getOrDefault("creationMode", "autogenerate"), 30);
        String quizLevel = InputSanitizer.clean((String) body.getOrDefault("quizLevel", "medium"), 30);
        boolean autogenerate = !"manual".equalsIgnoreCase(creationMode);
        Quiz quiz = dataStore.createQuiz(
                authenticated.user(),
                (String) body.getOrDefault("title", "Untitled Quiz"),
                (String) body.getOrDefault("description", ""),
                (String) body.getOrDefault("category", "General"),
                durationMinutes,
                questionCount,
                quizLevel,
                autogenerate,
                parseManualQuestions(body.get("questions")));
        json(exchange, 201, Map.of("quiz", safeQuizJson(quiz)));
    }

    private void startAttempt(HttpExchange exchange, String quizId) throws IOException {
        AuthenticatedUser authenticated = requireAuth(exchange, Role.STUDENT);
        requireCsrf(exchange, authenticated.session());
        Attempt attempt = dataStore.startAttempt(authenticated.user(), quizId);
        Quiz quiz = dataStore.quizById(quizId).orElseThrow();
        json(exchange, 201, Map.of(
                "attempt", attemptJson(attempt),
                "quiz", quizForAttemptJson(quiz),
                "serverNow", DateTimeFormatter.ISO_INSTANT.format(java.time.Instant.now())));
    }

    @SuppressWarnings("unchecked")
    private void submitAttempt(HttpExchange exchange, String attemptId) throws IOException {
        AuthenticatedUser authenticated = requireAuth(exchange, Role.STUDENT);
        requireCsrf(exchange, authenticated.session());
        Map<String, Object> body = Json.parseObject(readBody(exchange));
        Map<String, String> answers = new HashMap<>();
        Object rawAnswers = body.get("answers");
        if (rawAnswers instanceof Map<?, ?> map) {
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                answers.put(String.valueOf(entry.getKey()), String.valueOf(entry.getValue()));
            }
        }
        DataStore.SubmissionResult result = dataStore.submitAttempt(authenticated.user(), attemptId, answers);
        json(exchange, 200, Map.of(
                "message", result.message(),
                "attempt", attemptJson(result.attempt()),
                "quiz", safeQuizJson(result.quiz()),
                "review", reviewJson(dataStore.reviewAttempt(authenticated.user(), result.attempt().id()))));
    }

    private void reviewAttempt(HttpExchange exchange, String attemptId) throws IOException {
        AuthenticatedUser authenticated = requireAuth(exchange, Role.ADMIN, Role.TEACHER, Role.STUDENT);
        DataStore.AttemptReview review = dataStore.reviewAttempt(authenticated.user(), attemptId);
        json(exchange, 200, Map.of("review", reviewJson(review)));
    }

    private void securityEvent(HttpExchange exchange, String attemptId) throws IOException {
        AuthenticatedUser authenticated = requireAuth(exchange, Role.STUDENT);
        requireCsrf(exchange, authenticated.session());
        Map<String, Object> body = Json.parseObject(readBody(exchange));
        Attempt attempt = dataStore.recordProctoringEvent(
                authenticated.user(),
                attemptId,
                (String) body.getOrDefault("type", "UNKNOWN"),
                (String) body.getOrDefault("details", ""));
        json(exchange, 201, Map.of("attempt", attemptJson(attempt)));
    }

    private void analytics(HttpExchange exchange) throws IOException {
        requireAuth(exchange, Role.ADMIN);
        json(exchange, 200, Map.of("analytics", analyticsJson(dataStore.analytics())));
    }

    private void auditLogs(HttpExchange exchange) throws IOException {
        requireAuth(exchange, Role.ADMIN);
        json(exchange, 200, Map.of("auditLogs", dataStore.auditLogs().stream().map(this::auditJson).toList()));
    }

    private void categories(HttpExchange exchange) throws IOException {
        json(exchange, 200, Map.of("categories", dataStore.categories().stream().sorted().toList()));
    }

    private void addCategory(HttpExchange exchange) throws IOException {
        AuthenticatedUser authenticated = requireAuth(exchange, Role.ADMIN);
        requireCsrf(exchange, authenticated.session());
        Map<String, Object> body = Json.parseObject(readBody(exchange));
        dataStore.addCategory(authenticated.user(), (String) body.getOrDefault("category", ""));
        json(exchange, 201, Map.of("categories", dataStore.categories().stream().sorted().toList()));
    }

    private void registerFile(HttpExchange exchange) throws IOException {
        AuthenticatedUser authenticated = requireAuth(exchange, Role.ADMIN, Role.TEACHER, Role.STUDENT);
        requireCsrf(exchange, authenticated.session());
        Map<String, Object> body = Json.parseObject(readBody(exchange));
        FileAsset asset = files.registerMetadata(
                authenticated.user(),
                (String) body.getOrDefault("category", "user-media"),
                (String) body.getOrDefault("originalName", "upload.bin"),
                (String) body.getOrDefault("mimeType", "application/octet-stream"));
        dataStore.audit(authenticated.user().id(), "FILE_REGISTERED", asset.originalName() + " stored as " + asset.storedName());
        json(exchange, 201, Map.of("file", fileJson(asset)));
    }

    private AuthenticatedUser requireAuth(HttpExchange exchange, Role... roles) {
        AuthenticatedUser authenticated = authenticateOptional(exchange)
                .orElseThrow(() -> new SecurityException("Authentication required"));
        if (roles.length == 0) {
            return authenticated;
        }
        for (Role allowed : roles) {
            if (authenticated.user().role() == allowed) {
                return authenticated;
            }
        }
        throw new SecurityException("Role not permitted");
    }

    private Optional<AuthenticatedUser> authenticateOptional(HttpExchange exchange) {
        return sessions.find(bearerToken(exchange)).flatMap(session ->
                dataStore.userById(session.userId()).map(user -> new AuthenticatedUser(user, session)));
    }

    private void requireCsrf(HttpExchange exchange, SessionManager.Session session) {
        String header = exchange.getRequestHeaders().getFirst("X-CSRF-Token");
        if (header == null || !header.equals(session.csrfToken())) {
            throw new SecurityException("CSRF token mismatch");
        }
    }

    private String bearerToken(HttpExchange exchange) {
        String authorization = exchange.getRequestHeaders().getFirst("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        return authorization.substring("Bearer ".length()).trim();
    }

    private Map<String, Object> safeQuizJson(Quiz quiz) {
        return Map.of(
                "id", quiz.id(),
                "title", quiz.title(),
                "description", quiz.description(),
                "category", quiz.category(),
                "startsAt", DateTimeFormatter.ISO_INSTANT.format(quiz.startsAt()),
                "endsAt", DateTimeFormatter.ISO_INSTANT.format(quiz.endsAt()),
                "durationSeconds", quiz.durationSeconds(),
                "timeUpRule", quiz.timeUpRule().name(),
                "questionCount", quiz.questions().size(),
                "maxAttempts", quiz.maxAttempts());
    }

    private Map<String, Object> quizForAttemptJson(Quiz quiz) {
        List<Question> questions = new ArrayList<>(quiz.questions());
        if (quiz.shuffleQuestions()) {
            java.util.Collections.shuffle(questions);
        }
        return Map.of(
                "id", quiz.id(),
                "title", quiz.title(),
                "durationSeconds", quiz.durationSeconds(),
                "questions", questions.stream().map(question -> {
                    List<String> options = new ArrayList<>(question.options());
                    if (quiz.shuffleOptions()) {
                        java.util.Collections.shuffle(options);
                    }
                    return Map.of(
                            "id", question.id(),
                            "type", question.type().name(),
                            "prompt", question.prompt(),
                            "options", options,
                            "assetPath", question.assetPath() == null ? "" : question.assetPath());
                }).toList());
    }

    private Map<String, Object> attemptJson(Attempt attempt) {
        Map<String, Object> map = new HashMap<>();
        User student = dataStore.userById(attempt.studentId()).orElse(null);
        Quiz quiz = dataStore.quizById(attempt.quizId()).orElse(null);
        map.put("id", attempt.id());
        map.put("quizId", attempt.quizId());
        map.put("quizTitle", quiz == null ? "" : quiz.title());
        map.put("studentId", attempt.studentId());
        map.put("studentName", student == null ? "" : student.displayName());
        map.put("studentEmail", student == null ? "" : student.email());
        map.put("startedAt", DateTimeFormatter.ISO_INSTANT.format(attempt.startedAt()));
        map.put("durationSeconds", attempt.durationSeconds());
        map.put("graceSeconds", attempt.graceSeconds());
        map.put("status", attempt.status().name());
        map.put("score", attempt.score());
        map.put("percentage", Math.round(attempt.percentage() * 10.0) / 10.0);
        map.put("reviewNote", attempt.reviewNote() == null ? "" : attempt.reviewNote());
        map.put("proctoringEventCount", attempt.proctoringEvents().size());
        map.put("proctoringEvents", attempt.proctoringEvents().stream().map(event -> Map.of(
                "type", event.type(),
                "details", event.details(),
                "happenedAt", DateTimeFormatter.ISO_INSTANT.format(event.happenedAt()))).toList());
        if (attempt.submittedAt() != null) {
            map.put("submittedAt", DateTimeFormatter.ISO_INSTANT.format(attempt.submittedAt()));
        }
        return map;
    }

    private Map<String, Object> reviewJson(DataStore.AttemptReview review) {
        return Map.of(
                "attempt", attemptJson(review.attempt()),
                "quiz", safeQuizJson(review.quiz()),
                "student", userJson(review.student()),
                "questions", review.questions().stream().map(question -> Map.of(
                        "questionId", question.questionId(),
                        "type", question.type().name(),
                        "prompt", question.prompt(),
                        "options", question.options(),
                        "studentAnswer", question.studentAnswer(),
                        "correctAnswer", question.correctAnswer(),
                        "explanation", question.explanation(),
                        "autoGradable", question.autoGradable(),
                        "correct", question.correct())).toList());
    }

    private Map<String, Object> userJson(User user) {
        return Map.of(
                "id", user.id(),
                "email", user.email(),
                "displayName", user.displayName(),
                "role", user.role().name(),
                "active", user.active());
    }

    private Map<String, Object> analyticsJson(DataStore.Analytics analytics) {
        return Map.of(
                "activeUsers", analytics.activeUsers(),
                "liveQuizzes", analytics.liveQuizzes(),
                "attempts", analytics.attempts(),
                "uptimeSeconds", analytics.uptimeSeconds(),
                "defaultDurationSeconds", analytics.defaultDurationSeconds());
    }

    private Map<String, Object> auditJson(AuditLog log) {
        return Map.of(
                "id", log.id(),
                "happenedAt", DateTimeFormatter.ISO_INSTANT.format(log.happenedAt()),
                "actorUserId", log.actorUserId(),
                "action", log.action(),
                "details", log.details());
    }

    private Map<String, Object> fileJson(FileAsset asset) {
        return Map.of(
                "id", asset.id(),
                "category", asset.category(),
                "originalName", asset.originalName(),
                "storedName", asset.storedName(),
                "mimeType", asset.mimeType(),
                "storagePath", asset.storagePath(),
                "createdAt", DateTimeFormatter.ISO_INSTANT.format(asset.createdAt()));
    }

    private Map<String, Object> teacherReports(User teacher) {
        List<Attempt> teacherAttempts = dataStore.attemptsForUser(teacher);
        double average = teacherAttempts.stream()
                .filter(attempt -> attempt.status() == AttemptStatus.SUBMITTED || attempt.status() == AttemptStatus.FLAGGED)
                .mapToDouble(Attempt::percentage)
                .average()
                .orElse(0.0);
        return Map.of(
                "submittedAttempts", teacherAttempts.size(),
                "classAverage", Math.round(average * 10.0) / 10.0);
    }

    private Map<String, Object> studentPerformance(User student) {
        List<Attempt> studentAttempts = dataStore.attemptsForUser(student);
        double average = studentAttempts.stream()
                .filter(attempt -> attempt.status() == AttemptStatus.SUBMITTED || attempt.status() == AttemptStatus.FLAGGED)
                .mapToDouble(Attempt::percentage)
                .average()
                .orElse(0.0);
        Map<String, PerformanceBucket> buckets = new HashMap<>();
        for (Attempt attempt : studentAttempts) {
            if (attempt.status() != AttemptStatus.SUBMITTED && attempt.status() != AttemptStatus.FLAGGED) {
                continue;
            }
            Optional<Quiz> quiz = dataStore.quizById(attempt.quizId());
            if (quiz.isEmpty()) {
                continue;
            }
            for (Question question : quiz.get().questions()) {
                if (!question.isAutoGradable()) {
                    continue;
                }
                String answer = attempt.answers().getOrDefault(question.id(), "");
                boolean correct = question.correctAnswer().equalsIgnoreCase(answer.trim());
                bucket(buckets, "Subject", quiz.get().category()).add(correct);
                bucket(buckets, "Question Type", readableQuestionType(question.type())).add(correct);
            }
        }
        List<Map<String, Object>> areas = buckets.values().stream()
                .filter(bucket -> bucket.total > 0)
                .sorted((left, right) -> {
                    int scoreCompare = Double.compare(right.percentage(), left.percentage());
                    return scoreCompare != 0 ? scoreCompare : left.label.compareTo(right.label);
                })
                .map(PerformanceBucket::json)
                .toList();
        List<Map<String, Object>> strengths = buckets.values().stream()
                .filter(bucket -> bucket.total > 0 && bucket.percentage() >= 75.0)
                .sorted((left, right) -> Double.compare(right.percentage(), left.percentage()))
                .map(PerformanceBucket::json)
                .toList();
        List<Map<String, Object>> weaknesses = buckets.values().stream()
                .filter(bucket -> bucket.total > 0 && bucket.percentage() < 60.0)
                .sorted((left, right) -> Double.compare(left.percentage(), right.percentage()))
                .map(PerformanceBucket::json)
                .toList();
        return Map.of(
                "completed", studentAttempts.stream().filter(attempt -> attempt.status() != AttemptStatus.IN_PROGRESS).count(),
                "averageScore", Math.round(average * 10.0) / 10.0,
                "areas", areas,
                "strengths", strengths,
                "weaknesses", weaknesses,
                "insight", learningInsight(strengths, weaknesses, areas));
    }

    private PerformanceBucket bucket(Map<String, PerformanceBucket> buckets, String group, String label) {
        String key = group + ":" + label;
        return buckets.computeIfAbsent(key, ignored -> new PerformanceBucket(group, label));
    }

    private String readableQuestionType(QuestionType type) {
        return switch (type) {
            case MCQ -> "Multiple Choice";
            case TRUE_FALSE -> "True/False";
            case SUBJECTIVE -> "Subjective";
        };
    }

    private String learningInsight(List<Map<String, Object>> strengths, List<Map<String, Object>> weaknesses, List<Map<String, Object>> areas) {
        if (areas.isEmpty()) {
            return "Complete at least one auto-graded quiz to see strengths and weak areas.";
        }
        if (!weaknesses.isEmpty()) {
            return "Focus next on " + weaknesses.get(0).get("label") + "; review explanations and retake similar practice questions.";
        }
        if (!strengths.isEmpty()) {
            return "Strongest area: " + strengths.get(0).get("label") + ". Keep practicing to maintain consistency.";
        }
        return "Performance is balanced so far. More attempts will make the strength and weakness signal clearer.";
    }

    private static final class PerformanceBucket {
        private final String group;
        private final String label;
        private int correct;
        private int total;

        private PerformanceBucket(String group, String label) {
            this.group = group;
            this.label = label;
        }

        private void add(boolean wasCorrect) {
            total++;
            if (wasCorrect) {
                correct++;
            }
        }

        private double percentage() {
            return total == 0 ? 0.0 : (correct * 100.0) / total;
        }

        private Map<String, Object> json() {
            double rounded = Math.round(percentage() * 10.0) / 10.0;
            String status = rounded >= 75.0 ? "Strong" : rounded < 60.0 ? "Weak" : "Developing";
            String recommendation = switch (status) {
                case "Strong" -> "Keep using this as a confidence area while practicing mixed questions.";
                case "Weak" -> "Review explanations, retry similar questions, and ask for targeted help.";
                default -> "Practice a few more questions to turn this into a clear strength.";
            };
            return Map.of(
                    "group", group,
                    "label", label,
                    "correct", correct,
                    "total", total,
                    "percentage", rounded,
                    "status", status,
                    "recommendation", recommendation);
        }
    }

    private int numberField(Map<String, Object> body, String field, int fallback) {
        Object value = body.get(field);
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String string && !string.isBlank()) {
            return Integer.parseInt(string);
        }
        return fallback;
    }

    private List<Question> parseManualQuestions(Object rawQuestions) {
        if (!(rawQuestions instanceof List<?> list)) {
            return List.of();
        }
        List<Question> questions = new ArrayList<>();
        for (Object item : list) {
            if (!(item instanceof Map<?, ?> rawQuestion)) {
                continue;
            }
            Object rawType = rawQuestion.get("type");
            String typeValue = rawType == null ? "MCQ" : String.valueOf(rawType);
            QuestionType type = QuestionType.valueOf(typeValue.toUpperCase(Locale.ROOT));
            Object rawPrompt = rawQuestion.get("prompt");
            String prompt = rawPrompt == null ? "" : String.valueOf(rawPrompt);
            List<String> options = new ArrayList<>();
            Object rawOptions = rawQuestion.get("options");
            if (rawOptions instanceof List<?> optionList) {
                for (Object option : optionList) {
                    options.add(String.valueOf(option));
                }
            }
            if (type == QuestionType.TRUE_FALSE && options.isEmpty()) {
                options = List.of("True", "False");
            }
            Object rawCorrectAnswer = rawQuestion.get("correctAnswer");
            String correctAnswer = rawCorrectAnswer == null ? "" : String.valueOf(rawCorrectAnswer);
            Object rawExplanation = rawQuestion.get("explanation");
            String explanation = rawExplanation == null ? "" : String.valueOf(rawExplanation);
            questions.add(new Question("", type, prompt, options, correctAnswer, explanation, null));
        }
        return questions;
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream input = exchange.getRequestBody()) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void json(HttpExchange exchange, int status, Object value) throws IOException {
        write(exchange, status, "application/json; charset=utf-8", Json.stringify(value));
    }

    private void write(HttpExchange exchange, int status, String contentType, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        Headers headers = exchange.getResponseHeaders();
        headers.set("Content-Type", contentType);
        if (bytes.length == 0) {
            exchange.sendResponseHeaders(status, -1);
            return;
        }
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private void addSecurityHeaders(Headers headers) {
        headers.set("X-Content-Type-Options", "nosniff");
        headers.set("X-Frame-Options", "DENY");
        headers.set("Referrer-Policy", "same-origin");
        headers.set("Content-Security-Policy", "default-src 'self'; style-src 'self' 'unsafe-inline'; script-src 'self' 'unsafe-inline'; img-src 'self' data:; connect-src 'self'");
        headers.set("Access-Control-Allow-Origin", "*");
        headers.set("Access-Control-Allow-Methods", "GET,POST,OPTIONS");
        headers.set("Access-Control-Allow-Headers", "Content-Type,Authorization,X-CSRF-Token");
    }

    private record AuthenticatedUser(User user, SessionManager.Session session) {
    }
}

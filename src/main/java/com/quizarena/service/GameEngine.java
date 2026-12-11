package com.quizarena.service;

import com.quizarena.model.Difficulty;
import com.quizarena.model.GameState;
import com.quizarena.model.MatchResult;
import com.quizarena.model.Question;
import com.quizarena.model.TopicFilter;
import com.quizarena.repository.QuestionRepository;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class GameEngine {
    public static final int QUESTION_SECONDS = 20;

    private final QuestionRepository questionRepository;
    private final LeaderboardService leaderboardService;

    private Timeline timer;
    private GameState currentState;
    private Consumer<Integer> onTickCallback;
    private Runnable onTimeoutCallback;
    private boolean disposed = false;

    public GameEngine(QuestionRepository questionRepository, LeaderboardService leaderboardService) {
        this.questionRepository = questionRepository;
        this.leaderboardService = leaderboardService;
        ensureCatalogLoaded();
    }

    private void ensureCatalogLoaded() {
        List<Question> catalog = QuestionCatalog120.getAllQuestions();
        List<Question> existing = safeRepoQuestions();

        Map<String, Question> merged = new LinkedHashMap<>();
        for (Question q : existing) {
            if (q != null) {
                merged.put(dedupKey(q), q);
            }
        }

        List<Question> missing = new ArrayList<>();
        for (Question q : catalog) {
            String key = dedupKey(q);
            if (!merged.containsKey(key)) {
                merged.put(key, q);
                missing.add(q);
            }
        }

        if (!missing.isEmpty() && questionRepository != null) {
            try {
                questionRepository.addQuestions(missing);
            } catch (Exception ignored) {
            }
        }
    }

    private List<Question> safeRepoQuestions() {
        if (questionRepository == null) {
            return List.of();
        }
        try {
            List<Question> list = questionRepository.getAllQuestions();
            return list != null ? list : List.of();
        } catch (Exception ignored) {
            return List.of();
        }
    }

    private String dedupKey(Question q) {
        String cat = q.getCategory() == null ? "" : q.getCategory().trim();
        String code = q.getCodeSnippet() == null ? "" : q.getCodeSnippet().trim();
        return cat + "::" + code;
    }

    public List<Question> getFullQuestionPool() {
        Map<String, Question> merged = new LinkedHashMap<>();
        for (Question q : safeRepoQuestions()) {
            if (q != null) {
                merged.put(dedupKey(q), q);
            }
        }
        for (Question q : QuestionCatalog120.getAllQuestions()) {
            merged.putIfAbsent(dedupKey(q), q);
        }
        return new ArrayList<>(merged.values());
    }

    public int countAvailableQuestions(Difficulty difficulty, boolean allDifficulties, TopicFilter topicFilter) {
        TopicFilter safeTopic = topicFilter == null ? TopicFilter.ALL : topicFilter;
        int count = 0;
        for (Question q : getFullQuestionPool()) {
            if (matchesDifficulty(q, difficulty, allDifficulties) && matchesTopic(q, safeTopic)) {
                count++;
            }
        }
        return count;
    }

    public int countAvailableQuestions(Difficulty difficulty, TopicFilter topicFilter) {
        return countAvailableQuestions(difficulty, false, topicFilter);
    }

    public GameState startNewMatch(String playerName, Difficulty difficulty, TopicFilter topicFilter) {
        return startNewMatch(playerName, difficulty, false, topicFilter, 10);
    }

    public GameState startNewMatch(
            String playerName,
            Difficulty difficulty,
            TopicFilter topicFilter,
            int requestedQuestionCount
    ) {
        return startNewMatch(playerName, difficulty, false, topicFilter, requestedQuestionCount);
    }

    public GameState startNewMatch(
            String playerName,
            Difficulty difficulty,
            boolean allDifficulties,
            TopicFilter topicFilter,
            int requestedQuestionCount
    ) {
        stopAndDisposeTimer();
        disposed = false;

        Difficulty safeDiff = difficulty == null ? Difficulty.MEDIUM : difficulty;
        TopicFilter safeTopic = topicFilter == null ? TopicFilter.ALL : topicFilter;

        List<Question> matchingPool = new ArrayList<>();
        for (Question q : getFullQuestionPool()) {
            if (matchesDifficulty(q, safeDiff, allDifficulties) && matchesTopic(q, safeTopic)) {
                matchingPool.add(q);
            }
        }

        Collections.shuffle(matchingPool);

        int boundedRequest = Math.max(1, requestedQuestionCount);
        int finalCount = Math.min(boundedRequest, matchingPool.size());
        List<Question> selected = new ArrayList<>(matchingPool.subList(0, finalCount));

        String cleanName = (playerName == null || playerName.isBlank()) ? "მოთამაშე" : playerName.trim();
        this.currentState = new GameState(cleanName, safeDiff, safeTopic, selected);
        return this.currentState;
    }

    private boolean matchesDifficulty(Question q, Difficulty selectedDifficulty, boolean allDifficulties) {
        if (allDifficulties || selectedDifficulty == null) {
            return true;
        }
        return q.getDifficulty() == selectedDifficulty;
    }

    private boolean matchesTopic(Question q, TopicFilter topicFilter) {
        if (topicFilter == null || topicFilter.name().equalsIgnoreCase("ALL")) {
            return true;
        }
        String cat = q.getCategory() == null ? "" : q.getCategory().trim().toLowerCase(Locale.ROOT);
        String filterName = topicFilter.name().toUpperCase(Locale.ROOT);

        if (filterName.contains("STREAM")) {
            return cat.contains("stream");
        }
        if (filterName.contains("OOP")) {
            return cat.contains("oop") || cat.contains("მემკვიდრეობა");
        }
        if (filterName.contains("EXCEPTION") || filterName.contains("TRY")) {
            return cat.contains("try") || cat.contains("catch") || cat.contains("finally") || cat.contains("exception");
        }
        if (filterName.contains("STRING")) {
            return cat.contains("string");
        }
        if (filterName.contains("COLLECTION")) {
            return cat.contains("collection");
        }
        return true;
    }

    public void startQuestionTimer(Consumer<Integer> onTick, Runnable onTimeout) {
        stopAndDisposeTimer();
        if (disposed || currentState == null) {
            return;
        }
        this.onTickCallback = onTick;
        this.onTimeoutCallback = onTimeout;

        AtomicInteger remaining = new AtomicInteger(QUESTION_SECONDS);
        if (onTickCallback != null) {
            onTickCallback.accept(remaining.get());
        }

        timer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            if (disposed || currentState == null || currentState.isMatchFinished()) {
                stopAndDisposeTimer();
                return;
            }
            int next = remaining.decrementAndGet();
            if (onTickCallback != null) {
                onTickCallback.accept(Math.max(0, next));
            }
            if (next <= 0) {
                stopAndDisposeTimer();
                if (onTimeoutCallback != null) {
                    onTimeoutCallback.run();
                }
            }
        }));
        timer.setCycleCount(QUESTION_SECONDS);
        timer.play();
    }

    public void stopAndDisposeTimer() {
        if (timer != null) {
            timer.stop();
            timer = null;
        }
        onTickCallback = null;
        onTimeoutCallback = null;
    }

    public void abortAndCleanup() {
        disposed = true;
        stopAndDisposeTimer();
        currentState = null;
    }

    public GameState getCurrentState() {
        return currentState;
    }

    public MatchResult finalizeAndRecordMatch() {
        stopAndDisposeTimer();
        if (currentState == null) {
            return new MatchResult("მოთამაშე", Difficulty.MEDIUM, 0, 0, 0, 0, 1);
        }
        currentState.setMatchFinished(true);
        int rank = recordScoreSafely(
                currentState.getPlayerName(),
                currentState.getScore(),
                currentState.getDifficulty()
        );
        return new MatchResult(
                currentState.getPlayerName(),
                currentState.getDifficulty(),
                currentState.getScore(),
                currentState.getCorrectAnswers(),
                currentState.getTotalQuestions(),
                currentState.getBestStreak(),
                rank
        );
    }

    private int recordScoreSafely(String playerName, int score, Difficulty difficulty) {
        if (leaderboardService == null) {
            return 1;
        }
        try {
            Method m = leaderboardService.getClass().getMethod(
                    "recordPlayerScore",
                    String.class,
                    int.class,
                    Difficulty.class
            );
            Object res = m.invoke(leaderboardService, playerName, score, difficulty);
            if (res instanceof Integer i) {
                return i;
            }
        } catch (Exception ignored) {
        }
        return 1;
    }
}
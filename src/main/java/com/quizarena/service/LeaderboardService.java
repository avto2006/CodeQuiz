package com.quizarena.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.quizarena.exception.QuizDataException;
import com.quizarena.model.Difficulty;
import com.quizarena.model.PlayerScore;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LeaderboardService {
    public static final Path DATA_DIR = Paths.get("data");
    public static final Path LEADERBOARD_FILE = DATA_DIR.resolve("leaderboard.json");
    public static final int MAX_ENTRIES = 15;
    private static final Type SCORE_LIST_TYPE = new TypeToken<List<PlayerScore>>() { }.getType();

    private final Gson gson;
    private final List<PlayerScore> scores;

    public LeaderboardService() throws QuizDataException {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.scores = new ArrayList<>();
        initialize();
    }

    private void initialize() throws QuizDataException {
        try {
            Files.createDirectories(DATA_DIR);
            if (!Files.exists(LEADERBOARD_FILE) || Files.size(LEADERBOARD_FILE) == 0) {
                scores.addAll(buildDefaultBots());
                sortAndTrim();
                persistToDisk();
            } else {
                String json = Files.readString(LEADERBOARD_FILE, StandardCharsets.UTF_8);
                List<PlayerScore> loaded = gson.fromJson(json, SCORE_LIST_TYPE);
                if (loaded == null || loaded.isEmpty()) {
                    scores.addAll(buildDefaultBots());
                } else {
                    scores.addAll(loaded);
                }
                sortAndTrim();
                persistToDisk();
            }
        } catch (IOException e) {
            throw new QuizDataException("ლიდერბორდის (`data/leaderboard.json`) ჩატვირთვა ვერ მოხერხდა.", e);
        }
    }

    public synchronized List<PlayerScore> getTopScores() {
        sortAndTrim();
        return Collections.unmodifiableList(new ArrayList<>(scores));
    }

    public synchronized int recordPlayerScore(String playerName, int score, Difficulty difficulty) throws QuizDataException {
        String cleanName = (playerName == null || playerName.isBlank()) ? "მოთამაშე" : playerName.trim();
        PlayerScore entry = new PlayerScore(
                cleanName,
                Math.max(0, score),
                difficulty == null ? Difficulty.MEDIUM : difficulty,
                PlayerScore.nowFormatted(),
                false
        );

        scores.add(entry);
        sortAndTrim();
        persistToDisk();

        int index = scores.indexOf(entry);
        return index >= 0 ? index + 1 : scores.size();
    }

    private void sortAndTrim() {
        Collections.sort(scores);
        if (scores.size() > MAX_ENTRIES) {
            List<PlayerScore> top = new ArrayList<>(scores.subList(0, MAX_ENTRIES));
            scores.clear();
            scores.addAll(top);
        }
    }

    private void persistToDisk() throws QuizDataException {
        try {
            Files.createDirectories(DATA_DIR);
            String json = gson.toJson(scores, SCORE_LIST_TYPE);
            Files.writeString(LEADERBOARD_FILE, json, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new QuizDataException("ლიდერბორდის შენახვა `data/leaderboard.json` ფაილში ვერ მოხერხდა.", e);
        }
    }

    private List<PlayerScore> buildDefaultBots() {
        List<PlayerScore> bots = new ArrayList<>();
        bots.add(new PlayerScore("Nika_Dev", 1750, Difficulty.MEDIUM, "2026-12-01 18:10", true));
        bots.add(new PlayerScore("Ani_Java", 1520, Difficulty.MEDIUM, "2026-12-02 14:25", true));
        bots.add(new PlayerScore("CodeNinja_GE", 1280, Difficulty.EASY, "2026-12-03 20:05", true));
        bots.add(new PlayerScore("Saba_JVM", 950, Difficulty.EASY, "2026-12-04 11:40", true));
        bots.add(new PlayerScore("ByteMaster", 640, Difficulty.EASY, "2026-12-05 16:50", true));
        return bots;
    }
}
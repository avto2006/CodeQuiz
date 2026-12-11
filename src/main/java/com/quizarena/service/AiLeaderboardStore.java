package com.quizarena.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AiLeaderboardStore {
    public record AiScoreEntry(String playerName, int correctCount, int totalQuestions) {}

    private static final Path STORAGE_PATH = Paths.get("data", "ai_leaderboard.json");
    private static final Pattern OBJECT_PATTERN = Pattern.compile("\\{[^}]*\\}");
    private static final Pattern NAME_PATTERN = Pattern.compile("\"playerName\"\\s*:\\s*\"([^\"]*)\"");
    private static final Pattern CORRECT_PATTERN = Pattern.compile("\"correctCount\"\\s*:\\s*(\\d+)");
    private static final Pattern TOTAL_PATTERN = Pattern.compile("\"totalQuestions\"\\s*:\\s*(\\d+)");

    private final List<AiScoreEntry> entries = new ArrayList<>();

    public AiLeaderboardStore() {
        loadOrSeed();
    }

    public synchronized List<AiScoreEntry> getTopEntries() {
        List<AiScoreEntry> sorted = new ArrayList<>(entries);
        sorted.sort(Comparator.comparingInt(AiScoreEntry::correctCount).reversed());
        return sorted;
    }

    public synchronized void recordResult(String playerName, int correctCount, int totalQuestions) {
        String cleanName = (playerName == null || playerName.isBlank()) ? "მოთამაშე" : playerName.trim();
        int safeTotal = Math.max(1, totalQuestions);
        int safeCorrect = Math.max(0, Math.min(safeTotal, correctCount));

        entries.add(new AiScoreEntry(cleanName, safeCorrect, safeTotal));
        entries.sort(Comparator.comparingInt(AiScoreEntry::correctCount).reversed());
        if (entries.size() > 15) {
            entries.subList(15, entries.size()).clear();
        }
        persist();
    }

    private void loadOrSeed() {
        if (Files.exists(STORAGE_PATH)) {
            try {
                String json = Files.readString(STORAGE_PATH, StandardCharsets.UTF_8);
                List<AiScoreEntry> parsed = parseJson(json);
                if (!parsed.isEmpty()) {
                    entries.addAll(parsed);
                    return;
                }
            } catch (IOException ignored) {
                // Fall back to default entries below
            }
        }

        entries.add(new AiScoreEntry("ნინო", 5, 5));
        entries.add(new AiScoreEntry("კახა", 4, 5));
        entries.add(new AiScoreEntry("ზურაბი", 4, 5));
        entries.add(new AiScoreEntry("მარიამი", 3, 5));
        entries.add(new AiScoreEntry("ლუკა", 2, 5));
        persist();
    }

    private List<AiScoreEntry> parseJson(String json) {
        List<AiScoreEntry> result = new ArrayList<>();
        if (json == null || json.isBlank()) {
            return result;
        }
        Matcher objMatcher = OBJECT_PATTERN.matcher(json);
        while (objMatcher.find()) {
            String obj = objMatcher.group();
            Matcher nameM = NAME_PATTERN.matcher(obj);
            Matcher corrM = CORRECT_PATTERN.matcher(obj);
            Matcher totM = TOTAL_PATTERN.matcher(obj);
            if (nameM.find() && corrM.find()) {
                String name = unescape(nameM.group(1));
                int correct = Integer.parseInt(corrM.group(1));
                int total = totM.find() ? Integer.parseInt(totM.group(1)) : 5;
                result.add(new AiScoreEntry(name, correct, total));
            }
        }
        return result;
    }

    private void persist() {
        try {
            if (STORAGE_PATH.getParent() != null) {
                Files.createDirectories(STORAGE_PATH.getParent());
            }
            StringBuilder sb = new StringBuilder("[\n");
            for (int i = 0; i < entries.size(); i++) {
                AiScoreEntry e = entries.get(i);
                sb.append("  {\"playerName\": \"").append(escape(e.playerName())).append("\", ")
                  .append("\"correctCount\": ").append(e.correctCount()).append(", ")
                  .append("\"totalQuestions\": ").append(e.totalQuestions()).append("}");
                if (i < entries.size() - 1) {
                    sb.append(",");
                }
                sb.append("\n");
            }
            sb.append("]\n");
            Files.writeString(STORAGE_PATH, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            // Keep in-memory entries even if disk write fails
        }
    }

    private String escape(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String unescape(String s) {
        return s.replace("\\\"", "\"").replace("\\\\", "\\");
    }
}
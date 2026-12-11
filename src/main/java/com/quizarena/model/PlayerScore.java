package com.quizarena.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class PlayerScore implements Comparable<PlayerScore> {
    public static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private String playerName;
    private int score;
    private Difficulty difficulty;
    private String timestamp;
    private boolean bot;

    public PlayerScore() {
    }

    public PlayerScore(String playerName, int score, Difficulty difficulty, boolean bot) {
        this.playerName = playerName;
        this.score = score;
        this.difficulty = difficulty;
        this.timestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);
        this.bot = bot;
    }

    public PlayerScore(String playerName, int score, Difficulty difficulty, String timestamp, boolean bot) {
        this.playerName = playerName;
        this.score = score;
        this.difficulty = difficulty;
        this.timestamp = timestamp;
        this.bot = bot;
    }

    public static String nowFormatted() {
        return LocalDateTime.now().format(TIMESTAMP_FORMATTER);
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(String timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isBot() {
        return bot;
    }

    public void setBot(boolean bot) {
        this.bot = bot;
    }

    @Override
    public int compareTo(PlayerScore other) {
        if (other == null) {
            return -1;
        }
        int scoreCmp = Integer.compare(other.score, this.score);
        if (scoreCmp != 0) {
            return scoreCmp;
        }
        return Boolean.compare(this.bot, other.bot);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PlayerScore that)) {
            return false;
        }
        return score == that.score
                && bot == that.bot
                && Objects.equals(playerName, that.playerName)
                && Objects.equals(timestamp, that.timestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(playerName, score, timestamp, bot);
    }
}
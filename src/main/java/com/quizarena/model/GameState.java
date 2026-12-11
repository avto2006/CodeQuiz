package com.quizarena.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GameState {
    private final String playerName;
    private final Difficulty difficulty;
    private final TopicFilter topicFilter;
    private final List<Question> questions;

    private int currentIndex = 0;
    private int score = 0;
    private int streak = 0;
    private int bestStreak = 0;
    private int correctAnswers = 0;
    private boolean fiftyFiftyUsed = false;
    private boolean matchFinished = false;

    public GameState(
            String playerName,
            Difficulty difficulty,
            TopicFilter topicFilter,
            List<Question> questions
    ) {
        this.playerName = playerName;
        this.difficulty = difficulty;
        this.topicFilter = topicFilter;
        this.questions = questions == null ? new ArrayList<>() : new ArrayList<>(questions);
    }

    public String getPlayerName() {
        return playerName;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public TopicFilter getTopicFilter() {
        return topicFilter;
    }

    public List<Question> getQuestions() {
        return Collections.unmodifiableList(questions);
    }

    public int getTotalQuestions() {
        return questions.size();
    }

    public int getCurrentIndex() {
        return currentIndex;
    }

    public Question getCurrentQuestion() {
        if (currentIndex < 0 || currentIndex >= questions.size()) {
            return null;
        }
        return questions.get(currentIndex);
    }

    public int getScore() {
        return score;
    }

    public int getStreak() {
        return streak;
    }

    public int getBestStreak() {
        return bestStreak;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public boolean isFiftyFiftyUsed() {
        return fiftyFiftyUsed;
    }

    public void setFiftyFiftyUsed(boolean fiftyFiftyUsed) {
        this.fiftyFiftyUsed = fiftyFiftyUsed;
    }

    public boolean isMatchFinished() {
        return matchFinished;
    }

    public void setMatchFinished(boolean matchFinished) {
        this.matchFinished = matchFinished;
    }

    public int recordAnswer(boolean isCorrect, int remainingSeconds) {
        if (matchFinished) {
            return 0;
        }
        if (!isCorrect) {
            streak = 0;
            return 0;
        }

        correctAnswers++;
        streak++;
        if (streak > bestStreak) {
            bestStreak = streak;
        }

        int basePoints = switch (difficulty) {
            case EASY -> 150;
            case MEDIUM -> 200;
            case HARD -> 250;
        };
        int safeSeconds = Math.max(0, Math.min(20, remainingSeconds));
        int speedBonus = safeSeconds * 4;
        double rawPoints = basePoints + speedBonus;
        double multiplier = streak >= 3 ? 1.5 : 1.0;

        int earned = (int) Math.round(rawPoints * multiplier);
        score += earned;
        return earned;
    }

    public void advanceQuestion() {
        if (currentIndex < questions.size()) {
            currentIndex++;
        }
        if (currentIndex >= questions.size()) {
            matchFinished = true;
        }
    }
}
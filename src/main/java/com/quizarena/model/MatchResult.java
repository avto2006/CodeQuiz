package com.quizarena.model;

public record MatchResult(
        String playerName,
        Difficulty difficulty,
        int finalScore,
        int correctAnswers,
        int totalQuestions,
        int bestStreak,
        int leaderboardRank
) {
}
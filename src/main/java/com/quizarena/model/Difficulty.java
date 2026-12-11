package com.quizarena.model;

public enum Difficulty {
    EASY("მარტივი", 150),
    MEDIUM("საშუალო", 200),
    HARD("რთული", 250);

    private final String georgianLabel;
    private final int basePoints;

    Difficulty(String georgianLabel, int basePoints) {
        this.georgianLabel = georgianLabel;
        this.basePoints = basePoints;
    }

    public String getGeorgianLabel() {
        return georgianLabel;
    }

    public int getBasePoints() {
        return basePoints;
    }

    public static Difficulty fromString(String value) {
        if (value == null) {
            return MEDIUM;
        }
        String normalized = value.trim().toUpperCase();
        return switch (normalized) {
            case "EASY", "მარტივი" -> EASY;
            case "HARD", "რთული" -> HARD;
            default -> MEDIUM;
        };
    }

    @Override
    public String toString() {
        return georgianLabel;
    }
}
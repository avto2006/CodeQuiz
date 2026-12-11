package com.quizarena.model;

public enum TopicFilter {
    ALL("ყველაფერი (შერეული)", null),
    STREAM_API("Stream API", "stream"),
    OOP("OOP & მემკვიდრეობა", "oop"),
    STRING_POOL("String & String Pool", "string"),
    EXCEPTIONS("try-catch-finally", "try-catch"),
    COLLECTIONS("Collections (List/Set/Map)", "collections"),
    INCREMENT_PRECEDENCE("ინკრემენტი და ოპერატორები", "increment");

    private final String georgianLabel;
    private final String matchKeyword;

    TopicFilter(String georgianLabel, String matchKeyword) {
        this.georgianLabel = georgianLabel;
        this.matchKeyword = matchKeyword;
    }

    public String getGeorgianLabel() {
        return georgianLabel;
    }

    public boolean matchesCategory(String category) {
        if (this == ALL || matchKeyword == null) {
            return true;
        }
        if (category == null || category.isBlank()) {
            return false;
        }
        String lower = category.toLowerCase();
        return switch (this) {
            case STREAM_API -> lower.contains("stream");
            case OOP -> lower.contains("oop") || lower.contains("overrid") || lower.contains("constructor");
            case STRING_POOL -> lower.contains("string") || lower.contains("intern");
            case EXCEPTIONS -> lower.contains("try") || lower.contains("catch") || lower.contains("finally");
            case COLLECTIONS -> lower.contains("collect") || lower.contains("set") || lower.contains("map") || lower.contains("list");
            case INCREMENT_PRECEDENCE -> lower.contains("increment") || lower.contains("precedence") || lower.contains("operator");
            case ALL -> true;
        };
    }

    @Override
    public String toString() {
        return georgianLabel;
    }
}
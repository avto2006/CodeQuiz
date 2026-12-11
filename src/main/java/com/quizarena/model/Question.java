package com.quizarena.model;

import java.util.List;
import java.util.Objects;

public class Question {
    private String id;
    private String category;
    private Difficulty difficulty;
    private String codeSnippet;
    private List<String> options;
    private int correctIndex;
    private String explanation;

    public Question() {
    }

    public Question(
            String id,
            String category,
            Difficulty difficulty,
            String codeSnippet,
            List<String> options,
            int correctIndex,
            String explanation
    ) {
        this.id = id;
        this.category = category;
        this.difficulty = difficulty;
        this.codeSnippet = codeSnippet;
        this.options = options;
        this.correctIndex = correctIndex;
        this.explanation = explanation;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Difficulty difficulty) {
        this.difficulty = difficulty;
    }

    public String getCodeSnippet() {
        return codeSnippet;
    }

    public void setCodeSnippet(String codeSnippet) {
        this.codeSnippet = codeSnippet;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public int getCorrectIndex() {
        return correctIndex;
    }

    public void setCorrectIndex(int correctIndex) {
        this.correctIndex = correctIndex;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public String normalizedCodeKey() {
        if (codeSnippet == null) {
            return "";
        }
        return codeSnippet.replaceAll("\\s+", " ").trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Question other)) {
            return false;
        }
        return Objects.equals(normalizedCodeKey(), other.normalizedCodeKey());
    }

    @Override
    public int hashCode() {
        return Objects.hash(normalizedCodeKey());
    }
}
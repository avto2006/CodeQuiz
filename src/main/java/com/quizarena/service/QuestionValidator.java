package com.quizarena.service;

import com.quizarena.model.Question;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class QuestionValidator {
    public static final int MIN_CODE_LENGTH = 15;
    public static final int MIN_EXPLANATION_LENGTH = 15;
    public static final int REQUIRED_OPTIONS_COUNT = 4;

    public boolean isValid(Question question, Set<String> existingNormalizedCodeKeys) {
        if (question == null) {
            return false;
        }

        String code = question.getCodeSnippet();
        if (code == null || code.isBlank() || code.trim().length() < MIN_CODE_LENGTH) {
            return false;
        }

        List<String> options = question.getOptions();
        if (options == null || options.size() != REQUIRED_OPTIONS_COUNT) {
            return false;
        }

        List<String> trimmedOptions = new ArrayList<>(REQUIRED_OPTIONS_COUNT);
        for (String opt : options) {
            if (opt == null || opt.isBlank()) {
                return false;
            }
            trimmedOptions.add(opt.trim());
        }

        Set<String> distinctOptions = new HashSet<>(trimmedOptions);
        if (distinctOptions.size() != REQUIRED_OPTIONS_COUNT) {
            return false;
        }

        int correctIdx = question.getCorrectIndex();
        if (correctIdx < 0 || correctIdx >= REQUIRED_OPTIONS_COUNT) {
            return false;
        }

        String explanation = question.getExplanation();
        if (explanation == null || explanation.isBlank() || explanation.trim().length() < MIN_EXPLANATION_LENGTH) {
            return false;
        }

        String normalizedKey = question.normalizedCodeKey();
        if (normalizedKey.isBlank()) {
            return false;
        }

        return existingNormalizedCodeKeys == null || !existingNormalizedCodeKeys.contains(normalizedKey);
    }

    public List<Question> filterValidQuestions(List<Question> candidates, Set<String> existingNormalizedCodeKeys) {
        List<Question> accepted = new ArrayList<>();
        Set<String> seenInBatch = new HashSet<>();

        if (existingNormalizedCodeKeys != null) {
            seenInBatch.addAll(existingNormalizedCodeKeys);
        }

        if (candidates == null) {
            return accepted;
        }

        for (Question candidate : candidates) {
            if (isValid(candidate, seenInBatch)) {
                accepted.add(candidate);
                seenInBatch.add(candidate.normalizedCodeKey());
            }
        }
        return accepted;
    }
}
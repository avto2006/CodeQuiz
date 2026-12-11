package com.quizarena.exception;

public class AiGenerationException extends QuizDataException {
    public AiGenerationException(String message) {
        super(message);
    }

    public AiGenerationException(String message, Throwable cause) {
        super(message, cause);
    }
}
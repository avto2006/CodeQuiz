package com.quizarena.exception;

public class QuizDataException extends Exception {
    public QuizDataException(String message) {
        super(message);
    }

    public QuizDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
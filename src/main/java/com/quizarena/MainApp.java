package com.quizarena;

import com.quizarena.exception.QuizDataException;
import com.quizarena.repository.QuestionRepository;
import com.quizarena.service.AiQuestionGenerator;
import com.quizarena.service.GameEngine;
import com.quizarena.service.LeaderboardService;
import com.quizarena.service.PlayerProfileService;
import com.quizarena.ui.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {
    private GameEngine gameEngine;

    @Override
    public void start(Stage primaryStage) {
        QuestionRepository repository;
        LeaderboardService leaderboardService;
        PlayerProfileService profileService;
        String initError = null;

        try {
            repository = new QuestionRepository();
        } catch (QuizDataException e) {
            initError = e.getMessage();
            repository = createEmergencyFallbackRepository();
        }

        try {
            leaderboardService = new LeaderboardService();
        } catch (QuizDataException e) {
            initError = (initError == null) ? e.getMessage() : initError + " | " + e.getMessage();
            leaderboardService = createEmergencyFallbackLeaderboard();
        }

        try {
            profileService = new PlayerProfileService();
        } catch (QuizDataException e) {
            initError = (initError == null) ? e.getMessage() : initError + " | " + e.getMessage();
            profileService = createEmergencyFallbackProfile();
        }

        AiQuestionGenerator aiGenerator = new AiQuestionGenerator();
        this.gameEngine = new GameEngine(repository, leaderboardService);

        SceneManager sceneManager = new SceneManager(
                primaryStage,
                repository,
                leaderboardService,
                aiGenerator,
                profileService,
                this.gameEngine
        );

        if (initError != null) {
            sceneManager.setStartBanner(initError, true);
        }

        sceneManager.showStartView();
        primaryStage.show();
    }

    @Override
    public void stop() {
        if (gameEngine != null) {
            gameEngine.stopAndDisposeTimer();
        }
    }

    private QuestionRepository createEmergencyFallbackRepository() {
        try {
            return new QuestionRepository();
        } catch (QuizDataException ignored) {
            throw new IllegalStateException("კითხვების საწყისი ბაზის ჩატვირთვა ვერ მოხერხდა.");
        }
    }

    private LeaderboardService createEmergencyFallbackLeaderboard() {
        try {
            return new LeaderboardService();
        } catch (QuizDataException ignored) {
            throw new IllegalStateException("ლიდერბორდის საწყისი მონაცემების ჩატვირთვა ვერ მოხერხდა.");
        }
    }

    private PlayerProfileService createEmergencyFallbackProfile() {
        try {
            return new PlayerProfileService();
        } catch (QuizDataException ignored) {
            throw new IllegalStateException("პროფილის სერვისის ინიციალიზაცია ვერ მოხერხდა.");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
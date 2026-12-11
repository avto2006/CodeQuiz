package com.quizarena.ui;

import com.quizarena.model.Difficulty;
import com.quizarena.model.MatchResult;
import com.quizarena.model.Question;
import com.quizarena.model.TopicFilter;
import com.quizarena.repository.QuestionRepository;
import com.quizarena.service.AiLeaderboardStore;
import com.quizarena.service.AiQuestionGenerator;
import com.quizarena.service.GameEngine;
import com.quizarena.service.LeaderboardService;
import com.quizarena.service.PlayerProfileService;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.net.URL;
import java.util.List;

public class SceneManager {
    public static final double WINDOW_WIDTH = 1320;
    public static final double WINDOW_HEIGHT = 860;

    private final Stage primaryStage;
    private final StackPane rootContainer;
    private final Scene scene;

    private final QuestionRepository questionRepository;
    private final LeaderboardService leaderboardService;
    private final AiQuestionGenerator aiQuestionGenerator;
    private final PlayerProfileService playerProfileService;
    private final GameEngine gameEngine;
    private final AiLeaderboardStore aiLeaderboardStore;

    private Difficulty lastDifficulty = Difficulty.MEDIUM;
    private TopicFilter lastTopicFilter = TopicFilter.ALL;
    private int lastQuestionCount = 10;
    private String statusBannerMessage;
    private boolean statusBannerError;
    private boolean initialNameScreenShown = false;

    public SceneManager(
            Stage primaryStage,
            QuestionRepository questionRepository,
            LeaderboardService leaderboardService,
            AiQuestionGenerator aiQuestionGenerator,
            PlayerProfileService playerProfileService,
            GameEngine gameEngine
    ) {
        this.primaryStage = primaryStage;
        this.questionRepository = questionRepository;
        this.leaderboardService = leaderboardService;
        this.aiQuestionGenerator = aiQuestionGenerator;
        this.playerProfileService = playerProfileService;
        this.gameEngine = gameEngine;
        this.aiLeaderboardStore = new AiLeaderboardStore();

        this.rootContainer = new StackPane();
        this.rootContainer.getStyleClass().add("root-pane");

        this.scene = new Scene(rootContainer, WINDOW_WIDTH, WINDOW_HEIGHT);
        URL cssUrl = getClass().getResource("/styles.css");
        if (cssUrl != null) {
            this.scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        this.primaryStage.setTitle("CodeQuiz Arena — Java 17 ქვიზ-არენა");
        this.primaryStage.setMinWidth(1040);
        this.primaryStage.setMinHeight(700);
        this.primaryStage.setScene(this.scene);
    }

    public void showStartView() {
        showStartView(false);
    }

    public void showStartViewWithNamePrompt() {
        showStartView(true);
    }

    private void showStartView(boolean forceNamePrompt) {
        gameEngine.abortAndCleanup();
        boolean promptNow = forceNamePrompt || !initialNameScreenShown;
        initialNameScreenShown = true;

        StartView startView = new StartView(
                this,
                questionRepository,
                leaderboardService,
                aiLeaderboardStore,
                aiQuestionGenerator,
                playerProfileService,
                lastDifficulty,
                lastTopicFilter,
                lastQuestionCount,
                promptNow,
                statusBannerMessage,
                statusBannerError
        );
        statusBannerMessage = null;
        statusBannerError = false;
        setRoot(startView.getView());
    }

    public void showQuizView(String playerName, Difficulty difficulty, TopicFilter topicFilter, int questionCount) {
        String cleanName = (playerName == null || playerName.isBlank())
                ? (playerProfileService.hasSavedPlayerName() ? playerProfileService.getSavedPlayerName() : "მოთამაშე")
                : playerName.trim();
        this.lastDifficulty = difficulty == null ? Difficulty.MEDIUM : difficulty;
        this.lastTopicFilter = topicFilter == null ? TopicFilter.ALL : topicFilter;
        this.lastQuestionCount = clampQuestionCount(questionCount);

        QuizView quizView = new QuizView(
                this,
                gameEngine,
                cleanName,
                this.lastDifficulty,
                this.lastTopicFilter
        );
        Parent viewNode = quizView.getView();
        setRoot(viewNode);
        quizView.startMatchSafely();
    }

    public void showQuizView(String playerName, Difficulty difficulty, TopicFilter topicFilter) {
        showQuizView(playerName, difficulty, topicFilter, lastQuestionCount);
    }

    public void showAiQuizView(String playerName, List<Question> fiveQuestions) {
        gameEngine.abortAndCleanup();
        String cleanName = (playerName == null || playerName.isBlank())
                ? (playerProfileService.hasSavedPlayerName() ? playerProfileService.getSavedPlayerName() : "მოთამაშე")
                : playerName.trim();
        AiQuizView aiQuizView = new AiQuizView(this, aiLeaderboardStore, cleanName, fiveQuestions);
        setRoot(aiQuizView.getView());
    }

    public void showResultView(MatchResult result) {
        gameEngine.stopAndDisposeTimer();
        ResultView resultView = new ResultView(this, leaderboardService, result, lastTopicFilter);
        setRoot(resultView.getView());
    }

    public void showRulesAndSettingsView() {
        gameEngine.abortAndCleanup();
        RulesAndSettingsView rulesView = new RulesAndSettingsView(this);
        setRoot(rulesView.getView());
    }

    public void setStartBanner(String message, boolean isError) {
        this.statusBannerMessage = message;
        this.statusBannerError = isError;
    }

    private int clampQuestionCount(int count) {
        if (count == 5 || count == 10 || count == 15 || count == 20) {
            return count;
        }
        return 10;
    }

    private void setRoot(Parent node) {
        rootContainer.getChildren().setAll(node);
    }
}
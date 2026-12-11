package com.quizarena.ui;

import com.quizarena.model.Difficulty;
import com.quizarena.model.GameState;
import com.quizarena.model.MatchResult;
import com.quizarena.model.Question;
import com.quizarena.model.TopicFilter;
import com.quizarena.service.GameEngine;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class QuizView {
    private final SceneManager sceneManager;
    private final GameEngine gameEngine;
    private final String playerName;
    private final Difficulty difficulty;
    private final TopicFilter topicFilter;
    private final int questionCount;

    private final VBox root;
    private final Label progressLabel;
    private final Label timerLabel;
    private final ProgressBar timerBar;
    private final Label streakLabel;
    private final Label categoryLabel;
    private final Label codeLabel;
    private final Button fiftyFiftyBtn;
    private final List<Button> optionButtons;
    private final VBox explanationCard;
    private final Label explanationHeader;
    private final Label explanationText;
    private final Button nextBtn;

    private Timeline explanationTypewriter;
    private boolean answeredCurrent = false;

    public QuizView(
            SceneManager sceneManager,
            GameEngine gameEngine,
            String playerName,
            Difficulty difficulty,
            TopicFilter topicFilter
    ) {
        this(sceneManager, gameEngine, playerName, difficulty, topicFilter, 10);
    }

    public QuizView(
            SceneManager sceneManager,
            GameEngine gameEngine,
            String playerName,
            Difficulty difficulty,
            TopicFilter topicFilter,
            int questionCount
    ) {
        this.sceneManager = sceneManager;
        this.gameEngine = gameEngine;
        this.playerName = playerName;
        this.difficulty = difficulty;
        this.topicFilter = topicFilter;
        this.questionCount = questionCount;

        this.root = new VBox(16);
        this.root.setAlignment(Pos.TOP_CENTER);
        this.root.setPadding(new Insets(22, 32, 38, 32));
        this.root.setMaxWidth(980);

        this.progressLabel = new Label();
        this.timerLabel = new Label(GameEngine.QUESTION_SECONDS + " წმ");
        this.timerBar = new ProgressBar(1.0);
        this.streakLabel = new Label("სტრიკი: 0");
        this.categoryLabel = new Label();
        this.codeLabel = new Label();
        this.fiftyFiftyBtn = new Button("50/50 დახმარება");
        this.optionButtons = new ArrayList<>(4);
        this.explanationCard = new VBox(10);
        this.explanationHeader = new Label();
        this.explanationText = new Label();
        this.nextBtn = new Button("შემდეგი კითხვა");

        buildLayout();
    }

    public Parent getView() {
        HBox centerRow = new HBox(root);
        centerRow.setAlignment(Pos.TOP_CENTER);

        ScrollPane scrollPane = new ScrollPane(centerRow);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("scroll-transparent");
        centerRow.minWidthProperty().bind(scrollPane.widthProperty().subtract(2));

        return scrollPane;
    }

    public void startMatchSafely() {
        GameState state = gameEngine.startNewMatch(playerName, difficulty, topicFilter, questionCount);
        if (state.getTotalQuestions() == 0) {
            sceneManager.setStartBanner("არჩეული ფილტრით კითხვები ვერ მოიძებნა.", true);
            sceneManager.showStartView();
            return;
        }
        renderCurrentQuestion();
    }

    private void buildLayout() {
        HBox topBar = new HBox(14);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.getStyleClass().add("glass-card");
        topBar.setPadding(new Insets(14, 20, 14, 20));

        Button quitBtn = new Button("← გამოსვლა");
        quitBtn.getStyleClass().add("secondary-btn");
        quitBtn.setOnAction(e -> {
            stopTypewriter();
            gameEngine.abortAndCleanup();
            sceneManager.showStartView();
        });

        progressLabel.getStyleClass().add("stat-value");
        streakLabel.getStyleClass().add("violet-accent");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        timerLabel.getStyleClass().add("amber-accent");
        timerBar.setPrefWidth(130);
        timerBar.setPrefHeight(10);

        topBar.getChildren().addAll(quitBtn, progressLabel, streakLabel, spacer, timerLabel, timerBar);

        VBox questionCard = new VBox(12);
        questionCard.getStyleClass().add("glass-card");

        HBox qTop = new HBox(10);
        qTop.setAlignment(Pos.CENTER_LEFT);
        categoryLabel.getStyleClass().add("muted-label");
        Region qSpacer = new Region();
        HBox.setHgrow(qSpacer, Priority.ALWAYS);
        fiftyFiftyBtn.getStyleClass().add("secondary-btn");
        fiftyFiftyBtn.setOnAction(e -> applyFiftyFifty());
        qTop.getChildren().addAll(categoryLabel, qSpacer, fiftyFiftyBtn);

        VBox codeBox = new VBox();
        codeBox.getStyleClass().add("code-card");
        codeLabel.getStyleClass().add("code-text");
        codeLabel.setWrapText(true);
        codeBox.getChildren().add(codeLabel);

        Label prompt = new Label("რას დაბეჭდავს ეს Java კოდი?");
        prompt.getStyleClass().add("subtitle-text");

        questionCard.getChildren().addAll(qTop, codeBox, prompt);

        VBox optionsBox = new VBox(10);
        String[] prefixes = {"A. ", "B. ", "C. ", "D. "};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            Button btn = new Button();
            btn.getStyleClass().add("option-btn");
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setUserData(prefixes[i]);
            btn.setOnAction(e -> onOptionSelected(idx));
            optionButtons.add(btn);
            optionsBox.getChildren().add(btn);
        }

        explanationCard.getStyleClass().add("glass-card");
        explanationCard.setVisible(false);
        explanationCard.setManaged(false);

        explanationHeader.getStyleClass().add("section-title");
        explanationText.getStyleClass().add("subtitle-text");
        explanationText.setWrapText(true);

        nextBtn.getStyleClass().add("primary-btn");
        nextBtn.setOnAction(e -> goToNextQuestion());

        Region expSpacer = new Region();
        HBox.setHgrow(expSpacer, Priority.ALWAYS);
        HBox expBottom = new HBox(12, expSpacer, nextBtn);
        expBottom.setAlignment(Pos.CENTER_RIGHT);

        explanationCard.getChildren().addAll(explanationHeader, explanationText, expBottom);

        root.getChildren().addAll(topBar, questionCard, optionsBox, explanationCard);
    }

    private void renderCurrentQuestion() {
        stopTypewriter();
        answeredCurrent = false;
        explanationCard.setVisible(false);
        explanationCard.setManaged(false);

        GameState state = gameEngine.getCurrentState();
        if (state == null) {
            return;
        }
        if (state.isMatchFinished() || state.getCurrentIndex() >= state.getTotalQuestions()) {
            MatchResult res = gameEngine.finalizeAndRecordMatch();
            sceneManager.showResultView(res);
            return;
        }

        Question q = state.getCurrentQuestion();
        progressLabel.setText("კითხვა " + (state.getCurrentIndex() + 1) + " / " + state.getTotalQuestions());
        streakLabel.setText("სტრიკი: " + state.getStreak());
        categoryLabel.setText(q.getCategory() + "  •  " + q.getDifficulty().getGeorgianLabel());
        codeLabel.setText(q.getCodeSnippet());

        fiftyFiftyBtn.setDisable(state.isFiftyFiftyUsed());

        List<String> opts = q.getOptions();
        for (int i = 0; i < optionButtons.size(); i++) {
            Button btn = optionButtons.get(i);
            String prefix = (String) btn.getUserData();
            String text = (opts != null && i < opts.size()) ? opts.get(i) : "";
            btn.setText(prefix + text);
            btn.setDisable(false);
            btn.setOpacity(1.0);
            btn.getStyleClass().removeAll("option-correct", "option-wrong");
            if (!btn.getStyleClass().contains("option-btn")) {
                btn.getStyleClass().add("option-btn");
            }
        }

        gameEngine.startQuestionTimer(
                sec -> {
                    timerLabel.setText(sec + " წმ");
                    timerBar.setProgress((double) sec / GameEngine.QUESTION_SECONDS);
                },
                this::onTimeout
        );
    }

    private void applyFiftyFifty() {
        GameState state = gameEngine.getCurrentState();
        if (state == null || state.isFiftyFiftyUsed() || answeredCurrent) {
            return;
        }
        state.setFiftyFiftyUsed(true);
        fiftyFiftyBtn.setDisable(true);

        int correctIdx = state.getCurrentQuestion().getCorrectIndex();
        List<Integer> wrongIndices = new ArrayList<>();
        for (int i = 0; i < optionButtons.size(); i++) {
            if (i != correctIdx) {
                wrongIndices.add(i);
            }
        }
        Collections.shuffle(wrongIndices);
        int disabledCount = 0;
        for (int idx : wrongIndices) {
            if (disabledCount >= 2) {
                break;
            }
            Button btn = optionButtons.get(idx);
            btn.setDisable(true);
            btn.setOpacity(0.35);
            disabledCount++;
        }
    }

    private void onOptionSelected(int selectedIdx) {
        if (answeredCurrent) {
            return;
        }
        answeredCurrent = true;
        gameEngine.stopAndDisposeTimer();

        GameState state = gameEngine.getCurrentState();
        if (state == null) {
            return;
        }

        Question q = state.getCurrentQuestion();
        int correctIdx = q.getCorrectIndex();
        boolean isCorrect = (selectedIdx == correctIdx);

        int remainingSec = parseSeconds(timerLabel.getText());
        state.recordAnswer(isCorrect, remainingSec);
        streakLabel.setText("სტრიკი: " + state.getStreak());

        for (int i = 0; i < optionButtons.size(); i++) {
            Button btn = optionButtons.get(i);
            btn.setDisable(true);
            btn.getStyleClass().removeAll("option-correct", "option-wrong");
            if (i == correctIdx) {
                btn.getStyleClass().add("option-correct");
            } else if (i == selectedIdx) {
                btn.getStyleClass().add("option-wrong");
            }
        }

        explanationHeader.getStyleClass().removeAll("emerald-accent", "rose-accent");
        if (isCorrect) {
            explanationHeader.setText("სწორი პასუხი!");
            explanationHeader.getStyleClass().add("emerald-accent");
        } else {
            explanationHeader.setText("არასწორი პასუხი — სწორია " + (char) ('A' + correctIdx));
            explanationHeader.getStyleClass().add("rose-accent");
        }

        boolean isLast = (state.getCurrentIndex() >= state.getTotalQuestions() - 1);
        nextBtn.setText(isLast ? "შედეგის ნახვა" : "შემდეგი კითხვა");

        explanationCard.setVisible(true);
        explanationCard.setManaged(true);
        explanationTypewriter = TypewriterEffect.play(explanationText, q.getExplanation(), 14, null);
    }

    private void onTimeout() {
        if (answeredCurrent) {
            return;
        }
        answeredCurrent = true;
        GameState state = gameEngine.getCurrentState();
        if (state == null) {
            return;
        }
        Question q = state.getCurrentQuestion();
        state.recordAnswer(false, 0);
        streakLabel.setText("სტრიკი: 0");

        int correctIdx = q.getCorrectIndex();
        for (int i = 0; i < optionButtons.size(); i++) {
            Button btn = optionButtons.get(i);
            btn.setDisable(true);
            if (i == correctIdx) {
                btn.getStyleClass().add("option-correct");
            }
        }

        explanationHeader.getStyleClass().removeAll("emerald-accent", "rose-accent");
        explanationHeader.setText("დრო ამოიწურა — სწორია " + (char) ('A' + correctIdx));
        explanationHeader.getStyleClass().add("rose-accent");

        boolean isLast = (state.getCurrentIndex() >= state.getTotalQuestions() - 1);
        nextBtn.setText(isLast ? "შედეგის ნახვა" : "შემდეგი კითხვა");

        explanationCard.setVisible(true);
        explanationCard.setManaged(true);
        explanationTypewriter = TypewriterEffect.play(explanationText, q.getExplanation(), 14, null);
    }

    private void goToNextQuestion() {
        stopTypewriter();
        GameState state = gameEngine.getCurrentState();
        if (state == null) {
            sceneManager.showStartView();
            return;
        }
        state.advanceQuestion();
        renderCurrentQuestion();
    }

    private int parseSeconds(String text) {
        if (text == null) {
            return 0;
        }
        String digits = text.replaceAll("[^0-9]", "");
        if (digits.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(digits);
    }

    private void stopTypewriter() {
        if (explanationTypewriter != null) {
            explanationTypewriter.stop();
            explanationTypewriter = null;
        }
    }
}
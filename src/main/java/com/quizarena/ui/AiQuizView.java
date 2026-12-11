package com.quizarena.ui;

import com.quizarena.model.Question;
import com.quizarena.service.AiLeaderboardStore;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class AiQuizView {
    private final SceneManager sceneManager;
    private final AiLeaderboardStore aiLeaderboardStore;
    private final String playerName;
    private final List<Question> questions;

    private final VBox root;
    private final Label headerProgress;
    private final Label scoreCounterLabel;
    private final Label categoryBadge;
    private final Label codeLabel;
    private final List<Button> optionButtons;
    private final VBox explanationBox;
    private final Label explanationTitle;
    private final Label explanationBody;
    private final Button nextBtn;
    private final VBox summaryBox;
    private final Label summaryScoreLabel;

    private int currentIndex = 0;
    private int correctCount = 0;
    private boolean answeredCurrent = false;
    private boolean recorded = false;
    private Timeline typewriter;

    public AiQuizView(
            SceneManager sceneManager,
            AiLeaderboardStore aiLeaderboardStore,
            String playerName,
            List<Question> questions
    ) {
        this.sceneManager = sceneManager;
        this.aiLeaderboardStore = aiLeaderboardStore;
        this.playerName = (playerName == null || playerName.isBlank()) ? "მოთამაშე" : playerName.trim();
        this.questions = new ArrayList<>(questions);

        this.root = new VBox(18);
        this.root.setAlignment(Pos.TOP_CENTER);
        this.root.setPadding(new Insets(24, 32, 40, 32));
        this.root.setMaxWidth(980);

        this.headerProgress = new Label();
        this.scoreCounterLabel = new Label("სწორი პასუხები: 0 / " + this.questions.size());
        this.categoryBadge = new Label();
        this.codeLabel = new Label();
        this.optionButtons = new ArrayList<>(4);
        this.explanationBox = new VBox(10);
        this.explanationTitle = new Label();
        this.explanationBody = new Label();
        this.nextBtn = new Button("შემდეგი კითხვა");
        this.summaryBox = new VBox(16);
        this.summaryScoreLabel = new Label();

        buildLayout();
        renderQuestion();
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

    private void buildLayout() {
        HBox topBar = new HBox(14);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.getStyleClass().add("glass-card");
        topBar.setPadding(new Insets(14, 20, 14, 20));

        Button backBtn = new Button("← მთავარი გვერდი");
        backBtn.getStyleClass().add("secondary-btn");
        backBtn.setOnAction(e -> {
            stopTypewriter();
            sceneManager.showStartView();
        });

        headerProgress.getStyleClass().add("stat-value");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        scoreCounterLabel.getStyleClass().add("emerald-accent");

        topBar.getChildren().addAll(backBtn, headerProgress, spacer, scoreCounterLabel);

        VBox qCard = new VBox(14);
        qCard.getStyleClass().add("glass-card");

        categoryBadge.getStyleClass().add("muted-label");

        VBox codeBox = new VBox();
        codeBox.getStyleClass().add("code-card");
        codeLabel.getStyleClass().add("code-text");
        codeLabel.setWrapText(true);
        codeBox.getChildren().add(codeLabel);

        Label prompt = new Label("AI გენერირებული ტესტი — აირჩიეთ კოდის სწორი შედეგი:");
        prompt.getStyleClass().add("subtitle-text");

        qCard.getChildren().addAll(categoryBadge, codeBox, prompt);

        VBox optsBox = new VBox(10);
        String[] prefixes = {"A. ", "B. ", "C. ", "D. "};
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            Button btn = new Button();
            btn.getStyleClass().add("option-btn");
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setUserData(prefixes[i]);
            btn.setOnAction(e -> handleSelect(idx));
            optionButtons.add(btn);
            optsBox.getChildren().add(btn);
        }

        explanationBox.getStyleClass().add("info-tile");
        explanationBox.setVisible(false);
        explanationBox.setManaged(false);

        explanationTitle.getStyleClass().add("section-title");
        explanationBody.getStyleClass().add("subtitle-text");
        explanationBody.setWrapText(true);

        nextBtn.getStyleClass().add("primary-btn");
        nextBtn.setOnAction(e -> handleNext());

        Region expSpacer = new Region();
        HBox.setHgrow(expSpacer, Priority.ALWAYS);
        HBox expFooter = new HBox(12, expSpacer, nextBtn);
        expFooter.setAlignment(Pos.CENTER_RIGHT);

        explanationBox.getChildren().addAll(explanationTitle, explanationBody, expFooter);

        summaryBox.getStyleClass().add("glass-card");
        summaryBox.setVisible(false);
        summaryBox.setManaged(false);

        Label sumHeading = new Label("AI ტესტი დასრულდა");
        sumHeading.getStyleClass().add("hero-title");

        summaryScoreLabel.getStyleClass().add("emerald-accent");
        summaryScoreLabel.setStyle("-fx-font-size: 20px;");

        Label sumNote = new Label(
                "შედეგი ჩაიწერა AI ლიდერბორდში (ქულა = სწორი პასუხების რაოდენობა 5-დან)."
        );
        sumNote.getStyleClass().add("subtitle-text");
        sumNote.setWrapText(true);

        Button retryBtn = new Button("თავიდან (იგივე 5 კითხვა)");
        retryBtn.getStyleClass().add("ai-test-btn");
        retryBtn.setOnAction(e -> {
            currentIndex = 0;
            correctCount = 0;
            recorded = false;
            summaryBox.setVisible(false);
            summaryBox.setManaged(false);
            renderQuestion();
        });

        Button homeBtn = new Button("მთავარ გვერდზე დაბრუნება");
        homeBtn.getStyleClass().add("secondary-btn");
        homeBtn.setOnAction(e -> sceneManager.showStartView());

        HBox sumActions = new HBox(12, retryBtn, homeBtn);
        summaryBox.getChildren().addAll(sumHeading, summaryScoreLabel, sumNote, sumActions);

        root.getChildren().addAll(topBar, qCard, optsBox, explanationBox, summaryBox);
    }

    private void renderQuestion() {
        stopTypewriter();
        answeredCurrent = false;
        explanationBox.setVisible(false);
        explanationBox.setManaged(false);

        if (currentIndex >= questions.size()) {
            showSummary();
            return;
        }

        Question q = questions.get(currentIndex);
        headerProgress.setText("AI კითხვა " + (currentIndex + 1) + " / " + questions.size());
        scoreCounterLabel.setText("სწორი პასუხები: " + correctCount + " / " + questions.size());
        categoryBadge.setText(q.getCategory() + "  •  " + q.getDifficulty().getGeorgianLabel());
        codeLabel.setText(q.getCodeSnippet());

        List<String> opts = q.getOptions();
        for (int i = 0; i < optionButtons.size(); i++) {
            Button btn = optionButtons.get(i);
            String prefix = (String) btn.getUserData();
            String text = (opts != null && i < opts.size()) ? opts.get(i) : "";
            btn.setText(prefix + text);
            btn.setDisable(false);
            btn.getStyleClass().removeAll("option-correct", "option-wrong");
            if (!btn.getStyleClass().contains("option-btn")) {
                btn.getStyleClass().add("option-btn");
            }
        }
    }

    private void handleSelect(int selectedIdx) {
        if (answeredCurrent || currentIndex >= questions.size()) {
            return;
        }
        answeredCurrent = true;
        Question q = questions.get(currentIndex);
        int correctIdx = q.getCorrectIndex();
        boolean isCorrect = (selectedIdx == correctIdx);
        if (isCorrect) {
            correctCount++;
        }

        scoreCounterLabel.setText("სწორი პასუხები: " + correctCount + " / " + questions.size());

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

        explanationTitle.getStyleClass().removeAll("emerald-accent", "rose-accent");
        if (isCorrect) {
            explanationTitle.setText("სწორია! (+1 AI ქულა)");
            explanationTitle.getStyleClass().add("emerald-accent");
        } else {
            explanationTitle.setText("არასწორია — სწორია ვარიანტი " + (char) ('A' + correctIdx));
            explanationTitle.getStyleClass().add("rose-accent");
        }

        boolean isLast = (currentIndex == questions.size() - 1);
        nextBtn.setText(isLast ? "შედეგის ნახვა" : "შემდეგი კითხვა");

        explanationBox.setVisible(true);
        explanationBox.setManaged(true);
        typewriter = TypewriterEffect.play(explanationBody, q.getExplanation(), 14, null);
    }

    private void handleNext() {
        stopTypewriter();
        currentIndex++;
        renderQuestion();
    }

    private void showSummary() {
        if (!recorded) {
            aiLeaderboardStore.recordResult(playerName, correctCount, questions.size());
            recorded = true;
        }
        explanationBox.setVisible(false);
        explanationBox.setManaged(false);
        summaryScoreLabel.setText(
                playerName + " — სწორი პასუხები: " + correctCount + " / " + questions.size() +
                " (" + correctCount + " AI ქულა)"
        );
        summaryBox.setVisible(true);
        summaryBox.setManaged(true);
    }

    private void stopTypewriter() {
        if (typewriter != null) {
            typewriter.stop();
            typewriter = null;
        }
    }
}
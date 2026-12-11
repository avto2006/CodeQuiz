package com.quizarena.ui;

import com.quizarena.model.Difficulty;
import com.quizarena.model.PlayerScore;
import com.quizarena.model.Question;
import com.quizarena.model.TopicFilter;
import com.quizarena.repository.QuestionRepository;
import com.quizarena.service.AiLeaderboardStore;
import com.quizarena.service.AiQuestionGenerator;
import com.quizarena.service.GameEngine;
import com.quizarena.service.LeaderboardService;
import com.quizarena.service.PlayerProfileService;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class StartView {
    private enum DifficultyOption {
        EASY("მარტივი", Difficulty.EASY, false),
        MEDIUM("საშუალო", Difficulty.MEDIUM, false),
        HARD("რთული", Difficulty.HARD, false),
        MIXED("შერეული", Difficulty.MEDIUM, true);

        private final String label;
        private final Difficulty enumValue;
        private final boolean allDifficulties;

        DifficultyOption(String label, Difficulty enumValue, boolean allDifficulties) {
            this.label = label;
            this.enumValue = enumValue;
            this.allDifficulties = allDifficulties;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private enum LeaderboardPeriod {
        DAILY("დღიური"),
        WEEKLY("კვირის"),
        MONTHLY("თვის");

        private final String label;

        LeaderboardPeriod(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private static final List<String> HUMAN_BOT_NAMES = List.of(
            "ნინო", "კახა", "ზურაბი", "მარიამი", "ლუკა", "თამარი", "გიორგი", "სალომე"
    );

    private static final List<Integer> QUESTION_COUNT_CHOICES = List.of(5, 10, 15, 20);

    private final SceneManager sceneManager;
    private final QuestionRepository questionRepository;
    private final LeaderboardService leaderboardService;
    private final AiLeaderboardStore aiLeaderboardStore;
    private final AiQuestionGenerator aiQuestionGenerator;
    private final PlayerProfileService playerProfileService;
    private final GameEngine gameEngine;

    private final StackPane wrapperStack;
    private final HBox centerArenaRow;
    private final VBox mainArenaContent;
    private final Label subtitleLabel;
    private final Label bannerLabel;
    private final HBox aiActionRow;
    private final Button startFiveAiTestBtn;
    private final VBox mainLeaderboardRows;
    private final VBox aiLeaderboardRows;
    private final Button dailyTabBtn;
    private final Button weeklyTabBtn;
    private final Button monthlyTabBtn;

    private ComboBox<DifficultyOption> difficultyCombo;
    private ComboBox<TopicFilter> topicCombo;
    private ComboBox<Integer> countCombo;
    private Label questionCountBadge;
    private Label availabilityHintLabel;
    private int currentAvailableCount = 120;

    private Timeline heroTypewriter;
    private String activePlayerName;
    private LeaderboardPeriod currentPeriod = LeaderboardPeriod.DAILY;
    private List<Question> latestGeneratedFiveQuestions = new ArrayList<>();

    public StartView(
            SceneManager sceneManager,
            QuestionRepository questionRepository,
            LeaderboardService leaderboardService,
            AiLeaderboardStore aiLeaderboardStore,
            AiQuestionGenerator aiQuestionGenerator,
            PlayerProfileService playerProfileService,
            Difficulty initialDifficulty,
            TopicFilter initialTopicFilter,
            int initialQuestionCount,
            boolean showNamePromptOnEntry,
            String bannerMessage,
            boolean bannerIsError
    ) {
        this.sceneManager = sceneManager;
        this.questionRepository = questionRepository;
        this.leaderboardService = leaderboardService;
        this.aiLeaderboardStore = aiLeaderboardStore;
        this.aiQuestionGenerator = aiQuestionGenerator;
        this.playerProfileService = playerProfileService;
        this.gameEngine = new GameEngine(questionRepository, leaderboardService);

        this.activePlayerName = playerProfileService.hasSavedPlayerName()
                ? playerProfileService.getSavedPlayerName()
                : "";

        this.wrapperStack = new StackPane();

        this.mainArenaContent = new VBox(20);
        this.mainArenaContent.setAlignment(Pos.TOP_CENTER);
        this.mainArenaContent.setPadding(new Insets(24, 30, 42, 30));
        this.mainArenaContent.setMaxWidth(1280);

        this.centerArenaRow = new HBox(mainArenaContent);
        this.centerArenaRow.setAlignment(Pos.TOP_CENTER);
        this.mainArenaContent.minWidthProperty().bind(wrapperStack.widthProperty().subtract(60));

        this.subtitleLabel = new Label();
        this.subtitleLabel.getStyleClass().add("subtitle-text");
        this.subtitleLabel.setWrapText(true);
        this.subtitleLabel.setMaxWidth(780);

        this.bannerLabel = new Label();
        this.bannerLabel.setWrapText(true);
        this.bannerLabel.setMaxWidth(Double.MAX_VALUE);
        this.bannerLabel.setVisible(false);
        this.bannerLabel.setManaged(false);

        this.aiActionRow = new HBox(12);
        this.aiActionRow.setAlignment(Pos.CENTER_LEFT);
        this.aiActionRow.setVisible(false);
        this.aiActionRow.setManaged(false);

        this.startFiveAiTestBtn = new Button("ტესტის დაწყება (5 კითხვა)");
        this.startFiveAiTestBtn.getStyleClass().add("ai-test-btn");
        this.startFiveAiTestBtn.setOnAction(e -> {
            if (!latestGeneratedFiveQuestions.isEmpty()) {
                if (heroTypewriter != null) {
                    heroTypewriter.stop();
                }
                sceneManager.showAiQuizView(resolvePlayerName(), latestGeneratedFiveQuestions);
            }
        });

        this.mainLeaderboardRows = new VBox(8);
        this.aiLeaderboardRows = new VBox(7);

        this.dailyTabBtn = new Button(LeaderboardPeriod.DAILY.getLabel());
        this.weeklyTabBtn = new Button(LeaderboardPeriod.WEEKLY.getLabel());
        this.monthlyTabBtn = new Button(LeaderboardPeriod.MONTHLY.getLabel());

        if (bannerMessage != null && !bannerMessage.isBlank()) {
            showBanner(bannerMessage, bannerIsError);
        }

        int safeCount = QUESTION_COUNT_CHOICES.contains(initialQuestionCount) ? initialQuestionCount : 10;
        buildMainArena(initialDifficulty, initialTopicFilter, safeCount);
        syncAvailableCounts();
        refreshGreeting();
        refreshMainLeaderboard();
        refreshAiLeaderboard();

        if (showNamePromptOnEntry) {
            showNameEntryScreen();
        } else {
            wrapperStack.getChildren().setAll(centerArenaRow);
        }
    }

    public Parent getView() {
        ScrollPane scrollPane = new ScrollPane(wrapperStack);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("scroll-transparent");
        return scrollPane;
    }

    private String resolvePlayerName() {
        if (activePlayerName != null && !activePlayerName.isBlank()) {
            return activePlayerName;
        }
        return playerProfileService.hasSavedPlayerName() ? playerProfileService.getSavedPlayerName() : "მოთამაშე";
    }

    private void refreshGreeting() {
        if (heroTypewriter != null) {
            heroTypewriter.stop();
        }
        String namePart = (activePlayerName == null || activePlayerName.isBlank())
                ? "მოთამაშევ"
                : activePlayerName;
        String text = "მოგესალმებით, " + namePart + "! გამოცადე Java-ს ცოდნა, აირჩიე სირთულე და თემატიკა, გამოიყენე 50/50 და შეეჯიბრე ლიდერბორდში.";
        heroTypewriter = TypewriterEffect.play(subtitleLabel, text, 14, null);
    }

    private void showNameEntryScreen() {
        VBox gateBackdrop = new VBox();
        gateBackdrop.setAlignment(Pos.CENTER);
        gateBackdrop.setPadding(new Insets(32));
        gateBackdrop.setStyle(
                "-fx-background-color: linear-gradient(to bottom right, #3B128F 0%, #240961 55%, #120433 100%);"
        );
        gateBackdrop.minHeightProperty().bind(wrapperStack.heightProperty());

        VBox kahootCard = new VBox(14);
        kahootCard.setAlignment(Pos.CENTER);
        kahootCard.setMaxWidth(370);
        kahootCard.setPadding(new Insets(26, 24, 26, 24));
        kahootCard.setStyle(
                "-fx-background-color: #FFFFFF;" +
                "-fx-background-radius: 10px;" +
                "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.42), 28, 0.18, 0, 10);"
        );

        Label brandTag = new Label("CODEQUIZ ARENA");
        brandTag.setStyle("-fx-text-fill: #5B21B6; -fx-font-size: 11.5px; -fx-font-weight: 800;");

        Label cardTitle = new Label("შეიყვანეთ სახელი");
        cardTitle.setStyle("-fx-text-fill: #0F172A; -fx-font-size: 17px; -fx-font-weight: 800;");

        TextField nameInput = new TextField(activePlayerName != null ? activePlayerName : "");
        nameInput.setPromptText("თქვენი სახელი");
        nameInput.setAlignment(Pos.CENTER);
        nameInput.setPrefHeight(44);
        nameInput.setStyle(
                "-fx-background-color: #FFFFFF;" +
                "-fx-border-color: #CBD5E1;" +
                "-fx-border-width: 1.5px;" +
                "-fx-border-radius: 7px;" +
                "-fx-background-radius: 7px;" +
                "-fx-text-fill: #0F172A;" +
                "-fx-prompt-text-fill: #94A3B8;" +
                "-fx-font-size: 15px;" +
                "-fx-font-weight: 700;"
        );

        Label errorLbl = new Label("გთხოვთ შეიყვანოთ სახელი.");
        errorLbl.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12.5px; -fx-font-weight: 700;");
        errorLbl.setVisible(false);
        errorLbl.setManaged(false);

        Button joinBtn = new Button("შესვლა");
        joinBtn.setMaxWidth(Double.MAX_VALUE);
        joinBtn.setPrefHeight(44);
        joinBtn.setStyle(
                "-fx-background-color: #262626;" +
                "-fx-text-fill: #FFFFFF;" +
                "-fx-font-size: 15px;" +
                "-fx-font-weight: 800;" +
                "-fx-background-radius: 7px;" +
                "-fx-cursor: hand;"
        );

        Runnable submitName = () -> {
            String entered = nameInput.getText();
            if (entered == null || entered.trim().isEmpty()) {
                errorLbl.setVisible(true);
                errorLbl.setManaged(true);
                return;
            }
            try {
                String clean = entered.trim();
                playerProfileService.savePlayerName(clean);
                activePlayerName = clean;
                refreshGreeting();
                wrapperStack.getChildren().setAll(centerArenaRow);
            } catch (Exception ex) {
                errorLbl.setText(ex.getMessage());
                errorLbl.setVisible(true);
                errorLbl.setManaged(true);
            }
        };

        joinBtn.setOnAction(e -> submitName.run());
        nameInput.setOnAction(e -> submitName.run());

        kahootCard.getChildren().addAll(brandTag, cardTitle, nameInput, errorLbl, joinBtn);
        gateBackdrop.getChildren().add(kahootCard);

        kahootCard.setScaleX(0.94);
        kahootCard.setScaleY(0.94);
        wrapperStack.getChildren().setAll(gateBackdrop);

        FadeTransition fade = new FadeTransition(Duration.millis(180), gateBackdrop);
        fade.setToValue(1.0);

        ScaleTransition scale = new ScaleTransition(Duration.millis(200), kahootCard);
        scale.setToX(1.0);
        scale.setToY(1.0);

        fade.play();
        scale.play();
        nameInput.requestFocus();
    }

    private void buildMainArena(Difficulty initialDifficulty, TopicFilter initialTopicFilter, int initialQuestionCount) {
        HBox headerRow = new HBox(16);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        headerRow.getStyleClass().add("side-card");

        VBox titleBlock = new VBox(5);
        Label title = new Label("CodeQuiz Arena");
        title.getStyleClass().add("hero-title");
        titleBlock.getChildren().addAll(title, subtitleLabel);

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);

        Button changeNameBtn = new Button("სახელის შეცვლა");
        changeNameBtn.getStyleClass().add("secondary-btn");
        changeNameBtn.setOnAction(e -> showNameEntryScreen());

        Button rulesBtn = new Button("წესები და პარამეტრები");
        rulesBtn.getStyleClass().add("secondary-btn");
        rulesBtn.setOnAction(e -> {
            if (heroTypewriter != null) {
                heroTypewriter.stop();
            }
            sceneManager.showRulesAndSettingsView();
        });

        headerRow.getChildren().addAll(titleBlock, headerSpacer, changeNameBtn, rulesBtn);

        HBox mainGrid = new HBox(18);
        mainGrid.setAlignment(Pos.TOP_CENTER);

        VBox leftPanel = buildLeftTopicsAndArenaPanel();
        leftPanel.setPrefWidth(330);
        leftPanel.setMinWidth(290);

        VBox rightColumn = buildRightArenaColumn(initialDifficulty, initialTopicFilter, initialQuestionCount);
        HBox.setHgrow(rightColumn, Priority.ALWAYS);

        mainGrid.getChildren().addAll(leftPanel, rightColumn);

        mainArenaContent.getChildren().addAll(headerRow, bannerLabel, mainGrid);
    }

    private VBox buildLeftTopicsAndArenaPanel() {
        VBox panel = new VBox(16);

        VBox topicsCard = new VBox(12);
        topicsCard.getStyleClass().add("glass-card");

        Label topicsTitle = new Label("ძირითადი თემები");
        topicsTitle.getStyleClass().add("section-title");

        topicsCard.getChildren().addAll(
                topicsTitle,
                topicTile("Stream API & Lambdas", "ფილტრაცია, map/flatMap და ნაკადების დამუშავება."),
                topicTile("OOP / მემკვიდრეობა", "მემკვიდრეობა, გადაფარვა და Records."),
                topicTile("try / catch / finally", "გამონაკლისების დაჭერა და finally ბლოკის რიგი."),
                topicTile("Strings", "სტრიქონების მეთოდები, intern() და შედარება."),
                topicTile("Collections & Core Java", "List/Set/Map კოლექციები და ოპერატორები.")
        );

        VBox arenaInfoCard = new VBox(10);
        arenaInfoCard.getStyleClass().add("side-card");

        Label infoTitle = new Label("არენის ფორმატი");
        infoTitle.getStyleClass().add("card-heading");

        Label infoBody = new Label(
                "• კითხვები ბაზაში: " + gameEngine.getFullQuestionPool().size() + "\n" +
                "• დრო თითო კითხვაზე: 20 წამი\n" +
                "• დახმარება: 1x 50/50 თითო მატჩში\n" +
                "• სტრიკ-ბონუსი: 1.5x (3+ სწორი ზედიზედ)"
        );
        infoBody.getStyleClass().add("subtitle-text");
        infoBody.setWrapText(true);

        arenaInfoCard.getChildren().addAll(infoTitle, infoBody);
        panel.getChildren().addAll(topicsCard, arenaInfoCard);
        return panel;
    }

    private VBox topicTile(String name, String desc) {
        VBox box = new VBox(3);
        box.getStyleClass().add("info-tile");
        Label t = new Label(name);
        t.getStyleClass().add("violet-accent");
        Label d = new Label(desc);
        d.getStyleClass().add("subtitle-text");
        d.setWrapText(true);
        box.getChildren().addAll(t, d);
        return box;
    }

    private VBox buildRightArenaColumn(Difficulty initialDifficulty, TopicFilter initialTopicFilter, int initialQuestionCount) {
        VBox rightCol = new VBox(18);

        VBox matchCard = new VBox(16);
        matchCard.getStyleClass().add("glass-card");

        HBox cardHeader = new HBox(12);
        cardHeader.setAlignment(Pos.CENTER_LEFT);

        VBox titleGroup = new VBox(4);
        Label matchTitle = new Label("მატჩის კონფიგურაცია");
        matchTitle.getStyleClass().add("section-title");
        Label matchDesc = new Label(
                "აირჩიე სირთულე, თემატიკა და კითხვების რაოდენობა (5–20). ქულები ჯამდება რაუნდის ბოლოს."
        );
        matchDesc.getStyleClass().add("subtitle-text");
        matchDesc.setWrapText(true);
        titleGroup.getChildren().addAll(matchTitle, matchDesc);
        HBox.setHgrow(titleGroup, Priority.ALWAYS);

        questionCountBadge = new Label("ბაზაში: " + gameEngine.getFullQuestionPool().size() + " კითხვა");
        questionCountBadge.getStyleClass().add("violet-accent");
        questionCountBadge.setStyle(
                "-fx-background-color: rgba(124, 58, 237, 0.14);" +
                "-fx-border-color: rgba(167, 139, 250, 0.28);" +
                "-fx-border-radius: 8px;" +
                "-fx-background-radius: 8px;" +
                "-fx-padding: 6 11 6 11;" +
                "-fx-font-size: 12px;"
        );

        cardHeader.getChildren().addAll(titleGroup, questionCountBadge);

        difficultyCombo = new ComboBox<>();
        difficultyCombo.getItems().addAll(DifficultyOption.values());
        DifficultyOption defaultDiffOption = DifficultyOption.MIXED;
        if (initialDifficulty != null) {
            for (DifficultyOption opt : DifficultyOption.values()) {
                if (!opt.allDifficulties && opt.enumValue == initialDifficulty) {
                    defaultDiffOption = opt;
                    break;
                }
            }
        }
        difficultyCombo.setValue(defaultDiffOption);
        difficultyCombo.getStyleClass().add("cosmic-combo");
        difficultyCombo.setMaxWidth(Double.MAX_VALUE);

        topicCombo = new ComboBox<>();
        topicCombo.getItems().addAll(TopicFilter.values());
        topicCombo.setValue(initialTopicFilter != null ? initialTopicFilter : TopicFilter.ALL);
        topicCombo.getStyleClass().add("cosmic-combo");
        topicCombo.setMaxWidth(Double.MAX_VALUE);

        countCombo = new ComboBox<>();
        countCombo.getItems().addAll(QUESTION_COUNT_CHOICES);
        countCombo.setValue(initialQuestionCount);
        countCombo.getStyleClass().add("cosmic-combo");
        countCombo.setMaxWidth(Double.MAX_VALUE);

        countCombo.setCellFactory(lv -> new ListCell<>() {
            private final Text textNode = new Text();

            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    setDisable(false);
                    return;
                }
                boolean allowed = item <= currentAvailableCount;
                textNode.setText(String.valueOf(item));
                textNode.setStrikethrough(!allowed);
                textNode.setStyle(allowed ? "-fx-fill: #F8FAFC;" : "-fx-fill: #64748B;");
                setGraphic(textNode);
                setText(null);
                setDisable(!allowed);
            }
        });

        countCombo.setButtonCell(new ListCell<>() {
            private final Text textNode = new Text();

            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                boolean allowed = item <= currentAvailableCount;
                textNode.setText(String.valueOf(item));
                textNode.setStrikethrough(!allowed);
                textNode.setStyle(allowed ? "-fx-fill: #F8FAFC;" : "-fx-fill: #94A3B8;");
                setGraphic(textNode);
                setText(null);
            }
        });

        VBox diffGroup = new VBox(6, fieldLabel("სირთულის დონე"), difficultyCombo);
        HBox.setHgrow(diffGroup, Priority.ALWAYS);

        VBox topicGroup = new VBox(6, fieldLabel("თემატიკა"), topicCombo);
        HBox.setHgrow(topicGroup, Priority.ALWAYS);

        VBox countGroup = new VBox(6, fieldLabel("რაოდენობა"), countCombo);
        HBox.setHgrow(countGroup, Priority.ALWAYS);

        HBox selectorsRow = new HBox(14, diffGroup, topicGroup, countGroup);
        selectorsRow.setAlignment(Pos.CENTER_LEFT);

        difficultyCombo.valueProperty().addListener((obs, o, n) -> syncAvailableCounts());
        topicCombo.valueProperty().addListener((obs, o, n) -> syncAvailableCounts());

        Button startButton = new Button("თამაშის დაწყება");
        startButton.getStyleClass().add("primary-btn");
        startButton.setOnAction(e -> {
            syncAvailableCounts();
            if (heroTypewriter != null) {
                heroTypewriter.stop();
            }
            DifficultyOption chosenDiffOpt = difficultyCombo.getValue() != null
                    ? difficultyCombo.getValue()
                    : DifficultyOption.MIXED;
            TopicFilter chosenTopic = topicCombo.getValue() != null
                    ? topicCombo.getValue()
                    : TopicFilter.ALL;
            int chosenCount = countCombo.getValue() != null
                    ? Math.min(countCombo.getValue(), currentAvailableCount)
                    : Math.min(10, currentAvailableCount);

            if (!invokeShowQuizWithAllDifficulties(
                    resolvePlayerName(),
                    chosenDiffOpt.enumValue,
                    chosenDiffOpt.allDifficulties,
                    chosenTopic,
                    chosenCount
            )) {
                sceneManager.showQuizView(
                        resolvePlayerName(),
                        chosenDiffOpt.enumValue,
                        chosenTopic,
                        chosenCount
                );
            }
        });

        availabilityHintLabel = new Label();
        availabilityHintLabel.getStyleClass().add("muted-label");

        Region footerSpacer = new Region();
        HBox.setHgrow(footerSpacer, Priority.ALWAYS);

        Label rulesHint = new Label("20 წმ / კითხვა  •  1x 50/50  •  1.5x სტრიკი");
        rulesHint.getStyleClass().add("muted-label");

        HBox actionFooter = new HBox(12, startButton, availabilityHintLabel, footerSpacer, rulesHint);
        actionFooter.setAlignment(Pos.CENTER_LEFT);
        actionFooter.setPadding(new Insets(4, 0, 0, 0));

        matchCard.getChildren().addAll(cardHeader, selectorsRow, actionFooter);

        VBox aiCard = new VBox(12);
        aiCard.getStyleClass().add("glass-card");

        Label aiTitle = new Label("Gemini AI კითხვების გენერატორი (5 კითხვა)");
        aiTitle.getStyleClass().add("section-title");

        Label aiDesc = new Label(
                "შეიყვანე თემა და დააგენერირე 5 ახალი Java კითხვა. წარმატებით შექმნის შემდეგ გამოჩნდება ტესტის ღილაკი სწორედ ამ 5 კითხვაზე."
        );
        aiDesc.getStyleClass().add("subtitle-text");
        aiDesc.setWrapText(true);

        TextField topicField = new TextField();
        topicField.setPromptText("თემა (მაგ.: Stream API, OOP, Collections, Records)");
        topicField.getStyleClass().add("cosmic-input");
        HBox.setHgrow(topicField, Priority.ALWAYS);

        Button generateAiBtn = new Button("AI გენერაცია");
        generateAiBtn.getStyleClass().add("secondary-btn");

        generateAiBtn.setOnAction(e -> {
            DifficultyOption dOpt = difficultyCombo.getValue() != null
                    ? difficultyCombo.getValue()
                    : DifficultyOption.MEDIUM;
            triggerAiGeneration(
                    dOpt.enumValue,
                    topicField.getText(),
                    generateAiBtn,
                    startButton
            );
        });

        HBox aiInputRow = new HBox(10, topicField, generateAiBtn);
        aiInputRow.setAlignment(Pos.CENTER_LEFT);

        Label aiReadyLabel = new Label("5 ახალი კითხვა მზადაა!");
        aiReadyLabel.getStyleClass().add("emerald-accent");

        Region aiSpacer = new Region();
        HBox.setHgrow(aiSpacer, Priority.ALWAYS);

        aiActionRow.getChildren().setAll(aiReadyLabel, aiSpacer, startFiveAiTestBtn);

        aiCard.getChildren().addAll(aiTitle, aiDesc, aiInputRow, aiActionRow);

        HBox boardsRow = new HBox(16);
        boardsRow.setAlignment(Pos.TOP_CENTER);

        VBox mainBoardCard = buildMainLeaderboardCard();
        HBox.setHgrow(mainBoardCard, Priority.ALWAYS);

        VBox aiBoardCard = buildCompactAiLeaderboardCard();
        aiBoardCard.setPrefWidth(300);
        aiBoardCard.setMinWidth(275);

        boardsRow.getChildren().addAll(mainBoardCard, aiBoardCard);

        rightCol.getChildren().addAll(matchCard, aiCard, boardsRow);
        return rightCol;
    }

    private void syncAvailableCounts() {
        if (difficultyCombo == null || topicCombo == null || countCombo == null) {
            return;
        }
        DifficultyOption dOpt = difficultyCombo.getValue() != null
                ? difficultyCombo.getValue()
                : DifficultyOption.MIXED;
        TopicFilter topic = topicCombo.getValue() != null
                ? topicCombo.getValue()
                : TopicFilter.ALL;

        int totalDb = gameEngine.getFullQuestionPool().size();
        questionCountBadge.setText("ბაზაში: " + totalDb + " კითხვა");

        currentAvailableCount = gameEngine.countAvailableQuestions(
                dOpt.enumValue,
                dOpt.allDifficulties,
                topic
        );

        Integer selected = countCombo.getValue();
        if (selected == null || selected > currentAvailableCount) {
            int bestAllowed = 5;
            for (int c : QUESTION_COUNT_CHOICES) {
                if (c <= currentAvailableCount) {
                    bestAllowed = c;
                }
            }
            countCombo.setValue(Math.max(1, Math.min(currentAvailableCount, bestAllowed)));
        }

        Integer currentVal = countCombo.getValue();
        countCombo.setValue(null);
        countCombo.setValue(currentVal);

        availabilityHintLabel.setText("ხელმისაწვდომია: " + currentAvailableCount + " კითხვა");
    }

    private boolean invokeShowQuizWithAllDifficulties(
            String playerName,
            Difficulty diff,
            boolean allDiffs,
            TopicFilter topic,
            int count
    ) {
        try {
            Method showQuizMethod = sceneManager.getClass().getMethod(
                    "showQuizView",
                    String.class,
                    Difficulty.class,
                    boolean.class,
                    TopicFilter.class,
                    int.class
            );
            showQuizMethod.invoke(sceneManager, playerName, diff, allDiffs, topic, count);
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    private Label fieldLabel(String text) {
        Label lbl = new Label(text);
        lbl.getStyleClass().add("muted-label");
        return lbl;
    }

    private VBox buildMainLeaderboardCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("glass-card");

        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);

        Label title = new Label("ლიდერბორდი");
        title.getStyleClass().add("section-title");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        dailyTabBtn.setOnAction(e -> selectPeriod(LeaderboardPeriod.DAILY));
        weeklyTabBtn.setOnAction(e -> selectPeriod(LeaderboardPeriod.WEEKLY));
        monthlyTabBtn.setOnAction(e -> selectPeriod(LeaderboardPeriod.MONTHLY));
        updateTabStyles();

        HBox tabs = new HBox(6, dailyTabBtn, weeklyTabBtn, monthlyTabBtn);
        tabs.setAlignment(Pos.CENTER_RIGHT);

        topRow.getChildren().addAll(title, spacer, tabs);
        card.getChildren().addAll(topRow, mainLeaderboardRows);
        return card;
    }

    private VBox buildCompactAiLeaderboardCard() {
        VBox card = new VBox(10);
        card.getStyleClass().add("compact-ai-board");

        Label title = new Label("AI ლიდერბორდი");
        title.getStyleClass().add("card-heading");

        Label subtitle = new Label("ქულა = სწორი პასუხები 5-დან");
        subtitle.getStyleClass().add("emerald-accent");
        subtitle.setStyle("-fx-font-size: 12px;");

        card.getChildren().addAll(title, subtitle, aiLeaderboardRows);
        return card;
    }

    private void selectPeriod(LeaderboardPeriod period) {
        this.currentPeriod = period;
        updateTabStyles();
        refreshMainLeaderboard();
    }

    private void updateTabStyles() {
        Button[] all = {dailyTabBtn, weeklyTabBtn, monthlyTabBtn};
        LeaderboardPeriod[] periods = {LeaderboardPeriod.DAILY, LeaderboardPeriod.WEEKLY, LeaderboardPeriod.MONTHLY};
        for (int i = 0; i < all.length; i++) {
            all[i].getStyleClass().removeAll("tab-btn", "tab-btn-active");
            all[i].getStyleClass().add(periods[i] == currentPeriod ? "tab-btn-active" : "tab-btn");
        }
    }

    private void refreshMainLeaderboard() {
        mainLeaderboardRows.getChildren().clear();
        List<PlayerScore> raw = leaderboardService.getTopScores();

        double multiplier = switch (currentPeriod) {
            case DAILY -> 1.0;
            case WEEKLY -> 2.4;
            case MONTHLY -> 5.2;
        };

        int limit = Math.min(8, raw.size());
        for (int i = 0; i < limit; i++) {
            PlayerScore entry = raw.get(i);
            String displayName = entry.isBot()
                    ? HUMAN_BOT_NAMES.get(i % HUMAN_BOT_NAMES.size())
                    : entry.getPlayerName();

            int adjustedScore = (int) Math.round(entry.getScore() * multiplier);

            HBox row = new HBox(10);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add(!entry.isBot() ? "leader-row-player" : "leader-row");

            Label rankLbl = new Label("#" + (i + 1));
            rankLbl.setMinWidth(32);
            rankLbl.getStyleClass().add(i == 0 || !entry.isBot() ? "amber-accent" : "muted-label");

            Label nameLbl = new Label(displayName);
            nameLbl.setStyle("-fx-text-fill: #F8FAFC; -fx-font-weight: 700; -fx-font-size: 13px;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label scoreLbl = new Label(adjustedScore + " ქულა");
            scoreLbl.getStyleClass().add("violet-accent");

            row.getChildren().addAll(rankLbl, nameLbl, spacer, scoreLbl);
            mainLeaderboardRows.getChildren().add(row);
        }
    }

    private void refreshAiLeaderboard() {
        aiLeaderboardRows.getChildren().clear();
        List<AiLeaderboardStore.AiScoreEntry> list = aiLeaderboardStore.getTopEntries();
        int limit = Math.min(6, list.size());
        for (int i = 0; i < limit; i++) {
            AiLeaderboardStore.AiScoreEntry item = list.get(i);

            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add("leader-row");

            Label rankLbl = new Label("#" + (i + 1));
            rankLbl.setMinWidth(26);
            rankLbl.getStyleClass().add(i == 0 ? "amber-accent" : "muted-label");

            Label nameLbl = new Label(item.playerName());
            nameLbl.setStyle("-fx-text-fill: #F8FAFC; -fx-font-weight: 600; -fx-font-size: 12.5px;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label ptsLbl = new Label(item.correctCount() + " / " + item.totalQuestions());
            ptsLbl.getStyleClass().add("emerald-accent");

            row.getChildren().addAll(rankLbl, nameLbl, spacer, ptsLbl);
            aiLeaderboardRows.getChildren().add(row);
        }
    }

    private void triggerAiGeneration(
            Difficulty difficulty,
            String topic,
            Button generateBtn,
            Button startBtn
    ) {
        generateBtn.setDisable(true);
        startBtn.setDisable(true);
        generateBtn.setText("იგენერირება...");
        aiActionRow.setVisible(false);
        aiActionRow.setManaged(false);
        showBanner("მიმდინარეობს 5 ახალი Java კითხვის გენერირება და ვალიდაცია...", false);

        Task<List<Question>> task = aiQuestionGenerator.createGenerationTask(
                difficulty,
                topic,
                questionRepository.getExistingNormalizedCodeKeys()
        );

        task.setOnSucceeded(event -> {
            List<Question> generated = task.getValue();
            try {
                questionRepository.addQuestions(generated);
                syncAvailableCounts();
                if (!generated.isEmpty()) {
                    latestGeneratedFiveQuestions = new ArrayList<>(generated);
                    aiActionRow.setVisible(true);
                    aiActionRow.setManaged(true);
                }
                showBanner(
                        "წარმატებით შეიქმნა და დაემატა " + generated.size() + " ახალი AI კითხვა! შეგიძლია დაიწყო ტესტი სწორედ ამ 5 კითხვაზე.",
                        false
                );
            } catch (Exception ex) {
                showBanner("დაგენერირებული კითხვების შენახვა ვერ მოხერხდა: " + ex.getMessage(), true);
            } finally {
                generateBtn.setDisable(false);
                startBtn.setDisable(false);
                generateBtn.setText("AI გენერაცია");
            }
        });

        task.setOnFailed(event -> {
            Throwable err = task.getException();
            String msg = (err != null && err.getMessage() != null && !err.getMessage().isBlank())
                    ? err.getMessage()
                    : "AI კითხვების გენერირებისას მოხდა შეცდომა.";
            showBanner(msg, true);
            generateBtn.setDisable(false);
            startBtn.setDisable(false);
            generateBtn.setText("AI გენერაცია");
        });

        Thread worker = new Thread(task, "gemini-ai-generator");
        worker.setDaemon(true);
        worker.start();
    }

    private void showBanner(String message, boolean isError) {
        bannerLabel.setText(message);
        bannerLabel.getStyleClass().removeAll("banner-info", "banner-error");
        bannerLabel.getStyleClass().add(isError ? "banner-error" : "banner-info");
        bannerLabel.setVisible(true);
        bannerLabel.setManaged(true);
    }
}
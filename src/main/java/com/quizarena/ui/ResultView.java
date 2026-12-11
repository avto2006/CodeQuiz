package com.quizarena.ui;

import com.quizarena.model.MatchResult;
import com.quizarena.model.PlayerScore;
import com.quizarena.model.TopicFilter;
import com.quizarena.service.LeaderboardService;
import javafx.animation.KeyFrame;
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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

public class ResultView {
    private final SceneManager sceneManager;
    private final LeaderboardService leaderboardService;
    private final MatchResult result;
    private final TopicFilter topicFilter;

    private final StackPane centerWrapper;
    private final VBox root;
    private final VBox boardContainer;
    private final Label rankStatusLabel;

    public ResultView(
            SceneManager sceneManager,
            LeaderboardService leaderboardService,
            MatchResult result,
            TopicFilter topicFilter
    ) {
        this.sceneManager = sceneManager;
        this.leaderboardService = leaderboardService;
        this.result = result;
        this.topicFilter = topicFilter == null ? TopicFilter.ALL : topicFilter;

        this.centerWrapper = new StackPane();
        this.root = new VBox(20);
        this.root.setAlignment(Pos.TOP_CENTER);
        this.root.setPadding(new Insets(24, 32, 40, 32));
        this.root.setMaxWidth(980);

        this.boardContainer = new VBox(8);
        this.rankStatusLabel = new Label("მიმდინარეობს ქულების დაჯამება და რეიტინგში პოზიციის განსაზღვრა...");

        buildLayout();
        animateLeaderboardClimb();
    }

    public Parent getView() {
        ScrollPane scrollPane = new ScrollPane(centerWrapper);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("scroll-transparent");
        StackPane.setAlignment(root, Pos.TOP_CENTER);
        return scrollPane;
    }

    private void buildLayout() {
        Label title = new Label("შენი საბოლოო ქულა: " + result.finalScore());
        title.getStyleClass().add("hero-title");

        rankStatusLabel.getStyleClass().add("subtitle-text");
        rankStatusLabel.setAlignment(Pos.CENTER);

        VBox summaryCard = new VBox(16);
        summaryCard.getStyleClass().add("glass-card");

        HBox statsRow = new HBox(28);
        statsRow.setAlignment(Pos.CENTER_LEFT);

        statsRow.getChildren().addAll(
                createStatBlock("მოთამაშე", result.playerName()),
                createStatBlock("სწორი პასუხები", result.correctAnswers() + " / " + result.totalQuestions()),
                createStatBlock("საუკეთესო სტრიკი", String.valueOf(result.bestStreak())),
                createStatBlock("საბოლოო პოზიცია", "#" + result.leaderboardRank())
        );

        Button playAgainBtn = new Button("ითამაშე თავიდან");
        playAgainBtn.getStyleClass().add("primary-btn");
        playAgainBtn.setOnAction(e -> sceneManager.showQuizView(result.playerName(), result.difficulty(), topicFilter));

        Button homeBtn = new Button("მთავარ გვერდზე დაბრუნება");
        homeBtn.getStyleClass().add("secondary-btn");
        homeBtn.setOnAction(e -> sceneManager.showStartView());

        HBox buttonsRow = new HBox(14, playAgainBtn, homeBtn);
        buttonsRow.setAlignment(Pos.CENTER_LEFT);

        summaryCard.getChildren().addAll(statsRow, buttonsRow);

        VBox boardCard = new VBox(12);
        boardCard.getStyleClass().add("glass-card");

        Label boardTitle = new Label("ლიდერბორდის დაწინაურება (Top 15)");
        boardTitle.getStyleClass().add("section-title");

        boardCard.getChildren().addAll(boardTitle, boardContainer);

        root.getChildren().addAll(title, rankStatusLabel, summaryCard, boardCard);
        centerWrapper.getChildren().setAll(root);
    }

    private void animateLeaderboardClimb() {
        List<PlayerScore> finalScores = new ArrayList<>(leaderboardService.getTopScores());
        int targetIndex = findPlayerIndex(finalScores);
        if (targetIndex < 0) {
            renderLeaderboardRows(finalScores, -1);
            updateRankStatusText(finalScores.size());
            return;
        }

        PlayerScore playerEntry = finalScores.remove(targetIndex);
        int bottomIndex = finalScores.size();

        List<PlayerScore> stepList = new ArrayList<>(finalScores);
        stepList.add(bottomIndex, playerEntry);
        renderLeaderboardRows(stepList, bottomIndex);

        if (bottomIndex == targetIndex) {
            updateRankStatusText(targetIndex + 1);
            return;
        }

        final int[] currentPos = {bottomIndex};
        Timeline climbTimeline = new Timeline();
        KeyFrame stepFrame = new KeyFrame(Duration.millis(210), event -> {
            if (currentPos[0] > targetIndex) {
                stepList.remove(currentPos[0]);
                currentPos[0]--;
                stepList.add(currentPos[0], playerEntry);
                renderLeaderboardRows(stepList, currentPos[0]);
            }
        });
        int stepsNeeded = bottomIndex - targetIndex;
        climbTimeline.getKeyFrames().add(stepFrame);
        climbTimeline.setCycleCount(stepsNeeded);
        climbTimeline.setOnFinished(event -> {
            renderLeaderboardRows(finalScoresWithPlayer(finalScores, targetIndex, playerEntry), targetIndex);
            updateRankStatusText(targetIndex + 1);
        });
        climbTimeline.play();
    }

    private List<PlayerScore> finalScoresWithPlayer(List<PlayerScore> withoutPlayer, int idx, PlayerScore player) {
        List<PlayerScore> copy = new ArrayList<>(withoutPlayer);
        copy.add(Math.min(idx, copy.size()), player);
        return copy;
    }

    private int findPlayerIndex(List<PlayerScore> scores) {
        for (int i = scores.size() - 1; i >= 0; i--) {
            PlayerScore s = scores.get(i);
            if (!s.isBot()
                    && s.getPlayerName().equals(result.playerName())
                    && s.getScore() == result.finalScore()) {
                return i;
            }
        }
        return -1;
    }

    private void updateRankStatusText(int finalRank) {
        if (finalRank == 1) {
            rankStatusLabel.setText(result.playerName() + " — #1 ადგილი ლიდერბორდში!");
        } else {
            rankStatusLabel.setText(result.playerName() + " დაწინაურდა #" + finalRank + " ადგილზე.");
        }
    }

    private void renderLeaderboardRows(List<PlayerScore> scores, int activePlayerIdx) {
        boardContainer.getChildren().clear();
        for (int i = 0; i < scores.size(); i++) {
            PlayerScore entry = scores.get(i);
            boolean isPlayerRow = (i == activePlayerIdx);

            HBox row = new HBox(12);
            row.setAlignment(Pos.CENTER_LEFT);
            row.getStyleClass().add(isPlayerRow ? "leader-row-player" : "leader-row");

            Label rankLbl = new Label("#" + (i + 1));
            rankLbl.setMinWidth(38);
            if (i == 0 || isPlayerRow) {
                rankLbl.getStyleClass().add("amber-accent");
            } else {
                rankLbl.getStyleClass().add("muted-label");
            }

            String suffix = entry.isBot() ? " [AI ბოტი]" : (isPlayerRow ? " [შენ]" : " [მოთამაშე]");
            Label nameLbl = new Label(entry.getPlayerName() + suffix);
            nameLbl.setStyle("-fx-text-fill: #F8FAFC; -fx-font-weight: 700; -fx-font-size: 13.5px;");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            Label timeLbl = new Label(entry.getTimestamp() != null ? entry.getTimestamp() : "");
            timeLbl.getStyleClass().add("muted-label");

            Label scoreLbl = new Label(entry.getScore() + " ქულა");
            scoreLbl.getStyleClass().add("amber-accent");

            row.getChildren().addAll(rankLbl, nameLbl, spacer, timeLbl, scoreLbl);
            boardContainer.getChildren().add(row);
        }
    }

    private VBox createStatBlock(String caption, String value) {
        VBox box = new VBox(4);
        Label capLbl = new Label(caption);
        capLbl.getStyleClass().add("muted-label");
        Label valLbl = new Label(value);
        valLbl.getStyleClass().add("stat-value");
        box.getChildren().addAll(capLbl, valLbl);
        return box;
    }
}
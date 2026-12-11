package com.quizarena.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class RulesAndSettingsView {
    private final SceneManager sceneManager;
    private final VBox root;

    public RulesAndSettingsView(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
        this.root = new VBox(20);
        this.root.setAlignment(Pos.TOP_CENTER);
        this.root.setPadding(new Insets(24, 32, 40, 32));
        this.root.setMaxWidth(1080);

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

    private void buildLayout() {
        HBox topBar = new HBox(12);
        topBar.setAlignment(Pos.CENTER_LEFT);
        Button backBtn = new Button("← მთავარი გვერდი");
        backBtn.getStyleClass().add("secondary-btn");
        backBtn.setOnAction(e -> sceneManager.showStartView());
        topBar.getChildren().add(backBtn);

        VBox headerBox = new VBox(6);
        headerBox.setAlignment(Pos.CENTER);
        Label title = new Label("წესები და პარამეტრები");
        title.getStyleClass().add("hero-title");
        Label subtitle = new Label(
                "ქულების დათვლის სისტემა, რაუნდის წესები, 50/50 დახმარების პირობები და ინტერფეისის პარამეტრები."
        );
        subtitle.getStyleClass().add("subtitle-text");
        subtitle.setWrapText(true);
        subtitle.setMaxWidth(760);
        subtitle.setAlignment(Pos.CENTER);
        headerBox.getChildren().addAll(title, subtitle);

        HBox columns = new HBox(18);
        columns.setAlignment(Pos.TOP_CENTER);

        VBox leftCol = new VBox(16, buildScoringRulesCard(), buildMatchFlowRulesCard());
        HBox.setHgrow(leftCol, Priority.ALWAYS);

        VBox rightCol = new VBox(16, buildSettingsCard(), buildFaqAndFeedbackCard());
        HBox.setHgrow(rightCol, Priority.ALWAYS);

        columns.getChildren().addAll(leftCol, rightCol);

        root.getChildren().addAll(topBar, headerBox, columns);
    }

    private VBox buildScoringRulesCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("glass-card");

        Label heading = new Label("ქულების დათვლის წესები");
        heading.getStyleClass().add("section-title");

        VBox t1 = infoTile(
                "საბაზო ქულები სირთულის მიხედვით",
                "• მარტივი (EASY): 150 ქულა\n• საშუალო (MEDIUM): 200 ქულა\n• რთული (HARD): 250 ქულა"
        );
        VBox t2 = infoTile(
                "სისწრაფის ბონუსი",
                "თითოეული დარჩენილი წამი ამატებს +4 ქულას (მაქსიმუმ +80 ქულა თითო კითხვაზე)."
        );
        VBox t3 = infoTile(
                "სტრიკ-მამრავლი (1.5x)",
                "3 ან მეტი ზედიზედ სწორი პასუხისას კითხვის ქულა მრავლდება 1.5-ზე. არასწორი პასუხისას სტრიკი ნულდება."
        );
        VBox t4 = infoTile(
                "ქულების დაფარვა და რეიტინგი",
                "მატჩის მიმდინარეობისას ქულები დაფარულია და ჯამდება მხოლოდ მე-10 კითხვის დასრულების შემდეგ, რის შემდეგაც შედეგი ჩნდება ლიდერბორდში."
        );

        card.getChildren().addAll(heading, t1, t2, t3, t4);
        return card;
    }

    private VBox buildMatchFlowRulesCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("glass-card");

        Label heading = new Label("რაუნდის მსვლელობა და 50/50 დახმარება");
        heading.getStyleClass().add("section-title");

        VBox t1 = infoTile(
                "20-წამიანი ტაიმერი",
                "თითოეულ კითხვაზე გაქვთ 20 წამი. დროის ამოწურვისას პასუხი ფიქსირდება როგორც უპასუხო და 0 ქულა."
        );
        VBox t2 = infoTile(
                "50/50 დახმარება (1 მატჩში)",
                "შეგიძლიათ გამოიყენოთ მხოლოდ ერთხელ თითო მატჩში აქტიური კითხვისას — სისტემა გათიშავს 2 არასწორ ვარიანტს, ხოლო სწორ პასუხს ხელუხლებელს ტოვებს."
        );
        VBox t3 = infoTile(
                "განმარტება და ავტომატური გადასვლა",
                "პასუხის არჩევის შემდეგ იხსნება ახსნა typewriter ეფექტით, რის შემდეგაც სისტემა ავტომატურად გადადის შემდეგ კითხვაზე (ან შეგიძლიათ გადახვიდეთ დაუყოვნებლივ)."
        );

        card.getChildren().addAll(heading, t1, t2, t3);
        return card;
    }

    private VBox buildSettingsCard() {
        VBox card = new VBox(14);
        card.getStyleClass().add("glass-card");

        Label heading = new Label("აპლიკაციის პარამეტრები");
        heading.getStyleClass().add("section-title");

        Label themeLbl = new Label("ვიზუალური თემა");
        themeLbl.getStyleClass().add("muted-label");
        ComboBox<String> themeCombo = new ComboBox<>();
        themeCombo.getItems().addAll("Cosmic Dark (აქტიური)", "Deep Void Matte");
        themeCombo.setValue("Cosmic Dark (აქტიური)");
        themeCombo.getStyleClass().add("cosmic-combo");
        themeCombo.setMaxWidth(Double.MAX_VALUE);

        Label langLbl = new Label("ინტერფეისის ენა");
        langLbl.getStyleClass().add("muted-label");
        ComboBox<String> langCombo = new ComboBox<>();
        langCombo.getItems().addAll("ქართული");
        langCombo.setValue("ქართული");
        langCombo.getStyleClass().add("cosmic-combo");
        langCombo.setMaxWidth(Double.MAX_VALUE);

        CheckBox typewriterToggle = new CheckBox("ტექსტის თანმიმდევრული გამოჩენის ანიმაცია (Typewriter)");
        typewriterToggle.setSelected(true);
        typewriterToggle.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 13px;");

        CheckBox autoAdvanceToggle = new CheckBox("ავტომატური გადასვლა განმარტების შემდეგ");
        autoAdvanceToggle.setSelected(true);
        autoAdvanceToggle.setStyle("-fx-text-fill: #E2E8F0; -fx-font-size: 13px;");

        Label statusMsg = new Label();
        statusMsg.getStyleClass().add("emerald-accent");
        statusMsg.setVisible(false);
        statusMsg.setManaged(false);

        Button saveSettingsBtn = new Button("პარამეტრების შენახვა");
        saveSettingsBtn.getStyleClass().add("secondary-btn");
        saveSettingsBtn.setOnAction(e -> {
            statusMsg.setText("პარამეტრები განახლდა მიმდინარე სესიისთვის.");
            statusMsg.setVisible(true);
            statusMsg.setManaged(true);
        });

        card.getChildren().addAll(
                heading,
                themeLbl, themeCombo,
                langLbl, langCombo,
                typewriterToggle,
                autoAdvanceToggle,
                saveSettingsBtn,
                statusMsg
        );
        return card;
    }

    private VBox buildFaqAndFeedbackCard() {
        VBox card = new VBox(12);
        card.getStyleClass().add("glass-card");

        Label heading = new Label("ხშირად დასმული კითხვები და უკუკავშირი");
        heading.getStyleClass().add("section-title");

        VBox faq = infoTile(
                "სად ინახება ჩემი სახელი, კითხვები და ლიდერბორდი?",
                "ყველა მონაცემი ინახება ლოკალურად `data/` დირექტორიაში (`player_profile.json`, `questions.json`, `leaderboard.json`)."
        );

        TextArea noteArea = new TextArea();
        noteArea.setPromptText("შენიშვნა ან კომენტარი კითხვებისა და სისტემის შესახებ...");
        noteArea.setPrefRowCount(3);
        noteArea.getStyleClass().add("cosmic-input");

        Label sentLbl = new Label("შენიშვნა ჩაინიშნა.");
        sentLbl.getStyleClass().add("emerald-accent");
        sentLbl.setVisible(false);
        sentLbl.setManaged(false);

        Button sendBtn = new Button("შენიშვნის დაფიქსირება");
        sendBtn.getStyleClass().add("secondary-btn");
        sendBtn.setOnAction(e -> {
            if (!noteArea.getText().trim().isEmpty()) {
                noteArea.clear();
                sentLbl.setVisible(true);
                sentLbl.setManaged(true);
            }
        });

        card.getChildren().addAll(heading, faq, noteArea, sendBtn, sentLbl);
        return card;
    }

    private VBox infoTile(String title, String body) {
        VBox box = new VBox(4);
        box.getStyleClass().add("info-tile");
        Label t = new Label(title);
        t.getStyleClass().add("card-heading");
        Label b = new Label(body);
        b.getStyleClass().add("subtitle-text");
        b.setWrapText(true);
        box.getChildren().addAll(t, b);
        return box;
    }
}
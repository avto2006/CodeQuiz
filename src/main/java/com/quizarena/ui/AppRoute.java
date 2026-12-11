package com.quizarena.ui;

public enum AppRoute {
    LANDING("მთავარი"),
    PLAY("თამაში"),
    TOPICS("თემები"),
    AI_STUDIO("AI გენერატორი"),
    LEADERBOARD("ლიდერბორდი"),
    PROFILE("პროფილი"),
    RESULTS("შედეგები"),
    DUEL_ARENA("დუელის ოთახი"),
    CODE_LAB("კოდის ლაბი"),
    SETTINGS_HELP("წესები და პარამეტრები");

    private final String label;

    AppRoute(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
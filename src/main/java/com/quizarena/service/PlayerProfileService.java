package com.quizarena.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.quizarena.exception.QuizDataException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class PlayerProfileService {
    public static final Path DATA_DIR = Paths.get("data");
    public static final Path PROFILE_FILE = DATA_DIR.resolve("player_profile.json");

    private static final class ProfileData {
        String playerName;
        String updatedAt;
    }

    private final Gson gson;
    private String savedPlayerName;

    public PlayerProfileService() throws QuizDataException {
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        load();
    }

    private void load() throws QuizDataException {
        try {
            Files.createDirectories(DATA_DIR);
            if (Files.exists(PROFILE_FILE) && Files.size(PROFILE_FILE) > 0) {
                String json = Files.readString(PROFILE_FILE, StandardCharsets.UTF_8);
                ProfileData data = gson.fromJson(json, ProfileData.class);
                if (data != null && data.playerName != null && !data.playerName.isBlank()) {
                    this.savedPlayerName = data.playerName.trim();
                }
            }
        } catch (IOException e) {
            throw new QuizDataException("მოთამაშის პროფილის (`data/player_profile.json`) წაკითხვა ვერ მოხერხდა.", e);
        }
    }

    public String getSavedPlayerName() {
        return savedPlayerName;
    }

    public boolean hasSavedPlayerName() {
        return savedPlayerName != null && !savedPlayerName.isBlank();
    }

    public void savePlayerName(String playerName) throws QuizDataException {
        String cleaned = (playerName == null || playerName.isBlank()) ? "მოთამაშე" : playerName.trim();
        this.savedPlayerName = cleaned;

        ProfileData data = new ProfileData();
        data.playerName = cleaned;
        data.updatedAt = com.quizarena.model.PlayerScore.nowFormatted();

        try {
            Files.createDirectories(DATA_DIR);
            Files.writeString(PROFILE_FILE, gson.toJson(data), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new QuizDataException("მოთამაშის სახელის შენახვა ვერ მოხერხდა.", e);
        }
    }
}
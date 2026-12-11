package com.quizarena.ui;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.control.Labeled;
import javafx.util.Duration;

import java.util.Objects;

public final class TypewriterEffect {
    private TypewriterEffect() {
    }

    public static Timeline play(Labeled target, String fullText, double millisPerChar, Runnable onFinished) {
        Objects.requireNonNull(target, "Labeled target is required");
        String text = fullText != null ? fullText : "";
        target.setText("");

        if (text.isEmpty()) {
            if (onFinished != null) {
                onFinished.run();
            }
            return null;
        }

        double clampedMillis = Math.max(8.0, Math.min(45.0, millisPerChar));
        final int[] index = {0};

        Timeline timeline = new Timeline();
        KeyFrame frame = new KeyFrame(Duration.millis(clampedMillis), event -> {
            if (index[0] < text.length()) {
                index[0]++;
                target.setText(text.substring(0, index[0]));
            }
        });
        timeline.getKeyFrames().add(frame);
        timeline.setCycleCount(text.length());
        timeline.setOnFinished(event -> {
            target.setText(text);
            if (onFinished != null) {
                onFinished.run();
            }
        });
        timeline.play();
        return timeline;
    }
}
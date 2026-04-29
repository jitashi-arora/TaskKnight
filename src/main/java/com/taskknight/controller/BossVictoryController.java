package com.taskknight.controller;

import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * BossVictoryController — the big win screen shown after
 * defeating an epic quest boss.
 *
 * Static fields are set by BossBattleController before navigation.
 */
public class BossVictoryController implements Initializable {

    @FXML private Label titleLabel;
    @FXML private Label questNameLabel;
    @FXML private Label subtaskCountLabel;
    @FXML private Label xpRewardLabel;
    @FXML private Label goldRewardLabel;
    @FXML private Label levelUpLabel;
    @FXML private Label messageLabel;
    @FXML private VBox  rewardBox;
    @FXML private HBox  levelUpBanner;

    // ── Static data passed from BossBattleController ──────────
    public static String  questTitle   = "Epic Quest";
    public static int     xpGained     = 0;
    public static int     goldGained   = 0;
    public static boolean leveledUp    = false;
    public static int     newLevel     = 1;
    public static int     subtaskCount = 0;
    public static String  returnScreen = "/fxml/QuestLog.fxml";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Populate labels
        questNameLabel.setText("\"" + questTitle + "\"");
        subtaskCountLabel.setText(
                subtaskCount + " objective" +
                        (subtaskCount == 1 ? "" : "s") + " completed");
        xpRewardLabel.setText("+" + xpGained + " XP");
        goldRewardLabel.setText("+" + goldGained + " Gold");

        if (leveledUp) {
            levelUpBanner.setVisible(true);
            levelUpBanner.setManaged(true);
            levelUpLabel.setText("LEVEL UP!  You reached Level " + newLevel + "!");
        } else {
            levelUpBanner.setVisible(false);
            levelUpBanner.setManaged(false);
        }

        messageLabel.setText(getVictoryMessage());

        // Staggered entrance animations
        playEntranceAnimations();
    }

    private void playEntranceAnimations() {
        // Title bounces in
        ScaleTransition titleScale = new ScaleTransition(
                Duration.millis(600), titleLabel);
        titleScale.setFromX(0.2);
        titleScale.setFromY(0.2);
        titleScale.setToX(1.0);
        titleScale.setToY(1.0);
        titleScale.setInterpolator(Interpolator.SPLINE(0.175, 0.885, 0.32, 1.275));

        // Reward box fades up
        rewardBox.setOpacity(0);
        rewardBox.setTranslateY(30);
        FadeTransition rewardFade = new FadeTransition(
                Duration.millis(500), rewardBox);
        rewardFade.setFromValue(0);
        rewardFade.setToValue(1.0);
        TranslateTransition rewardSlide = new TranslateTransition(
                Duration.millis(500), rewardBox);
        rewardSlide.setFromY(30);
        rewardSlide.setToY(0);
        ParallelTransition rewardAnim = new ParallelTransition(
                rewardFade, rewardSlide);

        // XP label counts up
        animateCountUp(xpRewardLabel, xpGained, " XP", "+");
        animateCountUp(goldRewardLabel, goldGained, " Gold", "+");

        // Level-up banner pulses if applicable
        if (leveledUp && levelUpBanner != null) {
            ScaleTransition pulse = new ScaleTransition(
                    Duration.millis(400), levelUpBanner);
            pulse.setFromX(0.8);
            pulse.setFromY(0.8);
            pulse.setToX(1.0);
            pulse.setToY(1.0);
            pulse.setDelay(Duration.millis(800));
            pulse.play();
        }

        // Play sequence
        SequentialTransition seq = new SequentialTransition(
                titleScale,
                new PauseTransition(Duration.millis(100)),
                rewardAnim
        );
        seq.play();
    }

    /**
     * Animates a label counting up from 0 to finalValue.
     */
    private void animateCountUp(Label label, int finalValue,
                                String suffix, String prefix) {
        label.setText(prefix + "0" + suffix);
        Timeline timeline = new Timeline();
        int steps = 20;
        for (int i = 1; i <= steps; i++) {
            final int val = (int)((finalValue * i) / (double) steps);
            KeyFrame kf = new KeyFrame(
                    Duration.millis(300 + (i * 30L)),
                    e -> label.setText(prefix + val + suffix));
            timeline.getKeyFrames().add(kf);
        }
        timeline.setDelay(Duration.millis(400));
        timeline.play();
    }

    private String getVictoryMessage() {
        if (leveledUp) {
            return "Incredible! You levelled up defeating this boss!";
        }
        return switch (subtaskCount) {
            case 1  -> "A swift and decisive victory!";
            case 2, 3 -> "The boss stood no chance against your focus!";
            case 4, 5 -> "Five trials overcome. A true champion!";
            default -> subtaskCount >= 6
                    ? "An epic multi-stage victory! Legends will remember this."
                    : "Boss defeated! Your legend grows stronger.";
        };
    }

    @FXML
    private void handleContinue() {
        load(returnScreen);
    }

    @FXML
    private void handleDashboard() {
        load("/fxml/Dashboard.fxml");
    }

    private void load(String path) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(path));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage)
                    titleLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
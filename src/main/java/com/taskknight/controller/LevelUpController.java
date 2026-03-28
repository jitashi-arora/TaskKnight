package com.taskknight.controller;

import com.taskknight.dao.CharacterDAO;
import com.taskknight.model.CharacterStats;
import com.taskknight.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * LevelUpController — displays the level up celebration screen.
 *
 * The previous screen sets the static fields before loading
 * this screen so it knows which level was reached.
 */
public class LevelUpController implements Initializable {

    @FXML private Label levelLabel;
    @FXML private Label hpBonusLabel;
    @FXML private Label statBonusLabel;
    @FXML private Label messageLabel;

    // ── Static data passed from QuestLogController ────────────
    public static int   reachedLevel = 1;
    public static String returnScreen =
            "/fxml/QuestLog.fxml";

    private final CharacterDAO characterDAO =
            new CharacterDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        levelLabel.setText(
                "You reached Level " + reachedLevel + "!");

        // Grant bonus stats on level up
        CharacterStats stats =
                SessionManager.getInstance().getCurrentCharacter();
        if (stats != null) {
            // +2 to all stats per level up
            stats.setStrength(stats.getStrength() + 2);
            stats.setIntelligence(
                    stats.getIntelligence() + 2);
            stats.setSpirit(stats.getSpirit() + 2);
            // +10 max HP per level
            stats.setMaxHp(stats.getMaxHp() + 10);
            stats.setHp(stats.getMaxHp());
            characterDAO.update(stats);
        }

        hpBonusLabel.setText("+" + 10 + " Max HP");
        statBonusLabel.setText("+2 All Stats");
        messageLabel.setText(getLevelMessage(reachedLevel));
    }

    @FXML
    private void handleContinue() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(returnScreen));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage)
                    levelLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private String getLevelMessage(int level) {
        return switch (level) {
            case 2  -> "The journey begins. Keep pushing!";
            case 3  -> "Three levels deep. You're unstoppable!";
            case 4  -> "Level 4! Your legend spreads across the land.";
            case 5  -> "Halfway to a true warrior. Impressive!";
            case 10 -> "Level 10! You are a seasoned adventurer.";
            case 20 -> "Level 20! A true champion of TaskKnight!";
            default -> level >= 10
                    ? "Level " + level + "! Few warriors reach this height."
                    : "Your legend grows stronger every day!";
        };
    }
}
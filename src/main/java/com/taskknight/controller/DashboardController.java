package com.taskknight.controller;

import com.taskknight.dao.QuestDAO;
import com.taskknight.model.CharacterStats;
import com.taskknight.model.Quest;
import com.taskknight.model.User;
import com.taskknight.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * DashboardController — drives the main RPG dashboard.
 *
 * On load:
 *   1. Reads current user + character from SessionManager
 *   2. Populates avatar, stats, HP/XP bars
 *   3. Loads active quests and renders quest cards
 */
public class DashboardController implements Initializable {

    // ── Avatar + Stats ────────────────────────────────────────
    @FXML private Label       avatarLabel;
    @FXML private Label       characterNameLabel;
    @FXML private Label       levelBadgeLabel;
    @FXML private ProgressBar hpBar;
    @FXML private Label       hpValueLabel;
    @FXML private ProgressBar xpBar;
    @FXML private Label       xpValueLabel;
    @FXML private Label       strengthLabel;
    @FXML private Label       intelligenceLabel;
    @FXML private Label       spiritLabel;

    // ── Top bar ───────────────────────────────────────────────
    @FXML private Label goldLabel;
    @FXML private Label usernameLabel;

    // ── Quest list ────────────────────────────────────────────
    @FXML private VBox  questListContainer;
    @FXML private Label questCountLabel;
    @FXML private Label emptyQuestLabel;

    private final QuestDAO questDAO = new QuestDAO();

    // ─────────────────────────────────────────────────────────
    //  INITIALIZE — called automatically when FXML loads
    // ─────────────────────────────────────────────────────────

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadPlayerData();
        loadQuests();
    }

    // ─────────────────────────────────────────────────────────
    //  LOAD PLAYER DATA
    // ─────────────────────────────────────────────────────────

    private void loadPlayerData() {

        User user = SessionManager.getInstance().getCurrentUser();
        CharacterStats stats =
                SessionManager.getInstance().getCurrentCharacter();

        if (user == null || stats == null) return;

        // ── Top bar ───────────────────────────────────────────
        usernameLabel.setText(user.getUsername());
        goldLabel.setText(String.valueOf(stats.getGold()));

        // ── Character name + level ────────────────────────────
        characterNameLabel.setText(user.getUsername());
        levelBadgeLabel.setText("Level " + stats.getLevel());

        // ── Avatar emoji based on state ───────────────────────
        avatarLabel.setText(getAvatarEmoji(stats));

        // ── HP bar ────────────────────────────────────────────
        double hpPercent = stats.getHpPercent();
        hpBar.setProgress(hpPercent);
        hpValueLabel.setText(stats.getHp() + " / " + stats.getMaxHp());

        // Change HP bar colour based on health
        if (hpPercent <= 0.30) {
            hpBar.getStyleClass().removeAll("progress-bar-hp");
            hpBar.getStyleClass().add("progress-bar-hp-low");
        } else {
            hpBar.getStyleClass().removeAll("progress-bar-hp-low");
            hpBar.getStyleClass().add("progress-bar-hp");
        }

        // ── XP bar ────────────────────────────────────────────
        xpBar.setProgress(stats.getXpPercent());
        xpValueLabel.setText(
                stats.getCurrentXP() + " / " + stats.getXpToNext());

        // ── Stat tiles ────────────────────────────────────────
        strengthLabel.setText(String.valueOf(stats.getStrength()));
        intelligenceLabel.setText(
                String.valueOf(stats.getIntelligence()));
        spiritLabel.setText(String.valueOf(stats.getSpirit()));
    }

    // ─────────────────────────────────────────────────────────
    //  LOAD QUESTS
    // ─────────────────────────────────────────────────────────

    private void loadQuests() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        List<Quest> quests =
                questDAO.findActiveByUserId(user.getId());

        // Clear existing cards
        questListContainer.getChildren().clear();

        if (quests.isEmpty()) {
            questListContainer.getChildren().add(emptyQuestLabel);
            questCountLabel.setText("No active quests");
            return;
        }

        questCountLabel.setText(
                quests.size() + " quest" +
                        (quests.size() == 1 ? "" : "s") + " awaiting");

        // Build a card for each quest
        for (Quest quest : quests) {
            VBox card = buildQuestCard(quest);
            questListContainer.getChildren().add(card);
        }
    }

    // ─────────────────────────────────────────────────────────
    //  BUILD QUEST CARD
    // ─────────────────────────────────────────────────────────

    private VBox buildQuestCard(Quest quest) {
        VBox card = new VBox(6);
        card.getStyleClass().add("quest-card");

        // ── Row 1: Title + type badge ─────────────────────────
        HBox titleRow = new HBox(10);
        titleRow.setAlignment(
                javafx.geometry.Pos.CENTER_LEFT);

        Label title = new Label(quest.getTitle());
        title.getStyleClass().add("quest-title");

        Label badge = new Label(quest.getType().name());
        badge.getStyleClass().add(getBadgeStyle(quest));

        titleRow.getChildren().addAll(title, badge);

        // ── Row 2: Category + rewards ─────────────────────────
        HBox metaRow = new HBox(12);
        metaRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label category = new Label(
                getCategoryEmoji(quest) + " " +
                        quest.getCategory().name());
        category.getStyleClass().add("quest-meta");

        javafx.scene.layout.Pane spacer =
                new javafx.scene.layout.Pane();
        HBox.setHgrow(spacer,
                javafx.scene.layout.Priority.ALWAYS);

        Label xpReward = new Label(
                "✨ +" + quest.getEffectiveXP() + " XP");
        xpReward.getStyleClass().add("quest-xp");

        Label goldReward = new Label(
                "🪙 +" + quest.getEffectiveGold());
        goldReward.getStyleClass().add("quest-gold");

        metaRow.getChildren().addAll(
                category, spacer, xpReward, goldReward);

        // ── Row 3: Deadline (if set) ──────────────────────────
        card.getChildren().addAll(titleRow, metaRow);

        if (quest.getDeadline() != null) {
            Label deadline = new Label(
                    "⏰ Due: " + quest.getDeadline()
                            .toLocalDate().toString());
            deadline.getStyleClass().add("quest-meta");
            if (quest.isOverdue()) {
                deadline.setStyle("-fx-text-fill: #E05555;");
            }
            card.getChildren().add(deadline);
        }

        return card;
    }

    // ─────────────────────────────────────────────────────────
    //  NAVIGATION HANDLERS
    // ─────────────────────────────────────────────────────────

    @FXML private void showDashboard() { /* already here */ }



    @FXML
    private void showTavern() {
        loadScreen("/fxml/Tavern.fxml");
    }

    @FXML
    private void showTimer() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/fxml/TimerOverlay.fxml"));
            Scene timerScene = new Scene(loader.load());

            Stage timerStage = new Stage();
            timerStage.setTitle("Focus Timer");
            timerStage.setScene(timerScene);
            timerStage.setAlwaysOnTop(true);
            timerStage.setResizable(false);

            // Position top-right corner
            timerStage.setX(
                    javafx.stage.Screen.getPrimary()
                            .getVisualBounds().getMaxX() - 340);
            timerStage.setY(60);

            timerStage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void showAddQuest() {
        loadScreen("/fxml/AddQuest.fxml");
    }

    @FXML
    private void showQuestLog() {
        loadScreen("/fxml/QuestLog.fxml");
    }

    @FXML
    private void handleLogout() {
        SessionManager.getInstance().logout();
        loadScreen("/fxml/Login.fxml");
    }

    // ─────────────────────────────────────────────────────────
    //  HELPERS
    // ─────────────────────────────────────────────────────────

    private String getAvatarEmoji(CharacterStats stats) {
        return switch (stats.getAvatarState()) {
            case HEALTHY  -> "⚔";
            case TIRED    -> "~";
            case CRITICAL -> "!";
        };
    }

    private String getBadgeStyle(Quest quest) {
        return switch (quest.getType()) {
            case DAILY    -> "badge-daily";
            case EPIC     -> "badge-epic";
            case STANDARD -> "badge-standard";
        };
    }

    private String getCategoryEmoji(Quest quest) {
        return switch (quest.getCategory()) {
            case FITNESS   -> "⚔️";
            case STUDY     -> "📚";
            case SELF_CARE -> "🧘";
            case OTHER     -> "📌";
        };
    }

    private void showComingSoon(String feature) {
        System.out.println("[Nav] " + feature
                + " coming in a future phase.");
    }

    private void loadScreen(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxmlPath));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage)
                    goldLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            System.err.println("[Dashboard] Failed to load: "
                    + fxmlPath);
            e.printStackTrace();
        }
    }
}
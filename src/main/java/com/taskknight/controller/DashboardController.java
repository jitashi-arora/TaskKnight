package com.taskknight.controller;

import com.taskknight.dao.QuestDAO;
import com.taskknight.dao.AchievementDAO;
import com.taskknight.dao.UserDAO;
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
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.StackPane; // Added missing import
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.ResourceBundle;

/**
 * DashboardController — drives the main RPG dashboard.
 */
public class DashboardController implements Initializable {

    // ── Achievement / Badge UI ────────────────────────────────
    @FXML private FlowPane achievementPane;
    private final AchievementDAO achievementDAO = new AchievementDAO();

    // ── Avatar + Stats ────────────────────────────────────────
    @FXML private Label       avatarLabel;
    @FXML private StackPane   avatarContainer; // Added from FXML
    @FXML private ImageView   avatarImage;     // Added from FXML
    @FXML private Label       characterNameLabel;
    @FXML private Label       levelBadgeLabel;
    @FXML private ProgressBar hpBar;
    @FXML private Label       hpValueLabel;
    @FXML private ProgressBar xpBar;
    @FXML private Label       xpValueLabel;
    @FXML private Label       strengthLabel;
    @FXML private Label       intelligenceLabel;
    @FXML private Label       spiritLabel;
    @FXML private Label       streakLabel;

    // ── Top bar ───────────────────────────────────────────────
    @FXML private Label goldLabel;
    @FXML private Label usernameLabel;

    // ── Quest list ────────────────────────────────────────────
    @FXML private VBox  questListContainer;
    @FXML private Label questCountLabel;
    @FXML private Label emptyQuestLabel;

    private final UserDAO userDAO = new UserDAO();
    private final QuestDAO questDAO = new QuestDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadPlayerData();
        loadQuests();
        loadAchievements();
    }

    // ─────────────────────────────────────────────────────────
    //  LOAD PLAYER DATA
    // ─────────────────────────────────────────────────────────

    private void loadPlayerData() {
        User user = SessionManager.getInstance().getCurrentUser();
        CharacterStats stats = SessionManager.getInstance().getCurrentCharacter();

        if (user == null || stats == null) return;

        // 1. Avatar Logic
        if (user.getAvatarPath() != null && !user.getAvatarPath().isEmpty()) {
            File file = new File(user.getAvatarPath());
            if (file.exists()) {
                avatarImage.setImage(new Image(file.toURI().toString()));
                avatarLabel.setVisible(false);
                avatarImage.setVisible(true);
            }
        } else {
            avatarLabel.setText(getAvatarEmoji(stats));
            avatarLabel.setVisible(true);
            avatarImage.setVisible(false);
        }

        // 2. Update Text Labels
        streakLabel.setText(String.valueOf(user.getCurrentStreak()));
        usernameLabel.setText(user.getUsername());
        goldLabel.setText(String.valueOf(stats.getGold()));
        characterNameLabel.setText(user.getUsername());
        levelBadgeLabel.setText("Level " + stats.getLevel());

        // 3. HP Bar
        double hpPercent = stats.getHpPercent();
        hpBar.setProgress(hpPercent);
        hpValueLabel.setText(stats.getHp() + " / " + stats.getMaxHp());

        if (hpPercent <= 0.30) {
            hpBar.getStyleClass().removeAll("progress-bar-hp");
            hpBar.getStyleClass().add("progress-bar-hp-low");
        } else {
            hpBar.getStyleClass().removeAll("progress-bar-hp-low");
            hpBar.getStyleClass().add("progress-bar-hp");
        }

        // 4. XP Bar
        xpBar.setProgress(stats.getXpPercent());
        xpValueLabel.setText(stats.getCurrentXP() + " / " + stats.getXpToNext());

        // 5. Stats
        strengthLabel.setText(String.valueOf(stats.getStrength()));
        intelligenceLabel.setText(String.valueOf(stats.getIntelligence()));
        spiritLabel.setText(String.valueOf(stats.getSpirit()));
    }

    // ─────────────────────────────────────────────────────────
    //  LOAD ACHIEVEMENTS
    // ─────────────────────────────────────────────────────────

    private void loadAchievements() {
        if (SessionManager.getInstance().getCurrentUser() == null) return;

        int userId = SessionManager.getInstance().getCurrentUser().getId();
        var earned = achievementDAO.findByUserId(userId);

        achievementPane.getChildren().clear();

        for (var a : earned) {
            Label badge = new Label(getBadgeEmoji(a.getAchievementKey()));
            badge.getStyleClass().add("achievement-badge");
            Tooltip.install(badge, new Tooltip(a.getAchievementKey().replace("_", " ")));
            achievementPane.getChildren().add(badge);
        }
    }

    private String getBadgeEmoji(String key) {
        return switch (key) {
            case "FIRST_QUEST" -> "🥉";
            case "LEVEL_5"     -> "🥈";
            case "GOLD_100"    -> "💰";
            case "STR_15"      -> "🏋️";
            default            -> "⭐";
        };
    }

    // ─────────────────────────────────────────────────────────
    //  LOAD & BUILD QUESTS
    // ─────────────────────────────────────────────────────────

    private void loadQuests() {
        User user = SessionManager.getInstance().getCurrentUser();
        if (user == null) return;

        List<Quest> quests = questDAO.findActiveByUserId(user.getId());
        questListContainer.getChildren().clear();

        if (quests.isEmpty()) {
            questListContainer.getChildren().add(emptyQuestLabel);
            questCountLabel.setText("No active quests");
            return;
        }

        questCountLabel.setText(quests.size() + " quest" + (quests.size() == 1 ? "" : "s") + " awaiting");

        for (Quest quest : quests) {
            VBox card = buildQuestCard(quest);
            questListContainer.getChildren().add(card);
        }
    }

    private VBox buildQuestCard(Quest quest) {
        VBox card = new VBox(6);
        card.getStyleClass().add("quest-card");

        HBox titleRow = new HBox(10);
        titleRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label title = new Label(quest.getTitle());
        title.getStyleClass().add("quest-title");

        Label badge = new Label(quest.getType().name());
        badge.getStyleClass().add(getBadgeStyle(quest));

        titleRow.getChildren().addAll(title, badge);

        HBox metaRow = new HBox(12);
        metaRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        Label category = new Label(getCategoryEmoji(quest) + " " + quest.getCategory().name());
        category.getStyleClass().add("quest-meta");

        javafx.scene.layout.Pane spacer = new javafx.scene.layout.Pane();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        Label xpReward = new Label("✨ +" + quest.getEffectiveXP() + " XP");
        xpReward.getStyleClass().add("quest-xp");

        Label goldReward = new Label("🪙 +" + quest.getEffectiveGold());
        goldReward.getStyleClass().add("quest-gold");

        metaRow.getChildren().addAll(category, spacer, xpReward, goldReward);
        card.getChildren().addAll(titleRow, metaRow);

        if (quest.getDeadline() != null) {
            Label deadline = new Label("⏰ Due: " + quest.getDeadline().toLocalDate().toString());
            deadline.getStyleClass().add("quest-meta");
            if (quest.isOverdue()) {
                deadline.setStyle("-fx-text-fill: #E05555;");
            }
            card.getChildren().add(deadline);
        }
        return card;
    }

    // ─────────────────────────────────────────────────────────
    //  AVATAR UPLOAD
    // ─────────────────────────────────────────────────────────

    @FXML
    private void handleAvatarUpload(MouseEvent event) {
        User user = SessionManager.getInstance().getCurrentUser();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Hero Portrait");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );

        File selectedFile = fileChooser.showOpenDialog(avatarContainer.getScene().getWindow());

        if (selectedFile != null) {
            try {
                String appDataDir = System.getProperty("user.home") + File.separator +
                        "AppData" + File.separator + "Roaming" + File.separator + "TaskKnight";
                File dir = new File(appDataDir);
                if (!dir.exists()) dir.mkdirs();

                File destFile = new File(appDataDir + File.separator + "avatar_" + user.getId() + ".png");
                Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                String path = destFile.getAbsolutePath();
                userDAO.updateAvatar(user.getId(), path);
                user.setAvatarPath(path);

                loadPlayerData();

            } catch (Exception e) {
                System.err.println("[Avatar] Upload failed: " + e.getMessage());
            }
        }
    }

    // ─────────────────────────────────────────────────────────
    //  NAVIGATION & HELPERS
    // ─────────────────────────────────────────────────────────

    @FXML private void showDashboard() { }
    @FXML private void showTavern() { loadScreen("/fxml/Tavern.fxml"); }
    @FXML private void showTimer() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/TimerOverlay.fxml"));
            Scene timerScene = new Scene(loader.load());
            Stage timerStage = new Stage();
            timerStage.setTitle("Focus Timer");
            timerStage.setScene(timerScene);
            timerStage.setAlwaysOnTop(true);
            timerStage.setResizable(false);
            timerStage.setX(javafx.stage.Screen.getPrimary().getVisualBounds().getMaxX() - 340);
            timerStage.setY(60);
            timerStage.show();
        } catch (IOException e) { e.printStackTrace(); }
    }

    @FXML private void showAddQuest() { loadScreen("/fxml/AddQuest.fxml"); }
    @FXML private void showQuestLog() { loadScreen("/fxml/QuestLog.fxml"); }
    @FXML private void handleLogout() {
        SessionManager.getInstance().logout();
        loadScreen("/fxml/Login.fxml");
    }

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

    private void loadScreen(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) goldLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            System.err.println("[Dashboard] Failed to load: " + fxmlPath);
        }
    }
}
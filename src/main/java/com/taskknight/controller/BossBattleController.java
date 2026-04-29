package com.taskknight.controller;

import com.taskknight.dao.ActivityLogDAO;
import com.taskknight.dao.CharacterDAO;
import com.taskknight.dao.SubTaskDAO;
import com.taskknight.model.Quest;
import com.taskknight.model.SubTask;
import com.taskknight.service.QuestService;
import com.taskknight.util.SessionManager;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * BossBattleController — drives the Epic Quest boss battle screen.
 *
 * Visual layout:
 *   - Boss name + HP bar at top (drains as subtasks are completed)
 *   - Animated "DAMAGE!" flash on each subtask completion
 *   - Subtask checklist in the center
 *   - Character stats panel on the right
 *   - When all subtasks done → victory screen
 */
public class BossBattleController implements Initializable {

    // ── Boss panel ────────────────────────────────────────────
    @FXML private Label      bossNameLabel;
    @FXML private Label      bossHpLabel;
    @FXML private ProgressBar bossHpBar;
    @FXML private Label      bossEmojiLabel;
    @FXML private Label      damageFlashLabel;
    @FXML private Label      questCategoryLabel;
    @FXML private Label      difficultyLabel;
    @FXML private Label      rewardLabel;

    // ── Subtask list ──────────────────────────────────────────
    @FXML private VBox       subtaskContainer;
    @FXML private Label      progressLabel;
    @FXML private Label      emptySubtaskLabel;

    // ── Character panel ───────────────────────────────────────
    @FXML private Label      charNameLabel;
    @FXML private Label      charLevelLabel;
    @FXML private ProgressBar charHpBar;
    @FXML private Label      charHpLabel;
    @FXML private ProgressBar charXpBar;
    @FXML private Label      charXpLabel;
    @FXML private Label      goldLabel;
    @FXML private Label      usernameLabel;

    // ── Add subtask form ──────────────────────────────────────
    @FXML private HBox       addSubtaskRow;
    @FXML private TextField  newSubtaskField;

    // ── State ─────────────────────────────────────────────────
    public static Quest currentQuest;

    private final SubTaskDAO   subTaskDAO   = new SubTaskDAO();
    private final QuestService questService = new QuestService();
    private final CharacterDAO characterDAO = new CharacterDAO();
    private final ActivityLogDAO activityLog = new ActivityLogDAO();

    private List<SubTask> subtasks;
    private int totalSubtasks;
    private int completedSubtasks;

    // Boss emoji pool by category
    private static final String[] FITNESS_BOSSES   = {"", "", "", ""};
    private static final String[] STUDY_BOSSES     = {"", "", "", ""};
    private static final String[] SELFCARE_BOSSES  = {"", "", "", ""};
    private static final String[] OTHER_BOSSES     = {"", "", "", ""};

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        if (currentQuest == null) {
            goBack();
            return;
        }

        loadCharacterPanel();
        loadBossPanel();
        loadSubtasks();
    }

    // ─────────────────────────────────────────────────────────
    //  LOAD PANELS
    // ─────────────────────────────────────────────────────────

    private void loadCharacterPanel() {
        var user  = SessionManager.getInstance().getCurrentUser();
        var stats = SessionManager.getInstance().getCurrentCharacter();
        if (user == null || stats == null) return;

        usernameLabel.setText(user.getUsername());
        goldLabel.setText(String.valueOf(stats.getGold()));
        charNameLabel.setText(user.getUsername());
        charLevelLabel.setText("Lv. " + stats.getLevel());
        charHpBar.setProgress(stats.getHpPercent());
        charHpLabel.setText(stats.getHp() + "/" + stats.getMaxHp());
        charXpBar.setProgress(stats.getXpPercent());
        charXpLabel.setText(stats.getCurrentXP() + "/" + stats.getXpToNext());
    }

    private void loadBossPanel() {
        Quest q = currentQuest;

        // Boss name = quest title stylised
        bossNameLabel.setText(q.getTitle().toUpperCase());

        // Boss emoji based on category
        bossEmojiLabel.setText(getBossEmoji(q));

        // Category + difficulty
        questCategoryLabel.setText(q.getCategory().name());
        difficultyLabel.setText(getDifficultyStars(q.getDifficulty()));

        // Reward preview
        rewardLabel.setText(
                "Reward: +" + q.getEffectiveXP() + " XP  +" + q.getEffectiveGold() + " Gold");

        // HP bar starts at 1.0 — will drain as subtasks complete
        bossHpBar.setProgress(1.0);
        bossHpLabel.setText("Boss HP: MAX");

        damageFlashLabel.setVisible(false);
    }

    private void loadSubtasks() {
        subtasks = subTaskDAO.findByQuestId(currentQuest.getId());
        totalSubtasks = subtasks.size();
        completedSubtasks = (int) subtasks.stream()
                .filter(SubTask::isCompleted).count();

        renderSubtasks();
        updateBossHp();
        updateProgress();
    }

    // ─────────────────────────────────────────────────────────
    //  RENDER SUBTASKS
    // ─────────────────────────────────────────────────────────

    private void renderSubtasks() {
        subtaskContainer.getChildren().clear();

        if (subtasks.isEmpty()) {
            subtaskContainer.getChildren().add(emptySubtaskLabel);
            return;
        }

        for (int i = 0; i < subtasks.size(); i++) {
            SubTask st = subtasks.get(i);
            subtaskContainer.getChildren().add(buildSubtaskRow(st, i));
        }
    }

    private HBox buildSubtaskRow(SubTask st, int index) {
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("subtask-row");
        if (st.isCompleted()) {
            row.getStyleClass().add("subtask-row-done");
        }

        // ── Strike icon / checkbox ────────────────────────────
        Label checkIcon = new Label(st.isCompleted() ? "☑" : "☐");
        checkIcon.setStyle(
                "-fx-font-size:20px; -fx-text-fill:"
                        + (st.isCompleted() ? "#4CAF82" : "#4A6A8A") + ";");

        // ── Subtask title ─────────────────────────────────────
        Label title = new Label((index + 1) + ". " + st.getTitle());
        title.getStyleClass().add(st.isCompleted()
                ? "subtask-title-done" : "subtask-title");
        HBox.setHgrow(title, Priority.ALWAYS);

        // ── Action button ─────────────────────────────────────
        if (!st.isCompleted()) {
            Button strikeBtn = new Button("Attack!");
            strikeBtn.getStyleClass().add("attack-button");
            strikeBtn.setOnAction(e -> handleSubtaskComplete(st, row, checkIcon, title, strikeBtn));
            row.getChildren().addAll(checkIcon, title, strikeBtn);
        } else {
            Label doneTag = new Label("SLAIN");
            doneTag.setStyle(
                    "-fx-text-fill:#4CAF82; -fx-font-size:11px;"
                            + "-fx-font-weight:bold; -fx-padding:2px 8px;"
                            + "-fx-background-color:#1A4A3A;"
                            + "-fx-background-radius:4px;");
            row.getChildren().addAll(checkIcon, title, doneTag);
        }

        return row;
    }

    // ─────────────────────────────────────────────────────────
    //  HANDLE SUBTASK COMPLETION
    // ─────────────────────────────────────────────────────────

    private void handleSubtaskComplete(SubTask st, HBox row,
                                       Label checkIcon, Label title,
                                       Button strikeBtn) {
        // Persist to DB
        subTaskDAO.markCompleted(st.getId());
        st.setCompleted(true);
        completedSubtasks++;

        // Update row visuals
        checkIcon.setText("☑");
        checkIcon.setStyle("-fx-font-size:20px; -fx-text-fill:#4CAF82;");
        title.getStyleClass().remove("subtask-title");
        title.getStyleClass().add("subtask-title-done");
        row.getStyleClass().add("subtask-row-done");

        // Replace button with SLAIN tag
        row.getChildren().remove(strikeBtn);
        Label doneTag = new Label("SLAIN");
        doneTag.setStyle(
                "-fx-text-fill:#4CAF82; -fx-font-size:11px;"
                        + "-fx-font-weight:bold; -fx-padding:2px 8px;"
                        + "-fx-background-color:#1A4A3A;"
                        + "-fx-background-radius:4px;");
        row.getChildren().add(doneTag);

        // Animate boss damage
        animateBossDamage();
        updateBossHp();
        updateProgress();

        // Log
        activityLog.log(
                SessionManager.getInstance().getCurrentUser().getId(),
                "BOSS_HIT",
                "Hit: " + st.getTitle() + " on quest: " + currentQuest.getTitle());

        // Check if boss is defeated
        if (completedSubtasks >= totalSubtasks) {
            // Small delay so the last animation plays, then go to victory
            PauseTransition delay = new PauseTransition(Duration.millis(1200));
            delay.setOnFinished(e -> handleVictory());
            delay.play();
        }
    }

    // ─────────────────────────────────────────────────────────
    //  ANIMATIONS
    // ─────────────────────────────────────────────────────────

    private void animateBossDamage() {
        // 1. Boss emoji shake
        TranslateTransition shake = new TranslateTransition(
                Duration.millis(60), bossEmojiLabel);
        shake.setFromX(0);
        shake.setByX(14);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.play();

        // 2. Damage flash label
        damageFlashLabel.setVisible(true);
        damageFlashLabel.setOpacity(1.0);
        damageFlashLabel.setText("-" + getBossDamageAmount() + " HP!");

        FadeTransition flashFade = new FadeTransition(
                Duration.millis(900), damageFlashLabel);
        flashFade.setFromValue(1.0);
        flashFade.setToValue(0.0);
        flashFade.setOnFinished(e -> damageFlashLabel.setVisible(false));
        flashFade.play();

        // 3. Boss HP bar color pulse (red flash)
        bossHpBar.setStyle("-fx-accent:#E05555;");
        PauseTransition resetColor = new PauseTransition(Duration.millis(300));
        resetColor.setOnFinished(e -> bossHpBar.setStyle(""));
        resetColor.play();

        // 4. Glow effect on the boss panel
        Glow glow = new Glow(0.8);
        bossEmojiLabel.setEffect(glow);
        FadeTransition glowFade = new FadeTransition(
                Duration.millis(600), bossEmojiLabel);
        glowFade.setFromValue(0.5);
        glowFade.setToValue(1.0);
        glowFade.setOnFinished(e -> bossEmojiLabel.setEffect(null));
        glowFade.play();
    }

    private int getBossDamageAmount() {
        if (totalSubtasks == 0) return 0;
        int maxHp = 100 * currentQuest.getDifficulty();
        return maxHp / totalSubtasks;
    }

    private void updateBossHp() {
        if (totalSubtasks == 0) {
            bossHpBar.setProgress(1.0);
            bossHpLabel.setText("Boss HP: MAX");
            return;
        }

        double hpPercent = 1.0 - ((double) completedSubtasks / totalSubtasks);

        // Animate the HP bar drain
        Timeline hpTimeline = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(bossHpBar.progressProperty(),
                                bossHpBar.getProgress())),
                new KeyFrame(Duration.millis(500),
                        new KeyValue(bossHpBar.progressProperty(),
                                hpPercent, Interpolator.EASE_OUT))
        );
        hpTimeline.play();

        int maxHp = 100 * currentQuest.getDifficulty();
        int currentHp = (int)(hpPercent * maxHp);

        bossHpLabel.setText("Boss HP: " + currentHp + "/" + maxHp);

        // Change bar color as HP drops
        if (hpPercent <= 0.25) {
            bossHpBar.getStyleClass().removeAll("boss-hp-bar-mid");
            bossHpBar.getStyleClass().add("boss-hp-bar-low");
        } else if (hpPercent <= 0.6) {
            bossHpBar.getStyleClass().removeAll("boss-hp-bar-low");
            bossHpBar.getStyleClass().add("boss-hp-bar-mid");
        }
    }

    private void updateProgress() {
        progressLabel.setText(
                completedSubtasks + " / " + totalSubtasks
                        + " objectives complete");
    }

    // ─────────────────────────────────────────────────────────
    //  ADD SUBTASK
    // ─────────────────────────────────────────────────────────

    @FXML
    private void handleAddSubtask() {
        String text = newSubtaskField.getText();
        if (text == null || text.isBlank()) return;

        SubTask st = new SubTask(
                currentQuest.getId(),
                text.trim(),
                totalSubtasks);

        int id = subTaskDAO.insert(st);
        if (id != -1) {
            subtasks.add(st);
            totalSubtasks++;
            newSubtaskField.clear();
            renderSubtasks();
            updateBossHp();
            updateProgress();
        }
    }

    // ─────────────────────────────────────────────────────────
    //  VICTORY
    // ─────────────────────────────────────────────────────────

    private void handleVictory() {
        // Complete the quest through QuestService (awards XP + gold)
        QuestService.QuestResult result =
                questService.completeQuest(currentQuest.getId());

        // Pass data to victory screen
        BossVictoryController.questTitle   = currentQuest.getTitle();
        BossVictoryController.xpGained     = result.xpGained();
        BossVictoryController.goldGained   = result.goldGained();
        BossVictoryController.leveledUp    = result.leveledUp();
        BossVictoryController.newLevel     = result.newLevel();
        BossVictoryController.subtaskCount = totalSubtasks;
        BossVictoryController.returnScreen = "/fxml/QuestLog.fxml";

        load("/fxml/BossVictory.fxml");
    }

    // ─────────────────────────────────────────────────────────
    //  NAVIGATION
    // ─────────────────────────────────────────────────────────

    @FXML private void goBack()           { load("/fxml/QuestLog.fxml"); }
    @FXML private void showDashboard()    { load("/fxml/Dashboard.fxml"); }
    @FXML private void showQuestLog()     { load("/fxml/QuestLog.fxml"); }
    @FXML private void showTavern()       { load("/fxml/Tavern.fxml"); }

    private void load(String path) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(path));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage)
                    bossNameLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ─────────────────────────────────────────────────────────
    //  HELPERS
    // ─────────────────────────────────────────────────────────

    private String getBossEmoji(Quest q) {
        return switch (q.getCategory()) {
            case FITNESS   -> "";
            case STUDY     -> "";
            case SELF_CARE -> "";
            case OTHER     -> "";
        };
    }

    private String getDifficultyStars(int d) {
        return "★".repeat(d) + "☆".repeat(5 - d);
    }
}
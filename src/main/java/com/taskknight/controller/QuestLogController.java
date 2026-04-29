package com.taskknight.controller;

import com.taskknight.dao.SubTaskDAO;
import com.taskknight.model.Quest;
import com.taskknight.model.Quest.QuestStatus;
import com.taskknight.service.QuestService;
import com.taskknight.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

/**
 * QuestLogController — drives the Quest Log screen.
 *
 * Changes from original:
 *   - EPIC quests show an "⚔ Enter Boss Battle" button
 *     that navigates to BossBattle.fxml
 *   - Subtask progress shown inline for EPIC quests
 */
public class QuestLogController implements Initializable {

    @FXML private VBox  questContainer;
    @FXML private Label emptyLabel;
    @FXML private Label goldLabel;
    @FXML private Label usernameLabel;
    @FXML private Label summaryLabel;

    private final QuestService questService = new QuestService();
    private final SubTaskDAO   subTaskDAO   = new SubTaskDAO();
    private List<Quest> allQuests;
    private String currentFilter = "ALL";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        var user  = SessionManager.getInstance().getCurrentUser();
        var stats = SessionManager.getInstance().getCurrentCharacter();
        if (user != null) {
            usernameLabel.setText(user.getUsername());
            goldLabel.setText("Gold: " + stats.getGold());
            loadQuests();
        }
    }

    private void loadQuests() {
        int userId = SessionManager.getInstance()
                .getCurrentUser().getId();
        allQuests = questService.getAllQuests(userId);
        applyFilter(currentFilter);

        long active = allQuests.stream()
                .filter(q -> q.getStatus() == QuestStatus.ACTIVE)
                .count();
        summaryLabel.setText(allQuests.size()
                + " total, " + active + " active");
    }

    private void applyFilter(String filter) {
        currentFilter = filter;
        List<Quest> filtered = switch (filter) {
            case "ACTIVE" -> allQuests.stream()
                    .filter(q -> q.getStatus() == QuestStatus.ACTIVE)
                    .collect(Collectors.toList());
            case "COMPLETED" -> allQuests.stream()
                    .filter(q -> q.getStatus() == QuestStatus.COMPLETED)
                    .collect(Collectors.toList());
            default -> allQuests;
        };
        renderQuests(filtered);
    }

    private void renderQuests(List<Quest> quests) {
        questContainer.getChildren().clear();

        if (quests.isEmpty()) {
            emptyLabel.setText(currentFilter.equals("ALL")
                    ? "No quests yet. Create your first quest!"
                    : "No " + currentFilter.toLowerCase() + " quests.");
            questContainer.getChildren().add(emptyLabel);
            return;
        }

        for (Quest q : quests) {
            questContainer.getChildren().add(buildRow(q));
        }
    }

    private HBox buildRow(Quest quest) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("quest-card");

        // ── Left: title + meta ────────────────────────────────
        VBox info = new VBox(4);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label title = new Label(quest.getTitle());
        title.getStyleClass().add("quest-title");

        HBox meta = new HBox(10);
        Label type = new Label(quest.getType().name());
        type.getStyleClass().add(getBadge(quest));

        Label cat = new Label(quest.getCategory().name());
        cat.getStyleClass().add("quest-meta");

        Label rewards = new Label("XP: " + quest.getEffectiveXP()
                + "  Gold: " + quest.getEffectiveGold());
        rewards.getStyleClass().add("quest-meta");

        meta.getChildren().addAll(type, cat, rewards);
        info.getChildren().addAll(title, meta);

        // ── For EPIC quests: show subtask progress inline ─────
        if (quest.getType() == Quest.QuestType.EPIC
                && quest.getStatus() == QuestStatus.ACTIVE) {
            int total     = subTaskDAO.countTotal(quest.getId());
            int completed = subTaskDAO.countCompleted(quest.getId());
            if (total > 0) {
                Label subProgress = new Label(
                        "⚔  " + completed + "/" + total + " objectives");
                subProgress.setStyle(
                        "-fx-text-fill:#E05555; -fx-font-size:12px;"
                                + "-fx-font-weight:bold;");
                info.getChildren().add(subProgress);
            }
        }

        // Status badge
        Label statusBadge = new Label(quest.getStatus().name());
        statusBadge.setStyle(getStatusStyle(quest));

        // ── Right: action buttons ─────────────────────────────
        HBox buttons = new HBox(8);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        if (quest.getStatus() == QuestStatus.ACTIVE) {

            // ── EPIC quests → Boss Battle button ─────────────
            if (quest.getType() == Quest.QuestType.EPIC) {
                Button bossBtn = new Button("⚔  Boss Battle");
                bossBtn.setStyle(
                        "-fx-background-color:#3A0A0A;"
                                + "-fx-text-fill:#E05555;"
                                + "-fx-font-weight:bold;"
                                + "-fx-background-radius:6px;"
                                + "-fx-font-size:12px;"
                                + "-fx-padding:6px 14px;"
                                + "-fx-cursor:hand;"
                                + "-fx-border-color:#7A2A2A;"
                                + "-fx-border-width:1px;"
                                + "-fx-border-radius:6px;");
                bossBtn.setOnAction(e -> enterBossBattle(quest));
                buttons.getChildren().add(bossBtn);
            } else {
                // ── Standard / Daily → Complete button ───────
                Button completeBtn = new Button("Complete");
                completeBtn.setStyle(
                        "-fx-background-color:#1A4A3A;"
                                + "-fx-text-fill:#4CAF82;"
                                + "-fx-background-radius:6px;"
                                + "-fx-font-size:12px;"
                                + "-fx-padding:6px 14px;"
                                + "-fx-cursor:hand;");
                completeBtn.setOnAction(e -> {
                    QuestService.QuestResult result =
                            questService.completeQuest(quest.getId());
                    if (result.leveledUp()) {
                        LevelUpController.reachedLevel = result.newLevel();
                        LevelUpController.returnScreen = "/fxml/QuestLog.fxml";
                        load("/fxml/LevelUp.fxml");
                    } else {
                        loadQuests();
                    }
                });
                buttons.getChildren().add(completeBtn);
            }
        }

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle(
                "-fx-background-color:#4A1A1A;"
                        + "-fx-text-fill:#E05555;"
                        + "-fx-background-radius:6px;"
                        + "-fx-font-size:12px;"
                        + "-fx-padding:6px 14px;"
                        + "-fx-cursor:hand;");
        deleteBtn.setOnAction(e -> {
            questService.deleteQuest(quest.getId());
            loadQuests();
        });
        buttons.getChildren().add(deleteBtn);

        row.getChildren().addAll(info, statusBadge, buttons);
        return row;
    }

    // ── Boss Battle navigation ─────────────────────────────────

    private void enterBossBattle(Quest quest) {
        BossBattleController.currentQuest = quest;
        load("/fxml/BossBattle.fxml");
    }

    // ── Filter handlers ───────────────────────────────────────

    @FXML private void filterAll()       { applyFilter("ALL"); }
    @FXML private void filterActive()    { applyFilter("ACTIVE"); }
    @FXML private void filterCompleted() { applyFilter("COMPLETED"); }

    // ── Navigation ────────────────────────────────────────────

    @FXML private void showDashboard() { load("/fxml/Dashboard.fxml"); }
    @FXML private void showQuestLog()  { /* already here */ }
    @FXML private void showTavern()    { load("/fxml/Tavern.fxml"); }
    @FXML private void showTimer()     { /* Phase 6 */ }
    @FXML private void showAddQuest()  { load("/fxml/AddQuest.fxml"); }

    private void load(String path) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(path));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage)
                    questContainer.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ── Helpers ───────────────────────────────────────────────

    private String getBadge(Quest q) {
        return switch (q.getType()) {
            case DAILY    -> "badge-daily";
            case EPIC     -> "badge-epic";
            case STANDARD -> "badge-standard";
        };
    }

    private String getStatusStyle(Quest q) {
        return switch (q.getStatus()) {
            case ACTIVE    -> "-fx-text-fill:#4CAF82; -fx-font-size:12px;";
            case COMPLETED -> "-fx-text-fill:#C0A060; -fx-font-size:12px;";
            case FAILED    -> "-fx-text-fill:#E05555; -fx-font-size:12px;";
        };
    }
}

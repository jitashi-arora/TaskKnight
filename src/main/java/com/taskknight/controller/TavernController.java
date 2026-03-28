package com.taskknight.controller;

import com.taskknight.model.Reward;
import com.taskknight.service.TavernService;
import com.taskknight.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * TavernController — drives the Tavern reward shop.
 */
public class TavernController implements Initializable {

    @FXML private Label  goldLabel;
    @FXML private Label  usernameLabel;
    @FXML private VBox   rewardContainer;
    @FXML private Label  emptyLabel;
    @FXML private Label  notificationLabel;

    // Add reward form fields
    @FXML private VBox      addRewardForm;
    @FXML private TextField rewardTitleField;
    @FXML private TextField rewardCostField;
    @FXML private TextField rewardDescField;
    @FXML private Label     formMessageLabel;

    private final TavernService tavernService =
            new TavernService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        var user  = SessionManager.getInstance()
                .getCurrentUser();
        var stats = SessionManager.getInstance()
                .getCurrentCharacter();
        if (user != null) {
            usernameLabel.setText(user.getUsername());
            goldLabel.setText(
                    String.valueOf(stats.getGold()));
            loadRewards();
        }
    }

    // ─────────────────────────────────────────────────────────
    //  LOAD & RENDER REWARDS
    // ─────────────────────────────────────────────────────────

    private void loadRewards() {
        int userId = SessionManager.getInstance()
                .getCurrentUser().getId();
        List<Reward> rewards =
                tavernService.getAllRewards(userId);

        rewardContainer.getChildren().clear();

        if (rewards.isEmpty()) {
            rewardContainer.getChildren().add(emptyLabel);
            return;
        }

        for (Reward r : rewards) {
            rewardContainer.getChildren()
                    .add(buildRewardCard(r));
        }
    }

    private HBox buildRewardCard(Reward reward) {
        HBox card = new HBox(12);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("quest-card");

        // ── Info section ──────────────────────────────────────
        VBox info = new VBox(4);
        HBox.setHgrow(info, Priority.ALWAYS);

        Label title = new Label(reward.getTitle());
        title.getStyleClass().add("quest-title");

        HBox meta = new HBox(12);
        Label cost = new Label(
                reward.getGoldCost() + " Gold");
        cost.getStyleClass().add("quest-gold");
        cost.setStyle(
                "-fx-font-size:14px; -fx-font-weight:bold;"
                        + "-fx-text-fill:#C0A060;");

        if (reward.getDescription() != null
                && !reward.getDescription().isBlank()) {
            Label desc = new Label(
                    reward.getDescription());
            desc.getStyleClass().add("quest-meta");
            meta.getChildren().addAll(cost, desc);
        } else {
            meta.getChildren().add(cost);
        }

        info.getChildren().addAll(title, meta);

        // ── Status / Buttons ──────────────────────────────────
        HBox buttons = new HBox(8);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        if (reward.isRedeemed()) {
            Label redeemed = new Label("Redeemed");
            redeemed.setStyle(
                    "-fx-text-fill:#4CAF82;"
                            + "-fx-font-size:13px;");
            buttons.getChildren().add(redeemed);
        } else {
            // Check if player can afford it
            int playerGold = SessionManager.getInstance()
                    .getCurrentCharacter().getGold();
            boolean canAfford =
                    playerGold >= reward.getGoldCost();

            Button redeemBtn = new Button(
                    "Redeem (" + reward.getGoldCost()
                            + " Gold)");
            redeemBtn.setStyle(
                    "-fx-background-color:"
                            + (canAfford ? "#2A1F0A" : "#1A1A2A")
                            + "; -fx-text-fill:"
                            + (canAfford ? "#C0A060" : "#4A6A8A")
                            + "; -fx-background-radius:6px;"
                            + "-fx-font-size:12px;"
                            + "-fx-padding:6px 14px;"
                            + "-fx-cursor:"
                            + (canAfford ? "hand" : "default") + ";");
            redeemBtn.setDisable(!canAfford);

            redeemBtn.setOnAction(e -> {
                TavernService.TavernResult result =
                        tavernService.redeemReward(
                                reward.getId(),
                                reward.getGoldCost());
                showNotification(
                        result.message(),
                        result.success());
                // Refresh gold display
                goldLabel.setText(String.valueOf(
                        SessionManager.getInstance()
                                .getCurrentCharacter().getGold()));
                loadRewards();
            });
            buttons.getChildren().add(redeemBtn);
        }

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle(
                "-fx-background-color:#2A1A1A;"
                        + "-fx-text-fill:#E05555;"
                        + "-fx-background-radius:6px;"
                        + "-fx-font-size:12px;"
                        + "-fx-padding:6px 14px;"
                        + "-fx-cursor:hand;");
        deleteBtn.setOnAction(e -> {
            tavernService.deleteReward(reward.getId());
            loadRewards();
        });
        buttons.getChildren().add(deleteBtn);

        card.getChildren().addAll(info, buttons);
        return card;
    }

    // ─────────────────────────────────────────────────────────
    //  ADD REWARD FORM
    // ─────────────────────────────────────────────────────────

    @FXML
    private void showAddReward() {
        addRewardForm.setVisible(true);
        addRewardForm.setManaged(true);
        rewardTitleField.requestFocus();
    }

    @FXML
    private void hideAddReward() {
        addRewardForm.setVisible(false);
        addRewardForm.setManaged(false);
        clearForm();
    }

    @FXML
    private void handleSaveReward() {
        String title = rewardTitleField.getText();
        String costText = rewardCostField.getText();
        String desc = rewardDescField.getText();

        if (title == null || title.isBlank()) {
            formMessageLabel.setText(
                    "Please enter a reward title.");
            return;
        }

        int cost;
        try {
            cost = Integer.parseInt(costText.trim());
        } catch (NumberFormatException e) {
            formMessageLabel.setText(
                    "Gold cost must be a number.");
            return;
        }

        TavernService.TavernResult result =
                tavernService.addReward(title, desc, cost);

        if (result.success()) {
            hideAddReward();
            showNotification(result.message(), true);
            loadRewards();
        } else {
            formMessageLabel.setText(result.message());
        }
    }

    // ─────────────────────────────────────────────────────────
    //  HELPERS
    // ─────────────────────────────────────────────────────────

    private void showNotification(String msg,
                                  boolean success) {
        notificationLabel.setStyle(
                "-fx-text-fill:"
                        + (success ? "#4CAF82" : "#E05555")
                        + "; -fx-font-size:14px;");
        notificationLabel.setText(msg);

        // Auto-clear after 3 seconds
        new Thread(() -> {
            try { Thread.sleep(3000); }
            catch (InterruptedException ignored) {}
            javafx.application.Platform.runLater(
                    () -> notificationLabel.setText(""));
        }).start();
    }

    private void clearForm() {
        rewardTitleField.clear();
        rewardCostField.clear();
        rewardDescField.clear();
        formMessageLabel.setText("");
    }

    // ─────────────────────────────────────────────────────────
    //  NAVIGATION
    // ─────────────────────────────────────────────────────────

    @FXML private void showDashboard() {
        load("/fxml/Dashboard.fxml"); }
    @FXML private void showQuestLog()  {
        load("/fxml/QuestLog.fxml");  }
    @FXML private void showTavern()    { /* here */      }
    @FXML private void showTimer()     {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/fxml/TimerOverlay.fxml"));
            Stage s = new Stage();
            s.setScene(new Scene(loader.load()));
            s.setAlwaysOnTop(true);
            s.setTitle("Focus Timer");
            s.show();
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void load(String path) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(path));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage)
                    goldLabel.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) { e.printStackTrace(); }
    }
}
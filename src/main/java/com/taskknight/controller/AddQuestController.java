package com.taskknight.controller;

import com.taskknight.model.Quest;
import com.taskknight.model.Quest.QuestCategory;
import com.taskknight.model.Quest.QuestType;
import com.taskknight.service.QuestService;
import com.taskknight.util.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.ResourceBundle;

/**
 * AddQuestController — handles the Add Quest form.
 */
public class AddQuestController implements Initializable {

    @FXML private TextField  titleField;
    @FXML private TextArea   descriptionField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private Slider     difficultySlider;
    @FXML private Label      difficultyLabel;
    @FXML private DatePicker deadlinePicker;
    @FXML private Label      xpPreviewLabel;
    @FXML private Label      goldPreviewLabel;
    @FXML private Label      messageLabel;

    private final QuestService questService = new QuestService();

    private static final String[] DIFFICULTY_NAMES =
            {"", "Easy", "Medium", "Hard", "Epic", "Legendary"};

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Populate dropdowns
        typeCombo.getItems().addAll("STANDARD", "DAILY", "EPIC");
        typeCombo.setValue("STANDARD");

        categoryCombo.getItems().addAll(
                "FITNESS", "STUDY", "SELF_CARE", "OTHER");
        categoryCombo.setValue("OTHER");

        // Style combo boxes text
        typeCombo.setStyle(
                "-fx-background-color:#0D1B2A;" +
                        "-fx-text-fill:#E8EAF0;");
        categoryCombo.setStyle(
                "-fx-background-color:#0D1B2A;" +
                        "-fx-text-fill:#E8EAF0;");

        // Difficulty slider listener
        difficultySlider.valueProperty().addListener(
                (obs, old, val) -> updateDifficultyDisplay(
                        val.intValue()));

        // Also update preview when category changes
        categoryCombo.valueProperty().addListener(
                (obs, old, val) -> updateRewardPreview());
        typeCombo.valueProperty().addListener(
                (obs, old, val) -> updateRewardPreview());

        updateDifficultyDisplay(1);
    }

    private void updateDifficultyDisplay(int value) {
        String name = value >= 1 && value <= 5
                ? DIFFICULTY_NAMES[value] : "Easy";
        difficultyLabel.setText(value + " - " + name);
        updateRewardPreview();
    }

    private void updateRewardPreview() {
        int diff = (int) difficultySlider.getValue();
        xpPreviewLabel.setText("XP: " + (50 * diff));
        goldPreviewLabel.setText("Gold: " + (10 * diff));
    }

    @FXML
    private void handleCreate() {
        String title = titleField.getText();
        if (title == null || title.isBlank()) {
            messageLabel.setText("Please enter a quest title.");
            return;
        }

        int userId = SessionManager.getInstance()
                .getCurrentUser().getId();

        Quest quest = new Quest();
        quest.setUserId(userId);
        quest.setTitle(title.trim());
        quest.setDescription(descriptionField.getText());
        quest.setType(QuestType.valueOf(
                typeCombo.getValue()));
        quest.setCategory(QuestCategory.valueOf(
                categoryCombo.getValue()));
        quest.setDifficulty(
                (int) difficultySlider.getValue());

        // Set deadline if picked
        if (deadlinePicker.getValue() != null) {
            quest.setDeadline(
                    deadlinePicker.getValue().atTime(23, 59));
        }

        QuestService.QuestResult result =
                questService.createQuest(quest);

        if (result.success()) {
            goToDashboard();
        } else {
            messageLabel.setText(result.message());
        }
    }

    @FXML
    private void handleCancel() {
        goToDashboard();
    }

    private void goToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/fxml/Dashboard.fxml"));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage)
                    titleField.getScene().getWindow();
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
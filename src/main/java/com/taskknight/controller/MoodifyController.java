package com.taskknight.controller;

import com.taskknight.service.MoodifyService;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class MoodifyController {

    @FXML private Label statusLabel;
    private final MoodifyService musicService = MoodifyService.getInstance();

    @FXML
    private void playChill() {
        musicService.playMood("CHILL");
        statusLabel.setText("Now playing: Chill Vibes 🌊");
    }

    @FXML
    private void playHappy() {
        musicService.playMood("HAPPY");
        statusLabel.setText("Now playing: Happy Beats ✨");
    }

    @FXML
    private void playRelax() {
        musicService.playMood("RELAX");
        statusLabel.setText("Now playing: Deep Relax 🧘");
    }

    @FXML
    private void playMotivational() {
        musicService.playMood("MOTIVATIONAL");
        statusLabel.setText("Now playing: Focus Fire 🔥");
    }

    @FXML
    private void handlePause() {
        musicService.togglePause();
        statusLabel.setText("Music Paused/Resumed");
    }

    @FXML
    private void handleClose() {
        musicService.stopMusic();
        Stage stage = (Stage) statusLabel.getScene().getWindow();
        stage.close();
    }
}
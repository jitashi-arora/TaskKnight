package com.taskknight.controller;

import com.taskknight.timer.TimerService;
import com.taskknight.service.MoodifyService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * TimerController — drives the floating Pomodoro timer.
 * Automatically triggers Moodify when the focus session ends.
 */
public class TimerController implements Initializable {

    @FXML private Label       timeLabel;
    @FXML private Label       stateLabel;
    @FXML private Label       pomodoroCountLabel;
    @FXML private ProgressBar timerProgress;

    private static final TimerService timerService = new TimerService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Bind labels directly to timer properties
        // NOTE: Once bound, we cannot use stateLabel.setText() manually.
        timeLabel.textProperty().bind(timerService.timeDisplayProperty());
        stateLabel.textProperty().bind(timerService.stateDisplayProperty());

        timerService.pomodoroCountProperty().addListener((obs, old, val) ->
                pomodoroCountLabel.setText("Pomodoros: " + val.intValue()));

        timerService.secondsLeftProperty().addListener((obs, old, val) -> {
            int total = stateLabel.getText().contains("Break")
                    ? TimerService.BREAK_SECONDS
                    : TimerService.FOCUS_SECONDS;
            timerProgress.setProgress(val.doubleValue() / total);
        });

        // Callbacks for when each cycle finishes
        timerService.setOnFocusComplete(() -> {
            Platform.runLater(() -> {
                // We don't call stateLabel.setText here because it is bound
                // and the TimerService updates it automatically.
                openMoodifyWindow();
            });
        });

        timerService.setOnBreakComplete(() -> {
            Platform.runLater(() -> {
                // We don't call stateLabel.setText here because it is bound.
                MoodifyService.getInstance().stopMusic();
            });
        });
    }

    private void openMoodifyWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Moodify.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.setTitle("Moodify - Break Vibes");
            stage.setAlwaysOnTop(true);
            stage.setResizable(false);
            stage.show();
        } catch (IOException e) {
            System.err.println("[Timer] Could not open Moodify window: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleStart() {
        TimerService.TimerState state = timerService.getState();
        if (state == TimerService.TimerState.IDLE) {
            timerService.start();
        } else if (state == TimerService.TimerState.PAUSED) {
            timerService.resume();
        }
    }

    @FXML
    private void handlePause() {
        timerService.pause();
    }

    @FXML
    private void handleReset() {
        timerService.reset();
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) timeLabel.getScene().getWindow();
        stage.close();
    }
}
package com.taskknight.controller;

import com.taskknight.timer.TimerService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * TimerController — drives the floating Pomodoro timer.
 *
 * The timer runs on a background thread (TimerService).
 * This controller binds UI elements to observable properties
 * so they update automatically without blocking the UI thread.
 */
public class TimerController implements Initializable {

    @FXML private Label       timeLabel;
    @FXML private Label       stateLabel;
    @FXML private Label       pomodoroCountLabel;
    @FXML private ProgressBar timerProgress;

    // Single shared instance so timer survives
    // screen navigation
    private static final TimerService timerService =
            new TimerService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // Bind labels directly to timer properties
        timeLabel.textProperty().bind(
                timerService.timeDisplayProperty());
        stateLabel.textProperty().bind(
                timerService.stateDisplayProperty());

        // Bind pomodoro count label
        timerService.pomodoroCountProperty().addListener(
                (obs, old, val) ->
                        pomodoroCountLabel.setText(
                                "Pomodoros: " + val.intValue()));

        // Bind progress bar to seconds remaining
        timerService.secondsLeftProperty().addListener(
                (obs, old, val) -> {
                    int total = stateLabel.getText()
                            .contains("Break")
                            ? TimerService.BREAK_SECONDS
                            : TimerService.FOCUS_SECONDS;
                    timerProgress.setProgress(
                            val.doubleValue() / total);
                });

        // Callbacks for when each cycle finishes
        timerService.setOnFocusComplete(() -> {
            stateLabel.setText("Break Time!");
            System.out.println("[Timer] Focus done. Break!");
        });

        timerService.setOnBreakComplete(() -> {
            stateLabel.setText("Ready");
            System.out.println("[Timer] Break done. Ready!");
        });
    }

    @FXML
    private void handleStart() {
        TimerService.TimerState state =
                timerService.getState();
        if (state == TimerService.TimerState.IDLE) {
            timerService.start();
            stateLabel.setText("Focus!");
        } else if (state ==
                TimerService.TimerState.PAUSED) {
            timerService.resume();
            stateLabel.setText("Focus!");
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
        Stage stage = (Stage)
                timeLabel.getScene().getWindow();
        stage.close();
    }
}
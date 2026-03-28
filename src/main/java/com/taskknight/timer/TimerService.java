package com.taskknight.timer;

import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * TimerService — Pomodoro timer running on a background thread.
 *
 * Cycle:
 *   25 min FOCUS → 5 min BREAK → repeat
 *
 * Uses JavaFX properties so the UI can bind directly.
 * All UI updates go through Platform.runLater() to stay
 * on the JavaFX Application Thread.
 */
public class TimerService {

    public enum TimerState {
        IDLE, FOCUS, BREAK, PAUSED
    }

    // ── Constants ─────────────────────────────────────────────
    public static final int FOCUS_SECONDS = 25 * 60;
    public static final int BREAK_SECONDS = 5  * 60;

    // ── Observable properties (bound to UI labels) ────────────
    private final StringProperty  timeDisplay  =
            new SimpleStringProperty("25:00");
    private final StringProperty  stateDisplay =
            new SimpleStringProperty("Ready");
    private final IntegerProperty secondsLeft  =
            new SimpleIntegerProperty(FOCUS_SECONDS);
    private final IntegerProperty pomodoroCount =
            new SimpleIntegerProperty(0);

    private TimerState state     = TimerState.IDLE;
    private Thread     timerThread;
    private volatile boolean running = false;

    // ── Callbacks ─────────────────────────────────────────────
    private Runnable onFocusComplete;
    private Runnable onBreakComplete;

    // ─────────────────────────────────────────────────────────
    //  PUBLIC API
    // ─────────────────────────────────────────────────────────

    public void start() {
        if (state == TimerState.IDLE
                || state == TimerState.PAUSED) {
            state = TimerState.FOCUS;
            running = true;
            startThread();
        }
    }

    public void pause() {
        if (state == TimerState.FOCUS
                || state == TimerState.BREAK) {
            state = TimerState.PAUSED;
            running = false;
            updateStateDisplay("Paused");
        }
    }

    public void resume() {
        if (state == TimerState.PAUSED) {
            state = TimerState.FOCUS;
            running = true;
            startThread();
        }
    }

    public void reset() {
        running = false;
        state = TimerState.IDLE;
        Platform.runLater(() -> {
            secondsLeft.set(FOCUS_SECONDS);
            timeDisplay.set("25:00");
            stateDisplay.set("Ready");
        });
    }

    public void skipToBreak() {
        running = false;
        state = TimerState.BREAK;
        Platform.runLater(() ->
                secondsLeft.set(BREAK_SECONDS));
        running = true;
        startThread();
        updateStateDisplay("Break");
    }

    // ─────────────────────────────────────────────────────────
    //  BACKGROUND THREAD
    // ─────────────────────────────────────────────────────────

    private void startThread() {
        // Stop old thread if running
        if (timerThread != null
                && timerThread.isAlive()) {
            timerThread.interrupt();
        }

        timerThread = new Thread(() -> {
            while (running
                    && secondsLeft.get() > 0) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    return;
                }

                if (!running) return;

                int newVal = secondsLeft.get() - 1;

                // Update UI on JavaFX thread
                Platform.runLater(() -> {
                    secondsLeft.set(newVal);
                    timeDisplay.set(formatTime(newVal));
                });
            }

            // Timer finished
            if (running) {
                Platform.runLater(this::onTimerComplete);
            }
        });

        // Daemon = thread dies when app closes
        timerThread.setDaemon(true);
        timerThread.setName("TaskKnight-Timer");
        timerThread.start();
    }

    private void onTimerComplete() {
        if (state == TimerState.FOCUS) {
            pomodoroCount.set(pomodoroCount.get() + 1);
            System.out.println("[Timer] Pomodoro #"
                    + pomodoroCount.get() + " complete!");

            state = TimerState.BREAK;
            secondsLeft.set(BREAK_SECONDS);
            timeDisplay.set("05:00");
            stateDisplay.set("Break Time!");

            if (onFocusComplete != null)
                onFocusComplete.run();

            running = true;
            startThread();

        } else if (state == TimerState.BREAK) {
            state = TimerState.IDLE;
            secondsLeft.set(FOCUS_SECONDS);
            timeDisplay.set("25:00");
            stateDisplay.set("Ready");

            if (onBreakComplete != null)
                onBreakComplete.run();
        }
    }

    // ─────────────────────────────────────────────────────────
    //  HELPERS
    // ─────────────────────────────────────────────────────────

    private String formatTime(int totalSeconds) {
        int mins = totalSeconds / 60;
        int secs = totalSeconds % 60;
        return String.format("%02d:%02d", mins, secs);
    }

    private void updateStateDisplay(String text) {
        Platform.runLater(() -> stateDisplay.set(text));
    }

    // ─────────────────────────────────────────────────────────
    //  GETTERS — Observable Properties
    // ─────────────────────────────────────────────────────────

    public StringProperty  timeDisplayProperty()  {
        return timeDisplay; }
    public StringProperty  stateDisplayProperty() {
        return stateDisplay; }
    public IntegerProperty secondsLeftProperty()  {
        return secondsLeft; }
    public IntegerProperty pomodoroCountProperty(){
        return pomodoroCount; }
    public TimerState      getState()             {
        return state; }

    // ── Callbacks ─────────────────────────────────────────────
    public void setOnFocusComplete(Runnable r) {
        this.onFocusComplete = r; }
    public void setOnBreakComplete(Runnable r) {
        this.onBreakComplete = r; }
}
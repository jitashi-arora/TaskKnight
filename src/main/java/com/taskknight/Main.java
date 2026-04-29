package com.taskknight;

import com.taskknight.db.DatabaseManager;
import com.taskknight.model.User;            // ADDED: Needed to use the User object
import com.taskknight.service.StreakService; // ADDED: Needed to use the StreakService
import com.taskknight.service.PenaltyService;
import com.taskknight.util.SessionManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * TaskKnight — Main Entry Point
 */
public class Main extends Application {

    @Override
    public void start(Stage primaryStage)
            throws IOException {

        // Initialize database
        DatabaseManager.getInstance();

        // Load Login screen
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/fxml/Login.fxml"));
        Scene scene = new Scene(loader.load());

        primaryStage.setTitle("TaskKnight");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.centerOnScreen();

        // Clean shutdown
        primaryStage.setOnCloseRequest(e -> {
            DatabaseManager.getInstance()
                    .closeConnection();
        });

        primaryStage.show();
    }

    /**
     * Called after login — checks for overdue quests,
     * processes streaks, and applies penalties.
     */
    public static void runPostLoginChecks() {
        if (!SessionManager.getInstance().isLoggedIn())
            return;

        // Get the logged in user
        User user = SessionManager.getInstance().getCurrentUser();

        // ── STREAK CHECK ──────────────────────────────
        // This calculates if the fire grows or resets
        StreakService streakService = new StreakService();
        streakService.processStreak(user);

        // ── PENALTY CHECK ─────────────────────────────
        PenaltyService penaltyService = new PenaltyService();
        penaltyService.checkAndApplyPenalties();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
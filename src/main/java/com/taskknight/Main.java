package com.taskknight;

import com.taskknight.db.DatabaseManager;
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
     * Called after login — checks for overdue quests
     * and applies penalties before loading the dashboard.
     */
    public static void runPostLoginChecks() {
        if (!SessionManager.getInstance().isLoggedIn())
            return;

        // Process daily quest resets
        int userId = SessionManager.getInstance()
                .getCurrentUser().getId();

        // Check penalties
        PenaltyService penaltyService =
                new PenaltyService();
        PenaltyService.PenaltyResult result =
                penaltyService.checkAndApplyPenalties();

        if (result.questsFailed() > 0) {
            System.out.println("[Main] Penalties applied: "
                    + result.questsFailed()
                    + " quests failed, -"
                    + result.totalHpLost() + " HP");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
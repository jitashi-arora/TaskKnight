package com.taskknight.controller;
import com.taskknight.Main;
import com.taskknight.service.AuthService;
import com.taskknight.service.AuthService.AuthResult;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * AuthController — handles Login and Register screens.
 *
 * Both Login.fxml and Register.fxml use this same controller.
 * Fields that don't exist in a given screen are simply null
 * and are guarded with null checks.
 */
public class AuthController {

    // ── Injected from FXML ────────────────────────────────────
    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField; // Register only
    @FXML private Label         messageLabel;
    @FXML private Button        loginButton;
    @FXML private Button        registerButton;

    private final AuthService authService = new AuthService();

    // ─────────────────────────────────────────────────────────
    //  LOGIN
    // ─────────────────────────────────────────────────────────

    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        if (loginButton != null)
            loginButton.setDisable(true);

        AuthResult result =
                authService.login(username, password);

        if (result.success()) {
            Main.runPostLoginChecks(); // ← ADD THIS LINE
            showDashboard();
        } else {
            showError(result.message());
            if (loginButton != null)
                loginButton.setDisable(false);
        }
    }

    @FXML
    private void handleRegister() {
        String username = usernameField.getText();
        String password = passwordField.getText();
        String confirm  = confirmPasswordField != null
                ? confirmPasswordField.getText() : "";

        if (registerButton != null)
            registerButton.setDisable(true);

        AuthResult result = authService.register(
                username, password, confirm);

        if (result.success()) {
            Main.runPostLoginChecks(); // ← ADD THIS LINE
            showDashboard();
        } else {
            showError(result.message());
            if (registerButton != null)
                registerButton.setDisable(false);
        }
    }

    // ─────────────────────────────────────────────────────────
    //  REGISTER
    // ─────────────────────────────────────────────────────────



    // ─────────────────────────────────────────────────────────
    //  SCREEN NAVIGATION
    // ─────────────────────────────────────────────────────────

    @FXML
    private void showRegister() {
        loadScreen("/fxml/Register.fxml");
    }

    @FXML
    private void showLogin() {
        loadScreen("/fxml/Login.fxml");
    }

    private void showDashboard() {
        // Dashboard will be built in Phase 3
        // For now, show a placeholder
        loadScreen("/fxml/Dashboard.fxml");
    }

    // ─────────────────────────────────────────────────────────
    //  HELPERS
    // ─────────────────────────────────────────────────────────

    private void showError(String message) {
        if (messageLabel != null) {
            messageLabel.setStyle(
                    "-fx-text-fill: #E05555; -fx-font-size: 13px;");
            messageLabel.setText(message);
        }
    }

    private void showSuccess(String message) {
        if (messageLabel != null) {
            messageLabel.setStyle(
                    "-fx-text-fill: #4CAF82; -fx-font-size: 13px;");
            messageLabel.setText(message);
        }
    }

    private void loadScreen(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(fxmlPath));
            Scene scene = new Scene(loader.load());

            Stage stage = (Stage)
                    usernameField.getScene().getWindow();
            stage.setScene(scene);
            stage.centerOnScreen();

        } catch (IOException e) {
            System.err.println("[Auth] Failed to load screen: "
                    + fxmlPath);
            e.printStackTrace();
        }
    }
}
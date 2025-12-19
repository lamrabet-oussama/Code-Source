package com.oussamalamrabet.hotel.employee.controller;

import com.oussamalamrabet.hotel.common.model.EmployeeUser;
import com.oussamalamrabet.hotel.common.model.Role;
import com.oussamalamrabet.hotel.employee.util.SessionManager;
import com.oussamalamrabet.hotel.employee.service.AuthenticationService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDateTime;

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;

    @FXML
    public void initialize() {
        // Permettre la connexion avec la touche Entrée
        if (passwordField != null) {
            passwordField.setOnKeyPressed(event -> {
                if (event.getCode().toString().equals("ENTER")) {
                    handleLogin();
                }
            });
        }
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        // Masquer le message d'erreur précédent
        hideError();

        // Validation des champs
        if (username.isEmpty() || password.isEmpty()) {
            showError("Veuillez saisir votre nom d'utilisateur et votre mot de passe.");
            return;
        }

        // Désactiver le bouton pendant la connexion
        loginButton.setDisable(true);
        loginButton.setText("Connexion...");

        // Authentification via AuthenticationService
        Platform.runLater(() -> {
            try {
                AuthenticationService authService = AuthenticationService.getInstance();

                if (authService.login(username, password)) {
                    // Connexion réussie, rediriger vers l'interface principale
                    loadMainInterface();
                } else {
                    showError("Nom d'utilisateur ou mot de passe incorrect.");
                }
            } catch (Exception e) {
                showError("Erreur de connexion: " + e.getMessage());
                e.printStackTrace();
            } finally {
                // Réactiver le bouton
                loginButton.setDisable(false);
                loginButton.setText("Se connecter");
            }
        });
    }



    private void loadMainInterface() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Système de Gestion d'Hôtel - Interface Employé");
            stage.setMaximized(true);

        } catch (IOException e) {
            showError("Erreur lors du chargement de l'interface principale: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void showError(String message) {
        if (errorLabel != null) {
            errorLabel.setText(message);
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        }
    }

    private void hideError() {
        if (errorLabel != null) {
            errorLabel.setVisible(false);
            errorLabel.setManaged(false);
        }
    }
}

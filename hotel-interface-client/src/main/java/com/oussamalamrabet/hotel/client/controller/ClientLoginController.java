package com.oussamalamrabet.hotel.client.controller;

import com.oussamalamrabet.hotel.client.util.ClientSessionManager;
import com.oussamalamrabet.hotel.common.model.ClientUser;
import com.oussamalamrabet.hotel.common.service.AuthenticationClientService;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ClientLoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private AuthenticationClientService authService;

    @FXML
    public void initialize() {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            authService = (AuthenticationClientService) registry.lookup("AuthenticationClientService");
        } catch (Exception e) {
            errorLabel.setText("Erreur connexion serveur");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Veuillez remplir tous les champs");
            return;
        }

        try {
            ClientUser user = authService.login(email, password);
            ClientSessionManager sessionManager = ClientSessionManager.getInstance();
            sessionManager.login(user);

            // Configurer le listener d'expiration de session
            sessionManager.setExpirationListener(() -> {
                javafx.application.Platform.runLater(() -> {
                    javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                            javafx.scene.control.Alert.AlertType.WARNING);
                    alert.setTitle("Session expirée");
                    alert.setHeaderText("Votre session a expiré");
                    alert.setContentText("Veuillez vous reconnecter");
                    alert.showAndWait();
                });
            });

            chargerAccueil();

        } catch (Exception e) {
            errorLabel.setText("Identifiants incorrects");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleContinueWithoutLogin() {
        chargerAccueil();
    }

    private void chargerAccueil() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/accueil.fxml"));
            Scene scene = new Scene(loader.load(), 600, 500);

            Stage stage = (Stage) emailField.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("Réservation Hôtel");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}


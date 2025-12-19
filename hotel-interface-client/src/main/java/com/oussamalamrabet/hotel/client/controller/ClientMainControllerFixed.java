package com.oussamalamrabet.hotel.client.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Contrôleur principal pour l'interface client
 */
public class ClientMainControllerFixed {
    private static final Logger logger = LoggerFactory.getLogger(ClientMainControllerFixed.class);

    @FXML private Label welcomeLabel;
    @FXML private Button rechercherButton;
    @FXML private Button reserverButton;
    @FXML private Button mesReservationsButton;
    @FXML private Button profilButton;

    @FXML
    public void initialize() {
        logger.info("Initialisation du contrôleur client principal");
        welcomeLabel.setText("Bienvenue dans notre système de réservation!");
    }

    @FXML
    private void handleRechercher() {
        logger.info("Ouverture de la recherche de chambres");
        try {
            ouvrirNouvelleScene("/fxml/recherche-chambres.fxml", "Recherche de Chambres", 900, 600);
        } catch (Exception e) {
            logger.error("Erreur lors de l'ouverture de la recherche", e);
            showError("Erreur", "Impossible d'ouvrir l'interface de recherche");
        }
    }

    @FXML
    private void handleReserver() {
        logger.info("Ouverture de l'interface de réservation");
        try {
            ouvrirNouvelleScene("/fxml/reservation-client.fxml", "Réserver une Chambre", 1000, 800);
        } catch (Exception e) {
            logger.error("Erreur lors de l'ouverture de la réservation", e);
            showError("Erreur", "Impossible d'ouvrir l'interface de réservation");
        }
    }

    @FXML
    private void handleMesReservations() {
        logger.info("Ouverture de la gestion des réservations");
        try {
            ouvrirNouvelleScene("/fxml/gestion-reservations-client.fxml", "Mes Réservations", 1100, 700);
        } catch (Exception e) {
            logger.error("Erreur lors de l'ouverture de la gestion des réservations", e);
            showError("Erreur", "Impossible d'ouvrir l'interface de gestion des réservations");
        }
    }

    @FXML
    private void handleProfil() {
        logger.info("Ouverture du profil client");
        showInfo("Mon Profil", "Cette fonctionnalité sera bientôt disponible!");
    }

    private void ouvrirNouvelleScene(String fxmlPath, String title, int width, int height) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Scene scene = new Scene(loader.load(), width, height);

        Stage stage = new Stage();
        stage.setTitle(title);
        stage.setScene(scene);
        stage.show();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

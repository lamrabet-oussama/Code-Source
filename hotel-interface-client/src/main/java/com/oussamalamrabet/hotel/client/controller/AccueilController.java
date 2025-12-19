package com.oussamalamrabet.hotel.client.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class AccueilController {

    @FXML
    private void allerRechercherChambres() {
        chargerPage("/fxml/recherche.fxml", "Recherche de Chambres");
    }

    @FXML
    private void allerReserver() {
        chargerPage("/fxml/reservation.fxml", "Réservation");
    }

    @FXML
    private void allerProfil() {
        chargerPage("/fxml/profil.fxml", "Mon Profil");
    }

    private void chargerPage(String fxmlPath, String titre) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Scene scene = new Scene(loader.load(), 800, 600);

            Stage stage = new Stage();
            stage.setTitle(titre);
            stage.setScene(scene);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}


package com.oussamalamrabet.hotel.client.controller;

import com.oussamalamrabet.hotel.client.service.ServiceClientRMI;
import com.oussamalamrabet.hotel.common.model.Chambre;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;

import java.time.LocalDate;
import java.util.List;

public class RechercheController {

    @FXML private DatePicker dateDebutPicker;
    @FXML private DatePicker dateFinPicker;
    @FXML private TableView<Chambre> chambresTable;
    @FXML private Label messageLabel;

    private ServiceClientRMI serviceRMI;

    @FXML
    public void initialize() {
        serviceRMI = new ServiceClientRMI();
    }

    @FXML
    private void rechercher() {
        LocalDate dateDebut = dateDebutPicker.getValue();
        LocalDate dateFin = dateFinPicker.getValue();

        if (dateDebut == null || dateFin == null) {
            messageLabel.setText("Veuillez sélectionner les dates");
            return;
        }

        if (dateFin.isBefore(dateDebut)) {
            messageLabel.setText("La date de fin doit être après la date de début");
            return;
        }

        try {
            List<Chambre> chambres = serviceRMI.getChambresDisponibles(dateDebut, dateFin);
            chambresTable.setItems(FXCollections.observableArrayList(chambres));
            messageLabel.setText(chambres.size() + " chambre(s) disponible(s)");
        } catch (Exception e) {
            messageLabel.setText("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }
}


package com.oussamalamrabet.hotel.client.controller;
import com.oussamalamrabet.hotel.client.service.ServiceClientRMI;
import com.oussamalamrabet.hotel.client.util.ClientSessionManager;
import com.oussamalamrabet.hotel.common.model.*;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import java.time.LocalDate;
import java.util.List;
public class ReservationController {
    @FXML private ComboBox<Chambre> chambreComboBox;
    @FXML private DatePicker dateDebutPicker;
    @FXML private DatePicker dateFinPicker;
    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private TextField telephoneField;
    @FXML private Label messageLabel;
    private ServiceClientRMI serviceRMI;
    private ClientSessionManager sessionManager;
    @FXML
    public void initialize() {
        serviceRMI = new ServiceClientRMI();
        sessionManager = ClientSessionManager.getInstance();
        if (sessionManager.isLoggedIn()) {
            ClientUser user = sessionManager.getCurrentUser();
            nomField.setText(user.getNom());
            prenomField.setText(user.getPrenom());
            emailField.setText(user.getEmail());
            telephoneField.setText(user.getTelephone());
        }
        chargerChambres();
    }
    private void chargerChambres() {
        try {
            LocalDate aujourdhui = LocalDate.now();
            LocalDate dansSeptJours = aujourdhui.plusDays(7);
            List<Chambre> chambres = serviceRMI.getChambresDisponibles(aujourdhui, dansSeptJours);
            chambreComboBox.setItems(FXCollections.observableArrayList(chambres));
        } catch (Exception e) {
            messageLabel.setText("Erreur chargement chambres");
            e.printStackTrace();
        }
    }
    @FXML
    private void confirmerReservation() {
        if (!sessionManager.isLoggedIn()) {
            messageLabel.setText("Session expirée. Veuillez vous reconnecter");
            return;
        }
        if (!sessionManager.hasPermission("RESERVE")) {
            messageLabel.setText("Vous devez être connecté pour réserver");
            return;
        }
        Chambre chambre = chambreComboBox.getValue();
        LocalDate dateDebut = dateDebutPicker.getValue();
        LocalDate dateFin = dateFinPicker.getValue();
        String nom = nomField.getText();
        String prenom = prenomField.getText();
        String email = emailField.getText();
        String telephone = telephoneField.getText();
        if (chambre == null || dateDebut == null || dateFin == null ||
            nom.isEmpty() || prenom.isEmpty() || email.isEmpty()) {
            messageLabel.setText("Veuillez remplir tous les champs obligatoires");
            return;
        }
        if (dateFin.isBefore(dateDebut)) {
            messageLabel.setText("Dates invalides");
            return;
        }
        try {
            Client client = Client.builder()
                    .nom(nom)
                    .prenom(prenom)
                    .email(email)
                    .telephone(telephone)
                    .typeClient(TypeClient.STANDARD)
                    .build();
            Reservation reservation = serviceRMI.reserver(chambre, client, dateDebut, dateFin);
            messageLabel.setText("Réservation confirmée ! ID: " + reservation.getId());
            viderFormulaire();
        } catch (Exception e) {
            messageLabel.setText("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }
    private void viderFormulaire() {
        chambreComboBox.setValue(null);
        dateDebutPicker.setValue(null);
        dateFinPicker.setValue(null);
        nomField.clear();
        prenomField.clear();
        emailField.clear();
        telephoneField.clear();
    }
}

package com.oussamalamrabet.hotel.client.controller;

import com.oussamalamrabet.hotel.common.model.Chambre;
import com.oussamalamrabet.hotel.common.model.Reservation;
import com.oussamalamrabet.hotel.common.service.ChambreService;
import com.oussamalamrabet.hotel.common.service.ReservationService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;

/**
 * Contrôleur principal pour l'interface client
 */
public class ClientMainController {
    private static final Logger logger = LoggerFactory.getLogger(ClientMainController.class);

    private ChambreService chambreService;
    private ReservationService reservationService;
    private ObservableList<Chambre> chambresDisponibles = FXCollections.observableArrayList();

    @FXML
    private DatePicker dateArrivee;

    @FXML
    private DatePicker dateDepart;

    @FXML
    private ComboBox<String> typeChambremboBox;

    @FXML
    private ComboBox<Integer> nombrePersonnesComboBox;

    @FXML
    private ListView<Chambre> chambresListView;

    @FXML
    private TextArea detailsChambreTextArea;

    @FXML
    private TableView<Reservation> mesReservationsTable;

    @FXML
    private Button rechercherButton;

    @FXML
    private Button reserverButton;

    @FXML
    private Label statusLabel;

    @FXML
    public void initialize() {
        logger.info("Initialisation du contrôleur client");

        // Initialiser les ComboBox
        typeChambremboBox.getItems().addAll("Tous", "Simple", "Double", "Suite", "Suite Deluxe", "Familiale");
        typeChambremboBox.setValue("Tous");

        nombrePersonnesComboBox.getItems().addAll(1, 2, 3, 4, 5, 6);
        nombrePersonnesComboBox.setValue(2);

        // Initialiser les dates par défaut
        dateArrivee.setValue(LocalDate.now().plusDays(1));
        dateDepart.setValue(LocalDate.now().plusDays(3));

        // Listener pour la sélection de chambre
        chambresListView.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> afficherDetailsChambre(newValue)
        );

        connectToRMIServer();
    }

    private void connectToRMIServer() {
        try {
            java.rmi.registry.Registry registry = java.rmi.registry.LocateRegistry.getRegistry("localhost", 1099);

            chambreService = (ChambreService) registry.lookup("GestionChambresRMI");
            reservationService = (ReservationService) registry.lookup("GestionReservationsRMI");

            statusLabel.setText("Connecté au serveur");
            logger.info("Connexion au serveur RMI établie");
        } catch (Exception e) {
            logger.error("Erreur de connexion au serveur RMI", e);
            statusLabel.setText("Erreur de connexion au serveur");
            showError("Erreur de connexion", "Impossible de se connecter au serveur de réservation");
        }
    }

    @FXML
    private void handleRechercher() {
        try {
            logger.info("Recherche de chambres disponibles");

            LocalDate debut = dateArrivee.getValue();
            LocalDate fin = dateDepart.getValue();

            if (debut == null || fin == null) {
                showError("Erreur", "Veuillez sélectionner les dates");
                return;
            }

            if (fin.isBefore(debut)) {
                showError("Erreur", "La date de départ doit être après la date d'arrivée");
                return;
            }

            var chambres = chambreService.getChambresDisponiblesPourPeriode(debut, fin);

            chambresDisponibles.clear();
            if (chambres != null && !chambres.isEmpty()) {
                chambresDisponibles.addAll(chambres);
            }
            chambresListView.setItems(chambresDisponibles);

            int nombreChambres = (chambres != null) ? chambres.size() : 0;
            statusLabel.setText(nombreChambres + " chambre(s) disponible(s)");
            logger.info("Trouvé {} chambres disponibles", nombreChambres);

        } catch (Exception e) {
            logger.error("Erreur lors de la recherche", e);
            showError("Erreur", "Impossible de rechercher les chambres disponibles");
        }
    }

    @FXML
    private void handleReserver() {
        Chambre chambreSelectionnee = chambresListView.getSelectionModel().getSelectedItem();

        if (chambreSelectionnee == null) {
            showError("Erreur", "Veuillez sélectionner une chambre");
            return;
        }

        try {
            logger.info("Création de réservation pour la chambre {}", chambreSelectionnee.getNumero());

            // TODO: Ouvrir un dialogue pour les informations du client
            // et créer la réservation

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Réservation");
            alert.setHeaderText("Demande de réservation");
            alert.setContentText("La fonctionnalité de réservation sera bientôt disponible.\n" +
                    "Veuillez contacter la réception pour effectuer votre réservation.");
            alert.showAndWait();

        } catch (Exception e) {
            logger.error("Erreur lors de la réservation", e);
            showError("Erreur", "Impossible de créer la réservation");
        }
    }

    @FXML
    private void handleAnnulerReservation() {
        logger.info("Annulation de réservation");
        // TODO: Implémenter l'annulation de réservation
    }

    private void afficherDetailsChambre(Chambre chambre) {
        if (chambre == null) {
            detailsChambreTextArea.clear();
            return;
        }

        String details = "Chambre N° " + chambre.getNumero() + "\n\n" +
                         "Type: " + chambre.getType().getLibelle() + "\n" +
                         "Prix par nuit: " + chambre.getPrixParNuit() + " MAD\n" +
                         "Capacité: " + chambre.getCapacite() + " personne(s)\n" +
                         "Étage: " + chambre.getEtage() + "\n\n" +
                         "Description:\n" + chambre.getDescription();

        detailsChambreTextArea.setText(details);
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}


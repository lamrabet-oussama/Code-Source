package com.oussamalamrabet.hotel.client.controller;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.common.service.ReservationService;
import com.oussamalamrabet.hotel.common.service.ChambreService;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Contrôleur pour la gestion des réservations côté client (modification/annulation)
 */
public class GestionReservationsClientController {
    private static final Logger logger = LoggerFactory.getLogger(GestionReservationsClientController.class);

    @FXML private TextField emailRechercheField;
    @FXML private Button rechercherReservationsButton;
    @FXML private Label statusLabel;
    @FXML private ProgressIndicator loadingIndicator;

    @FXML private TableView<Reservation> reservationsTable;
    @FXML private TableColumn<Reservation, String> numeroColumn;
    @FXML private TableColumn<Reservation, String> chambreColumn;
    @FXML private TableColumn<Reservation, String> dateDebutColumn;
    @FXML private TableColumn<Reservation, String> dateFinColumn;
    @FXML private TableColumn<Reservation, String> statutColumn;
    @FXML private TableColumn<Reservation, String> montantColumn;

    @FXML private Button modifierButton;
    @FXML private Button annulerButton;
    @FXML private Button detailsButton;

    // Modification d'une réservation
    @FXML private Label reservationInfoLabel;
    @FXML private DatePicker nouvelleDateArrivee;
    @FXML private DatePicker nouvelleDateDepart;
    @FXML private ComboBox<Chambre> nouvelleChambreCombo;
    @FXML private TextArea nouveauxCommentaires;
    @FXML private Button confirmerModificationButton;
    @FXML private Button annulerModificationButton;

    private ObservableList<Reservation> reservationsData;
    private Reservation reservationSelectionnee;

    // Services RMI
    private ReservationService reservationService;
    private ChambreService chambreService;

    @FXML
    public void initialize() {
        logger.info("Initialisation du contrôleur de gestion des réservations client");

        reservationsData = FXCollections.observableArrayList();
        reservationsTable.setItems(reservationsData);

        initializeComponents();
        connectToRMIServices();
        setupEventHandlers();
    }

    private void initializeComponents() {
        setupReservationsTable();

        // État initial de l'interface
        modifierButton.setDisable(true);
        annulerButton.setDisable(true);
        detailsButton.setDisable(true);
        confirmerModificationButton.setDisable(true);
        loadingIndicator.setVisible(false);

        // Cacher le panneau de modification
        cachePanneauModification();
    }

    private void setupReservationsTable() {
        numeroColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty("#" + cellData.getValue().getId()));

        chambreColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty("Chambre " + cellData.getValue().getChambre().getNumero()));

        dateDebutColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getDateDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));

        dateFinColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getDateFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));

        statutColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getStatut().getLibelle()));

        montantColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(String.format("%.2f MAD", cellData.getValue().getMontantTotal().doubleValue())));

        // Styling des lignes selon le statut
        reservationsTable.setRowFactory(tv -> new TableRow<Reservation>() {
            @Override
            protected void updateItem(Reservation reservation, boolean empty) {
                super.updateItem(reservation, empty);
                if (empty || reservation == null) {
                    setStyle("");
                } else {
                    switch (reservation.getStatut()) {
                        case EN_ATTENTE:
                            setStyle("-fx-background-color: #fff3cd;");
                            break;
                        case CONFIRMEE:
                            setStyle("-fx-background-color: #d4edda;");
                            break;
                        case ANNULEE:
                            setStyle("-fx-background-color: #f8d7da;");
                            break;
                        case TERMINEE:
                            setStyle("-fx-background-color: #e2e3e5;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });
    }

    private void connectToRMIServices() {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            reservationService = (ReservationService) registry.lookup("GestionReservationsRMI");
            chambreService = (ChambreService) registry.lookup("GestionChambresRMI");

            statusLabel.setText("✅ Connecté au système de réservation");
            statusLabel.setStyle("-fx-text-fill: green;");

        } catch (Exception e) {
            logger.error("Erreur connexion RMI", e);
            statusLabel.setText("❌ Erreur de connexion au serveur");
            statusLabel.setStyle("-fx-text-fill: red;");

            showError("Erreur de connexion",
                     "Impossible de se connecter au système de réservation.\n" +
                     "Veuillez vérifier que le serveur est démarré.");
        }
    }

    private void setupEventHandlers() {
        // Sélection dans la table
        reservationsTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                reservationSelectionnee = newValue;
                updateButtonStates();
            });

        // Validation des nouvelles dates
        nouvelleDateArrivee.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && nouvelleDateDepart.getValue() != null) {
                validerNouvelleDates();
            }
        });

        nouvelleDateDepart.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && nouvelleDateArrivee.getValue() != null) {
                validerNouvelleDates();
            }
        });
    }

    @FXML
    private void handleRechercherReservations() {
        String email = emailRechercheField.getText();
        if (email == null || email.trim().isEmpty()) {
            showError("Email requis", "Veuillez saisir votre adresse email pour rechercher vos réservations");
            emailRechercheField.requestFocus();
            return;
        }

        rechercherReservationsButton.setDisable(true);
        loadingIndicator.setVisible(true);
        statusLabel.setText("🔍 Recherche de vos réservations...");
        statusLabel.setStyle("-fx-text-fill: blue;");

        new Thread(() -> {
            try {
                // Rechercher le client par email
                List<Reservation> toutesReservations = reservationService.getAllReservations();
                List<Reservation> reservationsClient = toutesReservations.stream()
                    .filter(r -> r.getClient().getEmail().equalsIgnoreCase(email.trim()))
                    .toList();

                Platform.runLater(() -> {
                    rechercherReservationsButton.setDisable(false);
                    loadingIndicator.setVisible(false);

                    reservationsData.clear();
                    reservationsData.addAll(reservationsClient);

                    if (reservationsClient.isEmpty()) {
                        statusLabel.setText("❌ Aucune réservation trouvée pour " + email);
                        statusLabel.setStyle("-fx-text-fill: orange;");
                    } else {
                        statusLabel.setText("✅ " + reservationsClient.size() + " réservation(s) trouvée(s)");
                        statusLabel.setStyle("-fx-text-fill: green;");
                    }

                    cachePanneauModification();
                });

            } catch (RemoteException e) {
                logger.error("Erreur recherche réservations", e);
                Platform.runLater(() -> {
                    rechercherReservationsButton.setDisable(false);
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("❌ Erreur lors de la recherche");
                    statusLabel.setStyle("-fx-text-fill: red;");
                    showError("Erreur de recherche",
                             "Impossible de rechercher les réservations: " + e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    private void handleModifier() {
        if (reservationSelectionnee == null) return;

        // Vérifier si la modification est possible
        if (!peutEtreModifiee(reservationSelectionnee)) {
            showError("Modification impossible",
                     "Cette réservation ne peut pas être modifiée.\n" +
                     "Seules les réservations EN_ATTENTE ou CONFIRMEE peuvent être modifiées.");
            return;
        }

        afficherPanneauModification();
    }

    @FXML
    private void handleAnnuler() {
        if (reservationSelectionnee == null) return;

        // Vérifier si l'annulation est possible
        if (!peutEtreAnnulee(reservationSelectionnee)) {
            showError("Annulation impossible",
                     "Cette réservation ne peut pas être annulée.\n" +
                     "Réservations terminées ou déjà annulées ne peuvent pas être annulées.");
            return;
        }

        // Dialogue de confirmation
        Alert confirmation = new Alert(AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmer l'annulation");
        confirmation.setHeaderText("Annuler la réservation #" + reservationSelectionnee.getId());

        String message = String.format(
            "Êtes-vous sûr de vouloir annuler cette réservation ?\n\n" +
            "Chambre: %s\n" +
            "Période: %s au %s\n" +
            "Montant: %.2f MAD\n\n" +
            "Cette action est irréversible.",
            reservationSelectionnee.getChambre().getNumero(),
            reservationSelectionnee.getDateDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            reservationSelectionnee.getDateFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            reservationSelectionnee.getMontantTotal().doubleValue()
        );

        confirmation.setContentText(message);

        // Demander le motif d'annulation
        TextInputDialog motifDialog = new TextInputDialog();
        motifDialog.setTitle("Motif d'annulation");
        motifDialog.setHeaderText("Veuillez préciser le motif d'annulation");
        motifDialog.setContentText("Motif:");

        Optional<String> motifResult = motifDialog.showAndWait();
        if (motifResult.isEmpty()) {
            return; // Annulation annulée
        }

        Optional<ButtonType> result = confirmation.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            procederAnnulation(motifResult.get());
        }
    }

    @FXML
    private void handleDetails() {
        if (reservationSelectionnee == null) return;

        afficherDetailsReservation(reservationSelectionnee);
    }

    @FXML
    private void handleConfirmerModification() {
        if (!validerModification()) {
            return;
        }

        confirmerModificationButton.setDisable(true);
        loadingIndicator.setVisible(true);
        statusLabel.setText("💾 Modification de la réservation...");
        statusLabel.setStyle("-fx-text-fill: blue;");

        new Thread(() -> {
            try {
                // Créer la réservation modifiée
                Reservation reservationModifiee = Reservation.builder()
                    .id(reservationSelectionnee.getId())
                    .client(reservationSelectionnee.getClient())
                    .chambre(nouvelleChambreCombo.getValue())
                    .dateDebut(nouvelleDateArrivee.getValue())
                    .dateFin(nouvelleDateDepart.getValue())
                    .nombrePersonnes(reservationSelectionnee.getNombrePersonnes())
                    .statut(reservationSelectionnee.getStatut())
                    .dateCreation(reservationSelectionnee.getDateCreation())
                    .commentaires(nouveauxCommentaires.getText().trim())
                    .build();

                // Utiliser la méthode avec validation
                Reservation reservationSauvee = reservationService.modifierReservationAvecValidation(reservationModifiee);

                Platform.runLater(() -> {
                    confirmerModificationButton.setDisable(false);
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("✅ Réservation modifiée avec succès!");
                    statusLabel.setStyle("-fx-text-fill: green;");

                    // Actualiser la liste
                    actualiserReservation(reservationSauvee);
                    cachePanneauModification();

                    showSuccess("Modification réussie",
                               "Votre réservation a été modifiée avec succès!");
                });

            } catch (RemoteException e) {
                logger.error("Erreur modification réservation", e);
                Platform.runLater(() -> {
                    confirmerModificationButton.setDisable(false);
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("❌ Erreur lors de la modification");
                    statusLabel.setStyle("-fx-text-fill: red;");

                    showError("Erreur de modification",
                             "Impossible de modifier la réservation:\n" + e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    private void handleAnnulerModification() {
        cachePanneauModification();
    }

    private void updateButtonStates() {
        boolean reservationSelected = reservationSelectionnee != null;

        detailsButton.setDisable(!reservationSelected);
        modifierButton.setDisable(!reservationSelected || !peutEtreModifiee(reservationSelectionnee));
        annulerButton.setDisable(!reservationSelected || !peutEtreAnnulee(reservationSelectionnee));
    }

    private boolean peutEtreModifiee(Reservation reservation) {
        if (reservation == null) return false;

        StatutReservation statut = reservation.getStatut();
        return statut == StatutReservation.EN_ATTENTE || statut == StatutReservation.CONFIRMEE;
    }

    private boolean peutEtreAnnulee(Reservation reservation) {
        if (reservation == null) return false;

        StatutReservation statut = reservation.getStatut();
        return statut != StatutReservation.ANNULEE && statut != StatutReservation.TERMINEE;
    }

    private void afficherPanneauModification() {
        // Pré-remplir les champs avec les valeurs actuelles
        nouvelleDateArrivee.setValue(reservationSelectionnee.getDateDebut());
        nouvelleDateDepart.setValue(reservationSelectionnee.getDateFin());
        nouveauxCommentaires.setText(reservationSelectionnee.getCommentaires());

        reservationInfoLabel.setText("Modification de la réservation #" + reservationSelectionnee.getId());

        // Charger les chambres disponibles
        chargerChambresDisponibles();

        // Afficher le panneau
        confirmerModificationButton.getParent().setVisible(true);
    }

    private void cachePanneauModification() {
        if (confirmerModificationButton.getParent() != null) {
            confirmerModificationButton.getParent().setVisible(false);
        }
    }

    private void chargerChambresDisponibles() {
        new Thread(() -> {
            try {
                List<Chambre> toutesChambres = chambreService.getAllChambres();

                // Filtrer les chambres disponibles pour la nouvelle période
                LocalDate debut = nouvelleDateArrivee.getValue();
                LocalDate fin = nouvelleDateDepart.getValue();

                List<Chambre> chambresDisponibles = toutesChambres.stream()
                    .filter(chambre -> {
                        try {
                            // Vérifier si disponible (en excluant la réservation courante)
                            List<Reservation> conflits = reservationService.getReservationsConflictuelles(
                                chambre.getId(), debut, fin);

                            return conflits.stream()
                                .noneMatch(r -> !r.getId().equals(reservationSelectionnee.getId()));

                        } catch (RemoteException e) {
                            return false;
                        }
                    })
                    .toList();

                Platform.runLater(() -> {
                    nouvelleChambreCombo.setItems(FXCollections.observableArrayList(chambresDisponibles));
                    nouvelleChambreCombo.setValue(reservationSelectionnee.getChambre());

                    // Converter pour affichage
                    nouvelleChambreCombo.setConverter(new javafx.util.StringConverter<Chambre>() {
                        @Override
                        public String toString(Chambre chambre) {
                            return chambre != null ?
                                "Chambre " + chambre.getNumero() + " (" + chambre.getType().getLibelle() + ")" :
                                "";
                        }

                        @Override
                        public Chambre fromString(String string) {
                            return null;
                        }
                    });
                });

            } catch (RemoteException e) {
                logger.error("Erreur chargement chambres", e);
            }
        }).start();
    }

    private boolean validerModification() {
        if (nouvelleDateArrivee.getValue() == null || nouvelleDateDepart.getValue() == null) {
            showError("Dates manquantes", "Veuillez sélectionner les nouvelles dates");
            return false;
        }

        if (nouvelleChambreCombo.getValue() == null) {
            showError("Chambre manquante", "Veuillez sélectionner une chambre");
            return false;
        }

        return validerNouvelleDates();
    }

    private boolean validerNouvelleDates() {
        LocalDate debut = nouvelleDateArrivee.getValue();
        LocalDate fin = nouvelleDateDepart.getValue();

        if (debut == null || fin == null) return true;

        if (debut.isBefore(LocalDate.now())) {
            showError("Date invalide", "La nouvelle date d'arrivée ne peut pas être dans le passé");
            return false;
        }

        if (debut.isAfter(fin) || debut.equals(fin)) {
            showError("Dates invalides", "La date de départ doit être postérieure à la date d'arrivée");
            return false;
        }

        long nuits = ChronoUnit.DAYS.between(debut, fin);
        if (nuits > 30) {
            showError("Séjour trop long", "La durée maximale d'un séjour est de 30 nuits");
            return false;
        }

        // Recharger les chambres si les dates ont changé
        if (!debut.equals(reservationSelectionnee.getDateDebut()) ||
            !fin.equals(reservationSelectionnee.getDateFin())) {
            chargerChambresDisponibles();
        }

        return true;
    }

    private void procederAnnulation(String motif) {
        loadingIndicator.setVisible(true);
        statusLabel.setText("🚫 Annulation de la réservation...");
        statusLabel.setStyle("-fx-text-fill: red;");

        new Thread(() -> {
            try {
                Reservation reservationAnnulee = reservationService.annulerReservationAvecValidation(
                    reservationSelectionnee.getId(), motif);

                Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("✅ Réservation annulée avec succès");
                    statusLabel.setStyle("-fx-text-fill: green;");

                    // Actualiser la liste
                    actualiserReservation(reservationAnnulee);

                    showSuccess("Annulation réussie",
                               "Votre réservation a été annulée avec succès.");
                });

            } catch (RemoteException e) {
                logger.error("Erreur annulation réservation", e);
                Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("❌ Erreur lors de l'annulation");
                    statusLabel.setStyle("-fx-text-fill: red;");

                    showError("Erreur d'annulation",
                             "Impossible d'annuler la réservation:\n" + e.getMessage());
                });
            }
        }).start();
    }

    private void actualiserReservation(Reservation reservationMiseAJour) {
        for (int i = 0; i < reservationsData.size(); i++) {
            if (reservationsData.get(i).getId().equals(reservationMiseAJour.getId())) {
                reservationsData.set(i, reservationMiseAJour);
                break;
            }
        }
        updateButtonStates();
    }

    private void afficherDetailsReservation(Reservation reservation) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Détails de la réservation");
        alert.setHeaderText("Réservation #" + reservation.getId());

        String details = String.format(
            "Client: %s %s\n" +
            "Email: %s\n" +
            "Téléphone: %s\n\n" +
            "Chambre: %s (%s)\n" +
            "Étage: %d\n" +
            "Capacité: %d personnes\n\n" +
            "Date d'arrivée: %s\n" +
            "Date de départ: %s\n" +
            "Nombre de nuits: %d\n" +
            "Nombre de personnes: %d\n\n" +
            "Montant total: %.2f MAD\n" +
            "Statut: %s\n\n" +
            "Date de création: %s\n" +
            "Commentaires: %s",
            reservation.getClient().getPrenom(),
            reservation.getClient().getNom(),
            reservation.getClient().getEmail(),
            reservation.getClient().getTelephone() != null ? reservation.getClient().getTelephone() : "Non renseigné",
            reservation.getChambre().getNumero(),
            reservation.getChambre().getType().getLibelle(),
            reservation.getChambre().getEtage(),
            reservation.getChambre().getCapacite(),
            reservation.getDateDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            reservation.getDateFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin()),
            reservation.getNombrePersonnes(),
            reservation.getMontantTotal().doubleValue(),
            reservation.getStatut().getLibelle(),
            reservation.getDateCreation().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")),
            reservation.getCommentaires() != null ? reservation.getCommentaires() : "Aucun"
        );

        alert.setContentText(details);
        alert.showAndWait();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

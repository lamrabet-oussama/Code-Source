package com.oussamalamrabet.hotel.employee.controller;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.employee.service.RMIClientService;
import com.oussamalamrabet.hotel.employee.util.ClientsUtil;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.rmi.RemoteException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Contrôleur pour la gestion complète des réservations côté employé
 */
public class GestionReservationsEmployeController {
    private static final Logger logger = LoggerFactory.getLogger(GestionReservationsEmployeController.class);

    // Filtres et recherche
    @FXML private ComboBox<StatutReservation> filtreStatutCombo;
    @FXML private DatePicker filtreDebutDate;
    @FXML private DatePicker filtreFinDate;
    @FXML private TextField rechercheClientField;
    @FXML private Button actualiserButton;
    @FXML private Button exporterButton;

    // Table des réservations
    @FXML private TableView<Reservation> reservationsTable;
    @FXML private TableColumn<Reservation, String> idColumn;
    @FXML private TableColumn<Reservation, String> clientColumn;
    @FXML private TableColumn<Reservation, String> emailColumn;
    @FXML private TableColumn<Reservation, String> chambreColumn;
    @FXML private TableColumn<Reservation, String> dateDebutColumn;
    @FXML private TableColumn<Reservation, String> dateFinColumn;
    @FXML private TableColumn<Reservation, String> dureeColumn;
    @FXML private TableColumn<Reservation, String> statutColumn;
    @FXML private TableColumn<Reservation, String> montantColumn;
    @FXML private TableColumn<Reservation, String> dateCreationColumn;

    // Actions sur les réservations
    @FXML private Button voirDetailsButton;
    @FXML private Button modifierReservationButton;
    @FXML private Button confirmerButton;
    @FXML private Button annulerReservationButton;
    @FXML private Button checkInButton;
    @FXML private Button checkOutButton;

    // Statistiques
    @FXML private Label totalReservationsLabel;
    @FXML private Label reservationsAujourdhuiLabel;
    @FXML private Label checkInsAujourdhuiLabel;
    @FXML private Label checkOutsAujourdhuiLabel;
    @FXML private Label chiffreAffairesLabel;

    // Panneau de modification
    @FXML private VBox panneauModification;
    @FXML private Label infoReservationLabel;
    @FXML private DatePicker nouvelleDateDebut;
    @FXML private DatePicker nouvelleDateFin;
    @FXML private ComboBox<Chambre> nouvelleChambreCombo;
    @FXML private ComboBox<StatutReservation> nouveauStatutCombo;
    @FXML private TextArea nouveauxCommentaires;
    @FXML private Button sauvegarderButton;
    @FXML private Button annulerModificationButton;

    @FXML private Label statusLabel;
    @FXML private ProgressIndicator loadingIndicator;

    private ObservableList<Reservation> reservationsData;
    private ObservableList<Reservation> reservationsFiltrees;
    private Reservation reservationSelectionnee;
    private RMIClientService rmiService;

    @FXML
    public void initialize() {
        logger.info("Initialisation du contrôleur de gestion des réservations employé");

        reservationsData = FXCollections.observableArrayList();
        reservationsFiltrees = FXCollections.observableArrayList();
        reservationsTable.setItems(reservationsFiltrees);

        initializeComponents();
        setupEventHandlers();
        connectToRMI();
        chargerReservations();
    }

    private void initializeComponents() {
        setupTable();
        setupFilters();
        setupButtons();

        // Cacher le panneau de modification
        if (panneauModification != null) {
            panneauModification.setVisible(false);
        }
        if (loadingIndicator != null) {
            loadingIndicator.setVisible(false);
        }
    }

    private void setupTable() {
        idColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty("#" + cellData.getValue().getId()));

        clientColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(ClientsUtil.formatNomComplet(cellData.getValue().getClient())));

        emailColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getClient().getEmail()));

        chambreColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty("Ch. " + cellData.getValue().getChambre().getNumero()));

        dateDebutColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getDateDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));

        dateFinColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getDateFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));

        dureeColumn.setCellValueFactory(cellData -> {
            long nuits = ChronoUnit.DAYS.between(
                cellData.getValue().getDateDebut(),
                cellData.getValue().getDateFin());
            return new SimpleStringProperty(nuits + " nuit" + (nuits > 1 ? "s" : ""));
        });

        statutColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getStatut().getLibelle()));

        montantColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(String.format("%.2f MAD", cellData.getValue().getMontantTotal().doubleValue())));

        dateCreationColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getDateCreation().format(DateTimeFormatter.ofPattern("dd/MM HH:mm"))));

        // Styling des lignes selon le statut
        reservationsTable.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Reservation reservation, boolean empty) {
                super.updateItem(reservation, empty);
                if (empty || reservation == null) {
                    setStyle("");
                } else {
                    switch (reservation.getStatut()) {
                        case EN_ATTENTE -> setStyle("-fx-background-color: #fff3cd;");
                        case CONFIRMEE -> setStyle("-fx-background-color: #d1ecf1;");
                        case EN_COURS -> setStyle("-fx-background-color: #d4edda;");
                        case TERMINEE -> setStyle("-fx-background-color: #e2e3e5;");
                        case ANNULEE -> setStyle("-fx-background-color: #f8d7da;");
                        default -> setStyle("");
                    }
                }
            }
        });
    }

    private void setupFilters() {
        // ComboBox des statuts
        filtreStatutCombo.setItems(FXCollections.observableArrayList(StatutReservation.values()));
        filtreStatutCombo.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(StatutReservation statut) {
                return statut != null ? statut.getLibelle() : "Tous";
            }

            @Override
            public StatutReservation fromString(String string) {
                return null;
            }
        });

        // ComboBox des nouveaux statuts (pour modification)
        nouveauStatutCombo.setItems(FXCollections.observableArrayList(StatutReservation.values()));
        nouveauStatutCombo.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(StatutReservation statut) {
                return statut != null ? statut.getLibelle() : "";
            }

            @Override
            public StatutReservation fromString(String string) {
                return null;
            }
        });
    }

    private void setupButtons() {
        voirDetailsButton.setDisable(true);
        modifierReservationButton.setDisable(true);
        confirmerButton.setDisable(true);
        annulerReservationButton.setDisable(true);
        checkInButton.setDisable(true);
        checkOutButton.setDisable(true);
    }

    private void setupEventHandlers() {
        reservationsTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                reservationSelectionnee = newValue;
                updateButtonStates();
            });

        filtreStatutCombo.valueProperty().addListener((obs, oldVal, newVal) -> appliquerFiltres());
        filtreDebutDate.valueProperty().addListener((obs, oldVal, newVal) -> appliquerFiltres());
        filtreFinDate.valueProperty().addListener((obs, oldVal, newVal) -> appliquerFiltres());
        rechercheClientField.textProperty().addListener((obs, oldVal, newVal) -> appliquerFiltres());

        nouvelleDateDebut.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && nouvelleDateFin.getValue() != null) {
                validerNouvellesDates();
            }
        });
        nouvelleDateFin.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && nouvelleDateDebut.getValue() != null) {
                validerNouvellesDates();
            }
        });
    }

    private void connectToRMI() {
        try {
            rmiService = RMIClientService.getInstance();
            statusLabel.setText("✅ Connecté au système RMI");
            statusLabel.setStyle("-fx-text-fill: green;");
        } catch (Exception e) {
            logger.error("Erreur connexion RMI", e);
            statusLabel.setText("❌ Erreur de connexion RMI");
            statusLabel.setStyle("-fx-text-fill: red;");
            showError("Erreur RMI", "Impossible de se connecter au serveur RMI");
        }
    }

    @FXML
    private void handleActualiser() {
        chargerReservations();
    }

    @FXML
    private void handleExporter() {
        showInfo("Export", "Fonctionnalité d'export sera bientôt disponible");
    }

    @FXML
    private void handleVoirDetails() {
        if (reservationSelectionnee == null) return;
        afficherDetailsReservation(reservationSelectionnee);
    }

    @FXML
    private void handleModifierReservation() {
        if (reservationSelectionnee == null) return;
        afficherPanneauModification();
    }

    @FXML
    private void handleConfirmer() {
        if (reservationSelectionnee == null) return;
        changerStatutReservation(reservationSelectionnee, StatutReservation.CONFIRMEE);
    }

    @FXML
    private void handleAnnulerReservation() {
        if (reservationSelectionnee == null) return;

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Annulation de réservation");
        dialog.setHeaderText("Annuler la réservation #" + reservationSelectionnee.getId());
        dialog.setContentText("Motif d'annulation:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            annulerReservation(reservationSelectionnee, result.get());
        }
    }

    @FXML
    private void handleCheckIn() {
        if (reservationSelectionnee == null) return;
        changerStatutReservation(reservationSelectionnee, StatutReservation.EN_COURS);
    }

    @FXML
    private void handleCheckOut() {
        if (reservationSelectionnee == null) return;
        changerStatutReservation(reservationSelectionnee, StatutReservation.TERMINEE);
    }

    @FXML
    private void handleSauvegarder() {
        if (!validerModification()) return;
        sauvegarderModification();
    }

    @FXML
    private void handleAnnulerModification() {
        panneauModification.setVisible(false);
    }

    private void chargerReservations() {
        actualiserButton.setDisable(true);
        loadingIndicator.setVisible(true);
        statusLabel.setText("🔄 Chargement des réservations...");
        statusLabel.setStyle("-fx-text-fill: blue;");

        new Thread(() -> {
            try {
                List<Reservation> reservations = rmiService.getReservationService().getAllReservations();

                Platform.runLater(() -> {
                    reservationsData.clear();
                    reservationsData.addAll(reservations);
                    appliquerFiltres();
                    calculerStatistiques();

                    actualiserButton.setDisable(false);
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("✅ " + reservations.size() + " réservation(s) chargée(s)");
                    statusLabel.setStyle("-fx-text-fill: green;");
                });

            } catch (RemoteException e) {
                logger.error("Erreur chargement réservations", e);
                Platform.runLater(() -> {
                    actualiserButton.setDisable(false);
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("❌ Erreur de chargement");
                    statusLabel.setStyle("-fx-text-fill: red;");
                    showError("Erreur", "Impossible de charger les réservations: " + e.getMessage());
                });
            }
        }).start();
    }

    private void appliquerFiltres() {
        if (reservationsData.isEmpty()) return;

        List<Reservation> filtrees = reservationsData.stream()
            .filter(r -> filtreStatutCombo.getValue() == null || r.getStatut() == filtreStatutCombo.getValue())
            .filter(r -> filtreDebutDate.getValue() == null || !r.getDateDebut().isBefore(filtreDebutDate.getValue()))
            .filter(r -> filtreFinDate.getValue() == null || !r.getDateFin().isAfter(filtreFinDate.getValue()))
            .filter(r -> rechercheClientField.getText() == null || rechercheClientField.getText().trim().isEmpty() ||
                        ClientsUtil.formatNomComplet(r.getClient()).toLowerCase().contains(rechercheClientField.getText().toLowerCase()) ||
                        r.getClient().getEmail().toLowerCase().contains(rechercheClientField.getText().toLowerCase()))
            .collect(Collectors.toList());

        reservationsFiltrees.clear();
        reservationsFiltrees.addAll(filtrees);
    }

    private void calculerStatistiques() {
        if (reservationsData.isEmpty()) return;

        LocalDate aujourd = LocalDate.now();

        totalReservationsLabel.setText(String.valueOf(reservationsData.size()));

        long reservationsAujourdhui = reservationsData.stream()
            .filter(r -> r.getDateDebut().equals(aujourd) || r.getDateFin().equals(aujourd))
            .count();
        reservationsAujourdhuiLabel.setText(String.valueOf(reservationsAujourdhui));

        long checkInsAujourdhui = reservationsData.stream()
            .filter(r -> r.getDateDebut().equals(aujourd))
            .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE)
            .count();
        checkInsAujourdhuiLabel.setText(String.valueOf(checkInsAujourdhui));

        long checkOutsAujourdhui = reservationsData.stream()
            .filter(r -> r.getDateFin().equals(aujourd))
            .filter(r -> r.getStatut() == StatutReservation.EN_COURS)
            .count();
        checkOutsAujourdhuiLabel.setText(String.valueOf(checkOutsAujourdhui));

        double chiffreAffaires = reservationsData.stream()
            .filter(r -> r.getStatut() != StatutReservation.ANNULEE)
            .mapToDouble(r -> r.getMontantTotal().doubleValue())
            .sum();
        chiffreAffairesLabel.setText(String.format("%.2f MAD", chiffreAffaires));
    }

    private void updateButtonStates() {
        boolean selected = reservationSelectionnee != null;

        voirDetailsButton.setDisable(!selected);
        modifierReservationButton.setDisable(!selected);

        if (selected) {
            StatutReservation statut = reservationSelectionnee.getStatut();

            confirmerButton.setDisable(statut != StatutReservation.EN_ATTENTE);
            checkInButton.setDisable(statut != StatutReservation.CONFIRMEE ||
                                   !reservationSelectionnee.getDateDebut().equals(LocalDate.now()));
            checkOutButton.setDisable(statut != StatutReservation.EN_COURS);
            annulerReservationButton.setDisable(statut == StatutReservation.TERMINEE ||
                                               statut == StatutReservation.ANNULEE);
        } else {
            confirmerButton.setDisable(true);
            checkInButton.setDisable(true);
            checkOutButton.setDisable(true);
            annulerReservationButton.setDisable(true);
        }
    }

    private void afficherPanneauModification() {
        nouvelleDateDebut.setValue(reservationSelectionnee.getDateDebut());
        nouvelleDateFin.setValue(reservationSelectionnee.getDateFin());
        nouveauStatutCombo.setValue(reservationSelectionnee.getStatut());
        nouveauxCommentaires.setText(reservationSelectionnee.getCommentaires());

        infoReservationLabel.setText("Modification réservation #" + reservationSelectionnee.getId() +
                                   " - " + ClientsUtil.formatNomComplet(reservationSelectionnee.getClient()));

        chargerChambresDisponibles();

        panneauModification.setVisible(true);
    }

    private void chargerChambresDisponibles() {
        new Thread(() -> {
            try {
                List<Chambre> toutesChambres = rmiService.getChambreService().getAllChambres();

                Platform.runLater(() -> {
                    nouvelleChambreCombo.setItems(FXCollections.observableArrayList(toutesChambres));
                    nouvelleChambreCombo.setValue(reservationSelectionnee.getChambre());

                    nouvelleChambreCombo.setConverter(new javafx.util.StringConverter<>() {
                        @Override
                        public String toString(Chambre chambre) {
                            return chambre != null ?
                                "Chambre " + chambre.getNumero() + " (" + chambre.getType().getLibelle() + ")" : "";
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
        if (nouvelleDateDebut.getValue() == null || nouvelleDateFin.getValue() == null) {
            showError("Dates manquantes", "Veuillez sélectionner les dates");
            return false;
        }

        if (nouvelleChambreCombo.getValue() == null) {
            showError("Chambre manquante", "Veuillez sélectionner une chambre");
            return false;
        }

        if (nouveauStatutCombo.getValue() == null) {
            showError("Statut manquant", "Veuillez sélectionner un statut");
            return false;
        }

        return validerNouvellesDates();
    }

    private boolean validerNouvellesDates() {
        LocalDate debut = nouvelleDateDebut.getValue();
        LocalDate fin = nouvelleDateFin.getValue();

        if (debut == null || fin == null) return true;

        if (debut.isAfter(fin) || debut.equals(fin)) {
            showError("Dates invalides", "La date de fin doit être postérieure à la date de début");
            return false;
        }

        return true;
    }

    private void sauvegarderModification() {
        sauvegarderButton.setDisable(true);
        loadingIndicator.setVisible(true);

        new Thread(() -> {
            try {
                Reservation reservationModifiee = Reservation.builder()
                    .id(reservationSelectionnee.getId())
                    .client(reservationSelectionnee.getClient())
                    .chambre(nouvelleChambreCombo.getValue())
                    .dateDebut(nouvelleDateDebut.getValue())
                    .dateFin(nouvelleDateFin.getValue())
                    .nombrePersonnes(reservationSelectionnee.getNombrePersonnes())
                    .statut(nouveauStatutCombo.getValue())
                    .dateCreation(reservationSelectionnee.getDateCreation())
                    .commentaires(nouveauxCommentaires.getText())
                    .build();

                Reservation sauvee = rmiService.getReservationService().modifierReservationAvecValidation(reservationModifiee);

                Platform.runLater(() -> {
                    sauvegarderButton.setDisable(false);
                    loadingIndicator.setVisible(false);
                    panneauModification.setVisible(false);

                    for (int i = 0; i < reservationsData.size(); i++) {
                        if (reservationsData.get(i).getId().equals(sauvee.getId())) {
                            reservationsData.set(i, sauvee);
                            break;
                        }
                    }
                    appliquerFiltres();
                    calculerStatistiques();

                    showSuccess("Modification réussie", "La réservation a été modifiée avec succès");
                });

            } catch (RemoteException e) {
                logger.error("Erreur modification", e);
                Platform.runLater(() -> {
                    sauvegarderButton.setDisable(false);
                    loadingIndicator.setVisible(false);
                    showError("Erreur", "Impossible de modifier la réservation: " + e.getMessage());
                });
            }
        }).start();
    }

    private void changerStatutReservation(Reservation reservation, StatutReservation nouveauStatut) {
        new Thread(() -> {
            try {
                Reservation reservationMiseAJour = rmiService.getReservationService()
                    .changerStatutReservation(reservation.getId(), nouveauStatut);

                Platform.runLater(() -> {
                    for (int i = 0; i < reservationsData.size(); i++) {
                        if (reservationsData.get(i).getId().equals(reservationMiseAJour.getId())) {
                            reservationsData.set(i, reservationMiseAJour);
                            break;
                        }
                    }
                    appliquerFiltres();
                    calculerStatistiques();
                    updateButtonStates();

                    showSuccess("Statut modifié",
                               "Réservation #" + reservation.getId() + " → " + nouveauStatut.getLibelle());
                });

            } catch (RemoteException e) {
                logger.error("Erreur changement statut", e);
                Platform.runLater(() ->
                    showError("Erreur", "Impossible de changer le statut: " + e.getMessage()));
            }
        }).start();
    }

    private void annulerReservation(Reservation reservation, String motif) {
        new Thread(() -> {
            try {
                Reservation reservationAnnulee = rmiService.getReservationService()
                    .annulerReservationAvecValidation(reservation.getId(), motif);

                Platform.runLater(() -> {
                    for (int i = 0; i < reservationsData.size(); i++) {
                        if (reservationsData.get(i).getId().equals(reservationAnnulee.getId())) {
                            reservationsData.set(i, reservationAnnulee);
                            break;
                        }
                    }
                    appliquerFiltres();
                    calculerStatistiques();
                    updateButtonStates();

                    showSuccess("Réservation annulée",
                               "Réservation #" + reservation.getId() + " annulée avec succès");
                });

            } catch (RemoteException e) {
                logger.error("Erreur annulation", e);
                Platform.runLater(() ->
                    showError("Erreur", "Impossible d'annuler la réservation: " + e.getMessage()));
            }
        }).start();
    }

    private void afficherDetailsReservation(Reservation reservation) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Détails de la réservation");
        alert.setHeaderText("Réservation #" + reservation.getId());

        String details = String.format(
            "═══ INFORMATIONS CLIENT ═══\n" +
            "Nom: %s %s (%s)\n" +
            "Email: %s\n" +
            "Téléphone: %s\n\n" +
            "═══ INFORMATIONS SÉJOUR ═══\n" +
            "Chambre: %s (%s)\n" +
            "Étage: %d - Capacité: %d pers.\n" +
            "Prix par nuit: %.2f MAD\n\n" +
            "Arrivée: %s\n" +
            "Départ: %s\n" +
            "Durée: %d nuit(s)\n" +
            "Nombre de personnes: %d\n\n" +
            "═══ FACTURATION ═══\n" +
            "Montant total: %.2f MAD\n" +
            "Statut: %s\n\n" +
            "═══ ADMINISTRATION ═══\n" +
            "Créée le: %s\n" +
            "Commentaires: %s",
            reservation.getClient().getPrenom(),
            reservation.getClient().getNom(),
            reservation.getClient().getTypeClient().getLibelle(),
            reservation.getClient().getEmail(),
            reservation.getClient().getTelephone() != null ? reservation.getClient().getTelephone() : "Non renseigné",
            reservation.getChambre().getNumero(),
            reservation.getChambre().getType().getLibelle(),
            reservation.getChambre().getEtage(),
            reservation.getChambre().getCapacite(),
            reservation.getChambre().getPrixParNuit().doubleValue(),
            reservation.getDateDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            reservation.getDateFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin()),
            reservation.getNombrePersonnes(),
            reservation.getMontantTotal().doubleValue(),
            reservation.getStatut().getLibelle(),
            reservation.getDateCreation().format(DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm")),
            reservation.getCommentaires() != null ? reservation.getCommentaires() : "Aucun"
        );

        alert.setContentText(details);
        alert.getDialogPane().setPrefSize(500, 400);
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

    private void showInfo(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

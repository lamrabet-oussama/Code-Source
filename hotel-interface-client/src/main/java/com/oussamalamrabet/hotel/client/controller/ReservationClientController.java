package com.oussamalamrabet.hotel.client.controller;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.common.service.ChambreService;
import com.oussamalamrabet.hotel.common.service.ReservationService;
import com.oussamalamrabet.hotel.common.service.ClientService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Contrôleur pour la création de réservations côté client
 */
public class ReservationClientController {
    private static final Logger logger = LoggerFactory.getLogger(ReservationClientController.class);

    @FXML private DatePicker dateArrivee;
    @FXML private DatePicker dateDepart;
    @FXML private ComboBox<Integer> nombrePersonnesCombo;
    @FXML private Button rechercherButton;
    @FXML private Button reinitialiserButton;

    @FXML private TableView<Chambre> chambresTable;
    @FXML private TableColumn<Chambre, String> numeroColumn;
    @FXML private TableColumn<Chambre, String> typeColumn;
    @FXML private TableColumn<Chambre, String> capaciteColumn;
    @FXML private TableColumn<Chambre, String> prixColumn;
    @FXML private TableColumn<Chambre, String> etageColumn;

    @FXML private VBox detailsReservationPanel;
    @FXML private Label chambreSelectionneeLabel;
    @FXML private Label periodeLabel;
    @FXML private Label nombreNuitsLabel;
    @FXML private Label prixTotalLabel;
    @FXML private TextArea descriptionTextArea;

    @FXML private TextField nomClientField;
    @FXML private TextField prenomClientField;
    @FXML private TextField emailClientField;
    @FXML private TextField telephoneClientField;
    @FXML private TextArea commentairesTextArea;

    @FXML private Button confirmerReservationButton;
    @FXML private Label statusLabel;
    @FXML private ProgressIndicator loadingIndicator;

    private ObservableList<Chambre> chambresDisponibles;
    private Chambre chambreSelectionnee;

    // Services RMI
    private ChambreService chambreService;
    private ReservationService reservationService;
    private ClientService clientService;

    @FXML
    public void initialize() {
        logger.info("Initialisation du contrôleur de réservation client");

        chambresDisponibles = FXCollections.observableArrayList();
        chambresTable.setItems(chambresDisponibles);

        initializeComponents();
        connectToRMIServices();
        setupEventHandlers();
        resetForm();
    }

    private void initializeComponents() {
        // Configuration des DatePickers
        dateArrivee.setValue(LocalDate.now().plusDays(1));
        dateDepart.setValue(LocalDate.now().plusDays(3));

        // Configuration du ComboBox nombre de personnes
        nombrePersonnesCombo.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5, 6));
        nombrePersonnesCombo.setValue(2);

        // Configuration de la table des chambres
        setupChambresTable();

        // État initial de l'interface
        detailsReservationPanel.setVisible(false);
        confirmerReservationButton.setDisable(true);
        loadingIndicator.setVisible(false);
    }

    private void setupChambresTable() {
        numeroColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNumero()));

        typeColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getType().getLibelle()));

        capaciteColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getCapacite() + " personnes"));

        prixColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getPrixParNuit() + " MAD/nuit"));

        etageColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty("Étage " + cellData.getValue().getEtage()));

        // Gestion de la sélection
        chambresTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                if (newValue != null) {
                    chambreSelectionnee = newValue;
                    afficherDetailsReservation();
                }
            });
    }

    private void connectToRMIServices() {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            chambreService = (ChambreService) registry.lookup("GestionChambresRMI");
            reservationService = (ReservationService) registry.lookup("GestionReservationsRMI");
            clientService = (ClientService) registry.lookup("GestionClientsRMI");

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
        // Validation automatique des dates
        dateArrivee.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                validateDates();
                if (chambreSelectionnee != null) {
                    afficherDetailsReservation();
                }
            }
        });

        dateDepart.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                validateDates();
                if (chambreSelectionnee != null) {
                    afficherDetailsReservation();
                }
            }
        });

        nombrePersonnesCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && chambreSelectionnee != null) {
                verifierCapaciteChambre();
            }
        });
    }

    @FXML
    private void handleRechercher() {
        if (!validerCriteres()) {
            return;
        }

        rechercherButton.setDisable(true);
        loadingIndicator.setVisible(true);
        statusLabel.setText("🔍 Recherche des chambres disponibles...");
        statusLabel.setStyle("-fx-text-fill: blue;");

        new Thread(() -> {
            try {
                LocalDate debut = dateArrivee.getValue();
                LocalDate fin = dateDepart.getValue();

                // Récupérer toutes les chambres
                List<Chambre> toutesChambres = chambreService.getAllChambres();

                // Filtrer par disponibilité
                List<Chambre> chambresLibres = toutesChambres.stream()
                    .filter(chambre -> {
                        try {
                            return reservationService.verifierDisponibiliteChambre(
                                chambre.getId(), debut, fin);
                        } catch (RemoteException e) {
                            logger.error("Erreur vérification disponibilité chambre " + chambre.getNumero(), e);
                            return false;
                        }
                    })
                    .filter(chambre -> chambre.getCapacite() >= nombrePersonnesCombo.getValue())
                    .toList();

                Platform.runLater(() -> {
                    chambresDisponibles.clear();
                    chambresDisponibles.addAll(chambresLibres);

                    rechercherButton.setDisable(false);
                    loadingIndicator.setVisible(false);

                    if (chambresLibres.isEmpty()) {
                        statusLabel.setText("❌ Aucune chambre disponible pour cette période");
                        statusLabel.setStyle("-fx-text-fill: orange;");
                        detailsReservationPanel.setVisible(false);
                    } else {
                        statusLabel.setText("✅ " + chambresLibres.size() + " chambre(s) disponible(s)");
                        statusLabel.setStyle("-fx-text-fill: green;");
                    }
                });

            } catch (RemoteException e) {
                logger.error("Erreur recherche chambres", e);
                Platform.runLater(() -> {
                    rechercherButton.setDisable(false);
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("❌ Erreur lors de la recherche");
                    statusLabel.setStyle("-fx-text-fill: red;");
                    showError("Erreur de recherche",
                             "Impossible de rechercher les chambres disponibles: " + e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    private void handleReinitialiser() {
        resetForm();
    }

    @FXML
    private void handleConfirmerReservation() {
        if (!validerFormulaire()) {
            return;
        }

        confirmerReservationButton.setDisable(true);
        loadingIndicator.setVisible(true);
        statusLabel.setText("📝 Création de la réservation...");
        statusLabel.setStyle("-fx-text-fill: blue;");

        new Thread(() -> {
            try {
                // Créer ou récupérer le client
                Client client = creerOuRecupererClient();

                // Créer la réservation
                Reservation reservation = Reservation.builder()
                    .client(client)
                    .chambre(chambreSelectionnee)
                    .dateDebut(dateArrivee.getValue())
                    .dateFin(dateDepart.getValue())
                    .nombrePersonnes(nombrePersonnesCombo.getValue())
                    .commentaires(commentairesTextArea.getText().trim())
                    .build();

                // Utiliser la méthode avec validation
                Reservation reservationCreee = reservationService.creerReservationAvecValidation(reservation);

                Platform.runLater(() -> {
                    confirmerReservationButton.setDisable(false);
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("✅ Réservation créée avec succès!");
                    statusLabel.setStyle("-fx-text-fill: green;");

                    afficherConfirmationReservation(reservationCreee);
                });

            } catch (RemoteException e) {
                logger.error("Erreur création réservation", e);
                Platform.runLater(() -> {
                    confirmerReservationButton.setDisable(false);
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("❌ Erreur lors de la création");
                    statusLabel.setStyle("-fx-text-fill: red;");

                    if (e.getMessage().contains("non disponible")) {
                        showError("Chambre non disponible",
                                 "La chambre sélectionnée n'est plus disponible.\n" +
                                 "Veuillez effectuer une nouvelle recherche.");
                        handleRechercher(); // Actualiser automatiquement
                    } else {
                        showError("Erreur de réservation", e.getMessage());
                    }
                });
            }
        }).start();
    }

    private boolean validerCriteres() {
        if (dateArrivee.getValue() == null) {
            showError("Date manquante", "Veuillez sélectionner une date d'arrivée");
            return false;
        }

        if (dateDepart.getValue() == null) {
            showError("Date manquante", "Veuillez sélectionner une date de départ");
            return false;
        }

        if (!validateDates()) {
            return false;
        }

        if (nombrePersonnesCombo.getValue() == null) {
            showError("Nombre de personnes manquant", "Veuillez sélectionner le nombre de personnes");
            return false;
        }

        return true;
    }

    private boolean validateDates() {
        LocalDate debut = dateArrivee.getValue();
        LocalDate fin = dateDepart.getValue();

        if (debut == null || fin == null) {
            return true; // Validation sera faite ailleurs
        }

        if (debut.isBefore(LocalDate.now())) {
            showError("Date invalide", "La date d'arrivée ne peut pas être dans le passé");
            dateArrivee.setValue(LocalDate.now().plusDays(1));
            return false;
        }

        if (debut.isAfter(fin) || debut.equals(fin)) {
            showError("Dates invalides", "La date de départ doit être postérieure à la date d'arrivée");
            dateDepart.setValue(debut.plusDays(1));
            return false;
        }

        long nuits = ChronoUnit.DAYS.between(debut, fin);
        if (nuits > 30) {
            showError("Séjour trop long", "La durée maximale d'un séjour est de 30 nuits");
            dateDepart.setValue(debut.plusDays(30));
            return false;
        }

        return true;
    }

    private boolean validerFormulaire() {
        if (chambreSelectionnee == null) {
            showError("Chambre non sélectionnée", "Veuillez sélectionner une chambre");
            return false;
        }

        if (nomClientField.getText() == null || nomClientField.getText().trim().isEmpty()) {
            showError("Nom manquant", "Veuillez saisir votre nom");
            nomClientField.requestFocus();
            return false;
        }

        if (prenomClientField.getText() == null || prenomClientField.getText().trim().isEmpty()) {
            showError("Prénom manquant", "Veuillez saisir votre prénom");
            prenomClientField.requestFocus();
            return false;
        }

        if (emailClientField.getText() == null || emailClientField.getText().trim().isEmpty()) {
            showError("Email manquant", "Veuillez saisir votre adresse email");
            emailClientField.requestFocus();
            return false;
        }

        if (!emailClientField.getText().contains("@")) {
            showError("Email invalide", "Veuillez saisir une adresse email valide");
            emailClientField.requestFocus();
            return false;
        }

        return true;
    }

    private void afficherDetailsReservation() {
        if (chambreSelectionnee == null || dateArrivee.getValue() == null || dateDepart.getValue() == null) {
            return;
        }

        LocalDate debut = dateArrivee.getValue();
        LocalDate fin = dateDepart.getValue();
        long nuits = ChronoUnit.DAYS.between(debut, fin);

        BigDecimal prixTotal = chambreSelectionnee.getPrixParNuit().multiply(BigDecimal.valueOf(nuits));

        chambreSelectionneeLabel.setText("Chambre " + chambreSelectionnee.getNumero() +
                                        " (" + chambreSelectionnee.getType().getLibelle() + ")");
        periodeLabel.setText("Du " + debut.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) +
                           " au " + fin.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        nombreNuitsLabel.setText(nuits + " nuit" + (nuits > 1 ? "s" : ""));
        prixTotalLabel.setText(prixTotal + " MAD");

        descriptionTextArea.setText(chambreSelectionnee.getDescription());

        detailsReservationPanel.setVisible(true);
        confirmerReservationButton.setDisable(false);

        verifierCapaciteChambre();
    }

    private void verifierCapaciteChambre() {
        if (chambreSelectionnee != null && nombrePersonnesCombo.getValue() != null) {
            int capacite = chambreSelectionnee.getCapacite();
            int personnes = nombrePersonnesCombo.getValue();

            if (personnes > capacite) {
                confirmerReservationButton.setDisable(true);
                statusLabel.setText("⚠️ Chambre trop petite pour " + personnes + " personne(s) (capacité: " + capacite + ")");
                statusLabel.setStyle("-fx-text-fill: orange;");
            } else {
                confirmerReservationButton.setDisable(false);
                statusLabel.setText("✅ Chambre adaptée pour " + personnes + " personne(s)");
                statusLabel.setStyle("-fx-text-fill: green;");
            }
        }
    }

    private Client creerOuRecupererClient() throws RemoteException {
        String email = emailClientField.getText().trim();

        // Essayer de récupérer le client existant
        try {
            List<Client> clients = clientService.getAllClients().stream()
                .filter(c -> c.getEmail().equalsIgnoreCase(email))
                .toList();
            if (!clients.isEmpty()) {
                return clients.get(0);
            }
        } catch (Exception e) {
            logger.debug("Client non trouvé, création d'un nouveau client");
        }

        // Créer un nouveau client
        Client nouveauClient = Client.builder()
            .nom(nomClientField.getText().trim())
            .prenom(prenomClientField.getText().trim())
            .email(email)
            .telephone(telephoneClientField.getText().trim())
            .typeClient(TypeClient.STANDARD)
            .build();

        return clientService.enregistrerClient(nouveauClient);
    }

    private void afficherConfirmationReservation(Reservation reservation) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Réservation confirmée");
        alert.setHeaderText("Votre réservation a été créée avec succès!");

        String message = String.format(
            "Numéro de réservation: #%d\n" +
            "Client: %s %s\n" +
            "Chambre: %s (%s)\n" +
            "Période: %s au %s\n" +
            "Montant total: %s MAD\n" +
            "Statut: %s\n\n" +
            "Un email de confirmation va vous être envoyé.",
            reservation.getId(),
            reservation.getClient().getPrenom(),
            reservation.getClient().getNom(),
            reservation.getChambre().getNumero(),
            reservation.getChambre().getType().getLibelle(),
            reservation.getDateDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            reservation.getDateFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            reservation.getMontantTotal(),
            reservation.getStatut().getLibelle()
        );

        alert.setContentText(message);
        alert.showAndWait();

        // Réinitialiser le formulaire après confirmation
        resetForm();
    }

    private void resetForm() {
        dateArrivee.setValue(LocalDate.now().plusDays(1));
        dateDepart.setValue(LocalDate.now().plusDays(3));
        nombrePersonnesCombo.setValue(2);

        chambresDisponibles.clear();
        chambreSelectionnee = null;
        detailsReservationPanel.setVisible(false);
        confirmerReservationButton.setDisable(true);

        nomClientField.clear();
        prenomClientField.clear();
        emailClientField.clear();
        telephoneClientField.clear();
        commentairesTextArea.clear();

        statusLabel.setText("Sélectionnez vos dates pour rechercher les chambres disponibles");
        statusLabel.setStyle("-fx-text-fill: #666;");
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

package com.oussamalamrabet.hotel.employee.controller;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.employee.service.RMIClientService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class NouvelleReservationController {
    private static final Logger logger = LoggerFactory.getLogger(NouvelleReservationController.class);

    // Client
    @FXML private TextField emailRechercheField;
    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private TextField telephoneField;
    @FXML private ComboBox<TypeClient> typeClientCombo;

    // Réservation
    @FXML private DatePicker dateArriveeField;
    @FXML private DatePicker dateDepartField;
    @FXML private ComboBox<Integer> nombrePersonnesCombo;
    @FXML private Label nombreNuitsLabel;
    @FXML private Label chambresDispoLabel;

    // Chambre
    @FXML private ComboBox<Chambre> chambreCombo;
    @FXML private Label prixChambreLabel;
    @FXML private TextArea commentairesArea;

    // Récapitulatif
    @FXML private Label recapClientLabel;
    @FXML private Label recapPeriodeLabel;
    @FXML private Label recapChambreLabel;
    @FXML private Label recapPrixNuitLabel;
    @FXML private Label recapMontantTotalLabel;

    // Status
    @FXML private Label statusLabel;
    @FXML private ProgressIndicator loadingIndicator;

    private RMIClientService rmiService;
    private Client clientSelectionne;

    @FXML
    public void initialize() {
        logger.info("Initialisation du contrôleur NouvelleReservation");

        rmiService = RMIClientService.getInstance();

        // Initialiser les ComboBox
        typeClientCombo.setItems(FXCollections.observableArrayList(TypeClient.values()));
        typeClientCombo.setValue(TypeClient.STANDARD);

        nombrePersonnesCombo.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5, 6));
        nombrePersonnesCombo.setValue(2);

        // Configurer le converter pour le ComboBox des chambres
        chambreCombo.setConverter(new javafx.util.StringConverter<Chambre>() {
            @Override
            public String toString(Chambre chambre) {
                if (chambre == null) {
                    return "";
                }
                return String.format("Ch. %s (%s) - %d pers. - %.2f MAD/nuit",
                    chambre.getNumero(),
                    chambre.getType().getLibelle(),
                    chambre.getCapacite(),
                    chambre.getPrixParNuit().doubleValue());
            }

            @Override
            public Chambre fromString(String string) {
                return null;
            }
        });

        // Dates par défaut
        dateArriveeField.setValue(LocalDate.now().plusDays(1));
        dateDepartField.setValue(LocalDate.now().plusDays(3));

        // Listeners
        setupListeners();

        // Calculer initialement
        calculerNombreNuits();
        mettreAJourRecapitulatif();
    }

    private void setupListeners() {
        // Calcul automatique du nombre de nuits
        dateArriveeField.valueProperty().addListener((obs, oldVal, newVal) -> {
            calculerNombreNuits();
            mettreAJourRecapitulatif();
        });

        dateDepartField.valueProperty().addListener((obs, oldVal, newVal) -> {
            calculerNombreNuits();
            mettreAJourRecapitulatif();
        });

        // Mise à jour du récapitulatif
        nomField.textProperty().addListener((obs, oldVal, newVal) -> mettreAJourRecapitulatif());
        prenomField.textProperty().addListener((obs, oldVal, newVal) -> mettreAJourRecapitulatif());

        // Affichage du prix de la chambre sélectionnée
        chambreCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                prixChambreLabel.setText(String.format("%.2f MAD/nuit", newVal.getPrixParNuit().doubleValue()));
                mettreAJourRecapitulatif();
            } else {
                prixChambreLabel.setText("");
            }
        });
    }

    @FXML
    private void handleRechercherClient() {
        String email = emailRechercheField.getText().trim();
        if (email.isEmpty()) {
            showError("Email requis", "Veuillez saisir un email pour rechercher un client");
            return;
        }

        loadingIndicator.setVisible(true);
        statusLabel.setText("🔍 Recherche du client...");

        new Thread(() -> {
            try {
                List<Client> clients = rmiService.getClientService().getAllClients();
                Client clientTrouve = clients.stream()
                    .filter(c -> c.getEmail().equalsIgnoreCase(email))
                    .findFirst()
                    .orElse(null);

                Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);
                    if (clientTrouve != null) {
                        clientSelectionne = clientTrouve;
                        remplirInformationsClient(clientTrouve);
                        statusLabel.setText("✅ Client trouvé: " + clientTrouve.getPrenom() + " " + clientTrouve.getNom());
                        statusLabel.setStyle("-fx-text-fill: green;");
                    } else {
                        statusLabel.setText("❌ Client non trouvé - Créez un nouveau client");
                        statusLabel.setStyle("-fx-text-fill: orange;");
                        emailField.setText(email);
                    }
                });

            } catch (RemoteException e) {
                logger.error("Erreur recherche client", e);
                Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("❌ Erreur lors de la recherche");
                    statusLabel.setStyle("-fx-text-fill: red;");
                    showError("Erreur", "Impossible de rechercher le client: " + e.getMessage());
                });
            }
        }).start();
    }

    private void remplirInformationsClient(Client client) {
        nomField.setText(client.getNom());
        prenomField.setText(client.getPrenom());
        emailField.setText(client.getEmail());
        telephoneField.setText(client.getTelephone());
        typeClientCombo.setValue(client.getTypeClient());

        // Désactiver les champs pour éviter la modification
        nomField.setDisable(true);
        prenomField.setDisable(true);
        emailField.setDisable(true);
    }

    @FXML
    private void handleRechercherChambres() {
        LocalDate dateDebut = dateArriveeField.getValue();
        LocalDate dateFin = dateDepartField.getValue();

        if (dateDebut == null || dateFin == null) {
            showError("Dates manquantes", "Veuillez sélectionner les dates d'arrivée et de départ");
            return;
        }

        if (!validerDates()) {
            return;
        }

        loadingIndicator.setVisible(true);
        statusLabel.setText("🔍 Recherche des chambres disponibles...");
        chambresDispoLabel.setText("Recherche en cours...");

        new Thread(() -> {
            try {
                List<Chambre> toutesChambres = rmiService.getChambreService().getAllChambres();
                logger.info("Nombre total de chambres récupérées: {}", toutesChambres.size());

                // Filtrer par disponibilité et capacité
                Integer nbPersonnes = nombrePersonnesCombo.getValue();
                List<Chambre> chambresDisponibles = toutesChambres.stream()
                    .filter(chambre -> {
                        try {
                            boolean dispo = rmiService.getReservationService()
                                .verifierDisponibiliteChambre(chambre.getId(), dateDebut, dateFin);
                            logger.debug("Chambre {} disponible: {}", chambre.getNumero(), dispo);
                            return dispo;
                        } catch (RemoteException e) {
                            logger.error("Erreur vérification chambre {}", chambre.getNumero(), e);
                            return false;
                        }
                    })
                    .filter(chambre -> {
                        boolean capaciteOk = chambre.getCapacite() >= nbPersonnes;
                        logger.debug("Chambre {} capacité OK ({} >= {}): {}",
                            chambre.getNumero(), chambre.getCapacite(), nbPersonnes, capaciteOk);
                        return capaciteOk;
                    })
                    .toList();

                logger.info("Nombre de chambres disponibles après filtrage: {}", chambresDisponibles.size());

                Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);

                    if (chambresDisponibles.isEmpty()) {
                        statusLabel.setText("❌ Aucune chambre disponible pour cette période");
                        statusLabel.setStyle("-fx-text-fill: orange;");
                        chambresDispoLabel.setText("Aucune chambre disponible");
                        chambreCombo.setItems(FXCollections.observableArrayList());
                    } else {
                        statusLabel.setText("✅ " + chambresDisponibles.size() + " chambre(s) disponible(s)");
                        statusLabel.setStyle("-fx-text-fill: green;");
                        chambresDispoLabel.setText(chambresDisponibles.size() + " chambre(s) disponible(s)");

                        chambreCombo.setItems(FXCollections.observableArrayList(chambresDisponibles));
                    }
                });

            } catch (RemoteException e) {
                logger.error("Erreur recherche chambres", e);
                Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("❌ Erreur lors de la recherche");
                    statusLabel.setStyle("-fx-text-fill: red;");
                    showError("Erreur", "Impossible de rechercher les chambres: " + e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    private void handleCreerReservation() {
        if (!validerFormulaire()) {
            return;
        }

        loadingIndicator.setVisible(true);
        statusLabel.setText("💾 Création de la réservation...");

        new Thread(() -> {
            try {
                // Créer ou récupérer le client
                Client client;
                if (clientSelectionne != null) {
                    client = clientSelectionne;
                } else {
                    client = creerNouveauClient();
                }

                // Créer la réservation
                Reservation reservation = Reservation.builder()
                    .client(client)
                    .chambre(chambreCombo.getValue())
                    .dateDebut(dateArriveeField.getValue())
                    .dateFin(dateDepartField.getValue())
                    .nombrePersonnes(nombrePersonnesCombo.getValue())
                    .commentaires(commentairesArea.getText().trim())
                    .build();

                Reservation reservationCreee = rmiService.getReservationService()
                    .creerReservationAvecValidation(reservation);

                Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("✅ Réservation créée avec succès!");
                    statusLabel.setStyle("-fx-text-fill: green;");

                    afficherConfirmation(reservationCreee);
                    fermerFenetre();
                });

            } catch (RemoteException e) {
                logger.error("Erreur création réservation", e);
                Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("❌ Erreur lors de la création");
                    statusLabel.setStyle("-fx-text-fill: red;");
                    showError("Erreur", "Impossible de créer la réservation: " + e.getMessage());
                });
            }
        }).start();
    }

    private Client creerNouveauClient() throws RemoteException {
        Client client = Client.builder()
            .nom(nomField.getText().trim())
            .prenom(prenomField.getText().trim())
            .email(emailField.getText().trim())
            .telephone(telephoneField.getText().trim())
            .typeClient(typeClientCombo.getValue())
            .build();

        return rmiService.getClientService().enregistrerClient(client);
    }

    @FXML
    private void handleAnnuler() {
        fermerFenetre();
    }

    private void calculerNombreNuits() {
        LocalDate debut = dateArriveeField.getValue();
        LocalDate fin = dateDepartField.getValue();

        if (debut != null && fin != null && !debut.isAfter(fin)) {
            long nuits = ChronoUnit.DAYS.between(debut, fin);
            nombreNuitsLabel.setText(nuits + " nuit" + (nuits > 1 ? "s" : ""));
        } else {
            nombreNuitsLabel.setText("-");
        }
    }

    private void mettreAJourRecapitulatif() {
        // Client
        String nom = nomField.getText().trim();
        String prenom = prenomField.getText().trim();
        if (!nom.isEmpty() && !prenom.isEmpty()) {
            recapClientLabel.setText(prenom + " " + nom);
        } else {
            recapClientLabel.setText("-");
        }

        // Période
        LocalDate debut = dateArriveeField.getValue();
        LocalDate fin = dateDepartField.getValue();
        if (debut != null && fin != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            recapPeriodeLabel.setText("Du " + debut.format(formatter) + " au " + fin.format(formatter));

            long nuits = ChronoUnit.DAYS.between(debut, fin);

            // Chambre et calcul
            Chambre chambre = chambreCombo.getValue();
            if (chambre != null) {
                recapChambreLabel.setText("Chambre " + chambre.getNumero() + " (" + chambre.getType().getLibelle() + ")");
                recapPrixNuitLabel.setText(String.format("%.2f MAD × %d nuit(s)", chambre.getPrixParNuit().doubleValue(), nuits));

                BigDecimal montantTotal = chambre.getPrixParNuit().multiply(BigDecimal.valueOf(nuits));
                recapMontantTotalLabel.setText(String.format("%.2f MAD", montantTotal.doubleValue()));
            } else {
                recapChambreLabel.setText("-");
                recapPrixNuitLabel.setText("-");
                recapMontantTotalLabel.setText("-");
            }
        } else {
            recapPeriodeLabel.setText("-");
            recapChambreLabel.setText("-");
            recapPrixNuitLabel.setText("-");
            recapMontantTotalLabel.setText("-");
        }
    }

    private boolean validerDates() {
        LocalDate debut = dateArriveeField.getValue();
        LocalDate fin = dateDepartField.getValue();

        if (debut.isBefore(LocalDate.now())) {
            showError("Date invalide", "La date d'arrivée ne peut pas être dans le passé");
            return false;
        }

        if (debut.isAfter(fin) || debut.equals(fin)) {
            showError("Dates invalides", "La date de départ doit être postérieure à la date d'arrivée");
            return false;
        }

        long nuits = ChronoUnit.DAYS.between(debut, fin);
        if (nuits > 30) {
            showError("Séjour trop long", "La durée maximale est de 30 nuits");
            return false;
        }

        return true;
    }

    private boolean validerFormulaire() {
        if (nomField.getText().trim().isEmpty()) {
            showError("Nom manquant", "Veuillez saisir le nom du client");
            nomField.requestFocus();
            return false;
        }

        if (prenomField.getText().trim().isEmpty()) {
            showError("Prénom manquant", "Veuillez saisir le prénom du client");
            prenomField.requestFocus();
            return false;
        }

        if (emailField.getText().trim().isEmpty() || !emailField.getText().contains("@")) {
            showError("Email invalide", "Veuillez saisir une adresse email valide");
            emailField.requestFocus();
            return false;
        }

        if (dateArriveeField.getValue() == null || dateDepartField.getValue() == null) {
            showError("Dates manquantes", "Veuillez sélectionner les dates");
            return false;
        }

        if (!validerDates()) {
            return false;
        }

        if (chambreCombo.getValue() == null) {
            showError("Chambre non sélectionnée", "Veuillez sélectionner une chambre");
            chambreCombo.requestFocus();
            return false;
        }

        return true;
    }

    private void afficherConfirmation(Reservation reservation) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Réservation créée");
        alert.setHeaderText("✅ Réservation créée avec succès!");

        String message = String.format(
            "Numéro de réservation: #%d\n\n" +
            "Client: %s %s\n" +
            "Email: %s\n\n" +
            "Chambre: %s (%s)\n" +
            "Période: %s au %s\n" +
            "Nombre de nuits: %d\n" +
            "Montant total: %.2f MAD\n\n" +
            "Statut: %s",
            reservation.getId(),
            reservation.getClient().getPrenom(),
            reservation.getClient().getNom(),
            reservation.getClient().getEmail(),
            reservation.getChambre().getNumero(),
            reservation.getChambre().getType().getLibelle(),
            reservation.getDateDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            reservation.getDateFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
            ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin()),
            reservation.getMontantTotal().doubleValue(),
            reservation.getStatut().getLibelle()
        );

        alert.setContentText(message);
        alert.showAndWait();
    }

    private void fermerFenetre() {
        Stage stage = (Stage) nomField.getScene().getWindow();
        stage.close();
    }

    private void showError(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}


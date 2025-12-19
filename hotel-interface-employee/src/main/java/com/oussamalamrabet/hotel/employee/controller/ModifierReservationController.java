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

public class ModifierReservationController {
    private static final Logger logger = LoggerFactory.getLogger(ModifierReservationController.class);

    // Informations actuelles
    @FXML private Label reservationInfoLabel;
    @FXML private Label clientActuelLabel;
    @FXML private Label chambreActuelleLabel;
    @FXML private Label periodeActuelleLabel;
    @FXML private Label statutActuelLabel;
    @FXML private Label montantActuelLabel;

    // Modification dates
    @FXML private DatePicker nouvelleDateArrivee;
    @FXML private DatePicker nouvelleDateDepart;
    @FXML private Label nouveauNombreNuitsLabel;
    @FXML private Label disponibiliteLabel;

    // Modification chambre
    @FXML private ComboBox<Chambre> nouvelleChambreCombo;
    @FXML private Label chambresDispoLabel;
    @FXML private Label prixChambreLabel;

    // Modification statut
    @FXML private ComboBox<StatutReservation> nouveauStatutCombo;

    // Commentaires
    @FXML private TextArea commentairesArea;

    // Récapitulatif
    @FXML private Label recapPeriodeLabel;
    @FXML private Label recapChambreLabel;
    @FXML private Label recapStatutLabel;
    @FXML private Label recapMontantLabel;

    // Status
    @FXML private Label statusLabel;
    @FXML private ProgressIndicator loadingIndicator;

    private RMIClientService rmiService;
    private Reservation reservationOriginale;

    public void setReservation(Reservation reservation) {
        this.reservationOriginale = reservation;
        afficherInformationsActuelles();
        initialiserChamps();
    }

    @FXML
    public void initialize() {
        logger.info("Initialisation du contrôleur ModifierReservation");
        rmiService = RMIClientService.getInstance();

        // Configurer le converter pour chambres
        nouvelleChambreCombo.setConverter(new javafx.util.StringConverter<Chambre>() {
            @Override
            public String toString(Chambre chambre) {
                if (chambre == null) return "";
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

        // Configurer le converter pour statuts
        nouveauStatutCombo.setItems(FXCollections.observableArrayList(StatutReservation.values()));
        nouveauStatutCombo.setConverter(new javafx.util.StringConverter<StatutReservation>() {
            @Override
            public String toString(StatutReservation statut) {
                return statut != null ? statut.getLibelle() : "";
            }

            @Override
            public StatutReservation fromString(String string) {
                return null;
            }
        });

        setupListeners();
    }

    private void afficherInformationsActuelles() {
        if (reservationOriginale == null) return;

        reservationInfoLabel.setText("Réservation #" + reservationOriginale.getId());
        clientActuelLabel.setText(reservationOriginale.getClient().getPrenom() + " " +
                                  reservationOriginale.getClient().getNom() + " (" +
                                  reservationOriginale.getClient().getEmail() + ")");
        chambreActuelleLabel.setText("Chambre " + reservationOriginale.getChambre().getNumero() +
                                     " (" + reservationOriginale.getChambre().getType().getLibelle() + ")");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        periodeActuelleLabel.setText("Du " + reservationOriginale.getDateDebut().format(formatter) +
                                    " au " + reservationOriginale.getDateFin().format(formatter));

        statutActuelLabel.setText(reservationOriginale.getStatut().getLibelle());
        montantActuelLabel.setText(String.format("%.2f MAD", reservationOriginale.getMontantTotal().doubleValue()));
    }

    private void initialiserChamps() {
        if (reservationOriginale == null) return;

        // Dates actuelles
        nouvelleDateArrivee.setValue(reservationOriginale.getDateDebut());
        nouvelleDateDepart.setValue(reservationOriginale.getDateFin());

        // Chambre actuelle (sera dans le combo après recherche)
        nouvelleChambreCombo.getItems().clear();
        nouvelleChambreCombo.getItems().add(reservationOriginale.getChambre());
        nouvelleChambreCombo.setValue(reservationOriginale.getChambre());

        // Statut actuel
        nouveauStatutCombo.setValue(reservationOriginale.getStatut());

        // Commentaires
        commentairesArea.setText(reservationOriginale.getCommentaires());

        // Calcul initial
        calculerNombreNuits();
        mettreAJourRecapitulatif();
    }

    private void setupListeners() {
        nouvelleDateArrivee.valueProperty().addListener((obs, oldVal, newVal) -> {
            calculerNombreNuits();
            mettreAJourRecapitulatif();
        });

        nouvelleDateDepart.valueProperty().addListener((obs, oldVal, newVal) -> {
            calculerNombreNuits();
            mettreAJourRecapitulatif();
        });

        nouvelleChambreCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                prixChambreLabel.setText(String.format("%.2f MAD/nuit", newVal.getPrixParNuit().doubleValue()));
                mettreAJourRecapitulatif();
            } else {
                prixChambreLabel.setText("");
            }
        });

        nouveauStatutCombo.valueProperty().addListener((obs, oldVal, newVal) -> mettreAJourRecapitulatif());
    }

    @FXML
    private void handleVerifierDisponibilite() {
        LocalDate debut = nouvelleDateArrivee.getValue();
        LocalDate fin = nouvelleDateDepart.getValue();

        if (debut == null || fin == null) {
            showError("Dates manquantes", "Veuillez sélectionner les dates");
            return;
        }

        if (!validerDates()) {
            return;
        }

        loadingIndicator.setVisible(true);
        disponibiliteLabel.setText("Vérification...");

        new Thread(() -> {
            try {
                Chambre chambreActuelle = nouvelleChambreCombo.getValue();
                if (chambreActuelle == null) {
                    chambreActuelle = reservationOriginale.getChambre();
                }

                List<Reservation> conflits = rmiService.getReservationService()
                    .getReservationsConflictuelles(chambreActuelle.getId(), debut, fin);

                // Exclure la réservation actuelle
                long autresConflits = conflits.stream()
                    .filter(r -> !r.getId().equals(reservationOriginale.getId()))
                    .count();

                Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);
                    if (autresConflits == 0) {
                        disponibiliteLabel.setText("✅ Disponible");
                        disponibiliteLabel.setStyle("-fx-text-fill: green;");
                    } else {
                        disponibiliteLabel.setText("❌ Non disponible (" + autresConflits + " conflit(s))");
                        disponibiliteLabel.setStyle("-fx-text-fill: red;");
                    }
                });

            } catch (RemoteException e) {
                logger.error("Erreur vérification disponibilité", e);
                Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);
                    disponibiliteLabel.setText("❌ Erreur");
                    disponibiliteLabel.setStyle("-fx-text-fill: red;");
                    showError("Erreur", "Impossible de vérifier la disponibilité: " + e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    private void handleChercherChambres() {
        LocalDate debut = nouvelleDateArrivee.getValue();
        LocalDate fin = nouvelleDateDepart.getValue();

        if (debut == null || fin == null) {
            showError("Dates manquantes", "Veuillez d'abord sélectionner les dates");
            return;
        }

        if (!validerDates()) {
            return;
        }

        loadingIndicator.setVisible(true);
        statusLabel.setText("🔍 Recherche des chambres disponibles...");
        chambresDispoLabel.setText("Recherche...");

        new Thread(() -> {
            try {
                List<Chambre> toutesChambres = rmiService.getChambreService().getAllChambres();

                List<Chambre> chambresDisponibles = toutesChambres.stream()
                    .filter(chambre -> {
                        try {
                            List<Reservation> conflits = rmiService.getReservationService()
                                .getReservationsConflictuelles(chambre.getId(), debut, fin);

                            // Exclure la réservation actuelle des conflits
                            return conflits.stream()
                                .noneMatch(r -> !r.getId().equals(reservationOriginale.getId()));

                        } catch (RemoteException e) {
                            return false;
                        }
                    })
                    .filter(chambre -> chambre.getCapacite() >= reservationOriginale.getNombrePersonnes())
                    .toList();

                Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);

                    if (chambresDisponibles.isEmpty()) {
                        statusLabel.setText("❌ Aucune chambre disponible");
                        chambresDispoLabel.setText("Aucune chambre disponible");
                        nouvelleChambreCombo.getItems().clear();
                        nouvelleChambreCombo.getItems().add(reservationOriginale.getChambre());
                        nouvelleChambreCombo.setValue(reservationOriginale.getChambre());
                    } else {
                        statusLabel.setText("✅ " + chambresDisponibles.size() + " chambre(s) disponible(s)");
                        chambresDispoLabel.setText(chambresDisponibles.size() + " chambre(s) disponible(s)");

                        nouvelleChambreCombo.setItems(FXCollections.observableArrayList(chambresDisponibles));
                        nouvelleChambreCombo.setValue(reservationOriginale.getChambre());
                    }
                });

            } catch (RemoteException e) {
                logger.error("Erreur recherche chambres", e);
                Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("❌ Erreur de recherche");
                    showError("Erreur", "Impossible de rechercher les chambres: " + e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    private void handleEnregistrer() {
        if (!validerModifications()) {
            return;
        }

        loadingIndicator.setVisible(true);
        statusLabel.setText("💾 Enregistrement des modifications...");

        new Thread(() -> {
            try {
                // Créer la réservation modifiée
                Reservation reservationModifiee = Reservation.builder()
                    .id(reservationOriginale.getId())
                    .client(reservationOriginale.getClient())
                    .chambre(nouvelleChambreCombo.getValue())
                    .dateDebut(nouvelleDateArrivee.getValue())
                    .dateFin(nouvelleDateDepart.getValue())
                    .nombrePersonnes(reservationOriginale.getNombrePersonnes())
                    .statut(nouveauStatutCombo.getValue())
                    .dateCreation(reservationOriginale.getDateCreation())
                    .commentaires(commentairesArea.getText().trim())
                    .build();

                // Appeler la méthode RMI avec validation
                Reservation reservationSauvee = rmiService.getReservationService()
                    .modifierReservationAvecValidation(reservationModifiee);

                Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("✅ Modifications enregistrées avec succès!");

                    afficherConfirmation(reservationSauvee);
                    fermerFenetre();
                });

            } catch (RemoteException e) {
                logger.error("Erreur modification réservation", e);
                Platform.runLater(() -> {
                    loadingIndicator.setVisible(false);
                    statusLabel.setText("❌ Erreur lors de l'enregistrement");
                    showError("Erreur", "Impossible d'enregistrer les modifications:\n" + e.getMessage());
                });
            }
        }).start();
    }

    @FXML
    private void handleAnnuler() {
        fermerFenetre();
    }

    private void calculerNombreNuits() {
        LocalDate debut = nouvelleDateArrivee.getValue();
        LocalDate fin = nouvelleDateDepart.getValue();

        if (debut != null && fin != null && !debut.isAfter(fin)) {
            long nuits = ChronoUnit.DAYS.between(debut, fin);
            nouveauNombreNuitsLabel.setText(nuits + " nuit" + (nuits > 1 ? "s" : ""));
        } else {
            nouveauNombreNuitsLabel.setText("-");
        }
    }

    private void mettreAJourRecapitulatif() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        // Période
        LocalDate debut = nouvelleDateArrivee.getValue();
        LocalDate fin = nouvelleDateDepart.getValue();
        if (debut != null && fin != null) {
            recapPeriodeLabel.setText("Du " + debut.format(formatter) + " au " + fin.format(formatter));

            // Calcul du montant
            Chambre chambre = nouvelleChambreCombo.getValue();
            if (chambre != null) {
                long nuits = ChronoUnit.DAYS.between(debut, fin);
                recapChambreLabel.setText("Chambre " + chambre.getNumero() + " (" + chambre.getType().getLibelle() + ")");

                BigDecimal montant = chambre.getPrixParNuit().multiply(BigDecimal.valueOf(nuits));
                recapMontantLabel.setText(String.format("%.2f MAD", montant.doubleValue()));
            } else {
                recapChambreLabel.setText("-");
                recapMontantLabel.setText("-");
            }
        } else {
            recapPeriodeLabel.setText("-");
            recapChambreLabel.setText("-");
            recapMontantLabel.setText("-");
        }

        // Statut
        StatutReservation statut = nouveauStatutCombo.getValue();
        if (statut != null) {
            recapStatutLabel.setText(statut.getLibelle());
        } else {
            recapStatutLabel.setText("-");
        }
    }

    private boolean validerDates() {
        LocalDate debut = nouvelleDateArrivee.getValue();
        LocalDate fin = nouvelleDateDepart.getValue();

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

    private boolean validerModifications() {
        if (nouvelleDateArrivee.getValue() == null || nouvelleDateDepart.getValue() == null) {
            showError("Dates manquantes", "Veuillez sélectionner les dates");
            return false;
        }

        if (!validerDates()) {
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

        return true;
    }

    private void afficherConfirmation(Reservation reservation) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Modifications enregistrées");
        alert.setHeaderText("✅ Réservation modifiée avec succès!");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String message = String.format(
            "Réservation #%d modifiée\n\n" +
            "Client: %s %s\n" +
            "Chambre: %s (%s)\n" +
            "Période: %s au %s\n" +
            "Nombre de nuits: %d\n" +
            "Montant total: %.2f MAD\n" +
            "Statut: %s",
            reservation.getId(),
            reservation.getClient().getPrenom(),
            reservation.getClient().getNom(),
            reservation.getChambre().getNumero(),
            reservation.getChambre().getType().getLibelle(),
            reservation.getDateDebut().format(formatter),
            reservation.getDateFin().format(formatter),
            ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin()),
            reservation.getMontantTotal().doubleValue(),
            reservation.getStatut().getLibelle()
        );

        alert.setContentText(message);
        alert.showAndWait();
    }

    private void fermerFenetre() {
        Stage stage = (Stage) nouvelleDateArrivee.getScene().getWindow();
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


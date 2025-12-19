package com.oussamalamrabet.hotel.employee.controller;

import com.oussamalamrabet.hotel.common.model.Reservation;
import com.oussamalamrabet.hotel.common.model.StatutReservation;
import com.oussamalamrabet.hotel.employee.service.RMIClientService;
import com.oussamalamrabet.hotel.employee.service.TestDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;

import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;

public class ReservationsController {

    private static final Logger logger = LoggerFactory.getLogger(ReservationsController.class);

    @FXML private ComboBox<StatutReservation> statutComboBox;
    @FXML private DatePicker dateDebutPicker;
    @FXML private DatePicker dateFinPicker;
    @FXML private TableView<Reservation> reservationsTable;
    @FXML private TableColumn<Reservation, Long> idColumn;
    @FXML private TableColumn<Reservation, String> clientColumn;
    @FXML private TableColumn<Reservation, String> chambreColumn;
    @FXML private Label countLabel;

    // Boutons d'action
    @FXML private Button detailsButton;
    @FXML private Button modifierButton;
    @FXML private Button changerStatutButton;
    @FXML private Button annulerButton;
    @FXML private Button confirmerButton;
    @FXML private Button checkInButton;
    @FXML private Button checkOutButton;

    private RMIClientService rmiService;
    private ObservableList<Reservation> reservationsData;

    @FXML
    public void initialize() {
        rmiService = RMIClientService.getInstance();
        reservationsData = FXCollections.observableArrayList();
        reservationsTable.setItems(reservationsData);

        statutComboBox.setItems(FXCollections.observableArrayList(StatutReservation.values()));

        // Configurer les colonnes pour afficher les ID au lieu des objets
        configurationColonnesTable();

        // Désactiver les boutons par défaut
        desactiverTousBoutons();

        // Listener sur la sélection pour activer/désactiver les boutons
        reservationsTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                if (newValue == null) {
                    desactiverTousBoutons();
                } else {
                    activerBoutonsSelonStatut(newValue);
                }
            });

        chargerReservations();
    }

    private void configurationColonnesTable() {
        // Colonne Client : afficher "ID: Nom Prénom"
        clientColumn.setCellValueFactory(cellData -> {
            Reservation reservation = cellData.getValue();
            if (reservation.getClient() != null) {
                String nom = reservation.getClient().getNom() != null ? reservation.getClient().getNom() : "";
                String prenom = reservation.getClient().getPrenom() != null ? reservation.getClient().getPrenom() : "";
                String clientDisplay = String.format("#%d: %s %s",
                    reservation.getClient().getId(),
                    nom.trim(),
                    prenom.trim()).trim();
                return new javafx.beans.property.SimpleStringProperty(clientDisplay);
            }
            return new javafx.beans.property.SimpleStringProperty("Client non défini");
        });

        // Colonne Chambre : afficher "Ch. Numéro"
        chambreColumn.setCellValueFactory(cellData -> {
            Reservation reservation = cellData.getValue();
            if (reservation.getChambre() != null) {
                return new javafx.beans.property.SimpleStringProperty(
                    "Ch. " + reservation.getChambre().getNumero()
                );
            }
            return new javafx.beans.property.SimpleStringProperty("Chambre non définie");
        });
    }

    private void chargerReservations() {
        new Thread(() -> {
            try {
                List<Reservation> reservations = rmiService.getReservationService().getAllReservations();
                Platform.runLater(() -> {
                    reservationsData.clear();
                    reservationsData.addAll(reservations);
                    updateCount();
                });
            } catch (Exception e) {
                logger.warn("Serveur RMI non disponible, utilisation des données de test", e);
                Platform.runLater(() -> {
                    reservationsData.clear();
                    reservationsData.addAll(TestDataService.getInstance().getReservations());
                    updateCount();
                    showInfo("Mode données de test - Serveur RMI non disponible");
                });
            }
        }).start();
    }

    @FXML
    private void handleFilter() {
        StatutReservation statut = statutComboBox.getValue();
        LocalDate dateDebut = dateDebutPicker.getValue();
        LocalDate dateFin = dateFinPicker.getValue();

        new Thread(() -> {
            try {
                List<Reservation> reservations;

                if (statut != null) {
                    reservations = rmiService.getReservationService().getReservationsByStatut(statut);
                } else if (dateDebut != null && dateFin != null) {
                    reservations = rmiService.getReservationService().getReservationsPourPeriode(dateDebut, dateFin);
                } else {
                    reservations = rmiService.getReservationService().getAllReservations();
                }

                Platform.runLater(() -> {
                    reservationsData.clear();
                    reservationsData.addAll(reservations);
                    updateCount();
                });

            } catch (RemoteException e) {
                e.printStackTrace();
                showError("Erreur lors du filtrage");
            }
        }).start();
    }

    @FXML
    private void handleShowAll() {
        statutComboBox.setValue(null);
        dateDebutPicker.setValue(null);
        dateFinPicker.setValue(null);
        chargerReservations();
    }

    @FXML
    private void handleNouvelleReservation() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/fxml/nouvelle-reservation.fxml"));
            javafx.scene.Parent root = loader.load();

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Nouvelle Réservation");
            stage.setScene(new javafx.scene.Scene(root, 900, 800));
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);

            stage.setOnHidden(e -> chargerReservations()); // Recharger après fermeture

            stage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Impossible d'ouvrir l'interface de nouvelle réservation: " + e.getMessage());
        }
    }

    @FXML
    private void handleDetails() {
        Reservation selected = reservationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner une réservation");
            return;
        }

        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Détails Réservation");
        alert.setHeaderText("Réservation #" + selected.getId());
        alert.setContentText(
            "Client: " + selected.getClient().getPrenom() + " " + selected.getClient().getNom() + "\n" +
            "Chambre: " + selected.getChambre().getNumero() + "\n" +
            "Du: " + selected.getDateDebut() + "\n" +
            "Au: " + selected.getDateFin() + "\n" +
            "Personnes: " + selected.getNombrePersonnes() + "\n" +
            "Montant: " + selected.getMontantTotal() + " MAD\n" +
            "Statut: " + selected.getStatut().getLibelle()
        );
        alert.showAndWait();
    }

    @FXML
    private void handleModifier() {
        Reservation selected = reservationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner une réservation");
            return;
        }

        // Vérifier si la réservation peut être modifiée
        if (selected.getStatut() == StatutReservation.ANNULEE) {
            showError("Une réservation annulée ne peut pas être modifiée");
            return;
        }

        if (selected.getStatut() == StatutReservation.TERMINEE) {
            showError("Une réservation terminée ne peut pas être modifiée");
            return;
        }

        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/fxml/modifier-reservation.fxml"));
            javafx.scene.Parent root = loader.load();

            // Passer la réservation au contrôleur
            ModifierReservationController controller = loader.getController();
            controller.setReservation(selected);

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.setTitle("Modifier Réservation #" + selected.getId());
            stage.setScene(new javafx.scene.Scene(root, 900, 800));
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);

            stage.setOnHidden(e -> chargerReservations()); // Recharger après fermeture

            stage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Impossible d'ouvrir l'interface de modification: " + e.getMessage());
        }
    }

    @FXML
    private void handleChangerStatut() {
        Reservation selected = reservationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner une réservation");
            return;
        }

        // Créer un dialogue de choix de statut
        ChoiceDialog<StatutReservation> dialog = new ChoiceDialog<>(
            selected.getStatut(),
            StatutReservation.values()
        );
        dialog.setTitle("Changer le statut");
        dialog.setHeaderText("Réservation #" + selected.getId() + " - " +
                           selected.getClient().getPrenom() + " " + selected.getClient().getNom());
        dialog.setContentText("Nouveau statut:");

        // Personnaliser l'affichage des statuts
        dialog.getItems().clear();
        for (StatutReservation statut : StatutReservation.values()) {
            dialog.getItems().add(statut);
        }
        dialog.setSelectedItem(selected.getStatut());

        dialog.showAndWait().ifPresent(nouveauStatut -> {
            if (nouveauStatut == selected.getStatut()) {
                showInfo("Le statut est déjà " + nouveauStatut.getLibelle());
                return;
            }

            // Confirmer le changement
            Alert confirm = new Alert(AlertType.CONFIRMATION);
            confirm.setTitle("Confirmation");
            confirm.setHeaderText("Changer le statut de la réservation");
            confirm.setContentText(String.format(
                "Êtes-vous sûr de vouloir changer le statut de :\n\n" +
                "%s → %s\n\n" +
                "Réservation #%d - %s %s",
                selected.getStatut().getLibelle(),
                nouveauStatut.getLibelle(),
                selected.getId(),
                selected.getClient().getPrenom(),
                selected.getClient().getNom()
            ));

            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    changerStatutReservation(selected, nouveauStatut);
                }
            });
        });
    }

    private void changerStatutReservation(Reservation reservation, StatutReservation nouveauStatut) {
        new Thread(() -> {
            try {
                rmiService.getReservationService().changerStatutReservation(reservation.getId(), nouveauStatut);
                Platform.runLater(() -> {
                    chargerReservations();
                    showSuccess("Statut changé de " + reservation.getStatut().getLibelle() +
                               " vers " + nouveauStatut.getLibelle());
                });
            } catch (RemoteException e) {
                e.printStackTrace();
                Platform.runLater(() ->
                    showError("Erreur lors du changement de statut: " + e.getMessage()));
            }
        }).start();
    }

    @FXML
    private void handleAnnuler() {
        Reservation selected = reservationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner une réservation");
            return;
        }

        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Annuler la réservation");
        confirm.setContentText("Voulez-vous vraiment annuler cette réservation ?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                new Thread(() -> {
                    try {
                        rmiService.getReservationService().annulerReservation(selected.getId());
                        Platform.runLater(() -> {
                            chargerReservations();
                            showSuccess("Réservation annulée");
                        });
                    } catch (RemoteException e) {
                        e.printStackTrace();
                        showError("Erreur lors de l'annulation");
                    }
                }).start();
            }
        });
    }

    @FXML
    private void handleConfirmer() {
        changerStatut("confirmer");
    }

    @FXML
    private void handleCheckIn() {
        Reservation selected = reservationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner une réservation");
            return;
        }

        new Thread(() -> {
            try {
                rmiService.getReservationService().effectuerCheckIn(selected.getId());
                Platform.runLater(() -> {
                    chargerReservations();
                    showSuccess("Check-in effectué");
                });
            } catch (RemoteException e) {
                e.printStackTrace();
                showError("Erreur lors du check-in");
            }
        }).start();
    }

    @FXML
    private void handleCheckOut() {
        Reservation selected = reservationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner une réservation");
            return;
        }

        new Thread(() -> {
            try {
                rmiService.getReservationService().effectuerCheckOut(selected.getId());
                Platform.runLater(() -> {
                    chargerReservations();
                    showSuccess("Check-out effectué");
                });
            } catch (RemoteException e) {
                e.printStackTrace();
                showError("Erreur lors du check-out");
            }
        }).start();
    }

    private void changerStatut(String action) {
        Reservation selected = reservationsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner une réservation");
            return;
        }

        new Thread(() -> {
            try {
                rmiService.getReservationService().confirmerReservation(selected.getId());
                Platform.runLater(() -> {
                    chargerReservations();
                    showSuccess("Réservation confirmée");
                });
            } catch (RemoteException e) {
                e.printStackTrace();
                showError("Erreur lors de la confirmation");
            }
        }).start();
    }

    private void updateCount() {
        countLabel.setText(reservationsData.size() + " réservation(s)");
    }

    private void desactiverTousBoutons() {
        detailsButton.setDisable(true);
        modifierButton.setDisable(true);
        changerStatutButton.setDisable(true);
        annulerButton.setDisable(true);
        confirmerButton.setDisable(true);
        checkInButton.setDisable(true);
        checkOutButton.setDisable(true);
    }

    private void activerBoutonsSelonStatut(Reservation reservation) {
        StatutReservation statut = reservation.getStatut();

        // Détails toujours disponible
        detailsButton.setDisable(false);

        // Modifier : uniquement si EN_ATTENTE, CONFIRMEE ou EN_COURS
        // (modification complète de la réservation interdite si ANNULEE ou TERMINEE)
        modifierButton.setDisable(
            statut == StatutReservation.ANNULEE ||
            statut == StatutReservation.TERMINEE
        );

        // Changer Statut : toujours disponible (permet de changer n'importe quel statut)
        changerStatutButton.setDisable(false);

        // Annuler : toujours disponible
        annulerButton.setDisable(false);

        // Confirmer : toujours disponible
        confirmerButton.setDisable(false);

        // Check-in : toujours disponible
        checkInButton.setDisable(false);

        // Check-out : toujours disponible
        checkOutButton.setDisable(false);
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showWarning(String message) {
        Alert alert = new Alert(AlertType.WARNING);
        alert.setTitle("Attention");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

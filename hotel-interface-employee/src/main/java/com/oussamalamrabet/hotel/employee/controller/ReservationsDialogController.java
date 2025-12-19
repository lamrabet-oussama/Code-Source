package com.oussamalamrabet.hotel.employee.controller;

import com.oussamalamrabet.hotel.common.model.Client;
import com.oussamalamrabet.hotel.common.model.Reservation;
import com.oussamalamrabet.hotel.common.model.StatutReservation;
import com.oussamalamrabet.hotel.employee.service.RMIClientService;
import com.oussamalamrabet.hotel.employee.util.ClientsUtil;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;

import java.rmi.RemoteException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

public class ReservationsDialogController {

    @FXML private Label clientInfoLabel;
    @FXML private Label clientDetailsLabel;
    @FXML private Label totalReservationsLabel;
    @FXML private Label reservationsActivesLabel;
    @FXML private Label totalNuiteesLabel;

    @FXML private ComboBox<StatutReservation> statutComboBox;
    @FXML private DatePicker dateDebutFiltre;
    @FXML private DatePicker dateFinFiltre;

    @FXML private TableView<Reservation> reservationsTable;
    @FXML private TableColumn<Reservation, String> idColumn;
    @FXML private TableColumn<Reservation, String> chambreColumn;
    @FXML private TableColumn<Reservation, String> typeColumn;
    @FXML private TableColumn<Reservation, String> dateDebutColumn;
    @FXML private TableColumn<Reservation, String> dateFinColumn;
    @FXML private TableColumn<Reservation, String> dureeColumn;
    @FXML private TableColumn<Reservation, String> statutColumn;
    @FXML private TableColumn<Reservation, String> prixColumn;

    @FXML private TextArea detailsTextArea;

    @FXML private ButtonType closeButtonType;

    private Client client;
    private RMIClientService rmiService;
    private ObservableList<Reservation> reservationsData;
    private List<Reservation> toutesReservations;

    @FXML
    public void initialize() {
        rmiService = RMIClientService.getInstance();
        reservationsData = FXCollections.observableArrayList();
        reservationsTable.setItems(reservationsData);

        setupTable();
        setupFilters();
        setupListeners();
    }

    private void setupTable() {
        // Configuration des colonnes
        idColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty("#" + cellData.getValue().getId().toString()));

        chambreColumn.setCellValueFactory(cellData -> {
            var chambre = cellData.getValue().getChambre();
            return new SimpleStringProperty(chambre != null ? chambre.getNumero() : "N/A");
        });

        typeColumn.setCellValueFactory(cellData -> {
            var chambre = cellData.getValue().getChambre();
            return new SimpleStringProperty(chambre != null ? chambre.getType().getLibelle() : "N/A");
        });

        dateDebutColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getDateDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));

        dateFinColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getDateFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))));

        dureeColumn.setCellValueFactory(cellData -> {
            long nuits = ChronoUnit.DAYS.between(
                cellData.getValue().getDateDebut(),
                cellData.getValue().getDateFin()
            );
            return new SimpleStringProperty(nuits + " nuit" + (nuits > 1 ? "s" : ""));
        });

        statutColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getStatut().getLibelle()));

        prixColumn.setCellValueFactory(cellData -> {
            double prix = cellData.getValue().getMontantTotal() != null ?
                         cellData.getValue().getMontantTotal().doubleValue() : 0.0;
            return new SimpleStringProperty(String.format("%.2f MAD", prix));
        });

        // Styling des lignes selon le statut
        reservationsTable.setRowFactory(tv -> new TableRow<Reservation>() {
            @Override
            protected void updateItem(Reservation reservation, boolean empty) {
                super.updateItem(reservation, empty);
                if (empty || reservation == null) {
                    setStyle("");
                } else {
                    switch (reservation.getStatut()) {
                        case CONFIRMEE:
                            setStyle("-fx-background-color: #d5f4e6;");
                            break;
                        case ANNULEE:
                            setStyle("-fx-background-color: #ffeaa7;");
                            break;
                        case TERMINEE:
                            setStyle("-fx-background-color: #fd79a8;");
                            break;
                        default:
                            setStyle("");
                    }
                }
            }
        });
    }

    private void setupFilters() {
        statutComboBox.getItems().addAll(StatutReservation.values());
        statutComboBox.setConverter(new javafx.util.StringConverter<StatutReservation>() {
            @Override
            public String toString(StatutReservation statut) {
                return statut != null ? statut.getLibelle() : "Tous";
            }

            @Override
            public StatutReservation fromString(String string) {
                return null;
            }
        });
    }

    private void setupListeners() {
        reservationsTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> afficherDetails(newValue)
        );
    }

    public void setClient(Client client) {
        this.client = client;
        if (client != null) {
            clientInfoLabel.setText("Client: " + ClientsUtil.formatNomComplet(client));
            clientDetailsLabel.setText(
                "Email: " + client.getEmail() + " | Type: " + client.getTypeClient().getLibelle()
            );
            chargerReservations();
        }
    }

    private void chargerReservations() {
        if (rmiService == null || client == null) {
            return;
        }

        new Thread(() -> {
            try {
                List<Reservation> reservations = rmiService.getReservationService()
                    .getReservationsByClient(client.getId());

                Platform.runLater(() -> {
                    toutesReservations = reservations;
                    reservationsData.clear();
                    reservationsData.addAll(reservations);
                    updateStatistiques();
                });

            } catch (RemoteException e) {
                e.printStackTrace();
                Platform.runLater(() ->
                    showError("Erreur lors du chargement des réservations: " + e.getMessage())
                );
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() ->
                    showError("Erreur inattendue: " + e.getMessage())
                );
            }
        }).start();
    }

    private void updateStatistiques() {
        int total = reservationsData.size();
        long actives = reservationsData.stream()
            .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE)
            .count();
        long totalNuitees = reservationsData.stream()
            .mapToLong(r -> ChronoUnit.DAYS.between(r.getDateDebut(), r.getDateFin()))
            .sum();

        totalReservationsLabel.setText(String.valueOf(total));
        reservationsActivesLabel.setText(String.valueOf(actives));
        totalNuiteesLabel.setText(String.valueOf(totalNuitees));
    }

    @FXML
    private void handleFiltrer() {
        if (toutesReservations == null) return;

        StatutReservation statutFiltre = statutComboBox.getValue();
        LocalDate dateDebut = dateDebutFiltre.getValue();
        LocalDate dateFin = dateFinFiltre.getValue();

        List<Reservation> reservationsFiltrees = toutesReservations.stream()
            .filter(r -> statutFiltre == null || r.getStatut() == statutFiltre)
            .filter(r -> dateDebut == null || !r.getDateFin().isBefore(dateDebut))
            .filter(r -> dateFin == null || !r.getDateDebut().isAfter(dateFin))
            .collect(Collectors.toList());

        reservationsData.clear();
        reservationsData.addAll(reservationsFiltrees);
        updateStatistiques();
    }

    @FXML
    private void handleTout() {
        statutComboBox.setValue(null);
        dateDebutFiltre.setValue(null);
        dateFinFiltre.setValue(null);

        if (toutesReservations != null) {
            reservationsData.clear();
            reservationsData.addAll(toutesReservations);
            updateStatistiques();
        }
    }

    @FXML
    private void handleActualiser() {
        chargerReservations();
    }

    @FXML
    private void handleExporterPDF() {
        showInfo("Fonctionnalité d'export PDF sera bientôt disponible");
    }

    @FXML
    private void handleEnvoyerEmail() {
        showInfo("Fonctionnalité d'envoi par email sera bientôt disponible");
    }

    private void afficherDetails(Reservation reservation) {
        if (reservation == null) {
            detailsTextArea.setText("Sélectionnez une réservation pour voir les détails...");
            return;
        }

        StringBuilder details = new StringBuilder();
        details.append("═══ DÉTAILS DE LA RÉSERVATION #").append(reservation.getId()).append(" ═══\n\n");

        details.append("📅 DATES:\n");
        details.append("   • Arrivée: ").append(reservation.getDateDebut().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\n");
        details.append("   • Départ: ").append(reservation.getDateFin().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\n");
        details.append("   • Durée: ").append(ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin())).append(" nuit(s)\n\n");

        if (reservation.getChambre() != null) {
            var chambre = reservation.getChambre();
            details.append("🏨 CHAMBRE:\n");
            details.append("   • Numéro: ").append(chambre.getNumero()).append("\n");
            details.append("   • Type: ").append(chambre.getType().getLibelle()).append("\n");
            details.append("   • Étage: ").append(chambre.getEtage()).append("\n");
            details.append("   • Capacité: ").append(chambre.getCapacite()).append(" personne(s)\n\n");
        }

        details.append("💰 TARIFICATION:\n");
        double prixTotal = reservation.getMontantTotal() != null ?
                          reservation.getMontantTotal().doubleValue() : 0.0;
        details.append("   • Prix total: ").append(String.format("%.2f MAD", prixTotal)).append("\n");
        long nuits = ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin());
        if (nuits > 0) {
            details.append("   • Prix par nuit: ").append(String.format("%.2f MAD", prixTotal / nuits)).append("\n");
        }
        details.append("\n");

        details.append("📋 STATUT: ").append(reservation.getStatut().getLibelle()).append("\n");

        if (reservation.getDateCreation() != null) {
            details.append("📝 Créée le: ").append(reservation.getDateCreation().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        }

        detailsTextArea.setText(details.toString());
    }

    private void showError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Erreur");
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

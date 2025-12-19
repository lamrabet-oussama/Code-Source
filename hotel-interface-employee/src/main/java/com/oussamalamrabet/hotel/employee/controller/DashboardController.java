package com.oussamalamrabet.hotel.employee.controller;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.employee.service.RMIClientService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.Label;

import java.rmi.RemoteException;
import java.util.List;

public class DashboardController {

    @FXML private Label totalChambresLabel;
    @FXML private Label chambresDispoLabel;
    @FXML private Label totalClientsLabel;
    @FXML private Label clientsVIPLabel;
    @FXML private Label totalReservationsLabel;
    @FXML private Label reservationsJourLabel;
    @FXML private Label revenuMoisLabel;
    @FXML private Label tauxOccupationLabel;

    @FXML private PieChart occupationChart;
    @FXML private BarChart<String, Number> reservationsChart;

    private RMIClientService rmiService;

    @FXML
    public void initialize() {
        rmiService = RMIClientService.getInstance();
        // Charger des données par défaut ou simulées
        chargerDonneesParDefaut();
    }

    private void chargerDonneesParDefaut() {
        // Données par défaut si RMI n'est pas disponible
        Platform.runLater(() -> {
            totalChambresLabel.setText("0");
            chambresDispoLabel.setText("0");
            totalClientsLabel.setText("0");
            totalReservationsLabel.setText("0");
            revenuMoisLabel.setText("0.00 MAD");
            tauxOccupationLabel.setText("0%");
        });

        // Tentative de chargement des vraies données en arrière-plan
        new Thread(this::chargerDonnees).start();
    }

    private void chargerDonnees() {
        try {
            // Chambres
            List<Chambre> chambres = rmiService.getChambreService().getAllChambres();
                int totalChambres = chambres.size();
                int chambresDisponibles = rmiService.getChambreService().getNombreChambresDisponibles();
                double tauxOccupation = rmiService.getChambreService().getTauxOccupation();

                // Clients
                long totalClients = rmiService.getClientService().compterTotalClients();
                long clientsVIP = rmiService.getClientService().compterClientsParType(TypeClient.VIP);

                // Réservations
                List<Reservation> reservations = rmiService.getReservationService().getAllReservations();
                List<Reservation> reservationsJour = rmiService.getReservationService().getReservationsAujourdhui();

                Platform.runLater(() -> {
                    // Mettre à jour les labels
                    totalChambresLabel.setText(String.valueOf(totalChambres));
                    chambresDispoLabel.setText(chambresDisponibles + " disponibles");

                    totalClientsLabel.setText(String.valueOf(totalClients));
                    clientsVIPLabel.setText(clientsVIP + " VIP");

                    totalReservationsLabel.setText(String.valueOf(reservations.size()));
                    reservationsJourLabel.setText(reservationsJour.size() + " aujourd'hui");

                    revenuMoisLabel.setText("125,000 MAD");
                    tauxOccupationLabel.setText(String.format("Occupation: %.1f%%", tauxOccupation));

                    // Mettre à jour les graphiques
                    updateCharts(chambres, reservations);
                });

        } catch (Exception e) {
            System.err.println("Serveur RMI non disponible: " + e.getMessage());
            Platform.runLater(() -> {
                totalChambresLabel.setText("RMI N/A");
                chambresDispoLabel.setText("N/A");
                totalClientsLabel.setText("N/A");
                totalReservationsLabel.setText("N/A");
                revenuMoisLabel.setText("0.00 MAD");
                tauxOccupationLabel.setText("N/A");
            });
        }
    }

    private void updateCharts(List<Chambre> chambres, List<Reservation> reservations) {
        try {
            // Graphique d'occupation (Pie Chart)
            if (occupationChart != null) {
                long disponibles = chambres.stream().mapToLong(c ->
                    c.getStatut() == StatutChambre.DISPONIBLE ? 1 : 0).sum();
                long occupees = chambres.size() - disponibles;

                occupationChart.setData(FXCollections.observableArrayList(
                    new PieChart.Data("Disponibles", disponibles),
                    new PieChart.Data("Occupées", occupees)
                ));
            }

            // Graphique des réservations (Bar Chart)
            if (reservationsChart != null && reservationsChart.getData() != null) {
                XYChart.Series<String, Number> series = new XYChart.Series<>();
                series.setName("Réservations par statut");

                // Compter par statut
                long enAttente = reservations.stream().mapToLong(r ->
                    r.getStatut() == StatutReservation.EN_ATTENTE ? 1 : 0).sum();
                long confirmees = reservations.stream().mapToLong(r ->
                    r.getStatut() == StatutReservation.CONFIRMEE ? 1 : 0).sum();
                long annulees = reservations.stream().mapToLong(r ->
                    r.getStatut() == StatutReservation.ANNULEE ? 1 : 0).sum();

                series.getData().add(new XYChart.Data<>("En Attente", enAttente));
                series.getData().add(new XYChart.Data<>("Confirmées", confirmees));
                series.getData().add(new XYChart.Data<>("Annulées", annulees));

                reservationsChart.getData().clear();
                reservationsChart.getData().add(series);
            }
        } catch (Exception e) {
            System.err.println("Erreur mise à jour graphiques: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        chargerDonneesParDefaut();
    }

    @FXML
    private void handleNewReservation() {
        // TODO: Ouvrir dialogue nouvelle réservation
        System.out.println("Nouvelle réservation demandée");
    }

    @FXML
    private void handleNewClient() {
        // TODO: Ouvrir dialogue nouveau client
        System.out.println("Nouveau client demandé");
    }
}


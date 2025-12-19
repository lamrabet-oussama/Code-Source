package com.oussamalamrabet.hotel.employee.controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;

import java.time.LocalDate;

public class RapportsController {

    @FXML private DatePicker dateDebutPicker;
    @FXML private DatePicker dateFinPicker;
    @FXML private LineChart<String, Number> revenusChart;
    @FXML private BarChart<String, Number> occupationChart;

    @FXML private Label tauxOccupationLabel;
    @FXML private Label chambresOccupeesLabel;
    @FXML private Label chambresDisponiblesLabel;
    @FXML private Label revenuTotalLabel;
    @FXML private Label revenuHebergementLabel;
    @FXML private Label revenuServicesLabel;
    @FXML private Label nbReservationsLabel;
    @FXML private Label nbClientsLabel;
    @FXML private Label montantMoyenLabel;

    @FXML
    public void initialize() {
        dateDebutPicker.setValue(LocalDate.now().minusMonths(6));
        dateFinPicker.setValue(LocalDate.now());

        chargerGraphiques();
        chargerStatistiques();
    }

    private void chargerGraphiques() {
        // Graphique revenus
        XYChart.Series<String, Number> revenusSeries = new XYChart.Series<>();
        revenusSeries.setName("Revenus");
        revenusSeries.getData().add(new XYChart.Data<>("Jan", 95000));
        revenusSeries.getData().add(new XYChart.Data<>("Fév", 105000));
        revenusSeries.getData().add(new XYChart.Data<>("Mar", 110000));
        revenusSeries.getData().add(new XYChart.Data<>("Avr", 120000));
        revenusSeries.getData().add(new XYChart.Data<>("Mai", 125000));
        revenusSeries.getData().add(new XYChart.Data<>("Juin", 135000));
        revenusChart.getData().add(revenusSeries);

        // Graphique occupation
        XYChart.Series<String, Number> occupationSeries = new XYChart.Series<>();
        occupationSeries.setName("Taux d'occupation");
        occupationSeries.getData().add(new XYChart.Data<>("Jan", 65));
        occupationSeries.getData().add(new XYChart.Data<>("Fév", 70));
        occupationSeries.getData().add(new XYChart.Data<>("Mar", 75));
        occupationSeries.getData().add(new XYChart.Data<>("Avr", 80));
        occupationSeries.getData().add(new XYChart.Data<>("Mai", 85));
        occupationSeries.getData().add(new XYChart.Data<>("Juin", 90));
        occupationChart.getData().add(occupationSeries);
    }

    private void chargerStatistiques() {
        // Occupation
        tauxOccupationLabel.setText("Taux: 85%");
        chambresOccupeesLabel.setText("Occupées: 42");
        chambresDisponiblesLabel.setText("Disponibles: 8");

        // Revenus
        revenuTotalLabel.setText("Total: 125,000 MAD");
        revenuHebergementLabel.setText("Hébergement: 106,250 MAD");
        revenuServicesLabel.setText("Services: 18,750 MAD");

        // Réservations
        nbReservationsLabel.setText("Nombre: 156");
        nbClientsLabel.setText("Clients: 89");
        montantMoyenLabel.setText("Montant moyen: 801 MAD");
    }

    @FXML
    private void handleGenerer() {
        LocalDate dateDebut = dateDebutPicker.getValue();
        LocalDate dateFin = dateFinPicker.getValue();

        if (dateDebut == null || dateFin == null) {
            showWarning("Veuillez sélectionner une période");
            return;
        }

        // TODO: Générer rapports avec EJB
        showInfo("Rapports générés pour la période du " + dateDebut + " au " + dateFin);
    }

    @FXML
    private void handleExportPDF() {
        showInfo("Export PDF en développement");
    }

    @FXML
    private void handleExportExcel() {
        showInfo("Export Excel en développement");
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Attention");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}


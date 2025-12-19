package com.oussamalamrabet.hotel.employee.controller;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.employee.service.TestDataService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.GridPane;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class PaiementsController {

    // Contrôles FXML
    @FXML private ComboBox<StatutPaiement> statutPaiementComboBox;
    @FXML private ComboBox<String> methodePaiementComboBox;
    @FXML private DatePicker dateDebutPaiementPicker;
    @FXML private DatePicker dateFinPaiementPicker;
    @FXML private TableView<Paiement> paiementsTable;
    @FXML private Label statistiquesPaiementLabel;
    @FXML private Label totalValidesLabel;
    @FXML private Label totalAttenteLabel;
    @FXML private Label totalAnnulesLabel;

    // Colonnes de la table
    @FXML private TableColumn<Paiement, Long> idPaiementColumn;
    @FXML private TableColumn<Paiement, String> numeroPaiementColumn;
    @FXML private TableColumn<Paiement, String> facturePaiementColumn;
    @FXML private TableColumn<Paiement, String> datePaiementColumn;
    @FXML private TableColumn<Paiement, String> montantPaiementColumn;
    @FXML private TableColumn<Paiement, String> methodePaiementColumn;
    @FXML private TableColumn<Paiement, String> statutPaiementColumn;

    // Boutons
    @FXML private Button detailsPaiementButton;
    @FXML private Button nouveauPaiementButton;
    @FXML private Button validerPaiementButton;
    @FXML private Button annulerPaiementButton;
    @FXML private Button exporterPaiementsButton;

    private ObservableList<Paiement> paiementsData;

    @FXML
    public void initialize() {
        paiementsData = FXCollections.observableArrayList();
        paiementsTable.setItems(paiementsData);

        // Configuration des ComboBox
        if (statutPaiementComboBox != null) {
            statutPaiementComboBox.setItems(FXCollections.observableArrayList(StatutPaiement.values()));
        }

        if (methodePaiementComboBox != null) {
            methodePaiementComboBox.setItems(FXCollections.observableArrayList(
                "CARTE_BANCAIRE", "VIREMENT", "ESPECES", "CHEQUE", "MOBILE_MONEY"
            ));
        }

        // Configuration des colonnes
        configurerColonnesTable();

        // Désactiver les boutons par défaut
        desactiverBoutons();

        // Listener sur la sélection
        paiementsTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                if (newValue == null) {
                    desactiverBoutons();
                } else {
                    activerBoutonsSelonStatut(newValue);
                }
            }
        );

        chargerPaiements();
    }

    private void configurerColonnesTable() {
        // Configuration des colonnes avec PropertyValueFactory
        if (idPaiementColumn != null) {
            idPaiementColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("id"));
        }

        if (numeroPaiementColumn != null) {
            numeroPaiementColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("numeroPaiement"));
        }

        // Configuration des colonnes personnalisées
        if (facturePaiementColumn != null) {
            facturePaiementColumn.setCellValueFactory(cellData -> {
                Paiement paiement = cellData.getValue();
                if (paiement.getFacture() != null && paiement.getFacture().getNumeroFacture() != null) {
                    return new javafx.beans.property.SimpleStringProperty(paiement.getFacture().getNumeroFacture());
                } else {
                    return new javafx.beans.property.SimpleStringProperty("FAC-N/A");
                }
            });
        }

        if (datePaiementColumn != null) {
            datePaiementColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                    cellData.getValue().getDatePaiement() != null ?
                    cellData.getValue().getDatePaiement().toString() : "N/A"
                )
            );
        }

        if (montantPaiementColumn != null) {
            montantPaiementColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                    String.format("%.2f MAD", cellData.getValue().getMontant().doubleValue())
                )
            );
        }

        if (methodePaiementColumn != null) {
            methodePaiementColumn.setCellValueFactory(cellData ->
                new javafx.beans.property.SimpleStringProperty(
                    cellData.getValue().getTypePaiement() != null ?
                    cellData.getValue().getTypePaiement().getLibelle() : "N/A"
                )
            );
        }

        if (statutPaiementColumn != null) {
            statutPaiementColumn.setCellValueFactory(cellData -> {
                Paiement p = cellData.getValue();
                String statut = "N/A";
                if (p.isValide()) {
                    statut = "Validé";
                } else if (p.isAnnule()) {
                    statut = "Annulé";
                } else {
                    statut = "En attente";
                }
                return new javafx.beans.property.SimpleStringProperty(statut);
            });
        }
    }

    private void chargerPaiements() {
        Platform.runLater(() -> {
            try {
                List<Paiement> paiements = TestDataService.getInstance().getPaiements();
                paiementsData.clear();
                paiementsData.addAll(paiements);
                mettreAJourStatistiquesPaiements();
                showInfo("Mode données de test - Paiements chargés");
            } catch (Exception e) {
                showError("Erreur lors du chargement des paiements: " + e.getMessage());
            }
        });
    }

    @FXML
    private void handleNouveauPaiement() {
        // Dialogue pour nouveau paiement
        Dialog<Paiement> dialog = new Dialog<>();
        dialog.setTitle("Nouveau Paiement");
        dialog.setHeaderText("Enregistrer un nouveau paiement");

        // Contenu du dialogue
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        ComboBox<String> factureCombo = new ComboBox<>();
        factureCombo.getItems().addAll("FAC-2024-001", "FAC-2024-002", "FAC-2024-003");
        TextField montantField = new TextField();
        ComboBox<String> methodeCombo = new ComboBox<>();
        methodeCombo.getItems().addAll("CARTE_BANCAIRE", "VIREMENT", "ESPECES", "CHEQUE");
        TextArea descriptionArea = new TextArea();
        descriptionArea.setPrefRowCount(3);

        grid.add(new Label("Facture:"), 0, 0);
        grid.add(factureCombo, 1, 0);
        grid.add(new Label("Montant:"), 0, 1);
        grid.add(montantField, 1, 1);
        grid.add(new Label("Méthode:"), 0, 2);
        grid.add(methodeCombo, 1, 2);
        grid.add(new Label("Description:"), 0, 3);
        grid.add(descriptionArea, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                try {
                    TypePaiement typePaiement = TypePaiement.CARTE_BANCAIRE; // Par défaut
                    String methode = methodeCombo.getValue();
                    if (methode != null) {
                        switch (methode) {
                            case "CARTE_BANCAIRE": typePaiement = TypePaiement.CARTE_BANCAIRE; break;
                            case "VIREMENT": typePaiement = TypePaiement.VIREMENT; break;
                            case "ESPECES": typePaiement = TypePaiement.ESPECES; break;
                            case "CHEQUE": typePaiement = TypePaiement.CHEQUE; break;
                        }
                    }

                    return Paiement.builder()
                            .id((long) (paiementsData.size() + 1))
                            .numeroPaiement("PAY-2024-" + String.format("%03d", paiementsData.size() + 1))
                            .montant(new BigDecimal(montantField.getText()))
                            .datePaiement(java.time.LocalDateTime.now())
                            .typePaiement(typePaiement)
                            .valide(false)
                            .annule(false)
                            .notes(descriptionArea.getText())
                            .build();
                } catch (Exception e) {
                    showError("Données invalides: " + e.getMessage());
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(paiement -> {
            if (paiement != null) {
                paiementsData.add(paiement);
                mettreAJourStatistiquesPaiements();
                showSuccess("Paiement créé avec succès");
            }
        });
    }

    @FXML
    private void handleValiderPaiement() {
        Paiement selected = paiementsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner un paiement");
            return;
        }

        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("Validation Paiement");
        confirm.setHeaderText("Valider le paiement");
        confirm.setContentText("Confirmer la validation de ce paiement ?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Simuler la validation
                Paiement paiementValide = Paiement.builder()
                        .id(selected.getId())
                        .numeroPaiement(selected.getNumeroPaiement())
                        .facture(selected.getFacture())
                        .montant(selected.getMontant())
                        .datePaiement(selected.getDatePaiement())
                        .typePaiement(selected.getTypePaiement())
                        .valide(true)
                        .annule(false)
                        .notes(selected.getNotes())
                        .build();

                int index = paiementsData.indexOf(selected);
                paiementsData.set(index, paiementValide);
                mettreAJourStatistiquesPaiements();
                showSuccess("Paiement validé");
            }
        });
    }

    @FXML
    private void handleAnnulerPaiement() {
        Paiement selected = paiementsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner un paiement");
            return;
        }

        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("Annulation Paiement");
        confirm.setHeaderText("Annuler le paiement");
        confirm.setContentText("Confirmer l'annulation de ce paiement ?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                // Simuler l'annulation
                Paiement paiementAnnule = Paiement.builder()
                        .id(selected.getId())
                        .numeroPaiement(selected.getNumeroPaiement())
                        .facture(selected.getFacture())
                        .montant(selected.getMontant())
                        .datePaiement(selected.getDatePaiement())
                        .typePaiement(selected.getTypePaiement())
                        .valide(false)
                        .annule(true)
                        .notes(selected.getNotes())
                        .build();

                int index = paiementsData.indexOf(selected);
                paiementsData.set(index, paiementAnnule);
                mettreAJourStatistiquesPaiements();
                showSuccess("Paiement annulé");
            }
        });
    }

    @FXML
    private void handleDetailsPaiement() {
        Paiement selected = paiementsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner un paiement");
            return;
        }

        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Détails Paiement");
        alert.setHeaderText("Paiement " + selected.getNumeroPaiement());
        String statut = "N/A";
        if (selected.isValide()) {
            statut = "Validé";
        } else if (selected.isAnnule()) {
            statut = "Annulé";
        } else {
            statut = "En attente";
        }

        alert.setContentText(String.format(
            "ID: %d\n" +
            "Numéro: %s\n" +
            "Montant: %.2f MAD\n" +
            "Date: %s\n" +
            "Méthode: %s\n" +
            "Statut: %s\n" +
            "Notes: %s",
            selected.getId(),
            selected.getNumeroPaiement(),
            selected.getMontant().doubleValue(),
            selected.getDatePaiement(),
            selected.getTypePaiement() != null ? selected.getTypePaiement().getLibelle() : "N/A",
            statut,
            selected.getNotes() != null ? selected.getNotes() : "Aucune"
        ));
        alert.showAndWait();
    }

    @FXML
    private void handleFiltrer() {
        // Implémentation du filtrage (simplifié)
        chargerPaiements();
    }

    @FXML
    private void handleToutAfficher() {
        statutPaiementComboBox.setValue(null);
        methodePaiementComboBox.setValue(null);
        dateDebutPaiementPicker.setValue(null);
        dateFinPaiementPicker.setValue(null);
        chargerPaiements();
    }

    private void mettreAJourStatistiquesPaiements() {
        long valides = paiementsData.stream().filter(p -> p.isValide()).count();
        long attente = paiementsData.stream().filter(p -> !p.isValide() && !p.isAnnule()).count();
        long annules = paiementsData.stream().filter(p -> p.isAnnule()).count();

        if (statistiquesPaiementLabel != null) {
            statistiquesPaiementLabel.setText(String.format(
                "Total: %d | Validés: %d | En attente: %d | Annulés: %d",
                paiementsData.size(), valides, attente, annules
            ));
        }

        if (totalValidesLabel != null) {
            totalValidesLabel.setText("Validés: " + valides);
        }
        if (totalAttenteLabel != null) {
            totalAttenteLabel.setText("En attente: " + attente);
        }
        if (totalAnnulesLabel != null) {
            totalAnnulesLabel.setText("Annulés: " + annules);
        }
    }

    private void desactiverBoutons() {
        if (detailsPaiementButton != null) detailsPaiementButton.setDisable(true);
        if (validerPaiementButton != null) validerPaiementButton.setDisable(true);
        if (annulerPaiementButton != null) annulerPaiementButton.setDisable(true);
        if (exporterPaiementsButton != null) exporterPaiementsButton.setDisable(true);
    }

    private void activerBoutonsSelonStatut(Paiement paiement) {
        if (detailsPaiementButton != null) detailsPaiementButton.setDisable(false);
        if (exporterPaiementsButton != null) exporterPaiementsButton.setDisable(false);

        if (validerPaiementButton != null) {
            validerPaiementButton.setDisable(paiement.isValide());
        }
        if (annulerPaiementButton != null) {
            annulerPaiementButton.setDisable(paiement.isAnnule());
        }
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

    @FXML
    private void handleExporterPaiements() {
        showInfo("Fonctionnalité d'export des paiements en cours de développement");
    }
}

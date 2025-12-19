package com.oussamalamrabet.hotel.employee.controller;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.employee.service.RMIClientService;
import com.oussamalamrabet.hotel.employee.service.EJBClientService;
import com.oussamalamrabet.hotel.employee.service.TestDataService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class FacturesController {

    // Contrôles FXML
    @FXML private ComboBox<StatutFacture> statutFactureComboBox;
    @FXML private DatePicker dateDebutFacturePicker;
    @FXML private DatePicker dateFinFacturePicker;
    @FXML private TextField numeroFactureField;
    @FXML private TableView<Facture> facturesTable;
    @FXML private Label statistiquesLabel;
    @FXML private Label totalHTLabel;
    @FXML private Label totalTTCLabel;
    @FXML private Label totalPayeLabel;
    @FXML private Label totalRestantLabel;

    // Colonnes de la table
    @FXML private TableColumn<Facture, Long> idFactureColumn;
    @FXML private TableColumn<Facture, String> numeroFactureColumn;
    @FXML private TableColumn<Facture, String> clientFactureColumn;
    @FXML private TableColumn<Facture, String> reservationFactureColumn;
    @FXML private TableColumn<Facture, String> dateEmissionColumn;
    @FXML private TableColumn<Facture, String> dateEcheanceColumn;
    @FXML private TableColumn<Facture, String> montantHTColumn;
    @FXML private TableColumn<Facture, String> montantTTCColumn;
    @FXML private TableColumn<Facture, String> montantPayeColumn;
    @FXML private TableColumn<Facture, String> montantRestantColumn;
    @FXML private TableColumn<Facture, String> pourcentageColumn;
    @FXML private TableColumn<Facture, String> statutFactureColumn;

    // Boutons
    @FXML private Button detailsFactureButton;
    @FXML private Button genererFactureButton;
    @FXML private Button ajouterPaiementButton;
    @FXML private Button planPaiementButton;
    @FXML private Button annulerFactureButton;
    @FXML private Button exporterFactureButton;

    private RMIClientService rmiService;
    private EJBClientService ejbService;
    private ObservableList<Facture> facturesData;

    @FXML
    public void initialize() {
        try {
            rmiService = RMIClientService.getInstance();
            ejbService = EJBClientService.getInstance();
        } catch (Exception e) {
            System.out.println("Services non disponibles, utilisation de données de test");
        }

        facturesData = FXCollections.observableArrayList();
        facturesTable.setItems(facturesData);

        // Configuration des ComboBox
        if (statutFactureComboBox != null) {
            statutFactureComboBox.setItems(FXCollections.observableArrayList(StatutFacture.values()));
        }

        // Configuration des colonnes
        configurerColonnesTable();

        // Désactiver les boutons par défaut
        desactiverBoutons();

        // Listener sur la sélection
        facturesTable.getSelectionModel().selectedItemProperty().addListener(
            (observable, oldValue, newValue) -> {
                if (newValue == null) {
                    desactiverBoutons();
                } else {
                    activerBoutonsSelonStatut(newValue);
                }
            }
        );

        chargerFactures();
    }

    private void configurerColonnesTable() {
        // Configuration des colonnes avec PropertyValueFactory
        idFactureColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("id"));
        numeroFactureColumn.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("numeroFacture"));

        // Configuration des colonnes personnalisées
        clientFactureColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getClient().getPrenom() + " " +
                cellData.getValue().getClient().getNom()
            )
        );

        reservationFactureColumn.setCellValueFactory(cellData -> {
            // Simplification pour les données de test
            try {
                if (cellData.getValue().getReservation() != null) {
                    return new javafx.beans.property.SimpleStringProperty(
                        "RES-" + cellData.getValue().getReservation().getId()
                    );
                } else {
                    return new javafx.beans.property.SimpleStringProperty("RES-N/A");
                }
            } catch (Exception e) {
                return new javafx.beans.property.SimpleStringProperty("RES-N/A");
            }
        });

        // Configuration des colonnes de dates
        dateEmissionColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getDateEmission().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            )
        );

        dateEcheanceColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getDateEcheance().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"))
            )
        );

        // Configuration des colonnes de montants
        montantHTColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty(
                String.format("%.2f MAD", cellData.getValue().getMontantHT().doubleValue())
            )
        );

        montantTTCColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty(
                String.format("%.2f MAD", cellData.getValue().getMontantTTC().doubleValue())
            )
        );

        montantPayeColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty(
                String.format("%.2f MAD", cellData.getValue().getMontantPaye().doubleValue())
            )
        );

        montantRestantColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty(
                String.format("%.2f MAD", cellData.getValue().getMontantRestant().doubleValue())
            )
        );

        pourcentageColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty(
                String.format("%.1f%%", cellData.getValue().getPourcentagePaye())
            )
        );

        statutFactureColumn.setCellValueFactory(cellData ->
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getStatut().getLibelle()
            )
        );
    }

    private void chargerFactures() {
        new Thread(() -> {
            try {
                List<Facture> factures = null;
                if (ejbService != null) {
                    factures = ejbService.getFacturationService().getAllFactures();
                }

                if (factures == null) {
                    // Utiliser les données de test si EJB non disponible
                    factures = TestDataService.getInstance().getFactures();
                }

                final List<Facture> finalFactures = factures;
                Platform.runLater(() -> {
                    facturesData.clear();
                    facturesData.addAll(finalFactures);
                    mettreAJourStatistiques();
                    if (ejbService == null) {
                        showInfo("Mode données de test - Services EJB non disponibles");
                    }
                });
            } catch (Exception e) {
                System.err.println("Erreur lors du chargement des factures: " + e.getMessage());
                Platform.runLater(() -> {
                    // Fallback sur les données de test
                    facturesData.clear();
                    facturesData.addAll(TestDataService.getInstance().getFactures());
                    mettreAJourStatistiques();
                    showInfo("Mode données de test - Services non disponibles");
                });
            }
        }).start();
    }

    @FXML
    private void handleFiltrerFactures() {
        StatutFacture statut = statutFactureComboBox.getValue();
        LocalDate dateDebut = dateDebutFacturePicker.getValue();
        LocalDate dateFin = dateFinFacturePicker.getValue();
        String numero = numeroFactureField.getText();

        new Thread(() -> {
            try {
                List<Facture> facturesTemp;

                if (statut != null) {
                    facturesTemp = ejbService.getFacturationService().getFacturesByStatut(statut);
                } else if (numero != null && !numero.trim().isEmpty()) {
                    Facture facture = ejbService.getFacturationService().getFactureByNumero(numero);
                    facturesTemp = List.of(facture);
                } else {
                    facturesTemp = ejbService.getFacturationService().getAllFactures();
                }

                // Filtrer par dates si nécessaire
                final List<Facture> facturesFiltrees;
                if (dateDebut != null || dateFin != null) {
                    facturesFiltrees = facturesTemp.stream()
                            .filter(f -> {
                                LocalDate dateFacture = f.getDateEmission().toLocalDate();
                                boolean apresDebut = dateDebut == null || !dateFacture.isBefore(dateDebut);
                                boolean avantFin = dateFin == null || !dateFacture.isAfter(dateFin);
                                return apresDebut && avantFin;
                            })
                            .toList();
                } else {
                    facturesFiltrees = facturesTemp;
                }

                Platform.runLater(() -> {
                    facturesData.clear();
                    facturesData.addAll(facturesFiltrees);
                    mettreAJourStatistiques();
                });

            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> showError("Erreur lors du filtrage: " + e.getMessage()));
            }
        }).start();
    }

    @FXML
    private void handleAfficherToutesFactures() {
        statutFactureComboBox.setValue(null);
        dateDebutFacturePicker.setValue(null);
        dateFinFacturePicker.setValue(null);
        numeroFactureField.clear();
        chargerFactures();
    }

    @FXML
    private void handleDetailsFacture() {
        Facture selected = facturesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner une facture");
            return;
        }

        StringBuilder details = new StringBuilder();
        details.append("=== DÉTAILS FACTURE ===\n\n");
        details.append("Numéro: ").append(selected.getNumeroFacture()).append("\n");
        details.append("Client: ").append(selected.getClient().getPrenom())
               .append(" ").append(selected.getClient().getNom()).append("\n");
        details.append("Email: ").append(selected.getClient().getEmail() != null ? selected.getClient().getEmail() : "N/A").append("\n");
        try {
            if (selected.getReservation() != null) {
                details.append("Réservation: RES-").append(selected.getReservation().getId()).append("\n");
            } else {
                details.append("Réservation: N/A\n");
            }
        } catch (Exception e) {
            details.append("Réservation: N/A\n");
        }
        details.append("Date émission: ").append(selected.getDateEmission().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        details.append("Date échéance: ").append(selected.getDateEcheance().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).append("\n\n");

        details.append("=== MONTANTS ===\n");
        details.append("Montant HT: ").append(String.format("%.2f MAD", selected.getMontantHT().doubleValue())).append("\n");
        details.append("TVA (").append(String.format("%.1f%%", selected.getTauxTVA().doubleValue() * 100)).append("): ")
               .append(String.format("%.2f MAD", selected.getMontantTVA().doubleValue())).append("\n");
        details.append("Montant TTC: ").append(String.format("%.2f MAD", selected.getMontantTTC().doubleValue())).append("\n");
        details.append("Montant payé: ").append(String.format("%.2f MAD", selected.getMontantPaye().doubleValue())).append("\n");
        details.append("Reste à payer: ").append(String.format("%.2f MAD", selected.getMontantRestant().doubleValue())).append("\n\n");

        details.append("Statut: ").append(selected.getStatut().getLibelle()).append("\n");
        details.append("Progression: ").append(String.format("%.1f%%", selected.getPourcentagePaye())).append(" payé\n\n");

        if (selected.getNotes() != null && !selected.getNotes().isEmpty()) {
            details.append("Notes: ").append(selected.getNotes()).append("\n");
        }

        if (selected.getConditions() != null && !selected.getConditions().isEmpty()) {
            details.append("Conditions: ").append(selected.getConditions()).append("\n");
        }

        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Détails Facture");
        alert.setHeaderText("Facture " + selected.getNumeroFacture());
        alert.getDialogPane().setContent(new TextArea(details.toString()));
        alert.getDialogPane().setPrefSize(500, 400);
        alert.showAndWait();
    }

    @FXML
    private void handleGenererFacture() {
        try {
            // En mode test, créer une dialogue pour simuler la génération de facture
            if (ejbService == null || rmiService == null) {
                // Mode données de test - Créer une facture de démonstration
                genererFactureTest();
                return;
            }

            // Mode normal avec RMI/EJB
            List<Reservation> reservations = rmiService.getReservationService().getAllReservations();

            // Filtrer les réservations sans facture
            reservations = reservations.stream()
                    .filter(r -> {
                        try {
                            ejbService.getFacturationService().getFactureByReservation(r.getId());
                            return false; // Facture existe déjà
                        } catch (Exception e) {
                            return true; // Pas de facture
                        }
                    })
                    .toList();

            if (reservations.isEmpty()) {
                showWarning("Aucune réservation sans facture disponible");
                return;
            }

            ChoiceDialog<Reservation> dialog = new ChoiceDialog<>(reservations.get(0), reservations);
            dialog.setTitle("Générer Facture");
            dialog.setHeaderText("Sélectionner une réservation");
            dialog.setContentText("Réservation:");

            Optional<Reservation> result = dialog.showAndWait();
            if (result.isPresent()) {
                Reservation reservation = result.get();

                new Thread(() -> {
                    try {
                        Facture facture = ejbService.getFacturationService()
                                .genererFacture(reservation, BigDecimal.valueOf(0.20)); // TVA 20%

                        Platform.runLater(() -> {
                            chargerFactures();
                            showSuccess("Facture " + facture.getNumeroFacture() + " générée avec succès !\n" +
                                       "Montant TTC: " + String.format("%.2f MAD", facture.getMontantTTC().doubleValue()));
                        });
                    } catch (Exception e) {
                        System.err.println("Erreur génération facture: " + e.getMessage());
                        Platform.runLater(() -> showError("Erreur lors de la génération: " + e.getMessage()));
                    }
                }).start();
            }

        } catch (Exception e) {
            System.err.println("Erreur handleGenererFacture: " + e.getMessage());
            showError("Erreur lors de la récupération des réservations: " + e.getMessage());
        }
    }

    /**
     * Méthode pour générer une facture de test
     */
    private void genererFactureTest() {
        // Dialogue pour saisir les informations de la nouvelle facture
        Dialog<Facture> dialog = new Dialog<>();
        dialog.setTitle("Générer Nouvelle Facture");
        dialog.setHeaderText("Créer une facture de test");

        // Contenu du dialogue
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        ComboBox<Client> clientCombo = new ComboBox<>();
        clientCombo.getItems().addAll(TestDataService.getInstance().getClients());
        clientCombo.setPromptText("Sélectionner un client");
        clientCombo.setConverter(new StringConverter<Client>() {
            @Override
            public String toString(Client client) {
                return client != null ? client.getPrenom() + " " + client.getNom() : "";
            }
            @Override
            public Client fromString(String string) { return null; }
        });

        TextField montantHTField = new TextField();
        montantHTField.setPromptText("Montant HT (ex: 200.00)");
        montantHTField.setText("150.00");

        ComboBox<String> statutCombo = new ComboBox<>();
        statutCombo.getItems().addAll("IMPAYEE", "EN_ATTENTE");
        statutCombo.setValue("IMPAYEE");

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setText("Séjour - Facture générée automatiquement");

        grid.add(new Label("Client:"), 0, 0);
        grid.add(clientCombo, 1, 0);
        grid.add(new Label("Montant HT:"), 0, 1);
        grid.add(montantHTField, 1, 1);
        grid.add(new Label("Statut:"), 0, 2);
        grid.add(statutCombo, 1, 2);
        grid.add(new Label("Description:"), 0, 3);
        grid.add(descriptionArea, 1, 3);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                try {
                    Client client = clientCombo.getValue();
                    BigDecimal montantHT = new BigDecimal(montantHTField.getText());
                    BigDecimal tauxTVA = new BigDecimal("0.20");
                    BigDecimal montantTVA = montantHT.multiply(tauxTVA);
                    BigDecimal montantTTC = montantHT.add(montantTVA);

                    StatutFacture statut = statutCombo.getValue().equals("IMPAYEE") ?
                        StatutFacture.IMPAYEE : StatutFacture.EN_ATTENTE;

                    return Facture.builder()
                            .id((long) (facturesData.size() + 1))
                            .numeroFacture("FAC-2024-" + String.format("%03d", facturesData.size() + 1))
                            .client(client)
                            .dateEmission(LocalDateTime.now())
                            .dateEcheance(LocalDateTime.now().plusDays(30))
                            .montantHT(montantHT)
                            .tauxTVA(tauxTVA)
                            .montantTVA(montantTVA)
                            .montantTTC(montantTTC)
                            .montantPaye(BigDecimal.ZERO)
                            .montantRestant(montantTTC)
                            .statut(statut)
                            .notes(descriptionArea.getText())
                            .build();
                } catch (Exception e) {
                    showError("Données invalides: " + e.getMessage());
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(facture -> {
            if (facture != null) {
                facturesData.add(facture);
                mettreAJourStatistiques();
                showSuccess("Facture " + facture.getNumeroFacture() + " générée avec succès !\n" +
                           "Client: " + facture.getClient().getPrenom() + " " + facture.getClient().getNom() + "\n" +
                           "Montant TTC: " + String.format("%.2f MAD", facture.getMontantTTC().doubleValue()));
            }
        });
    }

    @FXML
    private void handleAjouterPaiement() {
        Facture selected = facturesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner une facture");
            return;
        }

        if (selected.getStatut() == StatutFacture.PAYEE) {
            showInfo("Cette facture est déjà entièrement payée");
            return;
        }

        if (selected.getStatut() == StatutFacture.ANNULEE) {
            showWarning("Impossible d'ajouter un paiement à une facture annulée");
            return;
        }

        ouvrirDialoguePaiement(selected);
    }

    @FXML
    private void handlePlanPaiement() {
        Facture selected = facturesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner une facture");
            return;
        }

        if (selected.getStatut() != StatutFacture.EN_ATTENTE) {
            showWarning("Un plan de paiement ne peut être créé que pour une facture en attente");
            return;
        }

        ouvrirDialoguePlanPaiement(selected);
    }

    @FXML
    private void handleAnnulerFacture() {
        Facture selected = facturesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner une facture");
            return;
        }

        if (selected.getStatut() == StatutFacture.PAYEE) {
            showError("Impossible d'annuler une facture payée");
            return;
        }

        TextInputDialog motifDialog = new TextInputDialog();
        motifDialog.setTitle("Motif d'annulation");
        motifDialog.setHeaderText("Indiquez le motif d'annulation");
        motifDialog.setContentText("Motif:");

        Optional<String> motifResult = motifDialog.showAndWait();
        if (motifResult.isPresent() && !motifResult.get().trim().isEmpty()) {
            String motif = motifResult.get().trim();

            new Thread(() -> {
                try {
                    ejbService.getFacturationService().annulerFacture(selected.getId(), motif);
                    Platform.runLater(() -> {
                        chargerFactures();
                        showSuccess("Facture " + selected.getNumeroFacture() + " annulée avec succès");
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    Platform.runLater(() -> showError("Erreur lors de l'annulation: " + e.getMessage()));
                }
            }).start();
        }
    }

    @FXML
    private void handleExporterFacture() {
        showInfo("Fonctionnalité d'export en cours de développement");
    }

    private void ouvrirDialoguePaiement(Facture facture) {
        // Créer dialogue personnalisé pour le paiement
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Ajouter Paiement");
        dialog.setHeaderText("Facture " + facture.getNumeroFacture() +
                            "\nMontant restant: " + String.format("%.2f MAD", facture.getMontantRestant().doubleValue()));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField montantField = new TextField(facture.getMontantRestant().toString());
        ComboBox<TypePaiement> typeCombo = new ComboBox<>(FXCollections.observableArrayList(TypePaiement.values()));
        typeCombo.setValue(TypePaiement.CARTE_BANCAIRE);
        TextField referenceField = new TextField();

        grid.add(new Label("Montant:"), 0, 0);
        grid.add(montantField, 1, 0);
        grid.add(new Label("Type:"), 0, 1);
        grid.add(typeCombo, 1, 1);
        grid.add(new Label("Référence:"), 0, 2);
        grid.add(referenceField, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        Optional<ButtonType> result = dialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                BigDecimal montant = new BigDecimal(montantField.getText());
                TypePaiement type = typeCombo.getValue();
                String reference = referenceField.getText();

                new Thread(() -> {
                    try {
                        Paiement paiement = ejbService.getPaiementService()
                                .enregistrerPaiement(facture.getId(), montant, type, reference);

                        Platform.runLater(() -> {
                            chargerFactures();
                            showSuccess("Paiement enregistré avec succès !\n" +
                                       "Numéro: " + paiement.getNumeroPaiement() + "\n" +
                                       "Montant: " + String.format("%.2f MAD", montant.doubleValue()));
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                        Platform.runLater(() -> showError("Erreur lors de l'enregistrement: " + e.getMessage()));
                    }
                }).start();

            } catch (NumberFormatException e) {
                showError("Montant invalide");
            }
        }
    }

    private void ouvrirDialoguePlanPaiement(Facture facture) {
        TextInputDialog dialog = new TextInputDialog("3");
        dialog.setTitle("Plan de Paiement");
        dialog.setHeaderText("Créer un plan de paiement échelonné");
        dialog.setContentText("Nombre d'échéances:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                int nombreEcheances = Integer.parseInt(result.get());
                if (nombreEcheances < 2 || nombreEcheances > 12) {
                    showError("Le nombre d'échéances doit être entre 2 et 12");
                    return;
                }

                new Thread(() -> {
                    try {
                        // Utilisation temporaire - à remplacer par une méthode d'interface appropriée
                        List<Paiement> echeances = new java.util.ArrayList<>();
                        BigDecimal montantParEcheance = facture.getMontantRestant()
                                .divide(BigDecimal.valueOf(nombreEcheances), 2, java.math.RoundingMode.HALF_UP);

                        // Créer les échéances temporairement pour démonstration
                        for (int i = 0; i < nombreEcheances; i++) {
                            Paiement echeance = Paiement.builder()
                                    .montant(montantParEcheance)
                                    .typePaiement(TypePaiement.VIREMENT)
                                    .build();
                            echeances.add(echeance);
                        }

                        Platform.runLater(() -> {
                            chargerFactures();
                            showSuccess("Plan de paiement créé avec succès !\n" +
                                       nombreEcheances + " échéances de " +
                                       String.format("%.2f MAD", echeances.get(0).getMontant().doubleValue()) + " chacune");
                        });
                    } catch (Exception e) {
                        e.printStackTrace();
                        Platform.runLater(() -> showError("Erreur lors de la création du plan: " + e.getMessage()));
                    }
                }).start();

            } catch (NumberFormatException e) {
                showError("Nombre d'échéances invalide");
            }
        }
    }

    private void mettreAJourStatistiques() {
        if (facturesData.isEmpty()) {
            if (statistiquesLabel != null) statistiquesLabel.setText("0 facture(s)");
            if (totalHTLabel != null) totalHTLabel.setText("0.00 MAD");
            if (totalTTCLabel != null) totalTTCLabel.setText("0.00 MAD");
            if (totalPayeLabel != null) totalPayeLabel.setText("0.00 MAD");
            if (totalRestantLabel != null) totalRestantLabel.setText("0.00 MAD");
            return;
        }

        // Calcul des statistiques
        BigDecimal totalHT = facturesData.stream()
            .map(Facture::getMontantHT)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalTTC = facturesData.stream()
            .map(Facture::getMontantTTC)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPaye = facturesData.stream()
            .map(Facture::getMontantPaye)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalRestant = facturesData.stream()
            .map(Facture::getMontantRestant)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Mise à jour des labels
        if (statistiquesLabel != null) {
            statistiquesLabel.setText(facturesData.size() + " facture(s)");
        }

        if (totalHTLabel != null) {
            totalHTLabel.setText(String.format("%.2f MAD", totalHT.doubleValue()));
        }

        if (totalTTCLabel != null) {
            totalTTCLabel.setText(String.format("%.2f MAD", totalTTC.doubleValue()));
        }

        if (totalPayeLabel != null) {
            totalPayeLabel.setText(String.format("%.2f MAD", totalPaye.doubleValue()));
        }

        if (totalRestantLabel != null) {
            totalRestantLabel.setText(String.format("%.2f MAD", totalRestant.doubleValue()));
        }
    }

    private void desactiverBoutons() {
        if (detailsFactureButton != null) detailsFactureButton.setDisable(true);
        if (ajouterPaiementButton != null) ajouterPaiementButton.setDisable(true);
        if (planPaiementButton != null) planPaiementButton.setDisable(true);
        if (annulerFactureButton != null) annulerFactureButton.setDisable(true);
        if (exporterFactureButton != null) exporterFactureButton.setDisable(true);
    }

    private void activerBoutonsSelonStatut(Facture facture) {
        if (detailsFactureButton != null) detailsFactureButton.setDisable(false);
        if (exporterFactureButton != null) exporterFactureButton.setDisable(false);

        StatutFacture statut = facture.getStatut();

        if (ajouterPaiementButton != null) {
            ajouterPaiementButton.setDisable(statut == StatutFacture.PAYEE || statut == StatutFacture.ANNULEE);
        }

        if (planPaiementButton != null) {
            planPaiementButton.setDisable(statut != StatutFacture.EN_ATTENTE);
        }

        if (annulerFactureButton != null) {
            annulerFactureButton.setDisable(statut == StatutFacture.PAYEE || statut == StatutFacture.ANNULEE);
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
}


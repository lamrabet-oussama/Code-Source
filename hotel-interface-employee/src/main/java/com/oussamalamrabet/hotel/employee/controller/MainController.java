
package com.oussamalamrabet.hotel.employee.controller;

import com.oussamalamrabet.hotel.common.model.EmployeeUser;
import com.oussamalamrabet.hotel.common.model.Client;
import com.oussamalamrabet.hotel.employee.util.SessionManager;
import com.oussamalamrabet.hotel.employee.model.FactureTableModel;
import com.oussamalamrabet.hotel.employee.model.PaiementTableModel;
import com.oussamalamrabet.hotel.employee.service.TestDataService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainController {

    @FXML private TabPane mainTabPane;
    @FXML private Tab dashboardTab;
    @FXML private Tab chambresTab;
    @FXML private Tab clientsTab;
    @FXML private Tab reservationsTab;
    @FXML private Tab facturesTab;
    @FXML private Tab paiementsTab;
    @FXML private Tab rapportsTab;
    @FXML private Label userLabel;
    @FXML private Label dateLabel;
    @FXML private Label statusLabel;
    @FXML private Label connectionLabel;
    @FXML private Label welcomeUserLabel;

    // Composants des factures
    @FXML private TableView<FactureTableModel> facturesTableView;
    @FXML private TableColumn<FactureTableModel, String> factureIdColumn;
    @FXML private TableColumn<FactureTableModel, String> factureNumeroColumn;
    @FXML private TableColumn<FactureTableModel, String> factureClientColumn;
    @FXML private TableColumn<FactureTableModel, String> factureDateColumn;
    @FXML private TableColumn<FactureTableModel, String> factureMontantColumn;
    @FXML private TableColumn<FactureTableModel, String> factureStatutColumn;

    // Composants des paiements
    @FXML private TableView<PaiementTableModel> paiementsTableView;
    @FXML private TableColumn<PaiementTableModel, String> paiementIdColumn;
    @FXML private TableColumn<PaiementTableModel, String> paiementNumeroColumn;
    @FXML private TableColumn<PaiementTableModel, String> paiementFactureColumn;
    @FXML private TableColumn<PaiementTableModel, String> paiementMontantColumn;
    @FXML private TableColumn<PaiementTableModel, String> paiementMethodeColumn;
    @FXML private TableColumn<PaiementTableModel, String> paiementStatutColumn;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    // Données des tables
    private final ObservableList<FactureTableModel> facturesData = FXCollections.observableArrayList();
    private final ObservableList<PaiementTableModel> paiementsData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Gestion de la session utilisateur
        SessionManager sessionManager = SessionManager.getInstance();

        if (sessionManager.isLoggedIn()) {
            EmployeeUser user = sessionManager.getCurrentUser();
            String roleLabel = user.getRole() != null ? user.getRole().getLibelle() : "";
            userLabel.setText("Utilisateur: " + user.getPrenom() + " " + user.getNom() + " (" + roleLabel + ")");

            if (welcomeUserLabel != null) {
                welcomeUserLabel.setText("Bienvenue, " + user.getPrenom() + " " + user.getNom() + " !");
            }
        } else {
            userLabel.setText("Utilisateur: Non connecté");
            if (welcomeUserLabel != null) {
                welcomeUserLabel.setText("Bienvenue !");
            }
        }

        startClock();
        setupTables();
        updateConnectionStatus("Active");
    }

    private void startClock() {
        Thread clockThread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                    Platform.runLater(this::updateDateTime);
                } catch (InterruptedException e) {
                    break;
                }
            }
        });
        clockThread.setDaemon(true);
        clockThread.start();
    }

    private void updateDateTime() {
        LocalDateTime now = LocalDateTime.now();
        dateLabel.setText(now.format(formatter));
    }

    private void updateStatus(String message) {
        if (statusLabel != null) statusLabel.setText(message);
    }

    private void updateConnectionStatus(String status) {
        if (connectionLabel != null) connectionLabel.setText("● " + status);
    }

    @FXML
    private void handleRefresh() {
        updateStatus("Actualisation des données...");
        Platform.runLater(() -> updateStatus("Données actualisées"));
    }

    @FXML
    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Déconnexion");
        alert.setHeaderText("Confirmer la déconnexion");
        alert.setContentText("Voulez-vous vraiment vous déconnecter ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                Platform.exit();
            }
        });
    }

    @FXML
    private void handleExit() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Quitter");
        alert.setHeaderText("Confirmer la sortie");
        alert.setContentText("Voulez-vous vraiment quitter l'application ?");

        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                Platform.exit();
            }
        });
    }

    @FXML
    private void showReservations() {
        if (mainTabPane != null && reservationsTab != null) {
            mainTabPane.getSelectionModel().select(reservationsTab);
        }
    }

    @FXML
    private void showClients() {
        if (mainTabPane != null && clientsTab != null) {
            mainTabPane.getSelectionModel().select(clientsTab);
        }
    }

    @FXML
    private void showFactures() {
        if (mainTabPane != null && facturesTab != null) {
            mainTabPane.getSelectionModel().select(facturesTab);
        }
    }

    @FXML
    private void showPaiements() {
        if (mainTabPane != null && paiementsTab != null) {
            mainTabPane.getSelectionModel().select(paiementsTab);
        }
    }

    @FXML
    private void showReports() {
        if (mainTabPane != null && rapportsTab != null) {
            mainTabPane.getSelectionModel().select(rapportsTab);
        }
    }

    @FXML
    private void showChambres() {
        if (mainTabPane != null && chambresTab != null) {
            mainTabPane.getSelectionModel().select(chambresTab);
        }
    }

    @FXML
    private void handleAbout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("À propos");
        alert.setHeaderText("Système de Gestion d'Hôtel");
        alert.setContentText("Version 1.0\nInterface Employé\nDéveloppé avec JavaFX, RMI et EJB\n© 2024");
        alert.showAndWait();
    }

    /**
     * Configuration des tables factures et paiements
     */
    private void setupTables() {
        if (facturesTableView != null) {
            factureIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
            factureNumeroColumn.setCellValueFactory(new PropertyValueFactory<>("numero"));
            factureClientColumn.setCellValueFactory(new PropertyValueFactory<>("client"));
            factureDateColumn.setCellValueFactory(new PropertyValueFactory<>("date"));
            factureMontantColumn.setCellValueFactory(new PropertyValueFactory<>("montant"));
            factureStatutColumn.setCellValueFactory(new PropertyValueFactory<>("statut"));

            facturesTableView.setItems(facturesData);
            loadTestDataFactures();
        }

        if (paiementsTableView != null) {
            paiementIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
            paiementNumeroColumn.setCellValueFactory(new PropertyValueFactory<>("numero"));
            paiementFactureColumn.setCellValueFactory(new PropertyValueFactory<>("facture"));
            paiementMontantColumn.setCellValueFactory(new PropertyValueFactory<>("montant"));
            paiementMethodeColumn.setCellValueFactory(new PropertyValueFactory<>("methode"));
            paiementStatutColumn.setCellValueFactory(new PropertyValueFactory<>("statut"));

            paiementsTableView.setItems(paiementsData);
            loadTestDataPaiements();
        }
    }

    /**
     * Chargement des données de test pour les factures
     */
    private void loadTestDataFactures() {
        facturesData.clear();
        ObservableList<Client> clients = TestDataService.getInstance().getClients();

        for (int i = 1; i <= Math.min(5, clients.size()); i++) {
            Client client = clients.get(i - 1);
            String nomCompletClient = client.getPrenom() + " " + client.getNom() + " (ID: " + client.getId() + ")";

            facturesData.add(new FactureTableModel(
                String.valueOf(i),
                "FAC-2024-" + String.format("%03d", i),
                nomCompletClient,
                LocalDateTime.now().minusDays(i).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                String.format("%.2f", 200.0 + (i * 50)),
                i % 2 == 0 ? "Payée" : "Impayée"
            ));
        }
    }

    /**
     * Chargement des données de test pour les paiements
     */
    private void loadTestDataPaiements() {
        paiementsData.clear();

        paiementsData.add(new PaiementTableModel(
            "1", "PAY-2024-001", "FAC-2024-001", "250.00", "Carte bancaire", "Validé"
        ));

        paiementsData.add(new PaiementTableModel(
            "2", "PAY-2024-002", "FAC-2024-002", "300.00", "Virement", "En attente"
        ));

        paiementsData.add(new PaiementTableModel(
            "3", "PAY-2024-003", "FAC-2024-003", "400.00", "Espèces", "Validé"
        ));

        paiementsData.add(new PaiementTableModel(
            "4", "PAY-2024-004", "FAC-2024-004", "150.00", "Chèque", "Annulé"
        ));

        paiementsData.add(new PaiementTableModel(
            "5", "PAY-2024-005", "FAC-2024-005", "500.00", "Mobile Money", "En attente"
        ));
    }

    @FXML
    private void showRapports() {
        afficherRapportsDialog();
    }

    private void afficherRapportsDialog() {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("📊 Rapports et Statistiques Détaillés");
        dialog.setHeaderText("Tableau de bord complet de l'hôtel");
        dialog.setResizable(true);

        VBox mainContainer = new VBox();
        mainContainer.setSpacing(25);
        mainContainer.setStyle("-fx-padding: 20;");

        StatistiquesHotel stats = calculerStatistiques();

        // === SECTION 1: Vue d'ensemble ===
        Label titreVueEnsemble = new Label("📊 VUE D'ENSEMBLE");
        titreVueEnsemble.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #1976D2;");

        GridPane vueEnsembleGrid = new GridPane();
        vueEnsembleGrid.setHgap(40);
        vueEnsembleGrid.setVgap(15);
        vueEnsembleGrid.setStyle("-fx-background-color: linear-gradient(to bottom, #E3F2FD, #BBDEFB); -fx-padding: 20; -fx-background-radius: 10;");

        vueEnsembleGrid.add(new Label("💰 Revenus Total:"), 0, 0);
        Label revenusLabel = new Label(String.format("%.2f MAD", stats.getRevenusTotal()));
        revenusLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 20px; -fx-text-fill: #2E7D32;");
        vueEnsembleGrid.add(revenusLabel, 1, 0);

        vueEnsembleGrid.add(new Label("📄 Total Factures:"), 0, 1);
        Label totalFacturesLabel = new Label(String.valueOf(stats.getTotalFactures()));
        totalFacturesLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #1565C0;");
        vueEnsembleGrid.add(totalFacturesLabel, 1, 1);

        vueEnsembleGrid.add(new Label("💳 Total Paiements:"), 2, 1);
        Label totalPaiementsLabel = new Label(String.valueOf(stats.getTotalPaiements()));
        totalPaiementsLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 18px; -fx-text-fill: #1565C0;");
        vueEnsembleGrid.add(totalPaiementsLabel, 3, 1);

        // === SECTION 2: Statistiques des Factures ===
        Label titreFactures = new Label("📋 STATISTIQUES DES FACTURES");
        titreFactures.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #F57C00;");

        GridPane facturesGrid = new GridPane();
        facturesGrid.setHgap(40);
        facturesGrid.setVgap(12);
        facturesGrid.setStyle("-fx-background-color: #FFF3E0; -fx-padding: 20; -fx-background-radius: 10;");

        // Ligne 1
        facturesGrid.add(new Label("✅ Payées:"), 0, 0);
        Label facturesPayeesLabel = new Label(String.valueOf(stats.getFacturesPayees()));
        facturesPayeesLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #388E3C;");
        vueEnsembleGrid.add(facturesPayeesLabel, 1, 0);

        double tauxPaiement = stats.getTotalFactures() > 0 ?
            (stats.getFacturesPayees() * 100.0 / stats.getTotalFactures()) : 0;
        Label tauxPaiementLabel = new Label(String.format("(%.1f%%)", tauxPaiement));
        tauxPaiementLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #388E3C;");
        facturesGrid.add(tauxPaiementLabel, 2, 0);

        // Ligne 2
        facturesGrid.add(new Label("⏳ Impayées:"), 0, 1);
        Label facturesImpayeesLabel = new Label(String.valueOf(stats.getFacturesImpayees()));
        facturesImpayeesLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #F57C00;");
        facturesGrid.add(facturesImpayeesLabel, 1, 1);

        double tauxImpaye = stats.getTotalFactures() > 0 ?
            (stats.getFacturesImpayees() * 100.0 / stats.getTotalFactures()) : 0;
        Label tauxImpayeLabel = new Label(String.format("(%.1f%%)", tauxImpaye));
        tauxImpayeLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #F57C00;");
        facturesGrid.add(tauxImpayeLabel, 2, 1);

        // Ligne 3 - Montant moyen
        facturesGrid.add(new Label("📊 Montant Moyen:"), 0, 2);
        double montantMoyen = stats.getTotalFactures() > 0 ?
            (stats.getMontantTotalFactures() / stats.getTotalFactures()) : 0;
        Label montantMoyenLabel = new Label(String.format("%.2f MAD", montantMoyen));
        montantMoyenLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1976D2;");
        facturesGrid.add(montantMoyenLabel, 1, 2);

        // === SECTION 3: Statistiques des Paiements ===
        Label titrePaiements = new Label("💳 STATISTIQUES DES PAIEMENTS");
        titrePaiements.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #7B1FA2;");

        GridPane paiementsGrid = new GridPane();
        paiementsGrid.setHgap(40);
        paiementsGrid.setVgap(12);
        paiementsGrid.setStyle("-fx-background-color: #F3E5F5; -fx-padding: 20; -fx-background-radius: 10;");

        // Ligne 1 - Validés
        paiementsGrid.add(new Label("✅ Validés:"), 0, 0);
        Label paiementsValidesLabel = new Label(String.valueOf(stats.getPaiementsValides()));
        paiementsValidesLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #388E3C;");
        paiementsGrid.add(paiementsValidesLabel, 1, 0);

        double tauxValidation = stats.getTotalPaiements() > 0 ?
            (stats.getPaiementsValides() * 100.0 / stats.getTotalPaiements()) : 0;
        Label tauxValidationLabel = new Label(String.format("(%.1f%%)", tauxValidation));
        tauxValidationLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #388E3C;");
        paiementsGrid.add(tauxValidationLabel, 2, 0);

        // Ligne 2 - En attente
        paiementsGrid.add(new Label("⏳ En Attente:"), 0, 1);
        Label paiementsEnAttenteLabel = new Label(String.valueOf(stats.getPaiementsEnAttente()));
        paiementsEnAttenteLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #F57C00;");
        paiementsGrid.add(paiementsEnAttenteLabel, 1, 1);

        double tauxAttente = stats.getTotalPaiements() > 0 ?
            (stats.getPaiementsEnAttente() * 100.0 / stats.getTotalPaiements()) : 0;
        Label tauxAttenteLabel = new Label(String.format("(%.1f%%)", tauxAttente));
        tauxAttenteLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #F57C00;");
        paiementsGrid.add(tauxAttenteLabel, 2, 1);

        // Ligne 3 - Annulés
        paiementsGrid.add(new Label("❌ Annulés:"), 0, 2);
        Label paiementsAnnulesLabel = new Label(String.valueOf(stats.getPaiementsAnnules()));
        paiementsAnnulesLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #D32F2F;");
        paiementsGrid.add(paiementsAnnulesLabel, 1, 2);

        // Ligne 4 - Montant moyen paiement
        paiementsGrid.add(new Label("📊 Montant Moyen:"), 0, 3);
        double montantMoyenPaiement = stats.getTotalPaiements() > 0 ?
            (stats.getRevenusTotal() / stats.getPaiementsValides()) : 0;
        Label montantMoyenPaiementLabel = new Label(String.format("%.2f MAD", montantMoyenPaiement));
        montantMoyenPaiementLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #1976D2;");
        paiementsGrid.add(montantMoyenPaiementLabel, 1, 3);

        // === SECTION 4: Répartition par méthode de paiement ===
        Label titreMethodes = new Label("💰 RÉPARTITION PAR MÉTHODE DE PAIEMENT");
        titreMethodes.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #00796B;");

        GridPane methodesGrid = new GridPane();
        methodesGrid.setHgap(30);
        methodesGrid.setVgap(10);
        methodesGrid.setStyle("-fx-background-color: #E0F2F1; -fx-padding: 20; -fx-background-radius: 10;");

        int row = 0;
        for (var entry : stats.getRevenusParMethode().entrySet()) {
            methodesGrid.add(new Label(entry.getKey() + ":"), 0, row);
            Label montantMethodeLabel = new Label(String.format("%.2f MAD", entry.getValue()));
            montantMethodeLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #00695C;");
            methodesGrid.add(montantMethodeLabel, 1, row);

            double pourcentage = stats.getRevenusTotal() > 0 ?
                (entry.getValue() * 100.0 / stats.getRevenusTotal()) : 0;
            Label pourcentageLabel = new Label(String.format("(%.1f%%)", pourcentage));
            pourcentageLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #00695C;");
            methodesGrid.add(pourcentageLabel, 2, row);
            row++;
        }

        // === SECTION 5: Indicateurs clés ===
        Label titreIndicateurs = new Label("🎯 INDICATEURS CLÉS DE PERFORMANCE");
        titreIndicateurs.setStyle("-fx-font-weight: bold; -fx-font-size: 16px; -fx-text-fill: #C62828;");

        VBox indicateursBox = new VBox();
        indicateursBox.setSpacing(10);
        indicateursBox.setStyle("-fx-background-color: #FFEBEE; -fx-padding: 20; -fx-background-radius: 10;");

        HBox indicateur1 = creerIndicateur("💎", "Taux de recouvrement",
            String.format("%.1f%%", tauxPaiement), "#4CAF50");
        HBox indicateur2 = creerIndicateur("⚡", "Taux de validation",
            String.format("%.1f%%", tauxValidation), "#2196F3");
        HBox indicateur3 = creerIndicateur("📈", "Montant moyen facture",
            String.format("%.2f MAD", montantMoyen), "#FF9800");
        HBox indicateur4 = creerIndicateur("💵", "Revenu moyen/paiement",
            String.format("%.2f MAD", montantMoyenPaiement), "#9C27B0");

        indicateursBox.getChildren().addAll(indicateur1, indicateur2, indicateur3, indicateur4);

        // Assemblage final avec séparateurs
        mainContainer.getChildren().addAll(
            titreVueEnsemble, vueEnsembleGrid,
            new Separator(),
            titreFactures, facturesGrid,
            new Separator(),
            titrePaiements, paiementsGrid,
            new Separator(),
            titreMethodes, methodesGrid,
            new Separator(),
            titreIndicateurs, indicateursBox
        );

        // Ajouter un ScrollPane pour permettre le défilement
        ScrollPane scrollPane = new ScrollPane(mainContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");

        dialog.getDialogPane().setContent(scrollPane);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CLOSE);
        dialog.getDialogPane().setPrefSize(750, 600);
        dialog.getDialogPane().setMinSize(700, 500);
        dialog.getDialogPane().setMaxSize(900, 700);

        Button closeButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CLOSE);
        closeButton.setText("🚪 Fermer");
        closeButton.setStyle("-fx-background-color: #607d8b; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 20;");

        dialog.showAndWait();
    }

    /**
     * Créer un indicateur visuel avec icône, label et valeur
     */
    private HBox creerIndicateur(String icone, String label, String valeur, String couleur) {
        HBox box = new HBox();
        box.setSpacing(15);
        box.setStyle("-fx-alignment: CENTER_LEFT; -fx-padding: 10; -fx-background-color: white; -fx-background-radius: 5;");

        Label iconeLabel = new Label(icone);
        iconeLabel.setStyle("-fx-font-size: 24px;");

        Label textLabel = new Label(label + ":");
        textLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-min-width: 200;");

        Label valeurLabel = new Label(valeur);
        valeurLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: " + couleur + ";");

        box.getChildren().addAll(iconeLabel, textLabel, valeurLabel);
        return box;
    }

    private StatistiquesHotel calculerStatistiques() {
        StatistiquesHotel stats = new StatistiquesHotel();

        // Calculs sur les factures
        stats.setTotalFactures(facturesData.size());
        stats.setFacturesPayees((int) facturesData.stream().filter(f -> "Payée".equals(f.getStatut())).count());
        stats.setFacturesImpayees((int) facturesData.stream().filter(f -> "Impayée".equals(f.getStatut()) || "En attente".equals(f.getStatut())).count());

        // Calculer le montant total de toutes les factures
        double montantTotalFactures = facturesData.stream()
            .mapToDouble(f -> {
                try {
                    String montantStr = f.getMontant();
                    if (montantStr == null || montantStr.isEmpty()) {
                        return 0.0;
                    }
                    // Retirer "MAD" si présent, et nettoyer les espaces
                    montantStr = montantStr.replace("MAD", "").replace(",", ".").trim();
                    return Double.parseDouble(montantStr);
                } catch (NumberFormatException e) {
                    System.err.println("Erreur parsing montant facture: " + f.getMontant() + " - " + e.getMessage());
                    return 0.0;
                }
            })
            .sum();
        stats.setMontantTotalFactures(montantTotalFactures);

        // Calculs sur les paiements - Revenus totaux
        double revenus = paiementsData.stream()
            .filter(p -> "Validé".equals(p.getStatut()))
            .mapToDouble(p -> {
                try {
                    String montantStr = p.getMontant().replace("MAD", "").trim();
                    double montant = Double.parseDouble(montantStr);
                    return montant;
                } catch (NumberFormatException e) {
                    return 0.0;
                }
            })
            .sum();

        stats.setRevenusTotal(revenus);
        stats.setTotalPaiements(paiementsData.size());
        stats.setPaiementsValides((int) paiementsData.stream().filter(p -> "Validé".equals(p.getStatut())).count());
        stats.setPaiementsEnAttente((int) paiementsData.stream().filter(p -> "En attente".equals(p.getStatut())).count());
        stats.setPaiementsAnnules((int) paiementsData.stream().filter(p -> "Annulé".equals(p.getStatut())).count());

        // Calculer la répartition des revenus par méthode de paiement
        java.util.Map<String, Double> revenusParMethode = new java.util.HashMap<>();
        paiementsData.stream()
            .filter(p -> "Validé".equals(p.getStatut()))
            .forEach(p -> {
                try {
                    String montantStr = p.getMontant();
                    if (montantStr != null && !montantStr.isEmpty()) {
                        // Retirer "MAD" si présent, et nettoyer les espaces
                        montantStr = montantStr.replace("MAD", "").replace(",", ".").trim();
                        double montant = Double.parseDouble(montantStr);
                        String methode = p.getMethode();
                        revenusParMethode.put(methode, revenusParMethode.getOrDefault(methode, 0.0) + montant);
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Erreur parsing montant pour répartition: " + p.getMontant() + " - " + e.getMessage());
                }
            });
        stats.setRevenusParMethode(revenusParMethode);

        return stats;
    }

    @FXML
    private void handleGenererFacture() {
        Dialog<FactureTableModel> dialog = new Dialog<>();
        dialog.setTitle("💰 Générer Nouvelle Facture");
        dialog.setHeaderText("Créer une nouvelle facture");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setStyle("-fx-padding: 20;");

        ComboBox<Client> clientCombo = new ComboBox<>();
        clientCombo.getItems().addAll(TestDataService.getInstance().getClients());
        clientCombo.setPromptText("Sélectionner un client");
        clientCombo.setConverter(new javafx.util.StringConverter<Client>() {
            @Override
            public String toString(Client client) {
                return client != null ? client.getPrenom() + " " + client.getNom() + " (ID: " + client.getId() + ")" : "";
            }
            @Override
            public Client fromString(String string) { return null; }
        });

        TextField montantHTField = new TextField();
        montantHTField.setPromptText("Montant HT (ex: 200.00)");
        montantHTField.setText("150.00");

        ComboBox<String> statutCombo = new ComboBox<>();
        statutCombo.getItems().addAll("Impayée", "En attente", "Payée");
        statutCombo.setValue("Impayée");

        TextArea descriptionArea = new TextArea();
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setPromptText("Description de la facture...");
        descriptionArea.setText("Séjour - Facture générée automatiquement");

        grid.add(new Label("Client:"), 0, 0);
        grid.add(clientCombo, 1, 0);
        grid.add(new Label("Montant HT (MAD):"), 0, 1);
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
                    if (client == null) {
                        showWarning("Veuillez sélectionner un client");
                        return null;
                    }

                    double montantHTValue = Double.parseDouble(montantHTField.getText());
                    double tauxTVA = 0.20;
                    double montantTVA = montantHTValue * tauxTVA;
                    double montantTTC = montantHTValue + montantTVA;

                    String numeroFacture = "FAC-2024-" + String.format("%03d", facturesData.size() + 1);
                    String nomCompletClient = client.getPrenom() + " " + client.getNom() + " (ID: " + client.getId() + ")";
                    String dateFacture = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

                    return new FactureTableModel(
                            String.valueOf(facturesData.size() + 1),
                            numeroFacture,
                            nomCompletClient,
                            dateFacture,
                            String.format("%.2f", montantTTC),
                            statutCombo.getValue()
                    );
                } catch (NumberFormatException e) {
                    showError("Montant invalide. Veuillez entrer un nombre valide (ex: 150.00)");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(facture -> {
            facturesData.add(facture);

            if (facturesTableView != null) {
                facturesTableView.refresh();
            }

            showSuccess("✅ Facture générée avec succès !\n\n" +
                       "Numéro: " + facture.getNumero() + "\n" +
                       "Client: " + facture.getClient() + "\n" +
                       "Montant TTC: " + facture.getMontant() + " MAD\n" +
                       "Statut: " + facture.getStatut());
        });
    }

    @FXML
    private void showAjouterPaiement() {
        FactureTableModel factureSelectionnee = facturesTableView != null ?
            facturesTableView.getSelectionModel().getSelectedItem() : null;

        if (factureSelectionnee == null) {
            showWarning("Veuillez sélectionner une facture pour ajouter un paiement.");
            return;
        }

        if ("Payée".equals(factureSelectionnee.getStatut())) {
            showInfo("Cette facture est déjà entièrement payée.");
            return;
        }

        if ("Annulée".equals(factureSelectionnee.getStatut())) {
            showWarning("Impossible d'ajouter un paiement à une facture annulée.");
            return;
        }

        Dialog<PaiementTableModel> dialog = new Dialog<>();
        dialog.setTitle("💳 Ajouter un Paiement");
        dialog.setHeaderText("Enregistrer un nouveau paiement pour la facture " + factureSelectionnee.getNumero());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setStyle("-fx-padding: 20;");

        Label factureLabel = new Label(factureSelectionnee.getNumero());
        factureLabel.setStyle("-fx-font-weight: bold;");

        Label clientLabel = new Label(factureSelectionnee.getClient());
        Label montantFactureLabel = new Label(factureSelectionnee.getMontant() + " MAD");
        montantFactureLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2196F3;");

        TextField montantPaiementField = new TextField();
        montantPaiementField.setPromptText("Montant du paiement");
        montantPaiementField.setText(factureSelectionnee.getMontant());

        ComboBox<String> methodeCombo = new ComboBox<>();
        methodeCombo.getItems().addAll("Espèces", "Carte bancaire", "Chèque", "Virement", "Mobile Money");
        methodeCombo.setValue("Carte bancaire");

        TextArea notesArea = new TextArea();
        notesArea.setPrefRowCount(2);
        notesArea.setPromptText("Notes (optionnel)");

        grid.add(new Label("Facture:"), 0, 0);
        grid.add(factureLabel, 1, 0);
        grid.add(new Label("Client:"), 0, 1);
        grid.add(clientLabel, 1, 1);
        grid.add(new Label("Montant Facture:"), 0, 2);
        grid.add(montantFactureLabel, 1, 2);
        grid.add(new Label("Montant Paiement (MAD):"), 0, 3);
        grid.add(montantPaiementField, 1, 3);
        grid.add(new Label("Méthode:"), 0, 4);
        grid.add(methodeCombo, 1, 4);
        grid.add(new Label("Notes:"), 0, 5);
        grid.add(notesArea, 1, 5);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                try {
                    double montantPaiement = Double.parseDouble(montantPaiementField.getText());

                    if (montantPaiement <= 0) {
                        showError("Le montant doit être supérieur à zéro.");
                        return null;
                    }

                    String numeroPaiement = "PAY-2024-" + String.format("%03d", paiementsData.size() + 1);

                    return new PaiementTableModel(
                        String.valueOf(paiementsData.size() + 1),
                        numeroPaiement,
                        factureSelectionnee.getNumero(),
                        String.format("%.2f", montantPaiement),
                        methodeCombo.getValue(),
                        "Validé"
                    );
                } catch (NumberFormatException e) {
                    showError("Montant invalide. Veuillez entrer un nombre valide.");
                    return null;
                }
            }
            return null;
        });

        dialog.showAndWait().ifPresent(paiement -> {
            paiementsData.add(paiement);
            factureSelectionnee.setStatut("Payée");

            if (paiementsTableView != null) {
                paiementsTableView.refresh();
            }
            if (facturesTableView != null) {
                facturesTableView.refresh();
            }

            showSuccess("✅ Paiement enregistré avec succès !\n\n" +
                       "Numéro: " + paiement.getNumero() + "\n" +
                       "Facture: " + paiement.getFacture() + "\n" +
                       "Montant: " + paiement.getMontant() + " MAD\n" +
                       "Méthode: " + paiement.getMethode() + "\n" +
                       "Statut: " + paiement.getStatut() + "\n\n" +
                       "La facture a été marquée comme Payée.");
        });
    }

    @FXML
    private void showModifierStatutFacture() {
        FactureTableModel factureSelectionnee = facturesTableView != null ?
            facturesTableView.getSelectionModel().getSelectedItem() : null;

        if (factureSelectionnee == null) {
            showWarning("Veuillez sélectionner une facture pour modifier son statut.");
            return;
        }

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("⚙️ Modifier Statut Facture");
        dialog.setHeaderText("Modifier le statut de la facture " + factureSelectionnee.getNumero());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setStyle("-fx-padding: 20;");

        Label factureLabel = new Label(factureSelectionnee.getNumero());
        factureLabel.setStyle("-fx-font-weight: bold;");

        Label clientLabel = new Label(factureSelectionnee.getClient());

        Label statutActuelLabel = new Label(factureSelectionnee.getStatut());
        statutActuelLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #FF9800;");

        ComboBox<String> nouveauStatutCombo = new ComboBox<>();
        nouveauStatutCombo.getItems().addAll("Impayée", "En attente", "Payée", "Annulée");
        nouveauStatutCombo.setValue(factureSelectionnee.getStatut());

        TextArea motifArea = new TextArea();
        motifArea.setPrefRowCount(3);
        motifArea.setPromptText("Motif du changement (optionnel)");

        grid.add(new Label("Facture:"), 0, 0);
        grid.add(factureLabel, 1, 0);
        grid.add(new Label("Client:"), 0, 1);
        grid.add(clientLabel, 1, 1);
        grid.add(new Label("Statut actuel:"), 0, 2);
        grid.add(statutActuelLabel, 1, 2);
        grid.add(new Label("Nouveau statut:"), 0, 3);
        grid.add(nouveauStatutCombo, 1, 3);
        grid.add(new Label("Motif:"), 0, 4);
        grid.add(motifArea, 1, 4);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                return nouveauStatutCombo.getValue();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(nouveauStatut -> {
            if (nouveauStatut != null && !nouveauStatut.equals(factureSelectionnee.getStatut())) {
                String ancienStatut = factureSelectionnee.getStatut();

                factureSelectionnee.setStatut(nouveauStatut);

                // Synchroniser les paiements associés
                synchroniserPaiementsAvecFacture(factureSelectionnee, nouveauStatut);

                if (facturesTableView != null) {
                    facturesTableView.refresh();
                }
                if (paiementsTableView != null) {
                    paiementsTableView.refresh();
                }

                showSuccess("✅ Statut modifié avec succès !\n\n" +
                           "Facture: " + factureSelectionnee.getNumero() + "\n" +
                           "Ancien statut: " + ancienStatut + "\n" +
                           "Nouveau statut: " + nouveauStatut + "\n\n" +
                           "Les paiements associés ont été synchronisés.");
            }
        });
    }

    @FXML
    private void showModifierStatutPaiement() {
        PaiementTableModel paiementSelectionne = paiementsTableView != null ?
            paiementsTableView.getSelectionModel().getSelectedItem() : null;

        if (paiementSelectionne == null) {
            showWarning("Veuillez sélectionner un paiement pour modifier son statut.");
            return;
        }

        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("⚙️ Modifier Statut Paiement");
        dialog.setHeaderText("Modifier le statut du paiement " + paiementSelectionne.getNumero());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setStyle("-fx-padding: 20;");

        Label paiementLabel = new Label(paiementSelectionne.getNumero());
        paiementLabel.setStyle("-fx-font-weight: bold;");

        Label factureLabel = new Label(paiementSelectionne.getFacture());

        Label montantLabel = new Label(paiementSelectionne.getMontant() + " MAD");
        montantLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #2196F3;");

        Label statutActuelLabel = new Label(paiementSelectionne.getStatut());
        statutActuelLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #FF9800;");

        ComboBox<String> nouveauStatutCombo = new ComboBox<>();
        nouveauStatutCombo.getItems().addAll("En attente", "Validé", "Refusé", "Annulé", "Remboursé");
        nouveauStatutCombo.setValue(paiementSelectionne.getStatut());

        TextArea motifArea = new TextArea();
        motifArea.setPrefRowCount(3);
        motifArea.setPromptText("Motif du changement (optionnel)");

        grid.add(new Label("Paiement:"), 0, 0);
        grid.add(paiementLabel, 1, 0);
        grid.add(new Label("Facture:"), 0, 1);
        grid.add(factureLabel, 1, 1);
        grid.add(new Label("Montant:"), 0, 2);
        grid.add(montantLabel, 1, 2);
        grid.add(new Label("Statut actuel:"), 0, 3);
        grid.add(statutActuelLabel, 1, 3);
        grid.add(new Label("Nouveau statut:"), 0, 4);
        grid.add(nouveauStatutCombo, 1, 4);
        grid.add(new Label("Motif:"), 0, 5);
        grid.add(motifArea, 1, 5);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == ButtonType.OK) {
                return nouveauStatutCombo.getValue();
            }
            return null;
        });

        dialog.showAndWait().ifPresent(nouveauStatut -> {
            if (nouveauStatut != null && !nouveauStatut.equals(paiementSelectionne.getStatut())) {
                String ancienStatut = paiementSelectionne.getStatut();

                paiementSelectionne.setStatut(nouveauStatut);

                // Synchroniser la facture associée
                synchroniserFactureAvecPaiement(paiementSelectionne, nouveauStatut);

                if (paiementsTableView != null) {
                    paiementsTableView.refresh();
                }
                if (facturesTableView != null) {
                    facturesTableView.refresh();
                }

                showSuccess("✅ Statut modifié avec succès !\n\n" +
                           "Paiement: " + paiementSelectionne.getNumero() + "\n" +
                           "Ancien statut: " + ancienStatut + "\n" +
                           "Nouveau statut: " + nouveauStatut + "\n\n" +
                           "La facture associée a été synchronisée.");
            }
        });
    }

    /**
     * Synchroniser les paiements avec le nouveau statut de la facture
     */
    private void synchroniserPaiementsAvecFacture(FactureTableModel facture, String nouveauStatutFacture) {
        if (paiementsData == null || facture == null) {
            return;
        }

        String nouveauStatutPaiement;

        switch (nouveauStatutFacture) {
            case "Payée":
                nouveauStatutPaiement = "Validé";
                break;
            case "Annulée":
                nouveauStatutPaiement = "Annulé";
                break;
            case "Impayée":
                nouveauStatutPaiement = "En attente";
                break;
            case "En attente":
                nouveauStatutPaiement = "En attente";
                break;
            default:
                nouveauStatutPaiement = "En attente";
                break;
        }

        for (PaiementTableModel paiement : paiementsData) {
            if (paiement.getFacture().equals(facture.getNumero())) {
                paiement.setStatut(nouveauStatutPaiement);
            }
        }
    }

    /**
     * Synchroniser la facture avec le nouveau statut du paiement
     */
    private void synchroniserFactureAvecPaiement(PaiementTableModel paiement, String nouveauStatutPaiement) {
        if (facturesData == null || paiement == null) {
            return;
        }

        FactureTableModel factureAssociee = null;
        for (FactureTableModel facture : facturesData) {
            if (facture.getNumero().equals(paiement.getFacture())) {
                factureAssociee = facture;
                break;
            }
        }

        if (factureAssociee == null) {
            return;
        }

        String nouveauStatutFacture;

        switch (nouveauStatutPaiement) {
            case "Validé":
                nouveauStatutFacture = "Payée";
                break;
            case "Annulé":
                boolean tousAnnules = true;
                for (PaiementTableModel p : paiementsData) {
                    if (p.getFacture().equals(factureAssociee.getNumero()) && !"Annulé".equals(p.getStatut())) {
                        tousAnnules = false;
                        break;
                    }
                }
                nouveauStatutFacture = tousAnnules ? "Annulée" : "En attente";
                break;
            case "Refusé":
                nouveauStatutFacture = "Impayée";
                break;
            case "En attente":
                nouveauStatutFacture = "En attente";
                break;
            case "Remboursé":
                nouveauStatutFacture = "Annulée";
                break;
            default:
                nouveauStatutFacture = "En attente";
                break;
        }

        factureAssociee.setStatut(nouveauStatutFacture);
    }

    @FXML
    private void showDetailsFacture() {
        FactureTableModel factureSelectionnee = facturesTableView != null ?
            facturesTableView.getSelectionModel().getSelectedItem() : null;

        if (factureSelectionnee == null) {
            showWarning("Veuillez sélectionner une facture dans la liste pour voir ses détails.");
            return;
        }

        showInfo("📄 Détails Facture\n\n" +
                "Facture: " + factureSelectionnee.getNumero() + "\n" +
                "Client: " + factureSelectionnee.getClient() + "\n" +
                "Montant: " + factureSelectionnee.getMontant() + " MAD\n" +
                "Statut: " + factureSelectionnee.getStatut());
    }

    @FXML
    private void showDetailsPaiement() {
        PaiementTableModel paiementSelectionne = paiementsTableView != null ?
            paiementsTableView.getSelectionModel().getSelectedItem() : null;

        if (paiementSelectionne == null) {
            showWarning("Veuillez sélectionner un paiement dans la liste pour voir ses détails.");
            return;
        }

        showInfo("💳 Détails Paiement\n\n" +
                "Paiement: " + paiementSelectionne.getNumero() + "\n" +
                "Facture: " + paiementSelectionne.getFacture() + "\n" +
                "Montant: " + paiementSelectionne.getMontant() + " MAD\n" +
                "Méthode: " + paiementSelectionne.getMethode() + "\n" +
                "Statut: " + paiementSelectionne.getStatut());
    }

    @FXML
    private void showValiderPaiement() {
        PaiementTableModel paiementSelectionne = paiementsTableView != null ?
            paiementsTableView.getSelectionModel().getSelectedItem() : null;

        if (paiementSelectionne == null) {
            showWarning("Veuillez sélectionner un paiement dans la liste pour le valider.");
            return;
        }

        if (!"En attente".equals(paiementSelectionne.getStatut())) {
            showWarning("Ce paiement a déjà été traité et ne peut pas être validé.");
            return;
        }

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("✅ Valider Paiement");
        confirmDialog.setHeaderText("Confirmer la validation du paiement");
        confirmDialog.setContentText("Voulez-vous valider le paiement " + paiementSelectionne.getNumero() + " ?");

        confirmDialog.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                paiementSelectionne.setStatut("Validé");
                synchroniserFactureAvecPaiement(paiementSelectionne, "Validé");

                if (paiementsTableView != null) paiementsTableView.refresh();
                if (facturesTableView != null) facturesTableView.refresh();

                showSuccess("Le paiement " + paiementSelectionne.getNumero() + " a été validé avec succès.");
            }
        });
    }

    private void showWarning(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("⚠️ Attention");
        alert.setHeaderText("Avertissement");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("❌ Erreur");
        alert.setHeaderText("Une erreur s'est produite");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("✅ Succès");
        alert.setHeaderText("Opération réussie");
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("ℹ️ Information");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Classe pour stocker les statistiques de l'hôtel
     */
    private static class StatistiquesHotel {
        private int totalFactures;
        private int facturesPayees;
        private int facturesImpayees;
        private double revenusTotal;
        private double montantTotalFactures;
        private int totalPaiements;
        private int paiementsValides;
        private int paiementsEnAttente;
        private int paiementsAnnules;
        private java.util.Map<String, Double> revenusParMethode;

        public StatistiquesHotel() {
            this.revenusParMethode = new java.util.HashMap<>();
        }

        public int getTotalFactures() { return totalFactures; }
        public void setTotalFactures(int totalFactures) { this.totalFactures = totalFactures; }

        public int getFacturesPayees() { return facturesPayees; }
        public void setFacturesPayees(int facturesPayees) { this.facturesPayees = facturesPayees; }

        public int getFacturesImpayees() { return facturesImpayees; }
        public void setFacturesImpayees(int facturesImpayees) { this.facturesImpayees = facturesImpayees; }

        public double getRevenusTotal() { return revenusTotal; }
        public void setRevenusTotal(double revenusTotal) { this.revenusTotal = revenusTotal; }

        public double getMontantTotalFactures() { return montantTotalFactures; }
        public void setMontantTotalFactures(double montantTotalFactures) { this.montantTotalFactures = montantTotalFactures; }

        public int getTotalPaiements() { return totalPaiements; }
        public void setTotalPaiements(int totalPaiements) { this.totalPaiements = totalPaiements; }

        public int getPaiementsValides() { return paiementsValides; }
        public void setPaiementsValides(int paiementsValides) { this.paiementsValides = paiementsValides; }

        public int getPaiementsEnAttente() { return paiementsEnAttente; }
        public void setPaiementsEnAttente(int paiementsEnAttente) { this.paiementsEnAttente = paiementsEnAttente; }

        public int getPaiementsAnnules() { return paiementsAnnules; }
        public void setPaiementsAnnules(int paiementsAnnules) { this.paiementsAnnules = paiementsAnnules; }

        public java.util.Map<String, Double> getRevenusParMethode() { return revenusParMethode; }
        public void setRevenusParMethode(java.util.Map<String, Double> revenusParMethode) {
            this.revenusParMethode = revenusParMethode;
        }
    }
}


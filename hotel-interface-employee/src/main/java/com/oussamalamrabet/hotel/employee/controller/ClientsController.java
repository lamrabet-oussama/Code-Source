package com.oussamalamrabet.hotel.employee.controller;

import com.oussamalamrabet.hotel.common.model.Client;
import com.oussamalamrabet.hotel.common.model.TypeClient;
import com.oussamalamrabet.hotel.employee.service.RMIClientService;
import com.oussamalamrabet.hotel.employee.service.TestDataService;
import com.oussamalamrabet.hotel.employee.util.SessionManager;
import com.oussamalamrabet.hotel.employee.util.ClientsUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;

import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ClientsController {

    private static final Logger logger = LoggerFactory.getLogger(ClientsController.class);

    @FXML private TextField searchField;
    @FXML private ComboBox<TypeClient> typeClientComboBox;
    @FXML private ComboBox<String> nationaliteComboBox;
    @FXML private CheckBox vipOnlyCheckBox;
    @FXML private TableView<Client> clientsTable;
    @FXML private Label countLabel;
    @FXML private Label statsLabel;

    private RMIClientService rmiService;
    private ObservableList<Client> clientsData;
    private SessionManager sessionManager;

    @FXML
    public void initialize() {
        sessionManager = SessionManager.getInstance();
        clientsData = FXCollections.observableArrayList();
        clientsTable.setItems(clientsData);

        initializeComboBoxes();
        setupTable();
        setupSearchEvents();

        // Initialisation RMI avec gestion d'erreur
        try {
            rmiService = RMIClientService.getInstance();
            chargerClients();
        } catch (RuntimeException e) {
            showError("Impossible de se connecter au serveur RMI: " + e.getMessage() +
                     "\nAssurez-vous que le serveur RMI est démarré.");

            // Mode dégradé - charger des données de test locales
            chargerDonneesTest();
        }
    }

    private void initializeComboBoxes() {
        typeClientComboBox.setItems(FXCollections.observableArrayList(TypeClient.values()));
        nationaliteComboBox.setItems(FXCollections.observableArrayList(
                "Marocaine", "Française", "Espagnole", "Allemande", "Italienne",
                "Britannique", "Américaine", "Canadienne", "Belge", "Suisse"
        ));
    }

    private void setupTable() {
        clientsTable.setRowFactory(tv -> {
            TableRow<Client> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    handleModifier();
                }
            });
            return row;
        });
    }

    private void setupSearchEvents() {
        searchField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handleSearch();
            }
        });

        typeClientComboBox.setOnAction(e -> handleSearch());
        nationaliteComboBox.setOnAction(e -> handleSearch());
        vipOnlyCheckBox.setOnAction(e -> handleSearch());
    }

    private void chargerClients() {
        new Thread(() -> {
            try {
                List<Client> clients = rmiService.getClientService().getAllClients();
                Platform.runLater(() -> {
                    clientsData.clear();
                    clientsData.addAll(clients);
                    updateCount();
                });
            } catch (Exception e) {
                logger.warn("Serveur RMI non disponible, utilisation des données de test", e);
                Platform.runLater(() -> {
                    clientsData.clear();
                    clientsData.addAll(TestDataService.getInstance().getClients());
                    updateCount();
                    showInfo("Mode données de test - Serveur RMI non disponible");
                });
            }
        }).start();
    }

    @FXML
    private void handleSearch() {
        final String search = searchField.getText();
        final TypeClient type = typeClientComboBox.getValue();
        final String nationalite = nationaliteComboBox.getValue();
        final boolean vipOnly = vipOnlyCheckBox.isSelected();

        new Thread(() -> {
            try {
                List<Client> allClients = rmiService.getClientService().getAllClients();
                List<Client> filteredClients = applyFilters(allClients, search, type, nationalite, vipOnly);

                Platform.runLater(() -> {
                    clientsData.clear();
                    clientsData.addAll(filteredClients);
                    updateCount();
                });

            } catch (RemoteException e) {
                e.printStackTrace();
                Platform.runLater(() -> showError("Erreur lors de la recherche"));
            }
        }).start();
    }

    private List<Client> applyFilters(List<Client> clients, String search, TypeClient type, String nationalite, boolean vipOnly) {
        List<Client> result = new ArrayList<>(clients);

        if (search != null && !search.trim().isEmpty()) {
            String searchLower = search.toLowerCase().trim();
            result = result.stream()
                    .filter(c ->
                        (c.getNom() != null && c.getNom().toLowerCase().contains(searchLower)) ||
                        (c.getPrenom() != null && c.getPrenom().toLowerCase().contains(searchLower)) ||
                        (c.getEmail() != null && c.getEmail().toLowerCase().contains(searchLower)) ||
                        (c.getTelephone() != null && c.getTelephone().contains(searchLower)) ||
                        (c.getCin() != null && c.getCin().toLowerCase().contains(searchLower))
                    )
                    .collect(Collectors.toList());
        }

        if (type != null) {
            result = result.stream()
                    .filter(c -> c.getTypeClient() == type)
                    .collect(Collectors.toList());
        }

        if (nationalite != null && !nationalite.trim().isEmpty()) {
            result = result.stream()
                    .filter(c -> c.getNationalite() != null && c.getNationalite().equalsIgnoreCase(nationalite))
                    .collect(Collectors.toList());
        }

        if (vipOnly) {
            result = result.stream()
                    .filter(c -> c.getTypeClient() == TypeClient.VIP)
                    .collect(Collectors.toList());
        }

        return result;
    }

    @FXML
    private void handleShowAll() {
        searchField.clear();
        typeClientComboBox.setValue(null);
        nationaliteComboBox.setValue(null);
        vipOnlyCheckBox.setSelected(false);
        chargerClients();
    }

    @FXML
    private void handleNouveauClient() {
        // Vérifications de session (en mode développement, on ignore ces erreurs)
        if (sessionManager != null && !sessionManager.isLoggedIn()) {
            showError("Session expirée. Veuillez vous reconnecter");
            return;
        }

        if (sessionManager != null) {
            sessionManager.refreshActivity();

            if (!sessionManager.hasPermission("WRITE")) {
                showError("Vous n'avez pas la permission de créer des clients");
                return;
            }
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/client-dialog.fxml"));
            DialogPane dialogPane = loader.load();
            ClientDialogController controller = loader.getController();

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("Nouveau Client");

            controller.setClient(null);

            dialog.showAndWait().ifPresent(result -> {
                if (result.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                    Client nouveauClient = controller.getClient();
                    if (nouveauClient != null) {
                        creerClient(nouveauClient);
                    }
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur lors de l'ouverture du dialogue: " + e.getMessage());
        }
    }

    @FXML
    private void handleDetails() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner un client");
            return;
        }

        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Détails Client");
        alert.setHeaderText(ClientsUtil.formatNomComplet(selected));
        alert.setContentText(String.format(
            "Email: %s\nTéléphone: %s\nCIN: %s\nType: %s\nNationalité: %s\nAdresse: %s",
            selected.getEmail(), selected.getTelephone(), selected.getCin(),
            selected.getTypeClient().getLibelle(), selected.getNationalite(), selected.getAdresse()
        ));
        alert.showAndWait();
    }

    @FXML
    private void handleModifier() {
        if (sessionManager != null && !sessionManager.hasPermission("WRITE")) {
            showError("Vous n'avez pas la permission de modifier des clients");
            return;
        }

        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner un client");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/client-dialog.fxml"));
            DialogPane dialogPane = loader.load();
            ClientDialogController controller = loader.getController();

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("Modifier Client - " + ClientsUtil.formatNomComplet(selected));

            controller.setClient(selected);

            dialog.showAndWait().ifPresent(result -> {
                if (result.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                    Client clientModifie = controller.getClient();
                    if (clientModifie != null) {
                        modifierClient(clientModifie);
                    }
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur lors de l'ouverture du dialogue: " + e.getMessage());
        }
    }

    @FXML
    private void handleSupprimer() {
        if (sessionManager != null && !sessionManager.hasPermission("DELETE")) {
            showError("Vous n'avez pas la permission de supprimer des clients");
            return;
        }

        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner un client");
            return;
        }

        if (ClientsUtil.confirmerSuppression(selected)) {
            new Thread(() -> {
                try {
                    rmiService.getClientService().supprimerClient(selected.getId());
                    Platform.runLater(() -> {
                        clientsData.remove(selected);
                        updateCount();
                        showSuccess("Client supprimé avec succès");
                    });
                } catch (RemoteException e) {
                    e.printStackTrace();
                    Platform.runLater(() -> showError("Erreur lors de la suppression: " + e.getMessage()));
                }
            }).start();
        }
    }

    @FXML
    private void handlePromouvoirVIP() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner un client");
            return;
        }

        if (selected.getTypeClient() == TypeClient.VIP) {
            showInfo(ClientsUtil.formatNomComplet(selected) + " est déjà VIP");
            return;
        }

        if (ClientsUtil.confirmerPromotionVIP(selected)) {
            new Thread(() -> {
                try {
                    rmiService.getClientService().promouvoirClientVIP(selected.getId());
                    Platform.runLater(() -> {
                        chargerClients();
                        showSuccess("⭐ " + ClientsUtil.formatNomComplet(selected) + " promu VIP !");
                    });
                } catch (RemoteException e) {
                    e.printStackTrace();
                    Platform.runLater(() -> showError("Erreur lors de la promotion VIP"));
                }
            }).start();
        }
    }

    @FXML
    private void handleChangerTypeEntreprise() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner un client");
            return;
        }

        if (selected.getTypeClient() == TypeClient.ENTREPRISE) {
            showInfo(ClientsUtil.formatNomComplet(selected) + " est déjà de type Entreprise");
            return;
        }

        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("Changement de type");
        confirm.setHeaderText("Changer vers Entreprise");
        confirm.setContentText("Voulez-vous changer le type de " + ClientsUtil.formatNomComplet(selected) +
                               " vers \"Entreprise\" ?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                new Thread(() -> {
                    try {
                        rmiService.getClientService().changerTypeClient(selected.getId(), TypeClient.ENTREPRISE);
                        Platform.runLater(() -> {
                            chargerClients();
                            showSuccess("🏢 " + ClientsUtil.formatNomComplet(selected) + " est maintenant client Entreprise");
                        });
                    } catch (RemoteException e) {
                        e.printStackTrace();
                        Platform.runLater(() -> showError("Erreur lors du changement de type"));
                    }
                }).start();
            }
        });
    }

    @FXML
    private void handleVoirReservations() {
        Client selected = clientsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner un client");
            return;
        }

        // Vérification RMI disponible
        if (rmiService == null) {
            showError("Service RMI non disponible. Impossible d'afficher les réservations.");
            return;
        }

        try {
            // Charger le dialogue des réservations
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/reservations-dialog.fxml"));
            DialogPane dialogPane = loader.load();
            ReservationsDialogController controller = loader.getController();

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("Réservations de " + ClientsUtil.formatNomComplet(selected));

            // Définir une taille appropriée pour le dialogue
            dialog.getDialogPane().setPrefSize(900, 700);
            dialog.setResizable(true);

            // Passer le client au contrôleur du dialogue
            controller.setClient(selected);

            // Afficher le dialogue
            dialog.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur lors de l'ouverture de l'interface des réservations: " + e.getMessage() +
                     "\n\nVérifiez que le fichier reservations-dialog.fxml existe.");
        }
    }

    private void updateCount() {
        countLabel.setText(clientsData.size() + " client(s)");

        if (statsLabel != null) {
            long standard = clientsData.stream().filter(c -> c.getTypeClient() == TypeClient.STANDARD).count();
            long vip = clientsData.stream().filter(c -> c.getTypeClient() == TypeClient.VIP).count();
            long entreprise = clientsData.stream().filter(c -> c.getTypeClient() == TypeClient.ENTREPRISE).count();

            statsLabel.setText(String.format("Standard: %d | VIP: %d | Entreprise: %d",
                standard, vip, entreprise));
        }
    }

    private void creerClient(Client client) {
        if (rmiService == null) {
            showError("Service RMI non disponible. Impossible de créer un client.");
            return;
        }

        new Thread(() -> {
            try {
                Client nouveauClient = rmiService.getClientService().enregistrerClient(client);
                Platform.runLater(() -> {
                    clientsData.add(nouveauClient);
                    updateCount();
                    showSuccess("✅ Client " + ClientsUtil.formatNomComplet(nouveauClient) + " créé avec succès" +
                               "\nID: " + nouveauClient.getId());

                    clientsTable.getSelectionModel().select(nouveauClient);
                    clientsTable.scrollTo(nouveauClient);
                });
            } catch (RemoteException e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    if (e.getMessage() != null) {
                        if (e.getMessage().contains("email") && e.getMessage().contains("existe")) {
                            showError("❌ Un client avec cet email existe déjà");
                        } else if (e.getMessage().contains("CIN") && e.getMessage().contains("existe")) {
                            showError("❌ Un client avec ce CIN existe déjà");
                        } else {
                            showError("❌ Erreur lors de la création:\n" + e.getMessage() +
                                     "\n\nVérifiez que le serveur RMI est démarré.");
                        }
                    } else {
                        showError("❌ Erreur de connexion RMI lors de la création du client." +
                                 "\n\nVérifiez que le serveur RMI est démarré et accessible.");
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() ->
                    showError("❌ Erreur inattendue lors de la création: " + e.getMessage()));
            }
        }).start();
    }

    private void modifierClient(Client client) {
        if (rmiService == null) {
            showError("Service RMI non disponible. Impossible de modifier le client.");
            return;
        }

        new Thread(() -> {
            try {
                Client clientModifie = rmiService.getClientService().modifierClient(client);
                Platform.runLater(() -> {
                    int index = -1;
                    for (int i = 0; i < clientsData.size(); i++) {
                        if (clientsData.get(i).getId().equals(clientModifie.getId())) {
                            index = i;
                            break;
                        }
                    }

                    if (index >= 0) {
                        clientsData.set(index, clientModifie);
                        updateCount();
                        showSuccess("✅ Client " + ClientsUtil.formatNomComplet(clientModifie) + " modifié avec succès");
                        clientsTable.getSelectionModel().select(clientModifie);
                    } else {
                        showWarning("Client modifié mais non trouvé dans la liste locale");
                    }
                });
            } catch (RemoteException e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    if (e.getMessage() != null) {
                        if (e.getMessage().contains("email") && e.getMessage().contains("existe")) {
                            showError("❌ Un autre client avec cet email existe déjà");
                        } else if (e.getMessage().contains("CIN") && e.getMessage().contains("existe")) {
                            showError("❌ Un autre client avec ce CIN existe déjà");
                        } else {
                            showError("❌ Erreur lors de la modification:\n" + e.getMessage());
                        }
                    } else {
                        showError("❌ Erreur de connexion RMI lors de la modification." +
                                 "\n\nVérifiez que le serveur RMI est accessible.");
                    }
                });
            }
        }).start();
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

    private void chargerDonneesTest() {
        // Mode dégradé - données de test statiques quand RMI n'est pas disponible
        try {
            Client client1 = Client.builder()
                    .id(1L)
                    .nom("Alami")
                    .prenom("Mohammed")
                    .email("mohammed.alami@email.com")
                    .telephone("0612345678")
                    .cin("AB123456")
                    .dateNaissance(LocalDate.of(1985, 5, 15))
                    .nationalite("Marocaine")
                    .typeClient(TypeClient.STANDARD)
                    .adresse("123 Rue Mohammed V, Casablanca")
                    .build();

            Client client2 = Client.builder()
                    .id(2L)
                    .nom("Benali")
                    .prenom("Fatima")
                    .email("fatima.benali@email.com")
                    .telephone("0623456789")
                    .cin("CD789012")
                    .dateNaissance(LocalDate.of(1990, 8, 20))
                    .nationalite("Marocaine")
                    .typeClient(TypeClient.VIP)
                    .adresse("456 Avenue Hassan II, Rabat")
                    .build();

            Platform.runLater(() -> {
                clientsData.clear();
                clientsData.addAll(List.of(client1, client2));
                updateCount();

                // Afficher un message indiquant le mode dégradé
                Label modeLabel = new Label("⚠️ MODE TEST - Serveur RMI non disponible");
                modeLabel.setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                if (statsLabel != null) {
                    statsLabel.setText("MODE TEST SEULEMENT");
                    statsLabel.setStyle("-fx-text-fill: orange;");
                }
            });
        } catch (Exception e) {
            Platform.runLater(() -> showError("Erreur lors du chargement des données de test: " + e.getMessage()));
        }
    }
}

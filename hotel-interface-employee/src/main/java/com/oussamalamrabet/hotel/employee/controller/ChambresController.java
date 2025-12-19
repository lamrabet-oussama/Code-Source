package com.oussamalamrabet.hotel.employee.controller;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.employee.service.RMIClientService;
import com.oussamalamrabet.hotel.employee.service.TestDataService;
import com.oussamalamrabet.hotel.employee.util.SessionManager;
import com.oussamalamrabet.hotel.employee.util.ChambresUtil;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.rmi.RemoteException;
import java.util.List;

public class ChambresController {

    private static final Logger logger = LoggerFactory.getLogger(ChambresController.class);

    @FXML private TextField searchField;
    @FXML private ComboBox<TypeChambre> typeComboBox;
    @FXML private ComboBox<StatutChambre> statutComboBox;
    @FXML private ComboBox<Integer> etageComboBox;
    @FXML private TableView<Chambre> chambresTable;
    @FXML private Label countLabel;
    @FXML private Label statsLabel;

    private RMIClientService rmiService;
    private ObservableList<Chambre> chambresData;
    private SessionManager sessionManager;

    @FXML
    public void initialize() {
        sessionManager = SessionManager.getInstance();
        rmiService = RMIClientService.getInstance();
        chambresData = FXCollections.observableArrayList();
        chambresTable.setItems(chambresData);

        // Initialiser les comboBox
        typeComboBox.setItems(FXCollections.observableArrayList(TypeChambre.values()));
        statutComboBox.setItems(FXCollections.observableArrayList(StatutChambre.values()));
        etageComboBox.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5, 6, 7, 8, 9, 10));

        // Configurer la table
        chambresTable.setRowFactory(tv -> {
            TableRow<Chambre> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    handleModifier(); // Double-clic pour modifier
                }
            });
            return row;
        });

        // Raccourci pour recherche (Ctrl+F)
        searchField.setOnKeyPressed(event -> {
            if (event.getCode().toString().equals("ENTER")) {
                handleSearch();
            }
        });

        chargerChambres();
    }

    private void chargerChambres() {
        new Thread(() -> {
            try {
                List<Chambre> chambres = rmiService.getChambreService().getAllChambres();
                Platform.runLater(() -> {
                    chambresData.clear();
                    chambresData.addAll(chambres);
                    updateCount();
                });
            } catch (Exception e) {
                logger.warn("Serveur RMI non disponible, utilisation des données de test", e);
                // Utiliser les données de test quand RMI n'est pas disponible
                Platform.runLater(() -> {
                    chambresData.clear();
                    chambresData.addAll(TestDataService.getInstance().getChambres());
                    updateCount();
                    showInfo("Mode données de test - Serveur RMI non disponible");
                });
            }
        }).start();
    }

    @FXML
    private void handleSearch() {
        String search = searchField.getText();
        TypeChambre type = typeComboBox.getValue();
        StatutChambre statut = statutComboBox.getValue();
        Integer etage = etageComboBox.getValue();

        new Thread(() -> {
            try {
                List<Chambre> chambres;
                if (etage != null) {
                    chambres = rmiService.getChambreService().getChambresByEtage(etage);
                } else if (type != null) {
                    chambres = rmiService.getChambreService().getChambresByType(type);
                } else if (statut != null) {
                    chambres = rmiService.getChambreService().getChambresByStatut(statut);
                } else if (search != null && !search.isEmpty()) {
                    chambres = rmiService.getChambreService().rechercherChambres(search);
                } else {
                    chambres = rmiService.getChambreService().getAllChambres();
                }

                Platform.runLater(() -> {
                    chambresData.clear();
                    chambresData.addAll(chambres);
                    updateCount();
                });
            } catch (RemoteException e) {
                e.printStackTrace();
                Platform.runLater(() -> showError("Erreur lors de la recherche"));
            }
        }).start();
    }

    @FXML
    private void handleShowAll() {
        searchField.clear();
        typeComboBox.setValue(null);
        statutComboBox.setValue(null);
        etageComboBox.setValue(null);
        chargerChambres();
    }

    @FXML
    private void handleNouvelleChambre() {
        if (!sessionManager.isLoggedIn()) {
            showError("Session expirée. Veuillez vous reconnecter");
            return;
        }

        sessionManager.refreshActivity();

        if (!sessionManager.hasPermission("WRITE")) {
            showError("Vous n'avez pas la permission de créer des chambres");
            return;
        }

        try {
            // Charger le dialogue
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/chambre-dialog.fxml"));
            DialogPane dialogPane = loader.load();
            ChambreDialogController controller = loader.getController();

            // Créer le dialogue
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("Nouvelle Chambre");

            // Configurer pour création
            controller.setChambre(null);

            // Afficher et traiter le résultat
            dialog.showAndWait().ifPresent(result -> {
                if (result.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                    Chambre nouvelleChambre = controller.getChambre();
                    if (nouvelleChambre != null) {
                        creerChambre(nouvelleChambre);
                    }
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur lors de l'ouverture du dialogue: " + e.getMessage());
        }
    }

    @FXML
    private void handleModifier() {
        if (!sessionManager.isLoggedIn()) {
            showError("Session expirée. Veuillez vous reconnecter");
            return;
        }

        sessionManager.refreshActivity();

        if (!sessionManager.hasPermission("WRITE")) {
            showError("Vous n'avez pas la permission de modifier des chambres");
            return;
        }

        Chambre selected = chambresTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner une chambre");
            return;
        }

        try {
            // Charger le dialogue
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/chambre-dialog.fxml"));
            DialogPane dialogPane = loader.load();
            ChambreDialogController controller = loader.getController();

            // Créer le dialogue
            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setDialogPane(dialogPane);
            dialog.setTitle("Modifier Chambre - " + selected.getNumero());

            // Configurer pour modification
            controller.setChambre(selected);

            // Afficher et traiter le résultat
            dialog.showAndWait().ifPresent(result -> {
                if (result.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                    Chambre chambreModifiee = controller.getChambre();
                    if (chambreModifiee != null) {
                        modifierChambre(chambreModifiee);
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
        if (!sessionManager.isLoggedIn()) {
            showError("Session expirée. Veuillez vous reconnecter");
            return;
        }

        sessionManager.refreshActivity();

        if (!sessionManager.hasPermission("DELETE")) {
            showError("Vous n'avez pas la permission de supprimer des chambres");
            return;
        }

        Chambre selected = chambresTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner une chambre");
            return;
        }

        // Utiliser la confirmation améliorée de ChambresUtil
        if (ChambresUtil.confirmerSuppression(selected)) {
            new Thread(() -> {
                    try {
                        rmiService.getChambreService().supprimerChambre(selected.getId());
                        Platform.runLater(() -> {
                            chambresData.remove(selected);
                            updateCount();
                            showSuccess("Chambre supprimée avec succès");
                        });
                    } catch (RemoteException e) {
                        e.printStackTrace();
                        Platform.runLater(() -> showError("Erreur lors de la suppression"));
                    }
                }).start();
        }
    }

    @FXML
    private void handleMarquerDisponible() {
        changerStatut(StatutChambre.DISPONIBLE);
    }

    @FXML
    private void handleMarquerOccupee() {
        changerStatut(StatutChambre.OCCUPEE);
    }

    @FXML
    private void handleMarquerMaintenance() {
        changerStatut(StatutChambre.MAINTENANCE);
    }

    private void changerStatut(StatutChambre nouveauStatut) {
        Chambre selected = chambresTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showWarning("Veuillez sélectionner une chambre");
            return;
        }

        new Thread(() -> {
            try {
                Chambre updated = rmiService.getChambreService().changerStatutChambre(selected.getId(), nouveauStatut);
                Platform.runLater(() -> {
                    int index = chambresData.indexOf(selected);
                    chambresData.set(index, updated);
                    showSuccess("Statut changé: " + nouveauStatut.getLibelle());
                });
            } catch (RemoteException e) {
                e.printStackTrace();
                Platform.runLater(() -> showError("Erreur lors du changement de statut"));
            }
        }).start();
    }

    private void updateCount() {
        countLabel.setText(chambresData.size() + " chambre(s)");

        // Calculer les statistiques
        if (statsLabel != null) {
            long disponibles = chambresData.stream().filter(c -> c.getStatut() == StatutChambre.DISPONIBLE).count();
            long occupees = chambresData.stream().filter(c -> c.getStatut() == StatutChambre.OCCUPEE).count();
            long maintenance = chambresData.stream().filter(c -> c.getStatut() == StatutChambre.MAINTENANCE).count();

            statsLabel.setText(String.format("Dispo: %d | Occupées: %d | Maintenance: %d",
                disponibles, occupees, maintenance));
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

    private void creerChambre(Chambre chambre) {
        new Thread(() -> {
            try {
                Chambre nouvelleChambre = rmiService.getChambreService().creerChambre(chambre);
                Platform.runLater(() -> {
                    chambresData.add(nouvelleChambre);
                    updateCount();
                    showSuccess("Chambre " + nouvelleChambre.getNumero() + " créée avec succès");

                    // Sélectionner la nouvelle chambre
                    chambresTable.getSelectionModel().select(nouvelleChambre);
                    chambresTable.scrollTo(nouvelleChambre);
                });
            } catch (RemoteException e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    if (e.getMessage().contains("existe déjà")) {
                        showError("Une chambre avec ce numéro existe déjà");
                    } else {
                        showError("Erreur lors de la création: " + e.getMessage());
                    }
                });
            }
        }).start();
    }

    private void modifierChambre(Chambre chambre) {
        new Thread(() -> {
            try {
                Chambre chambreModifiee = rmiService.getChambreService().modifierChambre(chambre);
                Platform.runLater(() -> {
                    // Trouver et remplacer dans la liste
                    int index = -1;
                    for (int i = 0; i < chambresData.size(); i++) {
                        if (chambresData.get(i).getId().equals(chambreModifiee.getId())) {
                            index = i;
                            break;
                        }
                    }

                    if (index >= 0) {
                        chambresData.set(index, chambreModifiee);
                        updateCount();
                        showSuccess("Chambre " + chambreModifiee.getNumero() + " modifiée avec succès");

                        // Garder la sélection sur la chambre modifiée
                        chambresTable.getSelectionModel().select(chambreModifiee);
                    }
                });
            } catch (RemoteException e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    if (e.getMessage().contains("existe déjà")) {
                        showError("Une autre chambre avec ce numéro existe déjà");
                    } else {
                        showError("Erreur lors de la modification: " + e.getMessage());
                    }
                });
            }
        }).start();
    }
}

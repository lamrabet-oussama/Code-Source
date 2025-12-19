package com.oussamalamrabet.hotel.employee.controller;

import com.oussamalamrabet.hotel.common.model.Chambre;
import com.oussamalamrabet.hotel.common.model.StatutChambre;
import com.oussamalamrabet.hotel.common.model.TypeChambre;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.net.URL;
import java.util.ResourceBundle;

public class ChambreDialogController implements Initializable {

    @FXML private TextField numeroField;
    @FXML private ComboBox<TypeChambre> typeComboBox;
    @FXML private Spinner<Integer> etageSpinner;
    @FXML private Spinner<Integer> capaciteSpinner;
    @FXML private TextField prixField;
    @FXML private ComboBox<StatutChambre> statutComboBox;
    @FXML private TextArea descriptionField;
    @FXML private Label errorLabel;
    @FXML private ButtonType saveButtonType;
    @FXML private ButtonType cancelButtonType;

    private Chambre chambre;
    private boolean isModification = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeComboBoxes();
        initializeSpinners();
        initializeValidation();
    }

    private void initializeComboBoxes() {
        // Types de chambre
        typeComboBox.setItems(FXCollections.observableArrayList(TypeChambre.values()));
        typeComboBox.setValue(TypeChambre.SIMPLE);

        // Statuts de chambre
        statutComboBox.setItems(FXCollections.observableArrayList(StatutChambre.values()));
        statutComboBox.setValue(StatutChambre.DISPONIBLE);
    }

    private void initializeSpinners() {
        // Étage (1-20)
        etageSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 20, 1));
        etageSpinner.setEditable(true);

        // Capacité (1-10)
        capaciteSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 2));
        capaciteSpinner.setEditable(true);
    }

    private void initializeValidation() {
        // Validation en temps réel
        numeroField.textProperty().addListener((obs, oldVal, newVal) -> {
            clearError();
            // Limiter la longueur et format
            if (newVal.length() > 10) {
                numeroField.setText(oldVal);
            }
        });

        typeComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            clearError();
            // Ajuster les prix suggérés selon le type
            if (newVal != null && prixField.getText().isEmpty()) {
                switch (newVal) {
                    case SIMPLE -> prixField.setText("450.00");
                    case DOUBLE -> prixField.setText("750.00");
                    case SUITE -> prixField.setText("1200.00");
                    case SUITE_DELUXE -> prixField.setText("1800.00");
                    case FAMILIALE -> prixField.setText("1000.00");
                }
            }
        });

        prixField.textProperty().addListener((obs, oldVal, newVal) -> {
            clearError();
            // Validation numérique avec décimales
            if (!newVal.isEmpty() && !newVal.matches("\\d*\\.?\\d{0,2}")) {
                prixField.setText(oldVal);
            }
        });

        // Auto-focus sur le premier champ
        Platform.runLater(() -> numeroField.requestFocus());
    }

    public void setChambre(Chambre chambre) {
        this.chambre = chambre;
        this.isModification = chambre != null && chambre.getId() != null;

        if (isModification) {
            populateFields();
        }
    }

    private void populateFields() {
        if (chambre != null) {
            numeroField.setText(chambre.getNumero());
            typeComboBox.setValue(chambre.getType());
            etageSpinner.getValueFactory().setValue(chambre.getEtage());
            capaciteSpinner.getValueFactory().setValue(chambre.getCapacite());

            if (chambre.getPrixParNuit() != null) {
                prixField.setText(chambre.getPrixParNuit().toString());
            }

            statutComboBox.setValue(chambre.getStatut());
            descriptionField.setText(chambre.getDescription());
        }
    }

    public Chambre getChambre() {
        if (!validateFields()) {
            return null;
        }

        Chambre result = isModification ? chambre : new Chambre();

        result.setNumero(numeroField.getText().trim());
        result.setType(typeComboBox.getValue());
        result.setEtage(etageSpinner.getValue());
        result.setCapacite(capaciteSpinner.getValue());

        try {
            BigDecimal prix = new BigDecimal(prixField.getText().trim());
            result.setPrixParNuit(prix);
        } catch (NumberFormatException e) {
            showError("Prix invalide");
            return null;
        }

        result.setStatut(statutComboBox.getValue());
        result.setDescription(descriptionField.getText().trim());

        return result;
    }

    private boolean validateFields() {
        // Numéro obligatoire
        if (numeroField.getText() == null || numeroField.getText().trim().isEmpty()) {
            showError("Le numéro de chambre est obligatoire");
            numeroField.requestFocus();
            return false;
        }

        // Type obligatoire
        if (typeComboBox.getValue() == null) {
            showError("Le type de chambre est obligatoire");
            typeComboBox.requestFocus();
            return false;
        }

        // Prix obligatoire et valide
        if (prixField.getText() == null || prixField.getText().trim().isEmpty()) {
            showError("Le prix par nuit est obligatoire");
            prixField.requestFocus();
            return false;
        }

        try {
            BigDecimal prix = new BigDecimal(prixField.getText().trim());
            if (prix.compareTo(BigDecimal.ZERO) <= 0) {
                showError("Le prix doit être supérieur à 0");
                prixField.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Le prix doit être un nombre valide (ex: 500.00)");
            prixField.requestFocus();
            return false;
        }

        clearError();
        return true;
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void clearError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    public boolean isModification() {
        return isModification;
    }
}

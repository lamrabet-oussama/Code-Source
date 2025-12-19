package com.oussamalamrabet.hotel.employee.controller;

import com.oussamalamrabet.hotel.common.model.Client;
import com.oussamalamrabet.hotel.common.model.TypeClient;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;
import java.util.regex.Pattern;

public class ClientDialogController implements Initializable {

    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private TextField telephoneField;
    @FXML private TextField cinField;
    @FXML private DatePicker dateNaissancePicker;
    @FXML private ComboBox<TypeClient> typeClientComboBox;
    @FXML private ComboBox<String> nationaliteComboBox;
    @FXML private TextArea adresseField;
    @FXML private Label errorLabel;
    @FXML private ButtonType saveButtonType;
    @FXML private ButtonType cancelButtonType;

    private Client client;
    private boolean isModification = false;

    // Pattern pour validation email
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$"
    );

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeComboBoxes();
        initializeValidation();
        setupDatePicker();
    }

    private void initializeComboBoxes() {
        // Types de client
        typeClientComboBox.setItems(FXCollections.observableArrayList(TypeClient.values()));
        typeClientComboBox.setValue(TypeClient.STANDARD);

        // Nationalités communes
        nationaliteComboBox.setItems(FXCollections.observableArrayList(
                "Marocaine", "Française", "Espagnole", "Allemande", "Italienne",
                "Britannique", "Américaine", "Canadienne", "Belge", "Suisse",
                "Hollandaise", "Portugaise", "Russe", "Chinoise", "Japonaise",
                "Australienne", "Brésilienne", "Argentine", "Mexicaine", "Autres"
        ));
        nationaliteComboBox.setValue("Marocaine");
    }

    private void initializeValidation() {
        // Validation en temps réel
        nomField.textProperty().addListener((obs, oldVal, newVal) -> {
            clearError();
            if (!newVal.matches("[a-zA-ZÀ-ÿ\\s]*")) {
                nomField.setText(oldVal);
            }
        });

        prenomField.textProperty().addListener((obs, oldVal, newVal) -> {
            clearError();
            if (!newVal.matches("[a-zA-ZÀ-ÿ\\s]*")) {
                prenomField.setText(oldVal);
            }
        });

        emailField.textProperty().addListener((obs, oldVal, newVal) -> {
            clearError();
            if (!newVal.matches("[a-zA-Z0-9@._-]*")) {
                emailField.setText(oldVal);
            }
        });

        telephoneField.textProperty().addListener((obs, oldVal, newVal) -> {
            clearError();
            if (!newVal.matches("[0-9\\s+().-]*") || newVal.length() > 15) {
                telephoneField.setText(oldVal);
            }
        });

        cinField.textProperty().addListener((obs, oldVal, newVal) -> {
            clearError();
            if (!newVal.matches("[A-Za-z0-9]*") || newVal.length() > 10) {
                cinField.setText(oldVal);
            }
        });

        typeClientComboBox.valueProperty().addListener((obs, oldVal, newVal) -> clearError());

        Platform.runLater(() -> nomField.requestFocus());
    }

    private void setupDatePicker() {
        dateNaissancePicker.setValue(LocalDate.now().minusYears(30));
        dateNaissancePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                LocalDate today = LocalDate.now();
                LocalDate minDate = today.minusYears(120);
                setDisable(empty || date.isAfter(today) || date.isBefore(minDate));
            }
        });
    }

    public void setClient(Client client) {
        this.client = client;
        this.isModification = client != null && client.getId() != null;

        if (isModification) {
            populateFields();
        }
    }

    private void populateFields() {
        if (client != null) {
            nomField.setText(client.getNom());
            prenomField.setText(client.getPrenom());
            emailField.setText(client.getEmail());
            telephoneField.setText(client.getTelephone());
            cinField.setText(client.getCin());

            if (client.getDateNaissance() != null) {
                dateNaissancePicker.setValue(client.getDateNaissance());
            }

            typeClientComboBox.setValue(client.getTypeClient());
            nationaliteComboBox.setValue(client.getNationalite());
            adresseField.setText(client.getAdresse());
        }
    }

    public Client getClient() {
        if (!validateFields()) {
            return null;
        }

        if (isModification) {
            // Modification d'un client existant - mise à jour des champs
            client.setNom(nomField.getText().trim());
            client.setPrenom(prenomField.getText().trim());
            client.setEmail(emailField.getText().trim().toLowerCase());
            client.setTelephone(getTextOrNull(telephoneField.getText()));
            client.setCin(getTextOrNull(cinField.getText()));
            client.setDateNaissance(dateNaissancePicker.getValue());
            client.setTypeClient(typeClientComboBox.getValue());
            client.setNationalite(nationaliteComboBox.getValue());
            client.setAdresse(getTextOrNull(adresseField.getText()));
            return client;
        } else {
            // Création d'un nouveau client avec Builder pattern
            return Client.builder()
                    .nom(nomField.getText().trim())
                    .prenom(prenomField.getText().trim())
                    .email(emailField.getText().trim().toLowerCase())
                    .telephone(getTextOrNull(telephoneField.getText()))
                    .cin(getTextOrNull(cinField.getText()))
                    .dateNaissance(dateNaissancePicker.getValue())
                    .typeClient(typeClientComboBox.getValue())
                    .nationalite(nationaliteComboBox.getValue())
                    .adresse(getTextOrNull(adresseField.getText()))
                    .build();
        }
    }

    private String getTextOrNull(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return text.trim().toUpperCase();
    }

    private boolean validateFields() {
        if (nomField.getText() == null || nomField.getText().trim().isEmpty()) {
            showError("Le nom est obligatoire");
            nomField.requestFocus();
            return false;
        }

        if (prenomField.getText() == null || prenomField.getText().trim().isEmpty()) {
            showError("Le prénom est obligatoire");
            prenomField.requestFocus();
            return false;
        }

        if (emailField.getText() == null || emailField.getText().trim().isEmpty()) {
            showError("L'email est obligatoire");
            emailField.requestFocus();
            return false;
        }

        String email = emailField.getText().trim();
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            showError("Format d'email invalide");
            emailField.requestFocus();
            return false;
        }

        if (typeClientComboBox.getValue() == null) {
            showError("Le type de client est obligatoire");
            typeClientComboBox.requestFocus();
            return false;
        }

        if (cinField.getText() != null && !cinField.getText().trim().isEmpty()) {
            String cin = cinField.getText().trim();
            if (cin.length() < 6) {
                showError("Le CIN doit contenir au moins 6 caractères");
                cinField.requestFocus();
                return false;
            }
        }

        if (dateNaissancePicker.getValue() != null) {
            LocalDate dateNaissance = dateNaissancePicker.getValue();
            LocalDate today = LocalDate.now();

            if (dateNaissance.isAfter(today)) {
                showError("La date de naissance ne peut pas être dans le futur");
                dateNaissancePicker.requestFocus();
                return false;
            }

            long age = java.time.Period.between(dateNaissance, today).getYears();
            if (age > 120) {
                showError("Âge trop élevé");
                dateNaissancePicker.requestFocus();
                return false;
            }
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

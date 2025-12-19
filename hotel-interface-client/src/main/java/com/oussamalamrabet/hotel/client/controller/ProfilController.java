package com.oussamalamrabet.hotel.client.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;

public class ProfilController {

    @FXML private TextField nomField;
    @FXML private TextField prenomField;
    @FXML private TextField emailField;
    @FXML private TextField telephoneField;
    @FXML private TextField cinField;
    @FXML private TextField nationaliteField;
    @FXML private TextField adresseField;
    @FXML private TextField typeClientField;

    @FXML
    public void initialize() {
        chargerInformations();
    }

    private void chargerInformations() {
        nomField.setText("Dupont");
        prenomField.setText("Jean");
        emailField.setText("jean.dupont@email.com");
        telephoneField.setText("0612345678");
        cinField.setText("AB123456");
        nationaliteField.setText("Française");
        adresseField.setText("123 Rue de Paris, 75001 Paris");
        typeClientField.setText("Standard");
    }
}


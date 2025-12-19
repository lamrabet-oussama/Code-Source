package com.oussamalamrabet.hotel.employee.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Modèle amélioré pour représenter un paiement dans la TableView
 */
public class PaiementTableModel {
    private final StringProperty id;
    private final StringProperty numero;
    private final StringProperty facture;
    private final StringProperty montant;
    private final StringProperty methode;
    private final StringProperty statut;
    private final StringProperty date;
    private final StringProperty client;

    // Propriétés pour la gestion des statuts
    private boolean valide;
    private boolean annule;

    public PaiementTableModel(String id, String numero, String facture, String montant, String methode, String statut) {
        this(id, numero, facture, montant, methode, statut, "", "");
    }

    public PaiementTableModel(String id, String numero, String facture, String montant, String methode, String statut, String date, String client) {
        this.id = new SimpleStringProperty(id);
        this.numero = new SimpleStringProperty(numero);
        this.facture = new SimpleStringProperty(facture);
        this.montant = new SimpleStringProperty(montant);
        this.methode = new SimpleStringProperty(methode);
        this.statut = new SimpleStringProperty(statut);
        this.date = new SimpleStringProperty(date);
        this.client = new SimpleStringProperty(client);

        // Déterminer les statuts booléens à partir du statut string
        this.valide = "Validé".equals(statut);
        this.annule = "Annulé".equals(statut);
    }

    // Getters pour les propriétés
    public StringProperty idProperty() { return id; }
    public StringProperty numeroProperty() { return numero; }
    public StringProperty factureProperty() { return facture; }
    public StringProperty montantProperty() { return montant; }
    public StringProperty methodeProperty() { return methode; }
    public StringProperty statutProperty() { return statut; }
    public StringProperty dateProperty() { return date; }
    public StringProperty clientProperty() { return client; }

    // Getters pour les valeurs
    public String getId() { return id.get(); }
    public String getNumero() { return numero.get(); }
    public String getFacture() { return facture.get(); }
    public String getMontant() { return montant.get(); }
    public String getMethode() { return methode.get(); }
    public String getStatut() { return statut.get(); }
    public String getDate() { return date.get(); }
    public String getClient() { return client.get(); }

    // Getters/Setters pour les statuts
    public boolean isValide() { return valide; }
    public boolean isAnnule() { return annule; }

    /**
     * Met à jour le statut du paiement
     */
    public void setStatut(String nouveauStatut) {
        this.statut.set(nouveauStatut);
        this.valide = "Validé".equals(nouveauStatut);
        this.annule = "Annulé".equals(nouveauStatut);
    }

    /**
     * Valide le paiement
     */
    public void valider() {
        setStatut("Validé");
    }

    /**
     * Annule le paiement
     */
    public void annuler() {
        setStatut("Annulé");
    }

    /**
     * Met le paiement en attente
     */
    public void mettreEnAttente() {
        setStatut("En attente");
    }
}

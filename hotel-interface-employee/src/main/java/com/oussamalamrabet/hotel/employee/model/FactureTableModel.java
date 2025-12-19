package com.oussamalamrabet.hotel.employee.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Modèle amélioré pour représenter une facture dans la TableView avec synchronisation paiements
 */
public class FactureTableModel {
    private final StringProperty id;
    private final StringProperty numero;
    private final StringProperty client;
    private final StringProperty date;
    private final StringProperty montant;
    private final StringProperty statut;

    public FactureTableModel(String id, String numero, String client, String date, String montant, String statut) {
        this.id = new SimpleStringProperty(id);
        this.numero = new SimpleStringProperty(numero);
        this.client = new SimpleStringProperty(client);
        this.date = new SimpleStringProperty(date);
        this.montant = new SimpleStringProperty(montant);
        this.statut = new SimpleStringProperty(statut);
    }

    // Getters pour les propriétés
    public StringProperty idProperty() { return id; }
    public StringProperty numeroProperty() { return numero; }
    public StringProperty clientProperty() { return client; }
    public StringProperty dateProperty() { return date; }
    public StringProperty montantProperty() { return montant; }
    public StringProperty statutProperty() { return statut; }

    // Getters pour les valeurs
    public String getId() { return id.get(); }
    public String getNumero() { return numero.get(); }
    public String getClient() { return client.get(); }
    public String getDate() { return date.get(); }
    public String getMontant() { return montant.get(); }
    public String getStatut() { return statut.get(); }

    /**
     * Met à jour le statut de la facture
     */
    public void setStatut(String nouveauStatut) {
        this.statut.set(nouveauStatut);
    }

    /**
     * Marque la facture comme payée
     */
    public void marquerCommePaye() {
        setStatut("Payée");
    }

    /**
     * Marque la facture comme impayée
     */
    public void marquerCommeImpaye() {
        setStatut("Impayée");
    }

    /**
     * Marque la facture comme partiellement payée
     */
    public void marquerCommePartiellementPaye() {
        setStatut("Partiellement payée");
    }

    /**
     * Met la facture en attente
     */
    public void mettreEnAttente() {
        setStatut("En attente");
    }
}

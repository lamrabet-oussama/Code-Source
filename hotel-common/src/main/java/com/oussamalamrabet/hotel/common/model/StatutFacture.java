package com.oussamalamrabet.hotel.common.model;

/**
 * Énumération représentant les différents statuts possibles d'une facture
 */
public enum StatutFacture {
    PAYEE("Payée"),
    IMPAYEE("Impayée"),
    PARTIELLEMENT_PAYEE("Partiellement payée"),
    ANNULEE("Annulée"),
    EN_ATTENTE("En attente");

    private final String libelle;

    StatutFacture(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}

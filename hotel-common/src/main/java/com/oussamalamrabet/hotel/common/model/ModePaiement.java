package com.oussamalamrabet.hotel.common.model;

/**
 * Énumération des modes de paiement
 */
public enum ModePaiement {
    ESPECES("Espèces"),
    CARTE_CREDIT("Carte de crédit"),
    CARTE_DEBIT("Carte de débit"),
    VIREMENT("Virement bancaire"),
    CHEQUE("Chèque");

    private final String libelle;

    ModePaiement(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}


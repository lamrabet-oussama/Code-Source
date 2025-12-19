package com.oussamalamrabet.hotel.common.model;

import java.io.Serializable;

public enum TypePaiement implements Serializable {
    ESPECES("Espèces"),
    CARTE_BANCAIRE("Carte Bancaire"),
    CARTE_CREDIT("Carte de Crédit"),
    VIREMENT("Virement Bancaire"),
    CHEQUE("Chèque");

    private final String libelle;

    TypePaiement(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}


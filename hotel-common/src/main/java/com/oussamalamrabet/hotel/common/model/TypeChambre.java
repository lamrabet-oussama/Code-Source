package com.oussamalamrabet.hotel.common.model;

/**
 * Énumération des types de chambres
 */
public enum TypeChambre {
    SIMPLE("Chambre Simple"),
    DOUBLE("Chambre Double"),
    SUITE("Suite"),
    SUITE_DELUXE("Suite Deluxe"),
    FAMILIALE("Chambre Familiale");

    private final String libelle;

    TypeChambre(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}


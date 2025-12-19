package com.oussamalamrabet.hotel.common.model;

/**
 * Énumération des types de clients
 */
public enum TypeClient {
    STANDARD("Standard"),
    VIP("VIP"),
    ENTREPRISE("Entreprise"),
    PARTICULIER("Particulier");

    private final String libelle;

    TypeClient(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}


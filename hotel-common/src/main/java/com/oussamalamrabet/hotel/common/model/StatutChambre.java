package com.oussamalamrabet.hotel.common.model;

/**
 * Énumération représentant les différents statuts possibles d'une chambre
 */
public enum StatutChambre {
    DISPONIBLE("Disponible"),
    OCCUPEE("Occupée"),
    RESERVEE("Réservée"),
    MAINTENANCE("En maintenance"),
    NETTOYAGE("En nettoyage"),
    HORS_SERVICE("Hors service");

    private final String libelle;

    StatutChambre(String libelle) {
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

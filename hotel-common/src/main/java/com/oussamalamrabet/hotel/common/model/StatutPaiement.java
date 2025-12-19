package com.oussamalamrabet.hotel.common.model;

/**
 * Énumération représentant les différents statuts possibles d'un paiement
 */
public enum StatutPaiement {
    VALIDE("Validé"),
    EN_ATTENTE("En attente"),
    ANNULE("Annulé"),
    REFUSE("Refusé"),
    REMBOURSE("Remboursé");

    private final String libelle;

    StatutPaiement(String libelle) {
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

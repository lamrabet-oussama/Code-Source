package com.oussamalamrabet.hotel.common.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Facture implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String numeroFacture; // Format: FACT-YYYYMMDD-XXXX
    private Reservation reservation;
    private Client client;

    // Montants
    private BigDecimal montantHT; // Hors taxes
    private BigDecimal tauxTVA; // Taux TVA (ex: 0.20 pour 20%)
    private BigDecimal montantTVA; // Montant TVA calculé
    private BigDecimal montantTTC; // Total TTC
    private BigDecimal montantPaye; // Montant déjà payé
    private BigDecimal montantRestant; // Reste à payer

    // Dates et statut
    private LocalDateTime dateEmission;
    private LocalDateTime dateEcheance;
    private LocalDateTime datePaiementComplet;
    private StatutFacture statut;

    // Informations supplémentaires
    private String notes;
    private String conditions; // Conditions de paiement

    // Audit
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
    private String creeParUtilisateur;
    private String modifieParUtilisateur;

    /**
     * Vérifie si la facture est entièrement payée
     */
    public boolean estPayee() {
        return statut == StatutFacture.PAYEE;
    }

    /**
     * Vérifie si la facture est partiellement payée
     */
    public boolean estPayeePartiellement() {
        return statut == StatutFacture.PARTIELLEMENT_PAYEE;
    }

    /**
     * Vérifie si la facture peut être modifiée
     */
    public boolean peutEtreModifiee() {
        return statut == StatutFacture.EN_ATTENTE || statut == StatutFacture.PARTIELLEMENT_PAYEE;
    }

    /**
     * Calcule le pourcentage payé
     */
    public double getPourcentagePaye() {
        if (montantTTC == null || montantTTC.compareTo(BigDecimal.ZERO) == 0) {
            return 0.0;
        }
        return montantPaye.divide(montantTTC, 4, BigDecimal.ROUND_HALF_UP)
                         .multiply(BigDecimal.valueOf(100))
                         .doubleValue();
    }
}

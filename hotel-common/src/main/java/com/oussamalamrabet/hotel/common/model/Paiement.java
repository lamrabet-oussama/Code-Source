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
public class Paiement implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String numeroPaiement; // Format: PAY-YYYYMMDD-XXXX
    private Facture facture;

    // Montant et type
    private BigDecimal montant;
    private TypePaiement typePaiement;

    // Informations de paiement
    private LocalDateTime datePaiement;
    private String reference; // Référence bancaire, numéro de transaction, etc.
    private String notes;

    // Pour les paiements par carte
    private String derniers4ChiffresCarte;
    private String typecarte; // VISA, MASTERCARD, etc.

    // Pour les paiements par chèque
    private String numeroCheque;
    private String banqueEmettrice;

    // Statut
    private boolean valide; // true si le paiement est validé
    private boolean annule; // true si le paiement est annulé
    private LocalDateTime dateAnnulation;
    private String motifAnnulation;

    // Audit
    private LocalDateTime dateCreation;
    private String creeParUtilisateur;

    /**
     * Vérifie si le paiement est actif (valide et non annulé)
     */
    public boolean estActif() {
        return valide && !annule;
    }

    /**
     * Retourne une description formatée du type de paiement
     */
    public String getDescriptionPaiement() {
        StringBuilder desc = new StringBuilder(typePaiement.getLibelle());

        if (typePaiement == TypePaiement.CARTE_BANCAIRE || typePaiement == TypePaiement.CARTE_CREDIT) {
            if (typecarte != null) {
                desc.append(" (").append(typecarte).append(")");
            }
            if (derniers4ChiffresCarte != null) {
                desc.append(" ****").append(derniers4ChiffresCarte);
            }
        } else if (typePaiement == TypePaiement.CHEQUE && numeroCheque != null) {
            desc.append(" N°").append(numeroCheque);
        } else if (reference != null && !reference.isEmpty()) {
            desc.append(" Réf: ").append(reference);
        }

        return desc.toString();
    }
}


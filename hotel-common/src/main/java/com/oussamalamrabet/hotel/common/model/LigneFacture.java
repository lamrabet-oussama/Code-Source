package com.oussamalamrabet.hotel.common.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Entité représentant une ligne de facture
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LigneFacture implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String description;
    private int quantite;
    private BigDecimal prixUnitaire;
    private BigDecimal montantTotal;
}


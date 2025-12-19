package com.oussamalamrabet.hotel.common.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Entité représentant une chambre d'hôtel
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Chambre implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String numero;
    private TypeChambre type;
    private BigDecimal prixParNuit;
    private int capacite;
    private StatutChambre statut;
    private String description;
    private int etage;
}


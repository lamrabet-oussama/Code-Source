package com.oussamalamrabet.hotel.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO pour le rapport de revenus
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RapportRevenu implements Serializable {
    private static final long serialVersionUID = 1L;

    private LocalDate dateDebut;
    private LocalDate dateFin;
    private BigDecimal revenuTotal;
    private BigDecimal revenuHebergement;
    private BigDecimal revenuServices;
    private BigDecimal montantEncaisse;
    private BigDecimal montantEnAttente;
    private int nombreFacturesEmises;
    private int nombreFacturesPayees;
}


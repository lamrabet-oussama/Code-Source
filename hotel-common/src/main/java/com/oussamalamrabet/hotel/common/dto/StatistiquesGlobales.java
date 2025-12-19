package com.oussamalamrabet.hotel.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * DTO pour les statistiques globales
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatistiquesGlobales implements Serializable {
    private static final long serialVersionUID = 1L;

    private int nombreTotalChambres;
    private int nombreChambresDisponibles;
    private int nombreChambresOccupees;
    private double tauxOccupationActuel;
    private int nombreClientsActifs;
    private int nombreReservationsEnCours;
    private int nombreReservationsAujourdhui;
    private BigDecimal revenuMoisEnCours;
    private BigDecimal revenuAnneeEnCours;
}


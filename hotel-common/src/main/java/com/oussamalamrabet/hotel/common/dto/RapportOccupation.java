package com.oussamalamrabet.hotel.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * DTO pour le rapport d'occupation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RapportOccupation implements Serializable {
    private static final long serialVersionUID = 1L;

    private LocalDate dateDebut;
    private LocalDate dateFin;
    private int nombreChambresTotal;
    private int nombreChambresOccupees;
    private int nombreChambresDisponibles;
    private double tauxOccupation;
    private int nombreReservations;
    private int nombreClients;
}


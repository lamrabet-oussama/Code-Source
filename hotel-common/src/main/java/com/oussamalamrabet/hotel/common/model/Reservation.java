package com.oussamalamrabet.hotel.common.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entité représentant une réservation
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private Client client;
    private Chambre chambre;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private LocalDateTime dateCreation;
    private StatutReservation statut;
    private BigDecimal montantTotal;
    private int nombrePersonnes;
    private String commentaires;

    /**
     * Méthode utilitaire pour obtenir le prix total sous forme de double
     * @return le montant total en double
     */
    public double getPrixTotal() {
        return montantTotal != null ? montantTotal.doubleValue() : 0.0;
    }

    /**
     * Définir le prix total à partir d'un double
     * @param prixTotal le prix total
     */
    public void setPrixTotal(double prixTotal) {
        this.montantTotal = BigDecimal.valueOf(prixTotal);
    }
}


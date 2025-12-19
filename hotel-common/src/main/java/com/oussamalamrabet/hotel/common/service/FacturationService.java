package com.oussamalamrabet.hotel.common.service;

import com.oussamalamrabet.hotel.common.model.Facture;
import com.oussamalamrabet.hotel.common.model.Reservation;
import com.oussamalamrabet.hotel.common.model.StatutFacture;

import java.math.BigDecimal;
import java.util.List;

public interface FacturationService {

    /**
     * Génère une facture pour une réservation
     * @param reservation La réservation pour laquelle générer la facture
     * @param tauxTVA Le taux de TVA à appliquer (ex: 0.20 pour 20%)
     * @return La facture générée
     */
    Facture genererFacture(Reservation reservation, BigDecimal tauxTVA) throws Exception;

    /**
     * Récupère une facture par son ID
     */
    Facture getFactureById(Long id) throws Exception;

    /**
     * Récupère une facture par son numéro
     */
    Facture getFactureByNumero(String numeroFacture) throws Exception;

    /**
     * Récupère la facture d'une réservation
     */
    Facture getFactureByReservation(Long reservationId) throws Exception;

    /**
     * Récupère toutes les factures d'un client
     */
    List<Facture> getFacturesByClient(Long clientId) throws Exception;

    /**
     * Récupère toutes les factures avec un statut donné
     */
    List<Facture> getFacturesByStatut(StatutFacture statut) throws Exception;

    /**
     * Récupère toutes les factures
     */
    List<Facture> getAllFactures() throws Exception;

    /**
     * Met à jour le statut d'une facture
     */
    Facture mettreAJourStatut(Long factureId, StatutFacture nouveauStatut) throws Exception;

    /**
     * Met à jour les montants payés d'une facture
     */
    Facture mettreAJourMontantPaye(Long factureId, BigDecimal montantPaye) throws Exception;

    /**
     * Annule une facture
     */
    Facture annulerFacture(Long factureId, String motif) throws Exception;

    /**
     * Calcule le montant total TTC d'une facture
     */
    BigDecimal calculerMontantTTC(BigDecimal montantHT, BigDecimal tauxTVA);

    /**
     * Vérifie si une facture existe pour une réservation
     */
    boolean factureExistePourReservation(Long reservationId) throws Exception;
}


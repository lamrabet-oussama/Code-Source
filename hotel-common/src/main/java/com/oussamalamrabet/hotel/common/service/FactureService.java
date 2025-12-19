package com.oussamalamrabet.hotel.common.service;

import com.oussamalamrabet.hotel.common.model.Facture;
import com.oussamalamrabet.hotel.common.model.StatutFacture;

import java.util.List;

/**
 * Interface EJB pour la gestion des factures
 */
public interface FactureService {

    /**
     * Générer une facture pour une réservation
     */
    Facture genererFacture(Long reservationId);

    /**
     * Mettre à jour une facture
     */
    Facture modifierFacture(Facture facture);

    /**
     * Émettre une facture
     */
    Facture emettreFacture(Long id);

    /**
     * Annuler une facture
     */
    void annulerFacture(Long id);

    /**
     * Récupérer une facture par son ID
     */
    Facture getFactureById(Long id);

    /**
     * Récupérer toutes les factures
     */
    List<Facture> getAllFactures();

    /**
     * Récupérer les factures d'une réservation
     */
    Facture getFactureByReservation(Long reservationId);

    /**
     * Récupérer les factures par statut
     */
    List<Facture> getFacturesByStatut(StatutFacture statut);

    /**
     * Générer un PDF de la facture
     */
    byte[] genererPdfFacture(Long id);
}


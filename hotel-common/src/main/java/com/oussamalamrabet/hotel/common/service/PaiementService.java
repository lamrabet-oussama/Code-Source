package com.oussamalamrabet.hotel.common.service;

import com.oussamalamrabet.hotel.common.model.Paiement;
import com.oussamalamrabet.hotel.common.model.TypePaiement;

import java.math.BigDecimal;
import java.util.List;

public interface PaiementService {

    /**
     * Enregistre un nouveau paiement pour une facture
     * @param factureId L'ID de la facture
     * @param montant Le montant du paiement
     * @param typePaiement Le type de paiement
     * @param reference La référence du paiement
     * @return Le paiement créé
     */
    Paiement enregistrerPaiement(Long factureId, BigDecimal montant, TypePaiement typePaiement,
                                 String reference) throws Exception;

    /**
     * Enregistre un paiement complet (détails supplémentaires)
     */
    Paiement enregistrerPaiementComplet(Paiement paiement) throws Exception;

    /**
     * Récupère un paiement par son ID
     */
    Paiement getPaiementById(Long id) throws Exception;

    /**
     * Récupère un paiement par son numéro
     */
    Paiement getPaiementByNumero(String numeroPaiement) throws Exception;

    /**
     * Récupère tous les paiements d'une facture
     */
    List<Paiement> getPaiementsByFacture(Long factureId) throws Exception;

    /**
     * Récupère tous les paiements valides d'une facture
     */
    List<Paiement> getPaiementsValidesByFacture(Long factureId) throws Exception;

    /**
     * Récupère tous les paiements d'un type donné
     */
    List<Paiement> getPaiementsByType(TypePaiement typePaiement) throws Exception;

    /**
     * Récupère tous les paiements
     */
    List<Paiement> getAllPaiements() throws Exception;

    /**
     * Valide un paiement
     */
    Paiement validerPaiement(Long paiementId) throws Exception;

    /**
     * Annule un paiement
     */
    Paiement annulerPaiement(Long paiementId, String motif) throws Exception;

    /**
     * Calcule le total des paiements valides pour une facture
     */
    BigDecimal calculerTotalPaiementsValides(Long factureId) throws Exception;

    /**
     * Vérifie si une facture est entièrement payée
     */
    boolean factureEstPayee(Long factureId) throws Exception;
}


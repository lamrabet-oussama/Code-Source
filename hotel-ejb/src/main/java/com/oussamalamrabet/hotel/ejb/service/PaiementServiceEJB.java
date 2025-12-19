package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.common.model.Paiement;
import com.oussamalamrabet.hotel.common.model.StatutPaiement;
import com.oussamalamrabet.hotel.common.model.ModePaiement;

import jakarta.ejb.Local;
import java.math.BigDecimal;
import java.util.List;

@Local
public interface PaiementServiceEJB {

    Paiement enregistrerPaiement(Long reservationId, BigDecimal montant, ModePaiement modePaiement);

    Paiement validerPaiement(Long paiementId);

    Paiement refuserPaiement(Long paiementId, String motif);

    Paiement rembourserPaiement(Long paiementId);

    Paiement getPaiementById(Long id);

    List<Paiement> getPaiementsByReservation(Long reservationId);

    List<Paiement> getPaiementsByStatut(StatutPaiement statut);

    List<Paiement> getAllPaiements();

    BigDecimal calculerTotalPaiementsReservation(Long reservationId);

    boolean verifierPaiementComplet(Long reservationId);
}


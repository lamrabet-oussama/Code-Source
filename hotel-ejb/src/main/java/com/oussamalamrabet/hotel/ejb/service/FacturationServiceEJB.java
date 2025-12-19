package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.common.model.Facture;
import com.oussamalamrabet.hotel.common.model.LigneFacture;

import jakarta.ejb.Local;
import java.util.List;

@Local
public interface FacturationServiceEJB {

    Facture genererFacture(Long reservationId);

    Facture ajouterLigneFacture(Long factureId, LigneFacture ligne);

    byte[] genererFacturePDF(Long factureId);

    Facture emettreFacture(Long factureId);

    void annulerFacture(Long factureId);

    Facture getFactureById(Long id);

    Facture getFactureByReservation(Long reservationId);

    List<Facture> getAllFactures();

    byte[] exporterFactureExcel(Long factureId);

    void envoyerFactureEmail(Long factureId, String emailDestinataire);
}

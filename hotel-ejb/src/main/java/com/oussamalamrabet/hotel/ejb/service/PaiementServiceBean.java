package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.common.model.Paiement;
import com.oussamalamrabet.hotel.common.model.TypePaiement;
import com.oussamalamrabet.hotel.common.service.PaiementService;
import jakarta.ejb.Stateless;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Bean Session Stateless pour la gestion des paiements
 */
@Stateless
public class PaiementServiceBean implements PaiementService {
    private static final Logger logger = LoggerFactory.getLogger(PaiementServiceBean.class);

    // En production, utiliser une base de données avec JPA
    private static final Map<Long, Paiement> paiements = new ConcurrentHashMap<>();
    private static final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Paiement enregistrerPaiement(Long factureId, BigDecimal montant, TypePaiement typePaiement, String reference) throws Exception {
        logger.info("Enregistrement d'un nouveau paiement pour la facture ID : {}", factureId);

        Paiement paiement = Paiement.builder()
                .id(idGenerator.getAndIncrement())
                .numeroPaiement("PAY-" + System.currentTimeMillis())
                .montant(montant)
                .typePaiement(typePaiement)
                .reference(reference)
                .datePaiement(LocalDateTime.now())
                .valide(true)
                .annule(false)
                .dateCreation(LocalDateTime.now())
                .creeParUtilisateur("SYSTEM")
                .build();

        paiements.put(paiement.getId(), paiement);
        return paiement;
    }

    @Override
    public Paiement validerPaiement(Long id) throws Exception {
        logger.info("Validation du paiement ID : {}", id);
        Paiement paiement = getPaiementById(id);
        paiement.setValide(true);
        return paiement;
    }

    @Override
    public Paiement annulerPaiement(Long id, String motif) throws Exception {
        logger.info("Annulation du paiement ID : {} - Motif : {}", id, motif);
        Paiement paiement = getPaiementById(id);
        paiement.setAnnule(true);
        paiement.setMotifAnnulation(motif);
        paiement.setDateAnnulation(LocalDateTime.now());
        return paiement;
    }

    @Override
    public Paiement getPaiementById(Long id) throws Exception {
        logger.debug("Récupération du paiement ID : {}", id);
        Paiement paiement = paiements.get(id);
        if (paiement == null) {
            throw new Exception("Paiement non trouvé avec ID: " + id);
        }
        return paiement;
    }

    @Override
    public List<Paiement> getAllPaiements() {
        logger.debug("Récupération de tous les paiements");
        return new ArrayList<>(paiements.values());
    }

    @Override
    public Paiement enregistrerPaiementComplet(Paiement paiement) throws Exception {
        logger.info("Enregistrement paiement complet");
        paiement.setId(idGenerator.getAndIncrement());
        paiement.setDatePaiement(LocalDateTime.now());
        paiement.setValide(true);
        paiement.setAnnule(false);
        paiement.setDateCreation(LocalDateTime.now());
        paiements.put(paiement.getId(), paiement);
        return paiement;
    }

    @Override
    public Paiement getPaiementByNumero(String numeroPaiement) throws Exception {
        return paiements.values().stream()
                .filter(p -> p.getNumeroPaiement().equals(numeroPaiement))
                .findFirst()
                .orElseThrow(() -> new Exception("Paiement non trouvé avec numéro: " + numeroPaiement));
    }

    @Override
    public List<Paiement> getPaiementsByFacture(Long factureId) throws Exception {
        return paiements.values().stream()
                .filter(p -> p.getFacture().getId().equals(factureId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Paiement> getPaiementsValidesByFacture(Long factureId) throws Exception {
        return paiements.values().stream()
                .filter(p -> p.getFacture().getId().equals(factureId))
                .filter(Paiement::estActif)
                .collect(Collectors.toList());
    }

    @Override
    public List<Paiement> getPaiementsByType(TypePaiement typePaiement) throws Exception {
        return paiements.values().stream()
                .filter(p -> p.getTypePaiement() == typePaiement)
                .collect(Collectors.toList());
    }

    @Override
    public BigDecimal calculerTotalPaiementsValides(Long factureId) throws Exception {
        return paiements.values().stream()
                .filter(p -> p.getFacture().getId().equals(factureId))
                .filter(Paiement::estActif)
                .map(Paiement::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public boolean factureEstPayee(Long factureId) throws Exception {
        // Cette méthode nécessiterait l'accès au service de facturation
        // Pour le moment, retourner false
        return false;
    }
}


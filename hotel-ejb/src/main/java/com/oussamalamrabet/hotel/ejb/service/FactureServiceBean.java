package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.common.service.FactureService;
import jakarta.ejb.Stateless;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * Bean Session Stateless pour la gestion des factures
 */
@Stateless
public class FactureServiceBean implements FactureService {
    private static final Logger logger = LoggerFactory.getLogger(FactureServiceBean.class);

    private static final Map<Long, Facture> factures = new ConcurrentHashMap<>();
    private static final AtomicLong idGenerator = new AtomicLong(1);

    @Override
    public Facture genererFacture(Long reservationId) {
        logger.info("Génération d'une facture pour la réservation ID : {}", reservationId);

        // En production, récupérer la réservation depuis la base de données
        Facture facture = Facture.builder()
                .id(idGenerator.getAndIncrement())
                .numeroFacture("FACT-" + System.currentTimeMillis())
                .dateEmission(LocalDateTime.now())
                .statut(StatutFacture.EN_ATTENTE)
                .montantPaye(BigDecimal.ZERO)
                .dateCreation(LocalDateTime.now())
                .creeParUtilisateur("SYSTEM")
                .build();

        factures.put(facture.getId(), facture);
        return facture;
    }

    @Override
    public Facture modifierFacture(Facture facture) {
        logger.info("Modification de la facture ID : {}", facture.getId());
        if (!factures.containsKey(facture.getId())) {
            throw new RuntimeException("Facture non trouvée");
        }
        factures.put(facture.getId(), facture);
        return facture;
    }

    @Override
    public Facture emettreFacture(Long id) {
        logger.info("Émission de la facture ID : {}", id);
        Facture facture = getFactureById(id);
        facture.setStatut(StatutFacture.EN_ATTENTE);
        return modifierFacture(facture);
    }

    @Override
    public void annulerFacture(Long id) {
        logger.info("Annulation de la facture ID : {}", id);
        Facture facture = getFactureById(id);
        facture.setStatut(StatutFacture.ANNULEE);
        modifierFacture(facture);
    }

    @Override
    public Facture getFactureById(Long id) {
        logger.debug("Récupération de la facture ID : {}", id);
        Facture facture = factures.get(id);
        if (facture == null) {
            throw new RuntimeException("Facture non trouvée");
        }
        return facture;
    }

    @Override
    public List<Facture> getAllFactures() {
        logger.debug("Récupération de toutes les factures");
        return new ArrayList<>(factures.values());
    }

    @Override
    public Facture getFactureByReservation(Long reservationId) {
        logger.debug("Récupération de la facture de la réservation ID : {}", reservationId);
        return factures.values().stream()
                .filter(f -> f.getReservation() != null && f.getReservation().getId().equals(reservationId))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Facture> getFacturesByStatut(StatutFacture statut) {
        logger.debug("Récupération des factures avec statut : {}", statut);
        return factures.values().stream()
                .filter(f -> f.getStatut() == statut)
                .collect(Collectors.toList());
    }

    @Override
    public byte[] genererPdfFacture(Long id) {
        logger.info("Génération du PDF pour la facture ID : {}", id);
        // TODO: Implémenter la génération de PDF avec une bibliothèque comme iText
        return new byte[0];
    }
}


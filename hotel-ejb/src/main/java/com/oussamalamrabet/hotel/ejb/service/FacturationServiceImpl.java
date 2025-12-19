package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.common.service.FacturationService;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class FacturationServiceImpl implements FacturationService {
    private static final Logger logger = LoggerFactory.getLogger(FacturationServiceImpl.class);

    // Stockage en mémoire pour cette démonstration
    private static final Map<Long, Facture> factures = new ConcurrentHashMap<>();
    private static final AtomicLong idGenerator = new AtomicLong(1);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Facture genererFacture(Reservation reservation, BigDecimal tauxTVA) throws Exception {
        logger.info("Génération facture pour réservation ID: {}", reservation.getId());

        try {
            // Vérifier si une facture existe déjà
            if (factureExistePourReservation(reservation.getId())) {
                throw new Exception("Une facture existe déjà pour cette réservation");
            }

            // Générer le numéro de facture
            String numeroFacture = genererNumeroFacture();

            // Calculer les montants avec logique métier avancée
            BigDecimal montantBase = reservation.getMontantTotal();
            BigDecimal fraisService = calculerFraisService(montantBase, reservation.getClient().getTypeClient());
            BigDecimal remise = calculerRemise(montantBase, reservation.getClient());
            BigDecimal montantHT = montantBase.add(fraisService).subtract(remise);
            BigDecimal montantTVA = calculerMontantTVA(montantHT, tauxTVA);
            BigDecimal montantTTC = calculerMontantTTC(montantHT, tauxTVA);

            // Créer la facture avec calculs détaillés
            Facture facture = Facture.builder()
                    .id(idGenerator.getAndIncrement())
                    .numeroFacture(numeroFacture)
                    .reservation(reservation)
                    .client(reservation.getClient())
                    .montantHT(montantHT)
                    .tauxTVA(tauxTVA)
                    .montantTVA(montantTVA)
                    .montantTTC(montantTTC)
                    .montantPaye(BigDecimal.ZERO)
                    .montantRestant(montantTTC)
                    .dateEmission(LocalDateTime.now())
                    .dateEcheance(LocalDateTime.now().plusDays(getDelaiPaiement(reservation.getClient())))
                    .statut(StatutFacture.EN_ATTENTE)
                    .dateCreation(LocalDateTime.now())
                    .creeParUtilisateur("SYSTEM")
                    .conditions(genererConditionsPaiement(reservation.getClient()))
                    .notes(String.format("Montant base: %.2f MAD, Frais service: %.2f MAD, Remise: %.2f MAD",
                           montantBase.doubleValue(), fraisService.doubleValue(), remise.doubleValue()))
                    .build();

            // Sauvegarder
            factures.put(facture.getId(), facture);

            logger.info("Facture {} générée avec succès pour réservation {} - Montant TTC: {} MAD",
                       numeroFacture, reservation.getId(), montantTTC);
            return facture;

        } catch (Exception e) {
            logger.error("Erreur lors de la génération de facture: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public Facture getFactureById(Long id) throws Exception {
        logger.debug("Recherche facture par ID: {}", id);
        Facture facture = factures.get(id);
        if (facture == null) {
            throw new Exception("Facture non trouvée avec ID: " + id);
        }
        return facture;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public Facture getFactureByNumero(String numeroFacture) throws Exception {
        logger.debug("Recherche facture par numéro: {}", numeroFacture);
        return factures.values().stream()
                .filter(f -> f.getNumeroFacture().equals(numeroFacture))
                .findFirst()
                .orElseThrow(() -> new Exception("Facture non trouvée avec numéro: " + numeroFacture));
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public Facture getFactureByReservation(Long reservationId) throws Exception {
        logger.debug("Recherche facture pour réservation: {}", reservationId);
        return factures.values().stream()
                .filter(f -> f.getReservation().getId().equals(reservationId))
                .findFirst()
                .orElseThrow(() -> new Exception("Aucune facture trouvée pour la réservation: " + reservationId));
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Facture> getFacturesByClient(Long clientId) throws Exception {
        logger.debug("Recherche factures pour client: {}", clientId);
        return factures.values().stream()
                .filter(f -> f.getClient().getId().equals(clientId))
                .collect(Collectors.toList());
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Facture> getFacturesByStatut(StatutFacture statut) throws Exception {
        logger.debug("Recherche factures par statut: {}", statut);
        return factures.values().stream()
                .filter(f -> f.getStatut() == statut)
                .collect(Collectors.toList());
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Facture> getAllFactures() throws Exception {
        logger.debug("Récupération de toutes les factures");
        return new ArrayList<>(factures.values());
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Facture mettreAJourStatut(Long factureId, StatutFacture nouveauStatut) throws Exception {
        logger.info("Mise à jour statut facture {} vers {}", factureId, nouveauStatut);

        Facture facture = getFactureById(factureId);
        facture.setStatut(nouveauStatut);
        facture.setDateModification(LocalDateTime.now());
        facture.setModifieParUtilisateur("SYSTEM");

        if (nouveauStatut == StatutFacture.PAYEE) {
            facture.setDatePaiementComplet(LocalDateTime.now());
        }

        factures.put(factureId, facture);

        logger.info("Statut facture {} mis à jour vers {}", factureId, nouveauStatut);
        return facture;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Facture mettreAJourMontantPaye(Long factureId, BigDecimal montantPaye) throws Exception {
        logger.info("Mise à jour montant payé facture {}: {}", factureId, montantPaye);

        Facture facture = getFactureById(factureId);

        facture.setMontantPaye(montantPaye);
        facture.setMontantRestant(facture.getMontantTTC().subtract(montantPaye));

        // Mettre à jour le statut automatiquement
        if (montantPaye.compareTo(facture.getMontantTTC()) == 0) {
            facture.setStatut(StatutFacture.PAYEE);
            facture.setDatePaiementComplet(LocalDateTime.now());
        } else if (montantPaye.compareTo(BigDecimal.ZERO) > 0) {
            facture.setStatut(StatutFacture.PARTIELLEMENT_PAYEE);
        } else {
            facture.setStatut(StatutFacture.EN_ATTENTE);
        }

        facture.setDateModification(LocalDateTime.now());
        factures.put(factureId, facture);

        return facture;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Facture annulerFacture(Long factureId, String motif) throws Exception {
        Facture facture = getFactureById(factureId);
        facture.setStatut(StatutFacture.ANNULEE);
        facture.setNotes(motif);
        facture.setDateModification(LocalDateTime.now());
        factures.put(factureId, facture);
        return facture;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public BigDecimal calculerMontantTTC(BigDecimal montantHT, BigDecimal tauxTVA) {
        if (montantHT == null || tauxTVA == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal montantTVA = montantHT.multiply(tauxTVA).setScale(2, RoundingMode.HALF_UP);
        return montantHT.add(montantTVA);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public boolean factureExistePourReservation(Long reservationId) throws Exception {
        return factures.values().stream()
                .anyMatch(f -> f.getReservation().getId().equals(reservationId));
    }

    // Méthodes utilitaires privées
    private String genererNumeroFacture() {
        String date = LocalDateTime.now().format(DATE_FORMATTER);
        long sequence = idGenerator.get();
        return String.format("FACT-%s-%04d", date, sequence);
    }

    private BigDecimal calculerMontantTVA(BigDecimal montantHT, BigDecimal tauxTVA) {
        return montantHT.multiply(tauxTVA).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Calcule les frais de service selon le type de client
     */
    private BigDecimal calculerFraisService(BigDecimal montantBase, TypeClient typeClient) {
        switch (typeClient) {
            case STANDARD:
                return montantBase.multiply(BigDecimal.valueOf(0.05)); // 5% pour clients standard
            case VIP:
                return BigDecimal.ZERO; // Pas de frais pour VIP
            case ENTREPRISE:
                return montantBase.multiply(BigDecimal.valueOf(0.02)); // 2% pour entreprises
            default:
                return montantBase.multiply(BigDecimal.valueOf(0.05));
        }
    }

    /**
     * Calcule la remise selon le type de client et l'historique
     */
    private BigDecimal calculerRemise(BigDecimal montantBase, Client client) {
        BigDecimal remise = BigDecimal.ZERO;

        // Remise selon le type de client
        switch (client.getTypeClient()) {
            case VIP:
                remise = montantBase.multiply(BigDecimal.valueOf(0.10)); // 10% pour VIP
                break;
            case ENTREPRISE:
                remise = montantBase.multiply(BigDecimal.valueOf(0.05)); // 5% pour entreprises
                break;
            case STANDARD:
            default:
                remise = BigDecimal.ZERO;
                break;
        }

        // Remise supplémentaire pour clients fidèles (simulation)
        if (client.getId() != null && client.getId() % 10 == 0) {
            remise = remise.add(montantBase.multiply(BigDecimal.valueOf(0.02))); // 2% fidélité
        }

        return remise.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Détermine le délai de paiement selon le type de client
     */
    private int getDelaiPaiement(Client client) {
        switch (client.getTypeClient()) {
            case VIP:
                return 45; // 45 jours pour VIP
            case ENTREPRISE:
                return 60; // 60 jours pour entreprises
            case STANDARD:
            default:
                return 30; // 30 jours pour clients standard
        }
    }

    /**
     * Génère les conditions de paiement personnalisées
     */
    private String genererConditionsPaiement(Client client) {
        int delai = getDelaiPaiement(client);
        StringBuilder conditions = new StringBuilder();
        conditions.append("Paiement sous ").append(delai).append(" jours. ");

        switch (client.getTypeClient()) {
            case VIP:
                conditions.append("Conditions privilégiées client VIP. Paiement par virement préféré.");
                break;
            case ENTREPRISE:
                conditions.append("Facturation entreprise. Escompte 2% si paiement sous 15 jours.");
                break;
            case STANDARD:
            default:
                conditions.append("Paiement comptant ou par carte accepté.");
                break;
        }

        return conditions.toString();
    }
}

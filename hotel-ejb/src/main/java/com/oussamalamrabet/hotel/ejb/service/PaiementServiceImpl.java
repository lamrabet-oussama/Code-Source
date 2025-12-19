package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.common.service.PaiementService;
import com.oussamalamrabet.hotel.common.service.FacturationService;
import jakarta.ejb.EJB;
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
public class PaiementServiceImpl implements PaiementService {
    private static final Logger logger = LoggerFactory.getLogger(PaiementServiceImpl.class);

    @EJB
    private FacturationService facturationService;

    // Stockage en mémoire pour cette démonstration
    private static final Map<Long, Paiement> paiements = new ConcurrentHashMap<>();
    private static final AtomicLong idGenerator = new AtomicLong(1);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Paiement enregistrerPaiement(Long factureId, BigDecimal montant, TypePaiement typePaiement,
                                         String reference) throws Exception {
        logger.info("Enregistrement paiement pour facture {}: {} MAD", factureId, montant);

        try {
            // Récupérer la facture
            Facture facture = facturationService.getFactureById(factureId);

            // Valider le montant
            if (montant.compareTo(BigDecimal.ZERO) <= 0) {
                throw new Exception("Le montant du paiement doit être positif");
            }

            BigDecimal totalPaiements = calculerTotalPaiementsValides(factureId);
            if (totalPaiements.add(montant).compareTo(facture.getMontantTTC()) > 0) {
                throw new Exception("Le montant du paiement dépasse le montant restant dû");
            }

            // Créer le paiement
            Paiement paiement = Paiement.builder()
                    .id(idGenerator.getAndIncrement())
                    .numeroPaiement(genererNumeroPaiement())
                    .facture(facture)
                    .montant(montant)
                    .typePaiement(typePaiement)
                    .reference(reference)
                    .datePaiement(LocalDateTime.now())
                    .valide(true)
                    .annule(false)
                    .dateCreation(LocalDateTime.now())
                    .creeParUtilisateur("SYSTEM")
                    .build();

            // Sauvegarder le paiement
            paiements.put(paiement.getId(), paiement);

            // Mettre à jour le montant payé de la facture
            BigDecimal nouveauTotalPaye = totalPaiements.add(montant);
            facturationService.mettreAJourMontantPaye(factureId, nouveauTotalPaye);

            logger.info("Paiement {} enregistré avec succès pour facture {}",
                       paiement.getNumeroPaiement(), factureId);
            return paiement;

        } catch (Exception e) {
            logger.error("Erreur lors de l'enregistrement du paiement: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Paiement enregistrerPaiementComplet(Paiement paiement) throws Exception {
        logger.info("Enregistrement paiement complet pour facture {}", paiement.getFacture().getId());

        try {
            // Valider les données obligatoires
            if (paiement.getFacture() == null || paiement.getMontant() == null || paiement.getTypePaiement() == null) {
                throw new Exception("Données de paiement incomplètes");
            }

            // Générer l'ID et le numéro si pas déjà fait
            if (paiement.getId() == null) {
                paiement.setId(idGenerator.getAndIncrement());
            }
            if (paiement.getNumeroPaiement() == null) {
                paiement.setNumeroPaiement(genererNumeroPaiement());
            }

            // Définir les valeurs par défaut
            paiement.setDatePaiement(LocalDateTime.now());
            paiement.setValide(true);
            paiement.setAnnule(false);
            paiement.setDateCreation(LocalDateTime.now());
            paiement.setCreeParUtilisateur("SYSTEM");

            // Valider le montant
            Facture facture = facturationService.getFactureById(paiement.getFacture().getId());
            BigDecimal totalPaiements = calculerTotalPaiementsValides(facture.getId());

            if (totalPaiements.add(paiement.getMontant()).compareTo(facture.getMontantTTC()) > 0) {
                throw new Exception("Le montant du paiement dépasse le montant restant dû");
            }

            // Sauvegarder
            paiements.put(paiement.getId(), paiement);

            // Mettre à jour la facture
            BigDecimal nouveauTotalPaye = totalPaiements.add(paiement.getMontant());
            facturationService.mettreAJourMontantPaye(facture.getId(), nouveauTotalPaye);

            logger.info("Paiement complet {} enregistré avec succès", paiement.getNumeroPaiement());
            return paiement;

        } catch (Exception e) {
            logger.error("Erreur lors de l'enregistrement du paiement complet: {}", e.getMessage(), e);
            throw e;
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public Paiement getPaiementById(Long id) throws Exception {
        logger.debug("Recherche paiement par ID: {}", id);
        Paiement paiement = paiements.get(id);
        if (paiement == null) {
            throw new Exception("Paiement non trouvé avec ID: " + id);
        }
        return paiement;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public Paiement getPaiementByNumero(String numeroPaiement) throws Exception {
        logger.debug("Recherche paiement par numéro: {}", numeroPaiement);
        return paiements.values().stream()
                .filter(p -> p.getNumeroPaiement().equals(numeroPaiement))
                .findFirst()
                .orElseThrow(() -> new Exception("Paiement non trouvé avec numéro: " + numeroPaiement));
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Paiement> getPaiementsByFacture(Long factureId) throws Exception {
        logger.debug("Recherche paiements pour facture: {}", factureId);
        return paiements.values().stream()
                .filter(p -> p.getFacture().getId().equals(factureId))
                .collect(Collectors.toList());
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Paiement> getPaiementsValidesByFacture(Long factureId) throws Exception {
        logger.debug("Recherche paiements valides pour facture: {}", factureId);
        return paiements.values().stream()
                .filter(p -> p.getFacture().getId().equals(factureId))
                .filter(Paiement::estActif)
                .collect(Collectors.toList());
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Paiement> getPaiementsByType(TypePaiement typePaiement) throws Exception {
        logger.debug("Recherche paiements par type: {}", typePaiement);
        return paiements.values().stream()
                .filter(p -> p.getTypePaiement() == typePaiement)
                .collect(Collectors.toList());
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Paiement> getAllPaiements() throws Exception {
        logger.debug("Récupération de tous les paiements");
        return new ArrayList<>(paiements.values());
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Paiement validerPaiement(Long paiementId) throws Exception {
        logger.info("Validation paiement: {}", paiementId);

        Paiement paiement = getPaiementById(paiementId);

        if (paiement.isValide()) {
            throw new Exception("Le paiement est déjà validé");
        }

        if (paiement.isAnnule()) {
            throw new Exception("Impossible de valider un paiement annulé");
        }

        paiement.setValide(true);
        paiements.put(paiementId, paiement);

        // Recalculer le montant payé de la facture
        recalculerMontantPayeFacture(paiement.getFacture().getId());

        logger.info("Paiement {} validé avec succès", paiement.getNumeroPaiement());
        return paiement;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Paiement annulerPaiement(Long paiementId, String motif) throws Exception {
        logger.info("Annulation paiement {}: {}", paiementId, motif);

        Paiement paiement = getPaiementById(paiementId);

        if (paiement.isAnnule()) {
            throw new Exception("Le paiement est déjà annulé");
        }

        paiement.setAnnule(true);
        paiement.setDateAnnulation(LocalDateTime.now());
        paiement.setMotifAnnulation(motif);

        paiements.put(paiementId, paiement);

        // Recalculer le montant payé de la facture
        recalculerMontantPayeFacture(paiement.getFacture().getId());

        logger.info("Paiement {} annulé avec succès", paiement.getNumeroPaiement());
        return paiement;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public BigDecimal calculerTotalPaiementsValides(Long factureId) throws Exception {
        return paiements.values().stream()
                .filter(p -> p.getFacture().getId().equals(factureId))
                .filter(Paiement::estActif)
                .map(Paiement::getMontant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public boolean factureEstPayee(Long factureId) throws Exception {
        Facture facture = facturationService.getFactureById(factureId);
        BigDecimal totalPaiements = calculerTotalPaiementsValides(factureId);
        return totalPaiements.compareTo(facture.getMontantTTC()) >= 0;
    }

    // Méthodes utilitaires privées

    private String genererNumeroPaiement() {
        String date = LocalDateTime.now().format(DATE_FORMATTER);
        long sequence = idGenerator.get();
        return String.format("PAY-%s-%04d", date, sequence);
    }

    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    private void recalculerMontantPayeFacture(Long factureId) throws Exception {
        BigDecimal totalPaiements = calculerTotalPaiementsValides(factureId);
        facturationService.mettreAJourMontantPaye(factureId, totalPaiements);
        logger.debug("Montant payé recalculé pour facture {}: {} MAD", factureId, totalPaiements);
    }

    /**
     * Crée un plan de paiement échelonné pour une facture
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public List<Paiement> creerPlanPaiementEchelonne(Long factureId, int nombreEcheances, TypePaiement typePaiement) throws Exception {
        logger.info("Création plan de paiement échelonné pour facture {} en {} échéances", factureId, nombreEcheances);

        Facture facture = facturationService.getFactureById(factureId);

        if (facture.getStatut() != StatutFacture.EN_ATTENTE) {
            throw new Exception("Un plan de paiement ne peut être créé que pour une facture en attente");
        }

        BigDecimal montantParEcheance = facture.getMontantTTC()
                .divide(BigDecimal.valueOf(nombreEcheances), 2, RoundingMode.HALF_UP);

        List<Paiement> echeances = new ArrayList<>();

        for (int i = 0; i < nombreEcheances; i++) {
            // Ajuster le montant de la dernière échéance pour éviter les erreurs d'arrondi
            BigDecimal montant = (i == nombreEcheances - 1) ?
                facture.getMontantTTC().subtract(montantParEcheance.multiply(BigDecimal.valueOf(i))) :
                montantParEcheance;

            Paiement echeance = Paiement.builder()
                    .id(idGenerator.getAndIncrement())
                    .numeroPaiement(genererNumeroPaiement() + "-E" + (i + 1))
                    .facture(facture)
                    .montant(montant)
                    .typePaiement(typePaiement)
                    .reference("Échéance " + (i + 1) + "/" + nombreEcheances)
                    .datePaiement(LocalDateTime.now().plusDays(30L * (i + 1))) // Mensuel
                    .valide(false) // En attente de validation
                    .annule(false)
                    .dateCreation(LocalDateTime.now())
                    .creeParUtilisateur("SYSTEM")
                    .notes("Plan de paiement échelonné - Échéance " + (i + 1))
                    .build();

            paiements.put(echeance.getId(), echeance);
            echeances.add(echeance);
        }

        logger.info("Plan de paiement créé: {} échéances de {} MAD", nombreEcheances, montantParEcheance);
        return echeances;
    }

    /**
     * Valide une échéance du plan de paiement
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Paiement validerEcheancePaiement(Long paiementId, String referenceTransaction) throws Exception {
        logger.info("Validation échéance paiement: {}", paiementId);

        Paiement paiement = getPaiementById(paiementId);

        if (paiement.isValide()) {
            throw new Exception("Cette échéance est déjà validée");
        }

        paiement.setValide(true);
        paiement.setReference(referenceTransaction);
        paiement.setDatePaiement(LocalDateTime.now());
        paiement.setNotes(paiement.getNotes() + " - Validé le " + LocalDateTime.now().format(DATE_FORMATTER));

        paiements.put(paiementId, paiement);

        // Recalculer le montant payé de la facture
        recalculerMontantPayeFacture(paiement.getFacture().getId());

        logger.info("Échéance {} validée avec succès", paiement.getNumeroPaiement());
        return paiement;
    }

    /**
     * Calcule le pourcentage de paiement d'une facture
     */
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public BigDecimal calculerPourcentagePaiement(Long factureId) throws Exception {
        Facture facture = facturationService.getFactureById(factureId);
        BigDecimal totalPaiements = calculerTotalPaiementsValides(factureId);

        if (facture.getMontantTTC().compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return totalPaiements.divide(facture.getMontantTTC(), 4, RoundingMode.HALF_UP)
                            .multiply(BigDecimal.valueOf(100));
    }

    /**
     * Vérifie si un plan de paiement peut être respecté
     */
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public boolean verifierPlanPaiementRealisable(Long factureId, BigDecimal capacitePaiementClient) throws Exception {
        List<Paiement> planPaiements = paiements.values().stream()
                .filter(p -> p.getFacture().getId().equals(factureId))
                .filter(p -> !p.isValide())
                .collect(Collectors.toList());

        if (planPaiements.isEmpty()) {
            return true; // Pas de plan ou déjà payé
        }

        BigDecimal montantMaxEcheance = planPaiements.stream()
                .map(Paiement::getMontant)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        boolean realisable = capacitePaiementClient.compareTo(montantMaxEcheance) >= 0;

        logger.debug("Plan de paiement {} réalisable pour facture {} (capacité: {} MAD, max échéance: {} MAD)",
                    realisable ? "EST" : "N'EST PAS", factureId, capacitePaiementClient, montantMaxEcheance);

        return realisable;
    }
}

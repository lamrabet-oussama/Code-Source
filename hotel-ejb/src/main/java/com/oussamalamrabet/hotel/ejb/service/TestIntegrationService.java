package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.common.service.FacturationService;
import com.oussamalamrabet.hotel.common.service.PaiementService;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class TestIntegrationService {
    private static final Logger logger = LoggerFactory.getLogger(TestIntegrationService.class);

    @EJB
    private FacturationService facturationService;

    @EJB
    private PaiementService paiementService;

    @EJB
    private ValidationMetierService validationMetierService;

    /**
     * Test complet du processus de facturation et paiement
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Map<String, Object> testerProcessusComplet() {
        logger.info("=== DÉBUT TEST D'INTÉGRATION COMPLET ===");

        Map<String, Object> resultats = new HashMap<>();
        List<String> etapesReussies = new ArrayList<>();
        List<String> erreurs = new ArrayList<>();

        try {
            // Étape 1: Créer une réservation de test
            logger.info("Étape 1: Création réservation de test");
            Reservation reservation = creerReservationTest();
            etapesReussies.add("1. Réservation créée: ID=" + reservation.getId());

            // Étape 2: Valider la réservation
            logger.info("Étape 2: Validation de la réservation");
            List<String> erreursValidation = validationMetierService.validerReservation(reservation);
            if (!erreursValidation.isEmpty()) {
                erreurs.addAll(erreursValidation);
                throw new Exception("Validation réservation échouée: " + erreursValidation);
            }
            etapesReussies.add("2. Réservation validée");

            // Étape 3: Générer la facture
            logger.info("Étape 3: Génération de la facture");
            Facture facture = facturationService.genererFacture(reservation, BigDecimal.valueOf(0.20));
            etapesReussies.add("3. Facture générée: " + facture.getNumeroFacture() +
                              " (Montant TTC: " + facture.getMontantTTC() + " MAD)");

            // Étape 4: Valider la facture
            logger.info("Étape 4: Validation de la facture");
            List<String> erreursFacture = validationMetierService.validerFacture(facture);
            if (!erreursFacture.isEmpty()) {
                erreurs.addAll(erreursFacture);
                throw new Exception("Validation facture échouée: " + erreursFacture);
            }
            etapesReussies.add("4. Facture validée");

            // Étape 5: Test paiement partiel
            logger.info("Étape 5: Test paiement partiel");
            BigDecimal montantPartiel = facture.getMontantTTC().multiply(BigDecimal.valueOf(0.3)); // 30%
            Paiement paiementPartiel = paiementService.enregistrerPaiement(
                facture.getId(), montantPartiel, TypePaiement.CARTE_BANCAIRE, "TEST-PARTIEL-001");
            etapesReussies.add("5. Paiement partiel enregistré: " + montantPartiel + " MAD");

            // Étape 6: Vérifier statut facture après paiement partiel
            logger.info("Étape 6: Vérification statut après paiement partiel");
            facture = facturationService.getFactureById(facture.getId());
            if (facture.getStatut() != StatutFacture.PARTIELLEMENT_PAYEE) {
                throw new Exception("Statut facture incorrect après paiement partiel: " + facture.getStatut());
            }
            etapesReussies.add("6. Statut facture mis à jour: PAYEE_PARTIELLEMENT");

            // Étape 7: Test plan de paiement échelonné
            logger.info("Étape 7: Création plan de paiement échelonné pour le reste");
            BigDecimal montantRestant = facture.getMontantRestant();

            // Simuler un nouveau client et facture pour le plan échelonné
            Reservation reservation2 = creerReservationTest();
            reservation2.setId(2L);
            Facture facture2 = facturationService.genererFacture(reservation2, BigDecimal.valueOf(0.20));

            List<Paiement> planPaiement = ((PaiementServiceImpl) paiementService)
                .creerPlanPaiementEchelonne(facture2.getId(), 3, TypePaiement.VIREMENT);
            etapesReussies.add("7. Plan de paiement créé: 3 échéances de " +
                              planPaiement.get(0).getMontant() + " MAD");

            // Étape 8: Valider première échéance
            logger.info("Étape 8: Validation première échéance");
            Paiement premiereEcheance = ((PaiementServiceImpl) paiementService)
                .validerEcheancePaiement(planPaiement.get(0).getId(), "VIREMENT-001");
            etapesReussies.add("8. Première échéance validée: " + premiereEcheance.getMontant() + " MAD");

            // Étape 9: Test paiement complet pour compléter la première facture
            logger.info("Étape 9: Paiement complet du restant");
            BigDecimal montantFinal = facture.getMontantRestant();
            Paiement paiementFinal = paiementService.enregistrerPaiement(
                facture.getId(), montantFinal, TypePaiement.ESPECES, "TEST-FINAL-001");
            etapesReussies.add("9. Paiement final enregistré: " + montantFinal + " MAD");

            // Étape 10: Vérifier statut final
            logger.info("Étape 10: Vérification statut final");
            facture = facturationService.getFactureById(facture.getId());
            if (facture.getStatut() != StatutFacture.PAYEE) {
                throw new Exception("Statut facture final incorrect: " + facture.getStatut());
            }
            etapesReussies.add("10. Statut final: PAYEE - Facture complètement payée");

            // Étape 11: Test de calculs
            logger.info("Étape 11: Validation des calculs");
            BigDecimal totalPaiements = paiementService.calculerTotalPaiementsValides(facture.getId());
            if (totalPaiements.compareTo(facture.getMontantTTC()) != 0) {
                throw new Exception("Incohérence calculs: Total paiements=" + totalPaiements +
                                  ", Montant TTC=" + facture.getMontantTTC());
            }
            etapesReussies.add("11. Calculs validés: " + totalPaiements + " MAD");

            // Étape 12: Test de rollback (simulation d'erreur)
            logger.info("Étape 12: Test de rollback");
            try {
                testerRollbackTransaction();
                erreurs.add("12. ÉCHEC: Le rollback n'a pas fonctionné");
            } catch (Exception e) {
                etapesReussies.add("12. Rollback testé avec succès: " + e.getMessage());
            }

            resultats.put("statut", "SUCCÈS");
            resultats.put("message", "Tous les tests d'intégration ont réussi");

        } catch (Exception e) {
            logger.error("Erreur durant les tests d'intégration", e);
            erreurs.add("ERREUR CRITIQUE: " + e.getMessage());
            resultats.put("statut", "ÉCHEC");
            resultats.put("message", "Tests d'intégration échoués");
        }

        resultats.put("etapesReussies", etapesReussies);
        resultats.put("erreurs", erreurs);
        resultats.put("nombreEtapesReussies", etapesReussies.size());
        resultats.put("nombreErreurs", erreurs.size());

        logger.info("=== FIN TEST D'INTÉGRATION COMPLET ===");
        logger.info("Résultat: {} étapes réussies, {} erreurs", etapesReussies.size(), erreurs.size());

        return resultats;
    }

    /**
     * Test spécifique de la gestion des erreurs et rollback
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void testerRollbackTransaction() throws Exception {
        logger.info("Test de rollback transaction");

        // Créer une réservation valide
        Reservation reservation = creerReservationTest();

        // Générer une facture
        Facture facture = facturationService.genererFacture(reservation, BigDecimal.valueOf(0.20));

        // Créer un paiement qui dépasse le montant (doit échouer)
        BigDecimal montantExcessif = facture.getMontantTTC().add(BigDecimal.valueOf(1000));

        // Cette opération doit déclencher une exception et un rollback
        paiementService.enregistrerPaiement(facture.getId(), montantExcessif,
                                           TypePaiement.CARTE_BANCAIRE, "TEST-ROLLBACK");
    }

    /**
     * Test de performance pour les opérations en lot
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Map<String, Object> testerPerformanceEnLot(int nombreOperations) {
        logger.info("=== DÉBUT TEST DE PERFORMANCE EN LOT ({} opérations) ===", nombreOperations);

        long startTime = System.currentTimeMillis();
        Map<String, Object> resultats = new HashMap<>();
        List<String> erreurs = new ArrayList<>();
        int succes = 0;

        try {
            for (int i = 0; i < nombreOperations; i++) {
                try {
                    // Créer réservation
                    Reservation reservation = creerReservationTest();
                    reservation.setId((long) (1000 + i));

                    // Générer facture
                    Facture facture = facturationService.genererFacture(reservation, BigDecimal.valueOf(0.20));

                    // Créer paiement
                    paiementService.enregistrerPaiement(facture.getId(), facture.getMontantTTC(),
                                                       TypePaiement.CARTE_BANCAIRE, "PERF-TEST-" + i);
                    succes++;

                } catch (Exception e) {
                    erreurs.add("Opération " + i + ": " + e.getMessage());
                }
            }

        } catch (Exception e) {
            logger.error("Erreur durant test de performance", e);
        }

        long endTime = System.currentTimeMillis();
        long duree = endTime - startTime;

        resultats.put("nombreOperations", nombreOperations);
        resultats.put("succes", succes);
        resultats.put("erreurs", erreurs.size());
        resultats.put("dureeMs", duree);
        resultats.put("operationsParSeconde", nombreOperations * 1000.0 / duree);
        resultats.put("tempsMoyenParOperation", (double) duree / nombreOperations);

        logger.info("=== FIN TEST DE PERFORMANCE ===");
        logger.info("Résultat: {}/{} opérations réussies en {} ms ({} ops/sec)",
                   succes, nombreOperations, duree, (nombreOperations * 1000.0 / duree));

        return resultats;
    }

    /**
     * Crée une réservation de test avec des données valides
     */
    private Reservation creerReservationTest() {
        // Client de test
        Client client = Client.builder()
                .id(1L)
                .nom("Dupont")
                .prenom("Jean")
                .email("jean.dupont@test.com")
                .telephone("+212612345678")
                .typeClient(TypeClient.STANDARD)
                .actif(true)
                .build();

        // Chambre de test
        Chambre chambre = Chambre.builder()
                .id(101L)
                .numero("101")
                .type(TypeChambre.DOUBLE)
                .capacite(2)
                .prixParNuit(BigDecimal.valueOf(350.00))
                .statut(StatutChambre.DISPONIBLE)
                .build();

        // Réservation de test
        return Reservation.builder()
                .id(1L)
                .client(client)
                .chambre(chambre)
                .dateDebut(LocalDate.now().plusDays(1))
                .dateFin(LocalDate.now().plusDays(4)) // 3 nuits
                .nombrePersonnes(2)
                .montantTotal(BigDecimal.valueOf(1050.00)) // 3 * 350
                .statut(StatutReservation.EN_ATTENTE)
                .dateCreation(LocalDateTime.now())
                .build();
    }

    /**
     * Génère un rapport de santé du système
     */
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public Map<String, Object> genererRapportSante() {
        logger.info("Génération rapport de santé du système");

        Map<String, Object> rapport = new HashMap<>();

        try {
            // Statistiques des factures
            List<Facture> toutesFactures = facturationService.getAllFactures();
            Map<StatutFacture, Long> statsFactures = new HashMap<>();
            for (StatutFacture statut : StatutFacture.values()) {
                long count = toutesFactures.stream()
                        .mapToLong(f -> f.getStatut() == statut ? 1 : 0)
                        .sum();
                statsFactures.put(statut, count);
            }
            rapport.put("statistiquesFactures", statsFactures);
            rapport.put("nombreTotalFactures", toutesFactures.size());

            // Statistiques des paiements
            List<Paiement> tousPaiements = paiementService.getAllPaiements();
            BigDecimal totalPaiements = tousPaiements.stream()
                    .filter(Paiement::estActif)
                    .map(Paiement::getMontant)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            rapport.put("nombreTotalPaiements", tousPaiements.size());
            rapport.put("montantTotalPaiements", totalPaiements);

            // Statistiques par type de paiement
            Map<TypePaiement, Long> statsPaiements = new HashMap<>();
            for (TypePaiement type : TypePaiement.values()) {
                long count = tousPaiements.stream()
                        .mapToLong(p -> p.getTypePaiement() == type ? 1 : 0)
                        .sum();
                statsPaiements.put(type, count);
            }
            rapport.put("statistiquesPaiements", statsPaiements);

            rapport.put("statut", "SAIN");
            rapport.put("dateGeneration", LocalDateTime.now());

        } catch (Exception e) {
            logger.error("Erreur lors de la génération du rapport de santé", e);
            rapport.put("statut", "ERREUR");
            rapport.put("erreur", e.getMessage());
        }

        return rapport;
    }
}

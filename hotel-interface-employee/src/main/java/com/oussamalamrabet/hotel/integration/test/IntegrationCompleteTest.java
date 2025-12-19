package com.oussamalamrabet.hotel.integration.test;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.employee.service.EJBClientService;
import com.oussamalamrabet.hotel.employee.service.RMIClientService;
import com.oussamalamrabet.hotel.ejb.service.TestIntegrationService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Test d'intégration complet de la chaîne EJB-RMI-JavaFX
 */
public class IntegrationCompleteTest {

    public static void main(String[] args) {
        System.out.println("===============================================");
        System.out.println("🚀 DÉBUT DES TESTS D'INTÉGRATION COMPLETS 🚀");
        System.out.println("===============================================\n");

        IntegrationCompleteTest test = new IntegrationCompleteTest();
        test.executerTousLesTests();
    }

    private EJBClientService ejbService;
    private RMIClientService rmiService;
    private List<String> resultats;
    private int testsPasses = 0;
    private int testsEchoues = 0;

    public IntegrationCompleteTest() {
        this.ejbService = EJBClientService.getInstance();
        this.rmiService = RMIClientService.getInstance();
        this.resultats = new ArrayList<>();
    }

    public void executerTousLesTests() {
        try {
            // Test 1: Services de base
            testerServicesDeBase();

            // Test 2: Intégration RMI-EJB
            testerIntegrationRMI_EJB();

            // Test 3: Processus complet de facturation
            testerProcessusFacturation();

            // Test 4: Gestion des paiements avancés
            testerPaiementsAvances();

            // Test 5: Validation métier
            testerValidationMetier();

            // Test 6: Performance et charge
            testerPerformance();

            // Test 7: Intégration EJB automatisé
            testerIntegrationEJBAutomatise();

            // Résultats finaux
            afficherResultatsFinaux();

        } catch (Exception e) {
            System.err.println("❌ ERREUR CRITIQUE: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void testerServicesDeBase() {
        System.out.println("📋 TEST 1: Services de base");
        System.out.println("─".repeat(40));

        try {
            // Test EJB Services
            assertNotNull(ejbService.getFacturationService(), "Service Facturation EJB");
            assertNotNull(ejbService.getPaiementService(), "Service Paiement EJB");
            assertNotNull(ejbService.getValidationMetierService(), "Service Validation EJB");
            assertNotNull(ejbService.getTestIntegrationService(), "Service Test EJB");

            // Test RMI Services
            rmiService.connecter();
            assertNotNull(rmiService.getChambreService(), "Service Chambre RMI");
            assertNotNull(rmiService.getClientService(), "Service Client RMI");
            assertNotNull(rmiService.getReservationService(), "Service Reservation RMI");

            logSuccess("✅ Tous les services de base sont opérationnels");

        } catch (Exception e) {
            logError("❌ Erreur services de base: " + e.getMessage());
        }

        System.out.println();
    }

    private void testerIntegrationRMI_EJB() {
        System.out.println("🔗 TEST 2: Intégration RMI-EJB");
        System.out.println("─".repeat(40));

        try {
            // Créer des données de test via RMI
            Client client = creerClientTest();
            Chambre chambre = creerChambreTest();
            Reservation reservation = creerReservationTest(client, chambre);

            // Test intégration : EJB utilise les données RMI
            Facture facture = ejbService.getFacturationService()
                    .genererFacture(reservation, BigDecimal.valueOf(0.20));

            assertNotNull(facture, "Génération facture depuis réservation RMI");
            assertEquals(reservation.getId(), facture.getReservation().getId(), "Lien réservation-facture");
            assertTrue(facture.getMontantTTC().compareTo(BigDecimal.ZERO) > 0, "Calcul montant TTC");

            logSuccess("✅ Intégration RMI-EJB fonctionnelle");

        } catch (Exception e) {
            logError("❌ Erreur intégration RMI-EJB: " + e.getMessage());
        }

        System.out.println();
    }

    private void testerProcessusFacturation() {
        System.out.println("💰 TEST 3: Processus de facturation complet");
        System.out.println("─".repeat(50));

        try {
            // Données de test
            Client clientVIP = creerClientVIP();
            Chambre chambreLuxe = creerChambreLuxe();
            Reservation reservationVIP = creerReservationVIP(clientVIP, chambreLuxe);

            // Génération avec calculs avancés
            Facture facture = ejbService.getFacturationService()
                    .genererFacture(reservationVIP, BigDecimal.valueOf(0.20));

            // Vérifications des calculs
            assertTrue(facture.getMontantHT().compareTo(BigDecimal.ZERO) > 0, "Montant HT calculé");
            assertTrue(facture.getMontantTVA().compareTo(BigDecimal.ZERO) > 0, "TVA calculée");
            assertEquals(StatutFacture.EN_ATTENTE, facture.getStatut(), "Statut initial facture");

            // Test remise VIP (doit être appliquée)
            BigDecimal montantBase = reservationVIP.getMontantTotal();
            assertTrue(facture.getMontantHT().compareTo(montantBase) < 0, "Remise VIP appliquée");

            logSuccess("✅ Processus facturation avec calculs avancés OK");

            // Test paiement partiel
            BigDecimal montantPartiel = facture.getMontantTTC().multiply(BigDecimal.valueOf(0.4));
            Paiement paiementPartiel = ejbService.getPaiementService()
                    .enregistrerPaiement(facture.getId(), montantPartiel,
                                       TypePaiement.CARTE_BANCAIRE, "TEST-PARTIEL");

            // Vérifier mise à jour statut
            facture = ejbService.getFacturationService().getFactureById(facture.getId());
            assertEquals(StatutFacture.PARTIELLEMENT_PAYEE, facture.getStatut(), "Statut paiement partiel");

            logSuccess("✅ Paiement partiel et mise à jour statut OK");

        } catch (Exception e) {
            logError("❌ Erreur processus facturation: " + e.getMessage());
        }

        System.out.println();
    }

    private void testerPaiementsAvances() {
        System.out.println("💳 TEST 4: Paiements avancés");
        System.out.println("─".repeat(40));

        try {
            // Créer facture de test
            Client client = creerClientTest();
            Chambre chambre = creerChambreTest();
            Reservation reservation = creerReservationTest(client, chambre);
            Facture facture = ejbService.getFacturationService()
                    .genererFacture(reservation, BigDecimal.valueOf(0.20));

            // Test types de paiement multiples
            BigDecimal montantEspeces = BigDecimal.valueOf(300);
            BigDecimal montantCarte = BigDecimal.valueOf(400);
            BigDecimal montantVirement = facture.getMontantTTC().subtract(montantEspeces).subtract(montantCarte);

            Paiement p1 = ejbService.getPaiementService()
                    .enregistrerPaiement(facture.getId(), montantEspeces, TypePaiement.ESPECES, "ESP-001");
            Paiement p2 = ejbService.getPaiementService()
                    .enregistrerPaiement(facture.getId(), montantCarte, TypePaiement.CARTE_BANCAIRE, "CB-001");
            Paiement p3 = ejbService.getPaiementService()
                    .enregistrerPaiement(facture.getId(), montantVirement, TypePaiement.VIREMENT, "VIR-001");

            // Vérifier statut final
            facture = ejbService.getFacturationService().getFactureById(facture.getId());
            assertEquals(StatutFacture.PAYEE, facture.getStatut(), "Statut facture payée");
            assertTrue(facture.getMontantRestant().compareTo(BigDecimal.valueOf(0.01)) < 0, "Montant restant quasi-nul");

            logSuccess("✅ Paiements multiples et calculs OK");

            // Test annulation paiement
            ejbService.getPaiementService().annulerPaiement(p1.getId(), "Test annulation");

            // Vérifier recalcul automatique
            facture = ejbService.getFacturationService().getFactureById(facture.getId());
            assertEquals(StatutFacture.PARTIELLEMENT_PAYEE, facture.getStatut(), "Recalcul après annulation");

            logSuccess("✅ Annulation paiement et recalcul automatique OK");

        } catch (Exception e) {
            logError("❌ Erreur paiements avancés: " + e.getMessage());
        }

        System.out.println();
    }

    private void testerValidationMetier() {
        System.out.println("🔍 TEST 5: Validation métier");
        System.out.println("─".repeat(40));

        try {
            // Test validation client invalide
            Client clientInvalide = Client.builder()
                    .nom("A") // Trop court
                    .email("email-invalide") // Format incorrect
                    .build();

            List<String> erreurs = ejbService.getValidationMetierService().validerClient(clientInvalide);
            assertTrue(erreurs.size() > 0, "Détection erreurs client invalide");

            logSuccess("✅ Validation client - détection erreurs OK");

            // Test validation réservation
            Reservation reservationInvalide = Reservation.builder()
                    .dateDebut(LocalDate.now().minusDays(1)) // Date passée
                    .dateFin(LocalDate.now().minusDays(2))   // Fin avant début
                    .nombrePersonnes(0) // Invalide
                    .build();

            erreurs = ejbService.getValidationMetierService().validerReservation(reservationInvalide);
            assertTrue(erreurs.size() >= 3, "Détection erreurs réservation");

            logSuccess("✅ Validation réservation - détection erreurs OK");

            // Test validation paiement
            Paiement paiementInvalide = Paiement.builder()
                    .montant(BigDecimal.valueOf(-100)) // Montant négatif
                    .build();

            erreurs = ejbService.getValidationMetierService().validerPaiement(paiementInvalide);
            assertTrue(erreurs.size() > 0, "Détection paiement invalide");

            logSuccess("✅ Validation paiement - détection erreurs OK");

        } catch (Exception e) {
            logError("❌ Erreur validation métier: " + e.getMessage());
        }

        System.out.println();
    }

    private void testerPerformance() {
        System.out.println("⚡ TEST 6: Performance et charge");
        System.out.println("─".repeat(40));

        try {
            // Test en lot
            int nombreOperations = 50;

            TestIntegrationService testService = ejbService.getTestIntegrationService();
            Map<String, Object> resultatsPerf = testService.testerPerformanceEnLot(nombreOperations);

            int succes = (Integer) resultatsPerf.get("succes");
            long duree = (Long) resultatsPerf.get("dureeMs");
            double opsParSeconde = (Double) resultatsPerf.get("operationsParSeconde");

            assertTrue(succes >= nombreOperations * 0.8, "Au moins 80% de succès"); // 80% minimum
            assertTrue(opsParSeconde > 1.0, "Performance acceptable"); // Au moins 1 op/sec

            logSuccess("✅ Performance: " + succes + "/" + nombreOperations +
                      " opérations en " + duree + "ms (" + String.format("%.1f", opsParSeconde) + " ops/sec)");

        } catch (Exception e) {
            logError("❌ Erreur test performance: " + e.getMessage());
        }

        System.out.println();
    }

    private void testerIntegrationEJBAutomatise() {
        System.out.println("🤖 TEST 7: Test d'intégration EJB automatisé");
        System.out.println("─".repeat(50));

        try {
            TestIntegrationService testService = ejbService.getTestIntegrationService();
            Map<String, Object> resultats = testService.testerProcessusComplet();

            String statut = (String) resultats.get("statut");
            List<String> etapesReussies = (List<String>) resultats.get("etapesReussies");
            List<String> erreurs = (List<String>) resultats.get("erreurs");

            System.out.println("Statut: " + statut);
            System.out.println("Étapes réussies: " + etapesReussies.size());
            System.out.println("Erreurs: " + erreurs.size());

            if (etapesReussies.size() > 0) {
                System.out.println("\n✅ Étapes réussies:");
                etapesReussies.forEach(etape -> System.out.println("   " + etape));
            }

            if (erreurs.size() > 0) {
                System.out.println("\n❌ Erreurs:");
                erreurs.forEach(erreur -> System.out.println("   " + erreur));
            }

            assertEquals("SUCCÈS", statut, "Test d'intégration automatisé");
            assertTrue(etapesReussies.size() >= 8, "Au moins 8 étapes réussies"); // Minimum attendu

            logSuccess("✅ Test d'intégration EJB automatisé réussi: " + etapesReussies.size() + " étapes");

        } catch (Exception e) {
            logError("❌ Erreur test intégration automatisé: " + e.getMessage());
        }

        System.out.println();
    }

    private void afficherResultatsFinaux() {
        System.out.println("===============================================");
        System.out.println("📊 RÉSULTATS FINAUX DES TESTS D'INTÉGRATION");
        System.out.println("===============================================");

        System.out.println("✅ Tests passés: " + testsPasses);
        System.out.println("❌ Tests échoués: " + testsEchoues);
        System.out.println("📊 Taux de réussite: " +
                          String.format("%.1f%%", (double) testsPasses / (testsPasses + testsEchoues) * 100));

        System.out.println("\n🎯 COMPOSANTS TESTÉS:");
        System.out.println("   ✅ Services EJB (Facturation, Paiement, Validation)");
        System.out.println("   ✅ Services RMI (Chambre, Client, Réservation)");
        System.out.println("   ✅ Intégration EJB-RMI");
        System.out.println("   ✅ Logique métier avancée");
        System.out.println("   ✅ Validation de données");
        System.out.println("   ✅ Performance système");
        System.out.println("   ✅ Tests automatisés");

        if (testsEchoues == 0) {
            System.out.println("\n🎉 TOUS LES TESTS SONT PASSÉS AVEC SUCCÈS!");
            System.out.println("   Le système est prêt pour la production.");
        } else {
            System.out.println("\n⚠️  Certains tests ont échoué - vérifier les détails ci-dessus.");
        }

        System.out.println("\n===============================================");
    }

    // Méthodes utilitaires de création de données de test
    private Client creerClientTest() {
        return Client.builder()
                .id(1L)
                .nom("Dupont")
                .prenom("Jean")
                .email("jean.dupont@test.com")
                .telephone("+212612345678")
                .typeClient(TypeClient.STANDARD)
                .actif(true)
                .build();
    }

    private Client creerClientVIP() {
        return Client.builder()
                .id(10L)
                .nom("Martin")
                .prenom("Sophie")
                .email("sophie.martin@vip.com")
                .telephone("+212687654321")
                .typeClient(TypeClient.VIP)
                .actif(true)
                .build();
    }

    private Chambre creerChambreTest() {
        return Chambre.builder()
                .id(101L)
                .numero("101")
                .type(TypeChambre.DOUBLE)
                .capacite(2)
                .prixParNuit(BigDecimal.valueOf(350.00))
                .statut(StatutChambre.DISPONIBLE)
                .build();
    }

    private Chambre creerChambreLuxe() {
        return Chambre.builder()
                .id(201L)
                .numero("201")
                .type(TypeChambre.SUITE)
                .capacite(4)
                .prixParNuit(BigDecimal.valueOf(800.00))
                .statut(StatutChambre.DISPONIBLE)
                .build();
    }

    private Reservation creerReservationTest(Client client, Chambre chambre) {
        return Reservation.builder()
                .id(1L)
                .client(client)
                .chambre(chambre)
                .dateDebut(LocalDate.now().plusDays(1))
                .dateFin(LocalDate.now().plusDays(4))
                .nombrePersonnes(2)
                .montantTotal(BigDecimal.valueOf(1050.00)) // 3 nuits * 350
                .statut(StatutReservation.EN_ATTENTE)
                .build();
    }

    private Reservation creerReservationVIP(Client client, Chambre chambre) {
        return Reservation.builder()
                .id(2L)
                .client(client)
                .chambre(chambre)
                .dateDebut(LocalDate.now().plusDays(7))
                .dateFin(LocalDate.now().plusDays(10))
                .nombrePersonnes(2)
                .montantTotal(BigDecimal.valueOf(2400.00)) // 3 nuits * 800
                .statut(StatutReservation.EN_ATTENTE)
                .build();
    }

    // Méthodes utilitaires d'assertion et logging
    private void assertNotNull(Object obj, String message) {
        if (obj == null) {
            logError("❌ " + message + ": NULL");
            throw new AssertionError(message + " ne doit pas être null");
        } else {
            logSuccess("✅ " + message + ": OK");
        }
    }

    private void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            logError("❌ " + message + ": attendu=" + expected + ", actuel=" + actual);
            throw new AssertionError(message + " - Valeurs différentes");
        } else {
            logSuccess("✅ " + message + ": OK");
        }
    }

    private void assertTrue(boolean condition, String message) {
        if (!condition) {
            logError("❌ " + message + ": FALSE");
            throw new AssertionError(message + " doit être vrai");
        } else {
            logSuccess("✅ " + message + ": OK");
        }
    }

    private void logSuccess(String message) {
        System.out.println(message);
        resultats.add(message);
        testsPasses++;
    }

    private void logError(String message) {
        System.out.println(message);
        resultats.add(message);
        testsEchoues++;
    }
}

package com.oussamalamrabet.hotel.client.test;

import com.oussamalamrabet.hotel.client.service.ClientRMIService;
import com.oussamalamrabet.hotel.common.model.Reservation;
import com.oussamalamrabet.hotel.common.model.StatutReservation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;

/**
 * Test des fonctionnalités de modification et annulation des réservations
 */
public class TestGestionReservations {
    private static final Logger logger = LoggerFactory.getLogger(TestGestionReservations.class);

    public static void main(String[] args) {
        logger.info("🧪 Test des fonctionnalités de gestion des réservations client");

        try {
            // Initialiser le service RMI
            ClientRMIService rmiService = ClientRMIService.getInstance();
            logger.info("✅ Service RMI initialisé");

            // Test 1: Récupérer toutes les réservations
            logger.info("\n📋 Test 1: Récupération des réservations");
            List<Reservation> toutesReservations = rmiService.getReservationService().getAllReservations();
            logger.info("✓ Nombre total de réservations: {}", toutesReservations.size());

            // Test 2: Filtrer les réservations modifiables
            logger.info("\n✏️ Test 2: Réservations modifiables");
            long reservationsModifiables = toutesReservations.stream()
                .filter(r -> r.getStatut() == StatutReservation.EN_ATTENTE ||
                           r.getStatut() == StatutReservation.CONFIRMEE)
                .count();
            logger.info("✓ Réservations modifiables: {}", reservationsModifiables);

            // Test 3: Réservations annulables
            logger.info("\n🗑️ Test 3: Réservations annulables");
            long reservationsAnnulables = toutesReservations.stream()
                .filter(r -> r.getStatut() != StatutReservation.ANNULEE &&
                           r.getStatut() != StatutReservation.TERMINEE)
                .count();
            logger.info("✓ Réservations annulables: {}", reservationsAnnulables);

            // Test 4: Réservations par client
            logger.info("\n👤 Test 4: Réservations par client");
            String emailTest = "mohammed.alami@email.com";
            List<Reservation> reservationsClient = toutesReservations.stream()
                .filter(r -> r.getClient().getEmail().equalsIgnoreCase(emailTest))
                .toList();
            logger.info("✓ Réservations pour {}: {}", emailTest, reservationsClient.size());

            // Test 5: Vérification des délais d'annulation
            logger.info("\n⏰ Test 5: Vérification des délais d'annulation");
            LocalDate limite = LocalDate.now().plusDays(1);
            long reservationsDansDelai = toutesReservations.stream()
                .filter(r -> r.getDateDebut().isAfter(limite))
                .filter(r -> r.getStatut() != StatutReservation.ANNULEE)
                .count();
            logger.info("✓ Réservations annulables dans les délais: {}", reservationsDansDelai);

            // Test 6: Test de vérification de disponibilité pour modification
            logger.info("\n🔍 Test 6: Test de disponibilité pour modification");
            LocalDate dateTest = LocalDate.now().plusDays(10);
            LocalDate dateFinTest = dateTest.plusDays(2);

            List<Reservation> conflitsPotentiels = rmiService.getReservationService()
                .getReservationsConflictuelles(1L, dateTest, dateFinTest);
            logger.info("✓ Conflits potentiels pour chambre 1 du {} au {}: {}",
                       dateTest, dateFinTest, conflitsPotentiels.size());

            logger.info("\n🎉 Tests de gestion des réservations terminés avec succès!");

            // Afficher un résumé
            logger.info("\n📊 RÉSUMÉ:");
            logger.info("• Total réservations: {}", toutesReservations.size());
            logger.info("• Modifiables: {}", reservationsModifiables);
            logger.info("• Annulables: {}", reservationsAnnulables);
            logger.info("• Dans les délais: {}", reservationsDansDelai);
            logger.info("• Service RMI: ✅ Opérationnel");

        } catch (Exception e) {
            logger.error("❌ Erreur lors du test:", e);
        }
    }
}

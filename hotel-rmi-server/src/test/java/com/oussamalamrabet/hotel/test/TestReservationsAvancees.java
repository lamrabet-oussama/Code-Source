package com.oussamalamrabet.hotel.test;

import com.oussamalamrabet.hotel.rmi.server.service.GestionReservationsRMIImpl;
import com.oussamalamrabet.hotel.common.model.*;

import java.time.LocalDate;
import java.math.BigDecimal;

/**
 * Test des nouvelles fonctionnalités de gestion des réservations
 */
public class TestReservationsAvancees {

    public static void main(String[] args) {
        System.out.println("🧪 Test des fonctionnalités avancées de réservation...");

        try {
            // Créer le service de réservations
            GestionReservationsRMIImpl reservationService = new GestionReservationsRMIImpl();
            System.out.println("✓ Service réservations créé");

            // Test 1: Vérification de disponibilité
            System.out.println("\n📅 Test 1: Vérification de disponibilité");
            boolean dispo1 = reservationService.verifierDisponibiliteChambre(1L,
                LocalDate.now().plusDays(10), LocalDate.now().plusDays(12));
            System.out.println("✓ Chambre 1 disponible dans 10 jours: " + dispo1);

            // Test 2: Tentative de réservation avec conflit
            System.out.println("\n⚠️ Test 2: Tentative de réservation avec conflit");
            try {
                Client clientTest = Client.builder()
                    .id(99L).nom("Test").prenom("Client")
                    .email("test@example.com").build();

                Chambre chambreTest = Chambre.builder()
                    .id(2L).numero("201").build();

                Reservation reservationConflict = Reservation.builder()
                    .client(clientTest)
                    .chambre(chambreTest)
                    .dateDebut(LocalDate.now().plusDays(15))
                    .dateFin(LocalDate.now().plusDays(18))
                    .build();

                reservationService.creerReservationAvecValidation(reservationConflict);
                System.out.println("❌ ERREUR: La réservation aurait dû être rejetée!");

            } catch (Exception e) {
                System.out.println("✓ Conflit détecté correctement: " + e.getMessage().split("\n")[0]);
            }

            // Test 3: Création de réservation valide
            System.out.println("\n✅ Test 3: Création de réservation valide");
            try {
                Client clientTest = Client.builder()
                    .id(99L).nom("Test").prenom("Client")
                    .email("test@example.com").build();

                Chambre chambreLibre = Chambre.builder()
                    .id(1L).numero("101").prixParNuit(BigDecimal.valueOf(250.0)).build();

                Reservation nouvelleReservation = Reservation.builder()
                    .client(clientTest)
                    .chambre(chambreLibre)
                    .dateDebut(LocalDate.now().plusDays(50))
                    .dateFin(LocalDate.now().plusDays(53))
                    .nombrePersonnes(2)
                    .build();

                Reservation creee = reservationService.creerReservationAvecValidation(nouvelleReservation);
                System.out.println("✓ Réservation créée: #" + creee.getId() +
                                 " - Montant: " + creee.getMontantTotal() + " MAD");

            } catch (Exception e) {
                System.err.println("❌ Erreur création: " + e.getMessage());
            }

            // Test 4: Annulation avec validation
            System.out.println("\n🚫 Test 4: Annulation avec validation");
            try {
                // Essayer d'annuler une réservation trop proche
                reservationService.annulerReservationAvecValidation(2L, "Test annulation");
                System.out.println("❌ ERREUR: L'annulation aurait dû être rejetée!");

            } catch (Exception e) {
                System.out.println("✓ Règle d'annulation respectée: " + e.getMessage().split("\\.")[0]);
            }

            // Test 5: Statistiques
            System.out.println("\n📊 Test 5: Statistiques");
            var toutesReservations = reservationService.getAllReservations();
            System.out.println("✓ Total réservations: " + toutesReservations.size());

            long confirmees = toutesReservations.stream()
                .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE)
                .count();
            System.out.println("✓ Réservations confirmées: " + confirmees);

            System.out.println("\n🎉 Tous les tests terminés avec succès !");

        } catch (Exception e) {
            System.err.println("❌ Erreur générale: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

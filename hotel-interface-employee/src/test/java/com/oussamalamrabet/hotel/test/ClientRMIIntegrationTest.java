package com.oussamalamrabet.hotel.test;

import com.oussamalamrabet.hotel.employee.service.RMIClientService;
import com.oussamalamrabet.hotel.common.model.Client;
import com.oussamalamrabet.hotel.common.model.TypeClient;
import java.time.LocalDate;

/**
 * Test d'intégration RMI pour les clients depuis l'interface employee
 */
public class ClientRMIIntegrationTest {

    public static void main(String[] args) {
        System.out.println("🔗 Test d'intégration RMI pour les clients...");

        try {
            // Test 1: Initialisation du service RMI
            System.out.println("\n📡 Test 1: Connexion au service RMI");
            RMIClientService rmiService = RMIClientService.getInstance();
            System.out.println("✓ RMIClientService initialisé");

            // Test 2: Test de récupération des clients
            System.out.println("\n📋 Test 2: Récupération des clients");
            var clientService = rmiService.getClientService();
            if (clientService != null) {
                System.out.println("✓ ClientService obtenu depuis RMI");

                try {
                    var clients = clientService.getAllClients();
                    System.out.println("✓ getAllClients() -> " + clients.size() + " clients");

                    // Afficher les clients disponibles
                    for (Client client : clients) {
                        System.out.println("  - " + client.getPrenom() + " " + client.getNom() +
                                         " (" + client.getTypeClient().getLibelle() + ")");
                    }
                } catch (Exception e) {
                    System.err.println("❌ Erreur lors de la récupération des clients: " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                System.err.println("❌ ClientService est null");
            }

            // Test 3: Test de création d'un nouveau client via RMI
            System.out.println("\n➕ Test 3: Création d'un nouveau client");
            try {
                Client nouveauClient = Client.builder()
                        .nom("TestRMI")
                        .prenom("Client")
                        .email("test.rmi@example.com")
                        .telephone("0612345999")
                        .cin("TEST123")
                        .dateNaissance(LocalDate.of(1990, 6, 15))
                        .typeClient(TypeClient.STANDARD)
                        .nationalite("Marocaine")
                        .adresse("123 Rue Test RMI")
                        .build();

                Client clientCree = clientService.enregistrerClient(nouveauClient);
                if (clientCree != null && clientCree.getId() != null) {
                    System.out.println("✓ Client créé avec succès - ID: " + clientCree.getId());
                    System.out.println("  - Nom complet: " + clientCree.getPrenom() + " " + clientCree.getNom());
                } else {
                    System.err.println("❌ Erreur: Client créé mais sans ID");
                }
            } catch (Exception e) {
                System.err.println("❌ Erreur lors de la création: " + e.getMessage());
                e.printStackTrace();
            }

            // Test 4: Test des services de réservation (pour l'affichage des réservations)
            System.out.println("\n📅 Test 4: Service de réservations");
            try {
                var reservationService = rmiService.getReservationService();
                if (reservationService != null) {
                    System.out.println("✓ ReservationService obtenu");

                    // Test d'une méthode simple
                    var reservations = reservationService.getAllReservations();
                    System.out.println("✓ getAllReservations() -> " + reservations.size() + " réservations");
                } else {
                    System.err.println("❌ ReservationService est null");
                }
            } catch (Exception e) {
                System.err.println("⚠️ Service réservations non disponible: " + e.getMessage());
            }

            System.out.println("\n✅ Tests d'intégration RMI terminés !");

        } catch (Exception e) {
            System.err.println("❌ Erreur générale lors du test:");
            e.printStackTrace();
        }
    }
}

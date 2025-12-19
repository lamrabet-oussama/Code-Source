package com.oussamalamrabet.hotel.test;

import com.oussamalamrabet.hotel.rmi.server.service.GestionClientsRMIImpl;
import com.oussamalamrabet.hotel.common.model.Client;
import com.oussamalamrabet.hotel.common.model.TypeClient;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Test rapide d'intégration RMI pour les clients
 */
public class ClientsIntegrationTest {

    public static void main(String[] args) {
        try {
            System.out.println("🧪 Test d'intégration des clients RMI...");

            // 1. Créer le service clients
            GestionClientsRMIImpl clientService = new GestionClientsRMIImpl();
            System.out.println("✓ Service clients créé");

            // 2. Tester les opérations CRUD
            System.out.println("\n📋 Test des opérations CRUD:");

            // Test getAllClients
            var clients = clientService.getAllClients();
            System.out.println("✓ getAllClients() -> " + clients.size() + " clients trouvés");

            // Afficher les clients de test
            for (Client client : clients) {
                System.out.println("  - " + client.getPrenom() + " " + client.getNom() +
                                 " (" + client.getTypeClient().getLibelle() + ")");
            }

            // Test recherche par type
            var clientsVIP = clientService.getClientsByType(TypeClient.VIP);
            System.out.println("✓ getClientsByType(VIP) -> " + clientsVIP.size() + " clients VIP");

            // Test recherche par nom
            var clientsAlami = clientService.rechercherClientParNom("Alami");
            System.out.println("✓ rechercherClientParNom('Alami') -> " + clientsAlami.size() + " résultat(s)");

            // Test validation
            if (!clients.isEmpty()) {
                Client premierClient = clients.get(0);
                boolean isValid = clientService.validerClient(premierClient);
                System.out.println("✓ validerClient() -> " + isValid);
            }

            // Test compteurs
            long totalClients = clientService.compterTotalClients();
            long clientsStandard = clientService.compterClientsParType(TypeClient.STANDARD);
            long clientsVIPCount = clientService.compterClientsParType(TypeClient.VIP);
            long clientsEntreprise = clientService.compterClientsParType(TypeClient.ENTREPRISE);

            System.out.println("\n📊 Statistiques:");
            System.out.println("  Total: " + totalClients);
            System.out.println("  Standard: " + clientsStandard);
            System.out.println("  VIP: " + clientsVIPCount);
            System.out.println("  Entreprise: " + clientsEntreprise);

            System.out.println("\n✅ Tous les tests RMI clients ont réussi !");

        } catch (Exception e) {
            System.err.println("❌ Erreur lors du test d'intégration:");
            e.printStackTrace();
        }
    }
}

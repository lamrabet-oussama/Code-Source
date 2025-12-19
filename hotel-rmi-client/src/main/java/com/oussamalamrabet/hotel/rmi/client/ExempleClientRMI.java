package com.oussamalamrabet.hotel.rmi.client;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.common.service.ChambreService;
import com.oussamalamrabet.hotel.common.service.ClientService;
import com.oussamalamrabet.hotel.common.service.ReservationService;

import java.math.BigDecimal;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDate;
import java.util.List;

/**
 * Exemple de client RMI pour tester les services
 */
public class ExempleClientRMI {

    private static final String HOST = "localhost";
    private static final int PORT = 1099;

    private ChambreService chambreService;
    private ClientService clientService;
    private ReservationService reservationService;

    public static void main(String[] args) {
        ExempleClientRMI client = new ExempleClientRMI();

        try {
            System.out.println("=== CONNEXION AU SERVEUR RMI ===");
            client.connecter();

            System.out.println("\n=== TEST DES SERVICES ===");

            // Test 1: Lister les chambres
            client.testerListeChambres();

            // Test 2: Rechercher chambres disponibles
            client.testerChambresDisponibles();

            // Test 3: Lister les clients
            client.testerListeClients();

            // Test 4: Créer un nouveau client
            client.testerCreationClient();

            // Test 5: Créer une réservation
            client.testerCreationReservation();

            // Test 6: Lister les réservations
            client.testerListeReservations();

            // Test 7: Statistiques
            client.testerStatistiques();

            System.out.println("\n=== TESTS TERMINES AVEC SUCCES ===");

        } catch (Exception e) {
            System.err.println("ERREUR: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void connecter() throws RemoteException, NotBoundException {
        System.out.println("Connexion à " + HOST + ":" + PORT);

        Registry registry = LocateRegistry.getRegistry(HOST, PORT);

        chambreService = (ChambreService) registry.lookup("GestionChambresRMI");
        System.out.println("✓ Service Chambres connecté");

        clientService = (ClientService) registry.lookup("GestionClientsRMI");
        System.out.println("✓ Service Clients connecté");

        reservationService = (ReservationService) registry.lookup("GestionReservationsRMI");
        System.out.println("✓ Service Réservations connecté");
    }

    public void testerListeChambres() throws RemoteException {
        System.out.println("\n--- Test 1: Liste des chambres ---");
        List<Chambre> chambres = chambreService.getAllChambres();
        System.out.println("Nombre de chambres: " + chambres.size());

        for (Chambre chambre : chambres) {
            System.out.printf("  Chambre %s - %s - %s MAD/nuit - Statut: %s%n",
                    chambre.getNumero(),
                    chambre.getType().getLibelle(),
                    chambre.getPrixParNuit(),
                    chambre.getStatut().getLibelle());
        }
    }

    public void testerChambresDisponibles() throws RemoteException {
        System.out.println("\n--- Test 2: Chambres disponibles ---");

        LocalDate debut = LocalDate.now().plusDays(1);
        LocalDate fin = LocalDate.now().plusDays(3);

        List<Chambre> disponibles = chambreService.getChambresDisponiblesPourPeriode(debut, fin);
        System.out.printf("Chambres disponibles du %s au %s: %d%n", debut, fin, disponibles.size());

        for (Chambre chambre : disponibles) {
            System.out.printf("  - Chambre %s (%s) - %s MAD/nuit%n",
                    chambre.getNumero(),
                    chambre.getType().getLibelle(),
                    chambre.getPrixParNuit());
        }
    }

    public void testerListeClients() throws RemoteException {
        System.out.println("\n--- Test 3: Liste des clients ---");
        List<Client> clients = clientService.getAllClients();
        System.out.println("Nombre de clients: " + clients.size());

        for (Client client : clients) {
            System.out.printf("  %s %s - %s - Type: %s%n",
                    client.getPrenom(),
                    client.getNom(),
                    client.getEmail(),
                    client.getTypeClient().getLibelle());
        }
    }

    public void testerCreationClient() throws RemoteException {
        System.out.println("\n--- Test 4: Création d'un nouveau client ---");

        Client nouveauClient = Client.builder()
                .nom("Test")
                .prenom("Client")
                .email("test.client@example.com")
                .telephone("0600000000")
                .adresse("Adresse de test")
                .cin("TEST123")
                .dateNaissance(LocalDate.of(1990, 1, 1))
                .nationalite("Marocaine")
                .typeClient(TypeClient.STANDARD)
                .build();

        Client clientCree = clientService.enregistrerClient(nouveauClient);
        System.out.println("✓ Client créé avec ID: " + clientCree.getId());
        System.out.printf("  %s %s - %s%n",
                clientCree.getPrenom(),
                clientCree.getNom(),
                clientCree.getEmail());
    }

    public void testerCreationReservation() throws RemoteException {
        System.out.println("\n--- Test 5: Création d'une réservation ---");

        // Récupérer une chambre disponible
        List<Chambre> chambresDisponibles = chambreService.getChambresDisponibles();
        if (chambresDisponibles.isEmpty()) {
            System.out.println("⚠ Aucune chambre disponible");
            return;
        }
        Chambre chambre = chambresDisponibles.get(0);

        // Récupérer un client
        List<Client> clients = clientService.getAllClients();
        if (clients.isEmpty()) {
            System.out.println("⚠ Aucun client disponible");
            return;
        }
        Client client = clients.get(0);

        // Créer la réservation
        LocalDate debut = LocalDate.now().plusDays(5);
        LocalDate fin = LocalDate.now().plusDays(8);

        Reservation reservation = Reservation.builder()
                .client(client)
                .chambre(chambre)
                .dateDebut(debut)
                .dateFin(fin)
                .nombrePersonnes(2)
                .commentaires("Réservation de test")
                .build();

        Reservation reservationCreee = reservationService.creerReservation(reservation);
        System.out.println("✓ Réservation créée avec ID: " + reservationCreee.getId());
        System.out.printf("  Client: %s %s%n", client.getPrenom(), client.getNom());
        System.out.printf("  Chambre: %s%n", chambre.getNumero());
        System.out.printf("  Période: %s au %s%n", debut, fin);
        System.out.printf("  Montant: %s MAD%n", reservationCreee.getMontantTotal());
        System.out.printf("  Statut: %s%n", reservationCreee.getStatut().getLibelle());
    }

    public void testerListeReservations() throws RemoteException {
        System.out.println("\n--- Test 6: Liste des réservations ---");
        List<Reservation> reservations = reservationService.getAllReservations();
        System.out.println("Nombre de réservations: " + reservations.size());

        for (Reservation res : reservations) {
            System.out.printf("  Réservation #%d - Client: %s %s - Chambre: %s - %s au %s - Statut: %s%n",
                    res.getId(),
                    res.getClient().getPrenom(),
                    res.getClient().getNom(),
                    res.getChambre().getNumero(),
                    res.getDateDebut(),
                    res.getDateFin(),
                    res.getStatut().getLibelle());
        }
    }

    public void testerStatistiques() throws RemoteException {
        System.out.println("\n--- Test 7: Statistiques ---");

        // Statistiques chambres
        int nbChambres = chambreService.getAllChambres().size();
        int nbDisponibles = chambreService.getNombreChambresDisponibles();
        double tauxOccupation = chambreService.getTauxOccupation();

        System.out.println("\nChambres:");
        System.out.println("  Total: " + nbChambres);
        System.out.println("  Disponibles: " + nbDisponibles);
        System.out.printf("  Taux d'occupation: %.1f%%%n", tauxOccupation);

        // Statistiques clients
        long nbClients = clientService.compterTotalClients();
        long nbClientsVIP = clientService.compterClientsParType(TypeClient.VIP);

        System.out.println("\nClients:");
        System.out.println("  Total: " + nbClients);
        System.out.println("  VIP: " + nbClientsVIP);

        // Statistiques réservations
        long nbReservations = reservationService.getAllReservations().size();
        long nbEnCours = reservationService.compterReservationsParStatut(StatutReservation.EN_COURS);
        long nbConfirmees = reservationService.compterReservationsParStatut(StatutReservation.CONFIRMEE);

        System.out.println("\nRéservations:");
        System.out.println("  Total: " + nbReservations);
        System.out.println("  En cours: " + nbEnCours);
        System.out.println("  Confirmées: " + nbConfirmees);
    }
}


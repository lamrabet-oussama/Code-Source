package com.oussamalamrabet.hotel.rmi.client;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.common.service.ChambreService;
import com.oussamalamrabet.hotel.common.service.ClientService;
import com.oussamalamrabet.hotel.common.service.ReservationService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Client RMI interactif avec menu
 */
public class ClientRMIInteractif {

    private static final String HOST = "localhost";
    private static final int PORT = 1099;

    private ChambreService chambreService;
    private ClientService clientService;
    private ReservationService reservationService;
    private Scanner scanner;

    public static void main(String[] args) {
        ClientRMIInteractif client = new ClientRMIInteractif();
        client.demarrer();
    }

    public void demarrer() {
        scanner = new Scanner(System.in);

        try {
            connecter();
            afficherMenuPrincipal();
        } catch (Exception e) {
            System.err.println("Erreur: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }

    private void connecter() throws RemoteException, NotBoundException {
        System.out.println("=== CONNEXION AU SERVEUR RMI ===");
        System.out.println("Host: " + HOST);
        System.out.println("Port: " + PORT);

        Registry registry = LocateRegistry.getRegistry(HOST, PORT);

        chambreService = (ChambreService) registry.lookup("GestionChambresRMI");
        clientService = (ClientService) registry.lookup("GestionClientsRMI");
        reservationService = (ReservationService) registry.lookup("GestionReservationsRMI");

        System.out.println("✓ Connexion établie avec succès\n");
    }

    private void afficherMenuPrincipal() {
        while (true) {
            System.out.println("\n=== MENU PRINCIPAL ===");
            System.out.println("1. Gestion des chambres");
            System.out.println("2. Gestion des clients");
            System.out.println("3. Gestion des réservations");
            System.out.println("4. Statistiques");
            System.out.println("0. Quitter");
            System.out.print("Choix: ");

            int choix = lireEntier();

            try {
                switch (choix) {
                    case 1: menuChambres(); break;
                    case 2: menuClients(); break;
                    case 3: menuReservations(); break;
                    case 4: afficherStatistiques(); break;
                    case 0:
                        System.out.println("Au revoir !");
                        return;
                    default:
                        System.out.println("Choix invalide");
                }
            } catch (RemoteException e) {
                System.err.println("Erreur RMI: " + e.getMessage());
            }
        }
    }

    private void menuChambres() throws RemoteException {
        System.out.println("\n=== GESTION DES CHAMBRES ===");
        System.out.println("1. Lister toutes les chambres");
        System.out.println("2. Lister chambres disponibles");
        System.out.println("3. Rechercher par numéro");
        System.out.println("4. Filtrer par type");
        System.out.println("0. Retour");
        System.out.print("Choix: ");

        int choix = lireEntier();

        switch (choix) {
            case 1:
                listerChambres();
                break;
            case 2:
                listerChambresDisponibles();
                break;
            case 3:
                rechercherChambre();
                break;
            case 4:
                filtrerParType();
                break;
        }
    }

    private void listerChambres() throws RemoteException {
        List<Chambre> chambres = chambreService.getAllChambres();
        System.out.println("\n=== LISTE DES CHAMBRES (" + chambres.size() + ") ===");

        for (Chambre c : chambres) {
            System.out.printf("Chambre %s | %s | %s MAD/nuit | %d pers. | Etage %d | %s%n",
                    c.getNumero(),
                    c.getType().getLibelle(),
                    c.getPrixParNuit(),
                    c.getCapacite(),
                    c.getEtage(),
                    c.getStatut().getLibelle());
        }
    }

    private void listerChambresDisponibles() throws RemoteException {
        List<Chambre> disponibles = chambreService.getChambresDisponibles();
        System.out.println("\n=== CHAMBRES DISPONIBLES (" + disponibles.size() + ") ===");

        for (Chambre c : disponibles) {
            System.out.printf("Chambre %s | %s | %s MAD/nuit%n",
                    c.getNumero(),
                    c.getType().getLibelle(),
                    c.getPrixParNuit());
        }
    }

    private void rechercherChambre() throws RemoteException {
        System.out.print("Numéro de chambre: ");
        String numero = scanner.nextLine();

        List<Chambre> chambres = chambreService.rechercherChambres(numero);
        if (chambres.isEmpty()) {
            System.out.println("Aucune chambre trouvée");
        } else {
            for (Chambre c : chambres) {
                afficherDetailsChambre(c);
            }
        }
    }

    private void filtrerParType() throws RemoteException {
        System.out.println("\nTypes de chambres:");
        System.out.println("1. SIMPLE");
        System.out.println("2. DOUBLE");
        System.out.println("3. SUITE");
        System.out.println("4. SUITE_DELUXE");
        System.out.println("5. FAMILIALE");
        System.out.print("Choix: ");

        int choix = lireEntier();
        TypeChambre type = null;

        switch (choix) {
            case 1: type = TypeChambre.SIMPLE; break;
            case 2: type = TypeChambre.DOUBLE; break;
            case 3: type = TypeChambre.SUITE; break;
            case 4: type = TypeChambre.SUITE_DELUXE; break;
            case 5: type = TypeChambre.FAMILIALE; break;
            default:
                System.out.println("Choix invalide");
                return;
        }

        List<Chambre> chambres = chambreService.getChambresByType(type);
        System.out.println("\nChambres de type " + type.getLibelle() + ": " + chambres.size());
        for (Chambre c : chambres) {
            System.out.printf("  Chambre %s - %s - %s%n",
                    c.getNumero(),
                    c.getPrixParNuit() + " MAD",
                    c.getStatut().getLibelle());
        }
    }

    private void menuClients() throws RemoteException {
        System.out.println("\n=== GESTION DES CLIENTS ===");
        System.out.println("1. Lister tous les clients");
        System.out.println("2. Rechercher par nom");
        System.out.println("3. Rechercher par email");
        System.out.println("0. Retour");
        System.out.print("Choix: ");

        int choix = lireEntier();

        switch (choix) {
            case 1:
                listerClients();
                break;
            case 2:
                rechercherClientParNom();
                break;
            case 3:
                rechercherClientParEmail();
                break;
        }
    }

    private void listerClients() throws RemoteException {
        List<Client> clients = clientService.getAllClients();
        System.out.println("\n=== LISTE DES CLIENTS (" + clients.size() + ") ===");

        for (Client c : clients) {
            System.out.printf("%s %s | %s | %s | Type: %s%n",
                    c.getPrenom(),
                    c.getNom(),
                    c.getEmail(),
                    c.getTelephone(),
                    c.getTypeClient().getLibelle());
        }
    }

    private void rechercherClientParNom() throws RemoteException {
        System.out.print("Nom du client: ");
        String nom = scanner.nextLine();

        List<Client> clients = clientService.rechercherClientParNom(nom);
        System.out.println("\nClients trouvés: " + clients.size());
        for (Client c : clients) {
            System.out.printf("  %s %s - %s%n", c.getPrenom(), c.getNom(), c.getEmail());
        }
    }

    private void rechercherClientParEmail() throws RemoteException {
        System.out.print("Email du client: ");
        String email = scanner.nextLine();

        Client client = clientService.getClientByEmail(email);
        if (client == null) {
            System.out.println("Client non trouvé");
        } else {
            afficherDetailsClient(client);
        }
    }

    private void menuReservations() throws RemoteException {
        System.out.println("\n=== GESTION DES RESERVATIONS ===");
        System.out.println("1. Lister toutes les réservations");
        System.out.println("2. Réservations en cours");
        System.out.println("3. Réservations à venir");
        System.out.println("4. Réservations du jour");
        System.out.println("0. Retour");
        System.out.print("Choix: ");

        int choix = lireEntier();

        switch (choix) {
            case 1:
                listerReservations();
                break;
            case 2:
                listerReservationsEnCours();
                break;
            case 3:
                listerReservationsAVenir();
                break;
            case 4:
                listerReservationsAujourdhui();
                break;
        }
    }

    private void listerReservations() throws RemoteException {
        List<Reservation> reservations = reservationService.getAllReservations();
        System.out.println("\n=== TOUTES LES RESERVATIONS (" + reservations.size() + ") ===");

        for (Reservation r : reservations) {
            afficherReservation(r);
        }
    }

    private void listerReservationsEnCours() throws RemoteException {
        List<Reservation> reservations = reservationService.getReservationsEnCours();
        System.out.println("\n=== RESERVATIONS EN COURS (" + reservations.size() + ") ===");

        for (Reservation r : reservations) {
            afficherReservation(r);
        }
    }

    private void listerReservationsAVenir() throws RemoteException {
        List<Reservation> reservations = reservationService.getReservationsAVenir();
        System.out.println("\n=== RESERVATIONS A VENIR (" + reservations.size() + ") ===");

        for (Reservation r : reservations) {
            afficherReservation(r);
        }
    }

    private void listerReservationsAujourdhui() throws RemoteException {
        List<Reservation> reservations = reservationService.getReservationsAujourdhui();
        System.out.println("\n=== RESERVATIONS DU JOUR (" + reservations.size() + ") ===");

        for (Reservation r : reservations) {
            afficherReservation(r);
        }
    }

    private void afficherStatistiques() throws RemoteException {
        System.out.println("\n=== STATISTIQUES GLOBALES ===");

        System.out.println("\nChambres:");
        System.out.println("  Total: " + chambreService.getAllChambres().size());
        System.out.println("  Disponibles: " + chambreService.getNombreChambresDisponibles());
        System.out.printf("  Taux occupation: %.1f%%%n", chambreService.getTauxOccupation());

        System.out.println("\nClients:");
        System.out.println("  Total: " + clientService.compterTotalClients());
        System.out.println("  VIP: " + clientService.compterClientsParType(TypeClient.VIP));
        System.out.println("  Standard: " + clientService.compterClientsParType(TypeClient.STANDARD));

        System.out.println("\nRéservations:");
        System.out.println("  Total: " + reservationService.getAllReservations().size());
        System.out.println("  En cours: " + reservationService.compterReservationsParStatut(StatutReservation.EN_COURS));
        System.out.println("  Confirmées: " + reservationService.compterReservationsParStatut(StatutReservation.CONFIRMEE));
    }

    private void afficherDetailsChambre(Chambre c) {
        System.out.println("\n--- Détails Chambre ---");
        System.out.println("Numéro: " + c.getNumero());
        System.out.println("Type: " + c.getType().getLibelle());
        System.out.println("Prix: " + c.getPrixParNuit() + " MAD/nuit");
        System.out.println("Capacité: " + c.getCapacite() + " personne(s)");
        System.out.println("Etage: " + c.getEtage());
        System.out.println("Statut: " + c.getStatut().getLibelle());
        System.out.println("Description: " + c.getDescription());
    }

    private void afficherDetailsClient(Client c) {
        System.out.println("\n--- Détails Client ---");
        System.out.println("Nom: " + c.getNom());
        System.out.println("Prénom: " + c.getPrenom());
        System.out.println("Email: " + c.getEmail());
        System.out.println("Téléphone: " + c.getTelephone());
        System.out.println("Type: " + c.getTypeClient().getLibelle());
    }

    private void afficherReservation(Reservation r) {
        System.out.printf("Rés. #%d | Client: %s %s | Chambre: %s | %s → %s | %s | %s MAD%n",
                r.getId(),
                r.getClient().getPrenom(),
                r.getClient().getNom(),
                r.getChambre().getNumero(),
                r.getDateDebut(),
                r.getDateFin(),
                r.getStatut().getLibelle(),
                r.getMontantTotal());
    }

    private int lireEntier() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}


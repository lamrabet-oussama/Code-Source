package com.oussamalamrabet.hotel.employee.service;

import com.oussamalamrabet.hotel.common.service.ChambreService;
import com.oussamalamrabet.hotel.common.service.ClientService;
import com.oussamalamrabet.hotel.common.service.ReservationService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class RMIClientService {

    private static final String RMI_HOST = "localhost";
    private static final int RMI_PORT = 1099;

    private static RMIClientService instance;

    private ChambreService chambreService;
    private ClientService clientService;
    private ReservationService reservationService;

    private RMIClientService() {
        // Ne pas se connecter automatiquement au démarrage
        // La connexion se fera lors du premier appel aux services
    }

    public static synchronized RMIClientService getInstance() {
        if (instance == null) {
            instance = new RMIClientService();
        }
        return instance;
    }

    public void connecter() {
        try {
            System.out.println("🔗 Connexion au serveur RMI sur " + RMI_HOST + ":" + RMI_PORT + "...");
            Registry registry = LocateRegistry.getRegistry(RMI_HOST, RMI_PORT);

            chambreService = (ChambreService) registry.lookup("GestionChambresRMI");
            clientService = (ClientService) registry.lookup("GestionClientsRMI");
            reservationService = (ReservationService) registry.lookup("GestionReservationsRMI");

            System.out.println("✅ Connexion RMI établie avec succès");
            System.out.println("  - GestionChambresRMI: " + (chambreService != null ? "OK" : "ERREUR"));
            System.out.println("  - GestionClientsRMI: " + (clientService != null ? "OK" : "ERREUR"));
            System.out.println("  - GestionReservationsRMI: " + (reservationService != null ? "OK" : "ERREUR"));

        } catch (RemoteException e) {
            throw new RuntimeException("Erreur de connexion RMI - Vérifiez que le serveur est démarré sur " +
                                     RMI_HOST + ":" + RMI_PORT, e);
        } catch (NotBoundException e) {
            throw new RuntimeException("Services RMI non trouvés - Vérifiez que les services sont correctement enregistrés:\n" +
                                     "- GestionChambresRMI\n- GestionClientsRMI\n- GestionReservationsRMI", e);
        }
    }

    public boolean isConnected() {
        return chambreService != null && clientService != null && reservationService != null;
    }

    public void reconnect() {
        chambreService = null;
        clientService = null;
        reservationService = null;
        connecter();
    }

    public ChambreService getChambreService() {
        if (chambreService == null) {
            connecter();
        }
        return chambreService;
    }

    public ClientService getClientService() {
        if (clientService == null) {
            connecter();
        }
        return clientService;
    }

    public ReservationService getReservationService() {
        if (reservationService == null) {
            connecter();
        }
        return reservationService;
    }
}


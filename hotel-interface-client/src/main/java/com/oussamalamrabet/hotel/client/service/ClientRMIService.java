package com.oussamalamrabet.hotel.client.service;

import com.oussamalamrabet.hotel.common.service.ChambreService;
import com.oussamalamrabet.hotel.common.service.ClientService;
import com.oussamalamrabet.hotel.common.service.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Service centralisé pour l'accès aux services RMI côté client
 */
public class ClientRMIService {
    private static final Logger logger = LoggerFactory.getLogger(ClientRMIService.class);
    private static final String RMI_HOST = "localhost";
    private static final int RMI_PORT = 1099;

    private static ClientRMIService instance;

    private ChambreService chambreService;
    private ClientService clientService;
    private ReservationService reservationService;
    private Registry registry;

    private ClientRMIService() {
        connecter();
    }

    public static synchronized ClientRMIService getInstance() {
        if (instance == null) {
            instance = new ClientRMIService();
        }
        return instance;
    }

    private void connecter() {
        try {
            logger.info("🔗 Connexion au serveur RMI sur {}:{}", RMI_HOST, RMI_PORT);
            registry = LocateRegistry.getRegistry(RMI_HOST, RMI_PORT);

            chambreService = (ChambreService) registry.lookup("GestionChambresRMI");
            clientService = (ClientService) registry.lookup("GestionClientsRMI");
            reservationService = (ReservationService) registry.lookup("GestionReservationsRMI");

            logger.info("✅ Connexion RMI établie avec succès");

        } catch (Exception e) {
            logger.error("❌ Erreur de connexion RMI", e);
            throw new RuntimeException("Impossible de se connecter au serveur RMI: " + e.getMessage(), e);
        }
    }

    public void reconnect() {
        logger.info("🔄 Reconnexion au serveur RMI...");
        chambreService = null;
        clientService = null;
        reservationService = null;
        connecter();
    }

    public boolean isConnected() {
        return chambreService != null && clientService != null && reservationService != null;
    }

    public ChambreService getChambreService() {
        return chambreService;
    }

    public ClientService getClientService() {
        return clientService;
    }

    public ReservationService getReservationService() {
        return reservationService;
    }

    /**
     * Test de connexion avec les services
     */
    public boolean testerConnexion() {
        try {
            if (reservationService != null) {
                reservationService.getAllReservations();
                return true;
            }
            return false;
        } catch (Exception e) {
            logger.warn("Test de connexion échoué: {}", e.getMessage());
            return false;
        }
    }
}

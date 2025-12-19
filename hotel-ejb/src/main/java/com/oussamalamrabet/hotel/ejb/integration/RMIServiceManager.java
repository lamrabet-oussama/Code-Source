package com.oussamalamrabet.hotel.ejb.integration;

import com.oussamalamrabet.hotel.common.service.ChambreService;
import com.oussamalamrabet.hotel.common.service.ClientService;
import com.oussamalamrabet.hotel.common.service.ReservationService;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.logging.Level;
import java.util.logging.Logger;

@Singleton
@Startup
public class RMIServiceManager {

    private static final Logger logger = Logger.getLogger(RMIServiceManager.class.getName());

    private static final String RMI_HOST = "localhost";
    private static final int RMI_PORT = 1099;

    private ChambreService gestionChambresRMI;
    private ClientService gestionClientsRMI;
    private ReservationService gestionReservationsRMI;

    @PostConstruct
    public void initializeRMIConnections() {
        try {
            Registry registry = LocateRegistry.getRegistry(RMI_HOST, RMI_PORT);

            gestionChambresRMI = (ChambreService) registry.lookup("GestionChambresRMI");
            gestionClientsRMI = (ClientService) registry.lookup("GestionClientsRMI");
            gestionReservationsRMI = (ReservationService) registry.lookup("GestionReservationsRMI");

            logger.info("Connexions RMI initialisées avec succès");

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Erreur lors de l'initialisation des connexions RMI", e);
        }
    }

    public ChambreService getGestionChambresRMI() {
        if (gestionChambresRMI == null) {
            initializeRMIConnections();
        }
        return gestionChambresRMI;
    }

    public ClientService getGestionClientsRMI() {
        if (gestionClientsRMI == null) {
            initializeRMIConnections();
        }
        return gestionClientsRMI;
    }

    public ReservationService getGestionReservationsRMI() {
        if (gestionReservationsRMI == null) {
            initializeRMIConnections();
        }
        return gestionReservationsRMI;
    }

    public boolean isConnected() {
        return gestionChambresRMI != null &&
               gestionClientsRMI != null &&
               gestionReservationsRMI != null;
    }

    public void reconnect() {
        logger.info("Tentative de reconnexion aux services RMI...");
        initializeRMIConnections();
    }
}

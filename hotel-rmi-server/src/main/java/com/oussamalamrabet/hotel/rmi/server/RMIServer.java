package com.oussamalamrabet.hotel.rmi.server;

import com.oussamalamrabet.hotel.rmi.server.service.GestionChambresRMIImpl;
import com.oussamalamrabet.hotel.rmi.server.service.GestionClientsRMIImpl;
import com.oussamalamrabet.hotel.rmi.server.service.GestionReservationsRMIImpl;
import com.oussamalamrabet.hotel.rmi.server.service.AuthenticationClientServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.rmi.AlreadyBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

/**
 * Serveur RMI principal pour le système de gestion d'hôtel
 */
public class RMIServer {
    private static final Logger logger = LoggerFactory.getLogger(RMIServer.class);
    private static final int RMI_PORT = 1099;
    private static final String HOST = "localhost";

    private static Registry registry;
    private static GestionChambresRMIImpl chambreService;
    private static GestionClientsRMIImpl clientService;
    private static AuthenticationClientServiceImpl authenticationService;
    private static GestionReservationsRMIImpl reservationService;

    public static void main(String[] args) {
        logger.info("=== DEMARRAGE DU SERVEUR RMI ===");
        logger.info("Host: {}", HOST);
        logger.info("Port: {}", RMI_PORT);

        try {
            // Configuration système pour RMI
            System.setProperty("java.rmi.server.hostname", HOST);

            // Créer ou obtenir le registre RMI
            registry = createOrGetRegistry();

            // Créer et enregistrer les services
            bindServices();

            // Ajouter un hook pour arrêt propre
            addShutdownHook();

            logger.info("=== SERVEUR RMI DEMARRE AVEC SUCCES ===");
            afficherStatut();
            logger.info("En attente de connexions...");

            // Garder le serveur actif
            Thread.currentThread().join();

        } catch (InterruptedException e) {
            logger.info("Serveur interrompu");
        } catch (Exception e) {
            logger.error("Erreur critique lors du démarrage du serveur RMI", e);
            shutdown();
            System.exit(1);
        }
    }

    private static Registry createOrGetRegistry() throws RemoteException {
        try {
            Registry reg = LocateRegistry.createRegistry(RMI_PORT);
            logger.info("✓ Registre RMI créé sur le port {}", RMI_PORT);
            return reg;
        } catch (RemoteException e) {
            logger.warn("Registre RMI déjà existant, tentative de récupération...");
            try {
                Registry reg = LocateRegistry.getRegistry(RMI_PORT);
                logger.info("✓ Registre RMI existant récupéré");
                return reg;
            } catch (RemoteException ex) {
                logger.error("Impossible de créer ou récupérer le registre RMI", ex);
                throw ex;
            }
        }
    }

    private static void bindServices() throws RemoteException {
        logger.info("Enregistrement des services RMI...");

        // Service Gestion Chambres
        try {
            chambreService = new GestionChambresRMIImpl();
            registry.rebind("GestionChambresRMI", chambreService);
            registry.rebind("ChambreService", chambreService);
            logger.info("✓ GestionChambresRMI enregistré (7 chambres de test)");
        } catch (RemoteException e) {
            logger.error("Erreur lors de l'enregistrement du service Chambres", e);
            throw e;
        }

        // Service Gestion Clients
        try {
            clientService = new GestionClientsRMIImpl();
            registry.rebind("GestionClientsRMI", clientService);
            registry.rebind("ClientService", clientService);
            logger.info("✓ GestionClientsRMI enregistré (4 clients de test)");
        } catch (RemoteException e) {
            logger.error("Erreur lors de l'enregistrement du service Clients", e);
            throw e;
        }

        // Service Gestion Réservations
        try {
            reservationService = new GestionReservationsRMIImpl();
            registry.rebind("GestionReservationsRMI", reservationService);
            registry.rebind("ReservationService", reservationService);
            logger.info("✓ GestionReservationsRMI enregistré");
        } catch (RemoteException e) {
            logger.error("Erreur lors de l'enregistrement du service Réservations", e);
            throw e;
        }

        // Service Authentification Client
        try {
            authenticationService = new AuthenticationClientServiceImpl();
            registry.rebind("AuthenticationClientService", authenticationService);
            logger.info("✓ AuthenticationClientService enregistré");
        } catch (RemoteException e) {
            logger.error("Erreur lors de l'enregistrement du service Authentification", e);
            throw e;
        }
    }

    private static void afficherStatut() {
        try {
            String[] services = registry.list();
            logger.info("Services disponibles dans le registre RMI:");
            for (String service : services) {
                logger.info("  - {}", service);
            }
        } catch (RemoteException e) {
            logger.error("Erreur lors de la liste des services", e);
        }
    }

    private static void addShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Arrêt du serveur RMI...");
            shutdown();
        }));
    }

    private static void shutdown() {
        try {
            if (chambreService != null) {
                UnicastRemoteObject.unexportObject(chambreService, true);
                logger.info("✓ Service Chambres désenregistré");
            }
            if (clientService != null) {
                UnicastRemoteObject.unexportObject(clientService, true);
                logger.info("✓ Service Clients désenregistré");
            }
            if (reservationService != null) {
                UnicastRemoteObject.unexportObject(reservationService, true);
                logger.info("✓ Service Réservations désenregistré");
            }
            if (registry != null) {
                UnicastRemoteObject.unexportObject(registry, true);
                logger.info("✓ Registre RMI arrêté");
            }
            logger.info("=== SERVEUR RMI ARRETE ===");
        } catch (Exception e) {
            logger.error("Erreur lors de l'arrêt du serveur", e);
        }
    }
}


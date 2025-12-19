package com.oussamalamrabet.hotel.rmi.client;

import com.oussamalamrabet.hotel.common.service.ChambreService;
import com.oussamalamrabet.hotel.common.service.ClientService;
import com.oussamalamrabet.hotel.common.service.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Client RMI pour se connecter aux services distants
 */
public class RMIClient {
    private static final Logger logger = LoggerFactory.getLogger(RMIClient.class);

    private String host;
    private int port;
    private Registry registry;

    private ChambreService chambreService;
    private ClientService clientService;
    private ReservationService reservationService;

    public RMIClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    /**
     * Se connecter au serveur RMI
     */
    public void connect() throws RemoteException, NotBoundException {
        logger.info("Connexion au serveur RMI : {}:{}", host, port);
        registry = LocateRegistry.getRegistry(host, port);

        chambreService = (ChambreService) registry.lookup("ChambreService");
        clientService = (ClientService) registry.lookup("ClientService");
        reservationService = (ReservationService) registry.lookup("ReservationService");

        logger.info("Connexion établie avec succès");
    }

    /**
     * Se déconnecter du serveur RMI
     */
    public void disconnect() {
        logger.info("Déconnexion du serveur RMI");
        chambreService = null;
        clientService = null;
        reservationService = null;
        registry = null;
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

    public boolean isConnected() {
        return registry != null && chambreService != null;
    }
}


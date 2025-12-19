package com.oussamalamrabet.hotel.client.util;

import com.oussamalamrabet.hotel.common.model.ClientUser;
import com.oussamalamrabet.hotel.common.service.AuthenticationClientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDateTime;
import java.util.Timer;
import java.util.TimerTask;

public class ClientSessionManager {

    private static final Logger logger = LoggerFactory.getLogger(ClientSessionManager.class);
    private static final int SESSION_CHECK_INTERVAL = 120000; // 2 minutes

    private static ClientSessionManager instance;
    private ClientUser currentUser;
    private LocalDateTime lastCheck;
    private Timer sessionCheckTimer;
    private AuthenticationClientService authService;
    private SessionExpirationListener expirationListener;

    private ClientSessionManager() {
        try {
            Registry registry = LocateRegistry.getRegistry("localhost", 1099);
            authService = (AuthenticationClientService) registry.lookup("AuthenticationClientService");
        } catch (Exception e) {
            logger.error("Erreur initialisation AuthenticationClientService", e);
        }
    }

    public static synchronized ClientSessionManager getInstance() {
        if (instance == null) {
            instance = new ClientSessionManager();
        }
        return instance;
    }

    public void login(ClientUser user) {
        this.currentUser = user;
        this.lastCheck = LocalDateTime.now();

        startSessionCheck();
        logger.info("Session client démarrée pour: {}", user.getEmail());
    }

    public void logout() {
        stopSessionCheck();

        if (currentUser != null && authService != null) {
            try {
                authService.logout(currentUser.getEmail());
            } catch (RemoteException e) {
                logger.error("Erreur lors de la déconnexion", e);
            }
        }

        this.currentUser = null;
        this.lastCheck = null;
        logger.info("Session client terminée");
    }

    public boolean isLoggedIn() {
        if (currentUser == null) {
            return false;
        }

        // Vérifier avec le serveur RMI
        if (authService != null) {
            try {
                boolean active = authService.isSessionActive(currentUser.getEmail());
                if (!active) {
                    logger.warn("Session inactive côté serveur pour: {}", currentUser.getEmail());
                    handleSessionExpired();
                    return false;
                }
            } catch (RemoteException e) {
                logger.error("Erreur vérification session", e);
            }
        }

        return true;
    }

    private void startSessionCheck() {
        stopSessionCheck();

        sessionCheckTimer = new Timer(true);
        sessionCheckTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (currentUser != null && authService != null) {
                    try {
                        boolean active = authService.isSessionActive(currentUser.getEmail());
                        lastCheck = LocalDateTime.now();

                        if (!active) {
                            logger.warn("Session expirée détectée pour: {}", currentUser.getEmail());
                            handleSessionExpired();
                        }
                    } catch (RemoteException e) {
                        logger.error("Erreur vérification session", e);
                    }
                }
            }
        }, SESSION_CHECK_INTERVAL, SESSION_CHECK_INTERVAL);
    }

    private void stopSessionCheck() {
        if (sessionCheckTimer != null) {
            sessionCheckTimer.cancel();
            sessionCheckTimer = null;
        }
    }

    private void handleSessionExpired() {
        if (expirationListener != null) {
            expirationListener.onSessionExpired();
        }
        logout();
    }

    public void setExpirationListener(SessionExpirationListener listener) {
        this.expirationListener = listener;
    }

    public interface SessionExpirationListener {
        void onSessionExpired();
    }

    public ClientUser getCurrentUser() {
        return currentUser;
    }

    public boolean hasPermission(String permission) {
        if (!isLoggedIn()) {
            return false;
        }
        return currentUser.getRole().hasPermission(permission);
    }

    public String getEmail() {
        return isLoggedIn() ? currentUser.getEmail() : null;
    }
}


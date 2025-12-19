package com.oussamalamrabet.hotel.rmi.server.service;

import com.oussamalamrabet.hotel.common.model.ClientUser;
import com.oussamalamrabet.hotel.common.model.SessionToken;
import com.oussamalamrabet.hotel.common.model.User;
import com.oussamalamrabet.hotel.common.service.AuthenticationClientService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AuthenticationClientServiceImpl extends UnicastRemoteObject implements AuthenticationClientService {
    private static final Logger logger = LoggerFactory.getLogger(AuthenticationClientServiceImpl.class);
    private static final long serialVersionUID = 1L;

    private static final Map<String, ClientUser> users = new ConcurrentHashMap<>();
    private static final Map<String, SessionToken> activeTokens = new ConcurrentHashMap<>();
    private static final int SESSION_TIMEOUT_MINUTES = 30;

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    static {
        // Utilisateurs de test
        users.put("client1@email.com", ClientUser.builder()
                .id(1L).clientId(1L)
                .username("client1").email("client1@email.com").password("client123")
                .nom("Dupont").prenom("Jean")
                .telephone("0612345678")
                .role(User.Role.CLIENT)
                .actif(true)
                .build());

        users.put("client2@email.com", ClientUser.builder()
                .id(2L).clientId(2L)
                .username("client2").email("client2@email.com").password("client123")
                .nom("Martin").prenom("Marie")
                .telephone("0623456789")
                .role(User.Role.CLIENT)
                .actif(true)
                .build());
    }

    public AuthenticationClientServiceImpl() throws RemoteException {
        super();
        logger.info("AuthenticationClientService initialisé");
        // Démarrer le nettoyage automatique des sessions expirées toutes les 5 minutes
        scheduler.scheduleAtFixedRate(this::nettoyerSessionsExpirees, 5, 5, TimeUnit.MINUTES);
    }

    @Override
    public ClientUser login(String email, String password) throws RemoteException {
        logger.info("Tentative de connexion client: {}", email);

        ClientUser user = users.get(email);

        if (user == null || !user.getPassword().equals(password)) {
            logger.warn("Échec authentification: {}", email);
            throw new RemoteException("Identifiants incorrects");
        }

        if (!user.isActif()) {
            throw new RemoteException("Compte désactivé");
        }

        // Invalider session existante
        SessionToken oldToken = activeTokens.get(email);
        if (oldToken != null) {
            oldToken.setActive(false);
            activeTokens.remove(email);
        }

        // Créer un token de session
        String token = UUID.randomUUID().toString();
        SessionToken sessionToken = SessionToken.builder()
                .token(token)
                .email(email)
                .userId(user.getId())
                .creationTime(LocalDateTime.now())
                .lastAccessTime(LocalDateTime.now())
                .active(true)
                .build();

        activeTokens.put(email, sessionToken);

        logger.info("Connexion réussie: {}", email);
        return user;
    }

    @Override
    public void logout(String email) throws RemoteException {
        logger.info("Déconnexion client: {}", email);
        SessionToken token = activeTokens.get(email);
        if (token != null) {
            token.setActive(false);
            activeTokens.remove(email);
        }
    }

    @Override
    public boolean isSessionActive(String email) throws RemoteException {
        SessionToken token = activeTokens.get(email);

        if (token == null || !token.isActive()) {
            return false;
        }

        if (token.isExpired(SESSION_TIMEOUT_MINUTES)) {
            activeTokens.remove(email);
            logger.info("Session expirée: {}", email);
            return false;
        }

        // Rafraîchir le timestamp
        token.refresh();
        activeTokens.put(email, token);
        return true;
    }

    @Override
    public boolean verifierPermission(String email, String permission) throws RemoteException {
        if (!isSessionActive(email)) {
            return false;
        }

        ClientUser user = users.get(email);
        return user != null && user.getRole().hasPermission(permission);
    }

    private void nettoyerSessionsExpirees() {
        logger.info("Nettoyage des sessions expirées côté RMI");

        activeTokens.entrySet().removeIf(entry -> {
            SessionToken token = entry.getValue();
            boolean expired = token.isExpired(SESSION_TIMEOUT_MINUTES);

            if (expired) {
                logger.info("Session expirée nettoyée: {}", entry.getKey());
            }

            return expired;
        });

        logger.info("Sessions actives: {}", activeTokens.size());
    }

    @Override
    public ClientUser getClientUserByEmail(String email) throws RemoteException {
        return users.get(email);
    }
}


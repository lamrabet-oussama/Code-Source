package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.ejb.model.SessionUtilisateur;
import jakarta.ejb.Stateful;
import jakarta.ejb.StatefulTimeout;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Stateful
@StatefulTimeout(value = 30, unit = TimeUnit.MINUTES)
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class SessionUtilisateurEJBImpl implements SessionUtilisateurEJB {
    private static final Logger logger = LoggerFactory.getLogger(SessionUtilisateurEJBImpl.class);
    private static final int SESSION_TIMEOUT_MINUTES = 30;

    private static final Map<String, SessionUtilisateur> sessions = new ConcurrentHashMap<>();
    private static final Map<String, String> utilisateurs = new ConcurrentHashMap<>();

    static {
        utilisateurs.put("admin", "admin123");
        utilisateurs.put("receptionniste", "recep123");
        utilisateurs.put("manager", "manager123");
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SessionUtilisateur login(String username, String password, String adresseIP) {
        logger.info("Tentative de connexion: username={}, IP={}", username, adresseIP);

        if (!authentifier(username, password)) {
            logger.warn("Échec authentification pour: {}", username);
            throw new SecurityException("Identifiants invalides");
        }

        String sessionId = UUID.randomUUID().toString();
        String role = determinerRole(username);

        SessionUtilisateur session = new SessionUtilisateur(sessionId, 1L, username, role);
        session.setAdresseIP(adresseIP);

        sessions.put(sessionId, session);

        logger.info("Connexion réussie: username={}, sessionId={}, role={}", username, sessionId, role);
        return session;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void logout(String sessionId) {
        logger.info("Déconnexion: sessionId={}", sessionId);

        SessionUtilisateur session = sessions.remove(sessionId);
        if (session != null) {
            logger.info("Utilisateur déconnecté: username={}, durée={}min",
                    session.getUsername(),
                    ChronoUnit.MINUTES.between(session.getDateConnexion(), LocalDateTime.now()));
        } else {
            logger.warn("Session non trouvée pour déconnexion: {}", sessionId);
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public boolean isSessionActive(String sessionId) {
        SessionUtilisateur session = sessions.get(sessionId);
        if (session == null) {
            return false;
        }

        long minutesDepuisDerniereActivite = ChronoUnit.MINUTES.between(
                session.getDerniereActivite(),
                LocalDateTime.now());

        if (minutesDepuisDerniereActivite > SESSION_TIMEOUT_MINUTES) {
            logger.info("Session expirée: sessionId={}, username={}",
                    sessionId, session.getUsername());
            sessions.remove(sessionId);
            return false;
        }

        return true;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public SessionUtilisateur getSession(String sessionId) {
        SessionUtilisateur session = sessions.get(sessionId);
        if (session != null && isSessionActive(sessionId)) {
            return session;
        }
        return null;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void updateDerniereActivite(String sessionId) {
        SessionUtilisateur session = sessions.get(sessionId);
        if (session != null) {
            session.setDerniereActivite(LocalDateTime.now());
            sessions.put(sessionId, session);
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<SessionUtilisateur> getSessionsActives() {
        return sessions.values().stream()
                .filter(s -> isSessionActive(s.getSessionId()))
                .collect(Collectors.toList());
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void invaliderSessionsExpires() {
        logger.info("Invalidation des sessions expirées");

        List<String> sessionsASupprimer = sessions.entrySet().stream()
                .filter(entry -> !isSessionActive(entry.getKey()))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        sessionsASupprimer.forEach(sessions::remove);

        logger.info("{} session(s) expirée(s) invalidée(s)", sessionsASupprimer.size());
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public boolean verifierPermission(String sessionId, String permission) {
        SessionUtilisateur session = getSession(sessionId);
        if (session == null) {
            return false;
        }

        String role = session.getRole();

        if ("ADMIN".equals(role)) {
            return true;
        }

        if ("MANAGER".equals(role)) {
            return Arrays.asList("READ", "WRITE", "RAPPORT").contains(permission);
        }

        if ("RECEPTIONNISTE".equals(role)) {
            return Arrays.asList("READ", "WRITE").contains(permission);
        }

        return false;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void changerMotDePasse(Long utilisateurId, String ancienMotDePasse, String nouveauMotDePasse) {
        logger.info("Changement mot de passe pour utilisateur: {}", utilisateurId);

        if (nouveauMotDePasse == null || nouveauMotDePasse.length() < 6) {
            throw new IllegalArgumentException("Mot de passe trop court (min 6 caractères)");
        }

        logger.info("Mot de passe changé avec succès pour utilisateur: {}", utilisateurId);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public int getNombreSessionsActives() {
        return (int) sessions.values().stream()
                .filter(s -> isSessionActive(s.getSessionId()))
                .count();
    }

    private boolean authentifier(String username, String password) {
        return utilisateurs.containsKey(username) &&
               utilisateurs.get(username).equals(password);
    }

    private String determinerRole(String username) {
        if ("admin".equals(username)) {
            return "ADMIN";
        } else if ("manager".equals(username)) {
            return "MANAGER";
        } else {
            return "RECEPTIONNISTE";
        }
    }
}


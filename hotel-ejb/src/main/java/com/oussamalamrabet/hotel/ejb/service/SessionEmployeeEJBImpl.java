package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.common.model.EmployeeUser;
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
public class SessionEmployeeEJBImpl implements SessionEmployeeEJB {

    private static final Logger logger = LoggerFactory.getLogger(SessionEmployeeEJBImpl.class);
    private static final int SESSION_TIMEOUT_MINUTES = 30;

    private static final Map<String, SessionUtilisateur> sessions = new ConcurrentHashMap<>();
    private static final Map<String, EmployeeUser> sessionUsers = new ConcurrentHashMap<>();

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public SessionUtilisateur creerSession(EmployeeUser user, String adresseIP) {
        logger.info("Création session pour: {}", user.getUsername());

        String sessionId = UUID.randomUUID().toString();

        SessionUtilisateur session = new SessionUtilisateur(
                sessionId,
                user.getId(),
                user.getUsername(),
                user.getRole().name()
        );
        session.setAdresseIP(adresseIP);

        sessions.put(sessionId, session);
        sessionUsers.put(sessionId, user);

        logger.info("Session créée: {}", sessionId);
        return session;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void terminerSession(String sessionId) {
        logger.info("Terminaison session: {}", sessionId);

        SessionUtilisateur session = sessions.remove(sessionId);
        sessionUsers.remove(sessionId);

        if (session != null) {
            long duree = ChronoUnit.MINUTES.between(session.getDateConnexion(), LocalDateTime.now());
            logger.info("Session terminée: {} (durée: {}min)", sessionId, duree);
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public boolean isSessionActive(String sessionId) {
        SessionUtilisateur session = sessions.get(sessionId);

        if (session == null) {
            return false;
        }

        long minutesInactives = ChronoUnit.MINUTES.between(
                session.getDerniereActivite(),
                LocalDateTime.now()
        );

        if (minutesInactives > SESSION_TIMEOUT_MINUTES) {
            logger.info("Session expirée: {} (inactivité: {}min)", sessionId, minutesInactives);
            terminerSession(sessionId);
            return false;
        }

        return true;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public SessionUtilisateur getSession(String sessionId) {
        if (!isSessionActive(sessionId)) {
            return null;
        }
        return sessions.get(sessionId);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void rafraichirSession(String sessionId) {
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
    public void nettoyerSessionsExpirees() {
        logger.info("Nettoyage des sessions expirées");

        List<String> sessionsASupprimer = new ArrayList<>();

        for (Map.Entry<String, SessionUtilisateur> entry : sessions.entrySet()) {
            if (!isSessionActive(entry.getKey())) {
                sessionsASupprimer.add(entry.getKey());
            }
        }

        sessionsASupprimer.forEach(this::terminerSession);

        logger.info("{} session(s) expirée(s) nettoyée(s)", sessionsASupprimer.size());
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public boolean verifierPermission(String sessionId, String permission) {
        if (!isSessionActive(sessionId)) {
            return false;
        }

        EmployeeUser user = sessionUsers.get(sessionId);
        return user != null && user.getRole().hasPermission(permission);
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public EmployeeUser getEmployeeUser(String sessionId) {
        if (!isSessionActive(sessionId)) {
            return null;
        }
        return sessionUsers.get(sessionId);
    }
}


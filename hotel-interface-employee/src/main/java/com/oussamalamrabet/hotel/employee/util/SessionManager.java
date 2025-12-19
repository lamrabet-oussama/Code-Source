package com.oussamalamrabet.hotel.employee.util;

import com.oussamalamrabet.hotel.common.model.EmployeeUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Timer;
import java.util.TimerTask;

public class SessionManager {

    private static final Logger logger = LoggerFactory.getLogger(SessionManager.class);
    private static final int SESSION_CHECK_INTERVAL = 60000; // 1 minute
    private static final int SESSION_TIMEOUT_MINUTES = 30;

    private static SessionManager instance;
    private EmployeeUser currentUser;
    private String sessionId;
    private LocalDateTime lastActivity;
    private Timer sessionCheckTimer;
    private SessionExpirationListener expirationListener;

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void login(EmployeeUser user, String sessionId) {
        this.currentUser = user;
        this.sessionId = sessionId;
        this.lastActivity = LocalDateTime.now();

        startSessionCheck();
        logger.info("Session démarrée pour: {}", user.getUsername());
    }

    public void login(EmployeeUser user) {
        this.login(user, generateSessionId());
    }

    private String generateSessionId() {
        return "SESSION_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 1000);
    }

    public void logout() {
        stopSessionCheck();
        this.currentUser = null;
        this.sessionId = null;
        this.lastActivity = null;
        logger.info("Session terminée");
    }

    public boolean isLoggedIn() {
        if (currentUser == null || sessionId == null) {
            return false;
        }

        if (isExpired()) {
            logger.warn("Session expirée pour: {}", currentUser.getUsername());
            handleSessionExpired();
            return false;
        }

        return true;
    }

    public void refreshActivity() {
        this.lastActivity = LocalDateTime.now();
    }

    private boolean isExpired() {
        if (lastActivity == null) {
            return true;
        }

        long minutesInactive = ChronoUnit.MINUTES.between(lastActivity, LocalDateTime.now());
        return minutesInactive >= SESSION_TIMEOUT_MINUTES;
    }

    private void startSessionCheck() {
        stopSessionCheck();

        sessionCheckTimer = new Timer(true);
        sessionCheckTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (isExpired()) {
                    logger.warn("Session expirée détectée");
                    handleSessionExpired();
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

    public EmployeeUser getCurrentUser() {
        return currentUser;
    }

    public String getSessionId() {
        return sessionId;
    }

    public boolean hasPermission(String permission) {
        if (!isLoggedIn()) {
            return false;
        }
        return currentUser.getRole().hasPermission(permission);
    }

    public boolean hasRole(String... roles) {
        if (!isLoggedIn()) {
            return false;
        }

        for (String role : roles) {
            if (currentUser.getRole().name().equals(role)) {
                return true;
            }
        }
        return false;
    }
}

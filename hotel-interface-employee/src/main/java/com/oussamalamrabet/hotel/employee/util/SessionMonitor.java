package com.oussamalamrabet.hotel.employee.util;

import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.util.Timer;
import java.util.TimerTask;

/**
 * Service de surveillance de session avec notifications utilisateur
 */
public class SessionMonitor {

    private static final int WARNING_THRESHOLD_MINUTES = 25; // Avertir 5 min avant expiration
    private static final int CHECK_INTERVAL = 60000; // Vérifier chaque minute

    private Timer monitorTimer;
    private SessionManager sessionManager;
    private boolean warningShown = false;

    public SessionMonitor(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    public void start() {
        stop();

        monitorTimer = new Timer(true);
        monitorTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                checkSessionStatus();
            }
        }, CHECK_INTERVAL, CHECK_INTERVAL);
    }

    public void stop() {
        if (monitorTimer != null) {
            monitorTimer.cancel();
            monitorTimer = null;
        }
        warningShown = false;
    }

    private void checkSessionStatus() {
        if (!sessionManager.isLoggedIn()) {
            return;
        }

        // Logique d'avertissement si proche de l'expiration
        // TODO: Implémenter si nécessaire
    }

    public void showSessionWarning() {
        if (!warningShown) {
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Avertissement Session");
                alert.setHeaderText("Votre session va bientôt expirer");
                alert.setContentText("Effectuez une action pour maintenir votre session active");
                alert.show();

                warningShown = true;
            });
        }
    }
}


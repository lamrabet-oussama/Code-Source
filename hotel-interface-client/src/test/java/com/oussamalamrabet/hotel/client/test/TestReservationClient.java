package com.oussamalamrabet.hotel.client.test;

import com.oussamalamrabet.hotel.client.ClientApplication;
import javafx.application.Application;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Test de l'interface de réservation client
 */
public class TestReservationClient {
    private static final Logger logger = LoggerFactory.getLogger(TestReservationClient.class);

    public static void main(String[] args) {
        logger.info("🧪 Test de l'interface de réservation client");
        logger.info("✓ Lancement de l'application client JavaFX...");

        try {
            // Lancer l'application JavaFX
            Application.launch(ClientApplication.class, args);
        } catch (Exception e) {
            logger.error("Erreur lors du test de l'interface client", e);
        }
    }
}

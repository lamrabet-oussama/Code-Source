package com.oussamalamrabet.hotel.client;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Application JavaFX pour l'interface client
 */
public class ClientApplication extends Application {
    private static final Logger logger = LoggerFactory.getLogger(ClientApplication.class);

    @Override
    public void start(Stage primaryStage) {
        try {
            logger.info("Démarrage de l'application client");

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/client-main.fxml"));
            Scene scene = new Scene(loader.load(), 500, 600);

            primaryStage.setTitle("Hôtel Royal - Interface Client");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();
            primaryStage.show();

            logger.info("Application client démarrée avec succès");
        } catch (Exception e) {
            logger.error("Erreur lors du démarrage de l'application", e);
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}

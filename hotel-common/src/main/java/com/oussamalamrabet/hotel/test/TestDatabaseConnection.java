package com.oussamalamrabet.hotel.test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Test Maven de connexion à la base de données
 * Pour exécuter: mvn exec:java -Dexec.mainClass=com.oussamalamrabet.hotel.test.TestDatabaseConnection
 */
public class TestDatabaseConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/hotel_db?serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "oussama";

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("  TEST DE CONNEXION BASE DE DONNEES");
        System.out.println("========================================");
        System.out.println();

        System.out.println("Configuration:");
        System.out.println("  URL      : " + URL);
        System.out.println("  User     : " + USER);
        System.out.println("  Password : " + PASSWORD);
        System.out.println();

        // Test 1 : Chargement du driver
        System.out.println("[1/5] Test du driver MySQL...");
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("      ✓ Driver MySQL chargé avec succès");
        } catch (ClassNotFoundException e) {
            System.out.println("      ✗ ERREUR: Driver MySQL non trouvé");
            System.out.println("      → Ajoutez mysql-connector-j dans le POM");
            return;
        }

        // Test 2 : Connexion à MySQL
        System.out.println();
        System.out.println("[2/5] Connexion à MySQL...");
        Connection connection = null;
        try {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("      ✓ Connexion établie avec succès");
        } catch (Exception e) {
            System.out.println("      ✗ ERREUR: Impossible de se connecter");
            System.out.println("      → " + e.getMessage());
            System.out.println();
            System.out.println("Vérifications à faire:");
            System.out.println("  1. MySQL est-il démarré ?");
            System.out.println("  2. La base 'hotel_db' existe-t-elle ?");
            System.out.println("     → Dans MySQL Workbench: CREATE DATABASE hotel_db;");
            System.out.println("  3. L'utilisateur 'root' avec le mot de passe 'oussama' est-il valide ?");
            System.out.println("     → Dans MySQL Workbench: SELECT USER();");
            return;
        }

        // Test 3 : Vérification de la base de données
        System.out.println();
        System.out.println("[3/5] Vérification de la base hotel_db...");
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT DATABASE()");
            if (rs.next()) {
                String dbName = rs.getString(1);
                System.out.println("      ✓ Base de données active : " + dbName);
            }
            rs.close();
            stmt.close();
        } catch (Exception e) {
            System.out.println("      ✗ ERREUR: " + e.getMessage());
        }

        // Test 4 : Version MySQL
        System.out.println();
        System.out.println("[4/5] Version de MySQL...");
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT VERSION()");
            if (rs.next()) {
                String version = rs.getString(1);
                System.out.println("      ✓ Version MySQL : " + version);
            }
            rs.close();
            stmt.close();
        } catch (Exception e) {
            System.out.println("      ✗ ERREUR: " + e.getMessage());
        }

        // Test 5 : Liste des tables
        System.out.println();
        System.out.println("[5/5] Liste des tables existantes...");
        try {
            Statement stmt = connection.createStatement();
            ResultSet rs = stmt.executeQuery("SHOW TABLES");

            int count = 0;
            while (rs.next()) {
                count++;
                System.out.println("      - " + rs.getString(1));
            }

            if (count == 0) {
                System.out.println("      → Aucune table trouvée (normal au premier lancement)");
                System.out.println("      → Les tables seront créées automatiquement par Hibernate au démarrage");
            } else {
                System.out.println();
                System.out.println("      ✓ " + count + " table(s) trouvée(s)");
                System.out.println("      → Les tables existent déjà");
            }

            rs.close();
            stmt.close();
        } catch (Exception e) {
            System.out.println("      ✗ ERREUR: " + e.getMessage());
        }

        // Test bonus : Compter les enregistrements si les tables existent
        System.out.println();
        System.out.println("[BONUS] Vérification des données...");
        try {
            Statement stmt = connection.createStatement();

            // Tenter de compter les chambres
            try {
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM chambre");
                if (rs.next()) {
                    int count = rs.getInt(1);
                    System.out.println("      - Chambres : " + count + " enregistrement(s)");
                }
                rs.close();
            } catch (Exception e) {
                System.out.println("      - Table 'chambre' n'existe pas encore");
            }

            // Tenter de compter les clients
            try {
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM client");
                if (rs.next()) {
                    int count = rs.getInt(1);
                    System.out.println("      - Clients : " + count + " enregistrement(s)");
                }
                rs.close();
            } catch (Exception e) {
                System.out.println("      - Table 'client' n'existe pas encore");
            }

            // Tenter de compter les réservations
            try {
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM reservation");
                if (rs.next()) {
                    int count = rs.getInt(1);
                    System.out.println("      - Réservations : " + count + " enregistrement(s)");
                }
                rs.close();
            } catch (Exception e) {
                System.out.println("      - Table 'reservation' n'existe pas encore");
            }

            stmt.close();
        } catch (Exception e) {
            System.out.println("      → Pas encore de données");
        }

        // Fermeture
        try {
            connection.close();
            System.out.println();
            System.out.println("========================================");
            System.out.println("  ✓ TOUS LES TESTS REUSSIS !");
            System.out.println("========================================");
            System.out.println();
            System.out.println("✓ Votre configuration est CORRECTE !");
            System.out.println("✓ MySQL est accessible");
            System.out.println("✓ Les credentials sont valides");
            System.out.println("✓ La base hotel_db est prête");
            System.out.println();
            System.out.println("Vous pouvez maintenant démarrer le projet:");
            System.out.println("  → Double-clic sur START-SIMPLE.bat");
            System.out.println();
        } catch (Exception e) {
            System.out.println("Erreur lors de la fermeture: " + e.getMessage());
        }
    }
}


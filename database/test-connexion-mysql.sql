-- ========================================
-- TEST DE CONNEXION ET CONFIGURATION
-- À exécuter dans MySQL Workbench
-- ========================================

-- Test 1 : Vérifier la version de MySQL
SELECT 'Test 1: Version MySQL' AS Test;
SELECT VERSION() AS Version_MySQL;

-- Test 2 : Vérifier l'utilisateur actuel
SELECT 'Test 2: Utilisateur connecté' AS Test;
SELECT USER() AS Utilisateur_Actuel, CURRENT_USER() AS Utilisateur_Courant;

-- Test 3 : Vérifier que la base hotel_db existe
SELECT 'Test 3: Existence de hotel_db' AS Test;
SHOW DATABASES LIKE 'hotel_db';

-- Si la base n'existe pas, la créer
CREATE DATABASE IF NOT EXISTS hotel_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Test 4 : Sélectionner la base
USE hotel_db;
SELECT 'Test 4: Base sélectionnée' AS Test;
SELECT DATABASE() AS Base_Active;

-- Test 5 : Lister les tables existantes
SELECT 'Test 5: Tables existantes' AS Test;
SHOW TABLES;

-- Test 6 : Vérifier les privilèges de l'utilisateur root
SELECT 'Test 6: Privilèges sur hotel_db' AS Test;
SHOW GRANTS FOR 'root'@'localhost';

-- Test 7 : Tester la création d'une table temporaire
SELECT 'Test 7: Test création table' AS Test;
CREATE TABLE IF NOT EXISTS test_connexion (
    id INT AUTO_INCREMENT PRIMARY KEY,
    message VARCHAR(100),
    date_test TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Insérer un enregistrement de test
INSERT INTO test_connexion (message) VALUES ('Test de connexion réussi !');

-- Lire l'enregistrement
SELECT * FROM test_connexion;

-- Supprimer la table de test
DROP TABLE test_connexion;

-- Test 8 : Configuration des variables importantes
SELECT 'Test 8: Configuration MySQL' AS Test;
SHOW VARIABLES LIKE 'character_set%';
SHOW VARIABLES LIKE 'collation%';
SHOW VARIABLES LIKE 'max_connections';

-- ========================================
-- RÉSULTAT ATTENDU
-- ========================================
-- Si tous les tests passent, vous verrez :
-- ✓ Version MySQL affichée
-- ✓ Utilisateur root@localhost affiché
-- ✓ Base hotel_db existe
-- ✓ Base hotel_db est active
-- ✓ Tables listées (vide si premier lancement)
-- ✓ Table test_connexion créée et supprimée
-- ✓ Variables de configuration affichées
--
-- Votre configuration est PRÊTE !
-- ========================================

SELECT '✓ TOUS LES TESTS REUSSIS !' AS Resultat;
SELECT 'Vous pouvez maintenant démarrer le projet Java' AS Message;


-- Script de création de la base de données hotel_db
-- Exécuter avec : mysql -u root -oussama < setup-database.sql

-- Créer la base de données si elle n'existe pas
CREATE DATABASE IF NOT EXISTS hotel_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

-- Sélectionner la base
USE hotel_db;

-- Message de succès
SELECT 'Base de données hotel_db créée avec succès!' AS Message;
SELECT 'Configuration: root / oussama' AS Configuration;

-- Afficher les bases de données
SHOW DATABASES;



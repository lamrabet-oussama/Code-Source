-- Script de création de la base de données pour le système de gestion d'hôtel

-- Création de la base de données
CREATE DATABASE IF NOT EXISTS hotel_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE hotel_db;

-- Table des chambres
CREATE TABLE IF NOT EXISTS chambres (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    numero VARCHAR(20) NOT NULL UNIQUE,
    type VARCHAR(50) NOT NULL,
    prix_par_nuit DECIMAL(10, 2) NOT NULL,
    capacite INT NOT NULL,
    statut VARCHAR(50) NOT NULL,
    description TEXT,
    etage INT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_statut (statut),
    INDEX idx_type (type)
) ENGINE=InnoDB;

-- Table des clients
CREATE TABLE IF NOT EXISTS clients (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    telephone VARCHAR(20),
    adresse TEXT,
    cin VARCHAR(20) UNIQUE,
    date_naissance DATE,
    nationalite VARCHAR(100),
    type_client VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_cin (cin),
    INDEX idx_nom (nom, prenom)
) ENGINE=InnoDB;

-- Table des réservations
CREATE TABLE IF NOT EXISTS reservations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    client_id BIGINT NOT NULL,
    chambre_id BIGINT NOT NULL,
    date_debut DATE NOT NULL,
    date_fin DATE NOT NULL,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    statut VARCHAR(50) NOT NULL,
    montant_total DECIMAL(10, 2) NOT NULL,
    nombre_personnes INT NOT NULL,
    commentaires TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (client_id) REFERENCES clients(id),
    FOREIGN KEY (chambre_id) REFERENCES chambres(id),
    INDEX idx_client (client_id),
    INDEX idx_chambre (chambre_id),
    INDEX idx_dates (date_debut, date_fin),
    INDEX idx_statut (statut)
) ENGINE=InnoDB;

-- Table des paiements
CREATE TABLE IF NOT EXISTS paiements (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    reservation_id BIGINT NOT NULL,
    montant DECIMAL(10, 2) NOT NULL,
    date_paiement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    mode_paiement VARCHAR(50) NOT NULL,
    statut VARCHAR(50) NOT NULL,
    reference VARCHAR(100) UNIQUE,
    commentaires TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (reservation_id) REFERENCES reservations(id),
    INDEX idx_reservation (reservation_id),
    INDEX idx_reference (reference),
    INDEX idx_statut (statut)
) ENGINE=InnoDB;

-- Table des factures
CREATE TABLE IF NOT EXISTS factures (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    numero VARCHAR(50) NOT NULL UNIQUE,
    reservation_id BIGINT NOT NULL,
    date_emission TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    montant_total DECIMAL(10, 2) NOT NULL,
    montant_paye DECIMAL(10, 2) DEFAULT 0,
    montant_restant DECIMAL(10, 2) NOT NULL,
    statut VARCHAR(50) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (reservation_id) REFERENCES reservations(id),
    INDEX idx_numero (numero),
    INDEX idx_reservation (reservation_id),
    INDEX idx_statut (statut)
) ENGINE=InnoDB;

-- Table des lignes de facture
CREATE TABLE IF NOT EXISTS lignes_facture (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    facture_id BIGINT NOT NULL,
    description VARCHAR(255) NOT NULL,
    quantite INT NOT NULL,
    prix_unitaire DECIMAL(10, 2) NOT NULL,
    montant_total DECIMAL(10, 2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (facture_id) REFERENCES factures(id) ON DELETE CASCADE,
    INDEX idx_facture (facture_id)
) ENGINE=InnoDB;

-- Table des utilisateurs (pour l'authentification)
CREATE TABLE IF NOT EXISTS utilisateurs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    role VARCHAR(50) NOT NULL,
    actif BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB;

-- Insertion de données de test

-- Chambres
INSERT INTO chambres (numero, type, prix_par_nuit, capacite, statut, description, etage) VALUES
('101', 'SIMPLE', 500.00, 1, 'DISPONIBLE', 'Chambre simple confortable avec vue sur le jardin', 1),
('102', 'SIMPLE', 500.00, 1, 'DISPONIBLE', 'Chambre simple avec balcon', 1),
('201', 'DOUBLE', 800.00, 2, 'DISPONIBLE', 'Chambre double spacieuse avec lit king-size', 2),
('202', 'DOUBLE', 800.00, 2, 'OCCUPEE', 'Chambre double avec vue sur la mer', 2),
('301', 'SUITE', 1500.00, 4, 'DISPONIBLE', 'Suite luxueuse avec salon séparé', 3),
('302', 'SUITE_DELUXE', 2000.00, 4, 'DISPONIBLE', 'Suite deluxe avec jacuzzi et terrasse privée', 3),
('401', 'FAMILIALE', 1200.00, 5, 'DISPONIBLE', 'Chambre familiale avec deux chambres séparées', 4);

-- Clients
INSERT INTO clients (nom, prenom, email, telephone, adresse, cin, date_naissance, nationalite, type_client) VALUES
('Alami', 'Mohammed', 'mohammed.alami@email.com', '0612345678', '123 Rue Mohammed V, Casablanca', 'AB123456', '1985-05-15', 'Marocaine', 'STANDARD'),
('Benali', 'Fatima', 'fatima.benali@email.com', '0623456789', '456 Avenue Hassan II, Rabat', 'CD789012', '1990-08-20', 'Marocaine', 'VIP'),
('Martin', 'Jean', 'jean.martin@email.com', '0634567890', '789 Boulevard Zerktouni, Casablanca', 'EF345678', '1982-03-10', 'Française', 'STANDARD'),
('El Idrissi', 'Karim', 'karim.elidrissi@email.com', '0645678901', '321 Rue de la Liberté, Marrakech', 'GH901234', '1995-11-25', 'Marocaine', 'ENTREPRISE');

-- Utilisateurs (employés) - mot de passe: "password123" hashé
INSERT INTO utilisateurs (username, password_hash, nom, prenom, email, role) VALUES
('admin', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Admin', 'System', 'admin@hotel.com', 'ADMIN'),
('receptionniste1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Tazi', 'Sara', 'sara.tazi@hotel.com', 'RECEPTIONNISTE'),
('manager1', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Benjelloun', 'Ahmed', 'ahmed.benjelloun@hotel.com', 'MANAGER');

-- Réservations (exemple)
INSERT INTO reservations (client_id, chambre_id, date_debut, date_fin, statut, montant_total, nombre_personnes, commentaires) VALUES
(2, 4, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 3 DAY), 'EN_COURS', 2400.00, 2, 'Client VIP - Prévoir upgrade si disponible'),
(1, 1, DATE_ADD(CURDATE(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 7 DAY), 'CONFIRMEE', 1000.00, 1, 'Arrivée tardive prévue'),
(3, 5, DATE_ADD(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 15 DAY), 'CONFIRMEE', 7500.00, 3, 'Lune de miel - Prévoir décoration');

-- Vues pour les statistiques
CREATE OR REPLACE VIEW v_statistiques_journalieres AS
SELECT
    CURDATE() as date_stat,
    COUNT(DISTINCT c.id) as nombre_chambres_total,
    SUM(CASE WHEN c.statut = 'DISPONIBLE' THEN 1 ELSE 0 END) as chambres_disponibles,
    SUM(CASE WHEN c.statut = 'OCCUPEE' THEN 1 ELSE 0 END) as chambres_occupees,
    COUNT(DISTINCT r.id) as reservations_jour,
    COUNT(DISTINCT cl.id) as clients_jour
FROM chambres c
LEFT JOIN reservations r ON c.id = r.chambre_id
    AND CURDATE() BETWEEN r.date_debut AND r.date_fin
LEFT JOIN clients cl ON r.client_id = cl.id;

-- Procédure stockée pour calculer le taux d'occupation
DELIMITER //
CREATE PROCEDURE sp_calculer_taux_occupation(
    IN p_date_debut DATE,
    IN p_date_fin DATE,
    OUT p_taux_occupation DECIMAL(5,2)
)
BEGIN
    DECLARE total_chambres INT;
    DECLARE total_nuits INT;
    DECLARE nuits_occupees INT;

    SELECT COUNT(*) INTO total_chambres FROM chambres;

    SET total_nuits = DATEDIFF(p_date_fin, p_date_debut) * total_chambres;

    SELECT SUM(DATEDIFF(
        LEAST(date_fin, p_date_fin),
        GREATEST(date_debut, p_date_debut)
    )) INTO nuits_occupees
    FROM reservations
    WHERE statut IN ('CONFIRMEE', 'EN_COURS')
        AND date_debut < p_date_fin
        AND date_fin > p_date_debut;

    SET p_taux_occupation = (nuits_occupees / total_nuits) * 100;
END //
DELIMITER ;

-- Index supplémentaires pour les performances
CREATE INDEX idx_reservation_dates ON reservations(date_debut, date_fin, statut);
CREATE INDEX idx_paiement_date ON paiements(date_paiement);
CREATE INDEX idx_facture_date ON factures(date_emission);

-- Afficher un résumé
SELECT 'Base de données créée avec succès!' as Message;
SELECT COUNT(*) as 'Nombre de chambres' FROM chambres;
SELECT COUNT(*) as 'Nombre de clients' FROM clients;
SELECT COUNT(*) as 'Nombre de réservations' FROM reservations;


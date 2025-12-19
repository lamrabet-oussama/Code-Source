-- Script pour remplir la base de données hotel_db
USE hotel_db;

-- Vider les tables existantes (dans le bon ordre pour respecter les contraintes)
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE lignes_facture;
TRUNCATE TABLE factures;
TRUNCATE TABLE paiements;
TRUNCATE TABLE reservations;
TRUNCATE TABLE clients;
TRUNCATE TABLE chambres;
TRUNCATE TABLE utilisateurs;
SET FOREIGN_KEY_CHECKS = 1;

-- Insertion des chambres
INSERT INTO chambres (numero, type, prix_par_nuit, capacite, statut, description, etage) VALUES
('101', 'SIMPLE', 450.00, 1, 'DISPONIBLE', 'Chambre simple avec vue sur jardin', 1),
('102', 'SIMPLE', 450.00, 1, 'DISPONIBLE', 'Chambre simple confortable', 1),
('103', 'SIMPLE', 450.00, 1, 'MAINTENANCE', 'Chambre en maintenance', 1),
('201', 'DOUBLE', 750.00, 2, 'DISPONIBLE', 'Chambre double spacieuse', 2),
('202', 'DOUBLE', 750.00, 2, 'OCCUPEE', 'Chambre double premium', 2),
('203', 'DOUBLE', 750.00, 2, 'DISPONIBLE', 'Chambre double avec balcon', 2),
('301', 'SUITE', 1200.00, 3, 'DISPONIBLE', 'Suite avec salon séparé', 3),
('302', 'SUITE', 1200.00, 3, 'DISPONIBLE', 'Suite avec vue panoramique', 3),
('401', 'SUITE_DELUXE', 1800.00, 4, 'DISPONIBLE', 'Suite deluxe avec jacuzzi', 4),
('402', 'FAMILIALE', 1000.00, 5, 'DISPONIBLE', 'Chambre familiale avec kitchenette', 4);

-- Insertion des clients
INSERT INTO clients (nom, prenom, email, telephone, adresse, cin, date_naissance, nationalite, type_client) VALUES
('Alami', 'Mohammed', 'mohammed.alami@email.com', '+212612345678', '123 Rue Mohammed V, Casablanca', 'AB123456', '1985-05-15', 'Marocaine', 'STANDARD'),
('Benali', 'Fatima', 'fatima.benali@email.com', '+212623456789', '456 Avenue Hassan II, Rabat', 'CD789012', '1990-08-20', 'Marocaine', 'VIP'),
('Martin', 'Jean', 'jean.martin@email.com', '+33634567890', '789 Boulevard Zerktouni, Paris', 'EF345678', '1982-03-10', 'Française', 'STANDARD'),
('El Idrissi', 'Karim', 'karim.elidrissi@email.com', '+212645678901', '321 Rue de la Liberté, Marrakech', 'GH901234', '1995-11-25', 'Marocaine', 'ENTREPRISE'),
('Smith', 'Sarah', 'sarah.smith@email.com', '+1555123456', '456 Main Street, New York', 'US567890', '1988-12-05', 'Américaine', 'VIP'),
('Tazi', 'Omar', 'omar.tazi@email.com', '+212656789012', '789 Avenue des FAR, Fès', 'IJ234567', '1992-07-18', 'Marocaine', 'STANDARD'),
('García', 'Maria', 'maria.garcia@email.com', '+34667890123', 'Calle Mayor 123, Madrid', 'ES678901', '1987-09-30', 'Espagnole', 'STANDARD');

-- Insertion des utilisateurs (employés) - mot de passe hashé pour "password123"
INSERT INTO utilisateurs (username, password_hash, nom, prenom, email, role, actif) VALUES
('admin', 'password123', 'Admin', 'System', 'admin@hotel.com', 'ADMIN', TRUE),
('receptionniste1', 'password123', 'Tazi', 'Sara', 'sara.tazi@hotel.com', 'RECEPTIONNISTE', TRUE),
('manager1', 'password123', 'Benjelloun', 'Ahmed', 'ahmed.benjelloun@hotel.com', 'MANAGER', TRUE),
('receptionniste2', 'password123', 'Alaoui', 'Zineb', 'zineb.alaoui@hotel.com', 'RECEPTIONNISTE', TRUE),
('maintenance1', 'password123', 'Benkirane', 'Hassan', 'hassan.benkirane@hotel.com', 'MAINTENANCE', TRUE);

-- Insertion des réservations
INSERT INTO reservations (client_id, chambre_id, date_debut, date_fin, statut, montant_total, nombre_personnes, commentaires) VALUES
(2, 5, '2025-12-01', '2025-12-05', 'EN_COURS', 3000.00, 2, 'Client VIP - Service premium requis'),
(1, 1, '2025-12-10', '2025-12-12', 'CONFIRMEE', 900.00, 1, 'Arrivée prévue en soirée'),
(3, 7, '2025-12-15', '2025-12-20', 'CONFIRMEE', 6000.00, 3, 'Voyage d affaires - facture société'),
(4, 4, '2025-12-08', '2025-12-11', 'CONFIRMEE', 2250.00, 2, 'Réservation entreprise'),
(5, 9, '2025-12-20', '2025-12-25', 'CONFIRMEE', 9000.00, 4, 'Vacances de fin d année - suite premium'),
(6, 2, '2025-12-06', '2025-12-08', 'CONFIRMEE', 900.00, 1, 'Week-end détente'),
(7, 6, '2025-12-12', '2025-12-14', 'CONFIRMEE', 1500.00, 2, 'Court séjour touristique');

-- Insertion des paiements
INSERT INTO paiements (reservation_id, montant, mode_paiement, statut, reference, commentaires) VALUES
(1, 1500.00, 'CARTE_CREDIT', 'VALIDE', 'PAY001', 'Acompte 50% - Client VIP'),
(2, 900.00, 'ESPECES', 'VALIDE', 'PAY002', 'Paiement intégral à l arrivée'),
(3, 3000.00, 'VIREMENT', 'VALIDE', 'PAY003', 'Paiement entreprise - 50% acompte'),
(4, 2250.00, 'CARTE_CREDIT', 'VALIDE', 'PAY004', 'Paiement intégral'),
(5, 4500.00, 'CARTE_CREDIT', 'VALIDE', 'PAY005', 'Acompte 50% - Suite deluxe');

-- Insertion des factures
INSERT INTO factures (numero, reservation_id, montant_total, montant_paye, montant_restant, statut) VALUES
('FAC-2025-001', 1, 3000.00, 1500.00, 1500.00, 'PARTIELLEMENT_PAYEE'),
('FAC-2025-002', 2, 900.00, 900.00, 0.00, 'PAYEE'),
('FAC-2025-003', 3, 6000.00, 3000.00, 3000.00, 'PARTIELLEMENT_PAYEE'),
('FAC-2025-004', 4, 2250.00, 2250.00, 0.00, 'PAYEE'),
('FAC-2025-005', 5, 9000.00, 4500.00, 4500.00, 'PARTIELLEMENT_PAYEE');

-- Insertion des lignes de facture
INSERT INTO lignes_facture (facture_id, description, quantite, prix_unitaire, montant_total) VALUES
(1, 'Chambre Double - 4 nuits', 4, 750.00, 3000.00),
(2, 'Chambre Simple - 2 nuits', 2, 450.00, 900.00),
(3, 'Suite - 5 nuits', 5, 1200.00, 6000.00),
(4, 'Chambre Double - 3 nuits', 3, 750.00, 2250.00),
(5, 'Suite Deluxe - 5 nuits', 5, 1800.00, 9000.00);

-- Affichage des statistiques
SELECT '=== STATISTIQUES DE LA BASE DE DONNÉES ===' as Info;
SELECT COUNT(*) as 'Nombre de chambres' FROM chambres;
SELECT COUNT(*) as 'Nombre de clients' FROM clients;
SELECT COUNT(*) as 'Nombre de réservations' FROM reservations;
SELECT COUNT(*) as 'Nombre de paiements' FROM paiements;
SELECT COUNT(*) as 'Nombre de factures' FROM factures;
SELECT COUNT(*) as 'Nombre d utilisateurs' FROM utilisateurs;

SELECT '=== RÉPARTITION DES CHAMBRES PAR STATUT ===' as Info;
SELECT statut, COUNT(*) as nombre FROM chambres GROUP BY statut;

SELECT '=== RÉSERVATIONS PAR STATUT ===' as Info;
SELECT statut, COUNT(*) as nombre FROM reservations GROUP BY statut;

SELECT 'Base de données remplie avec succès!' as Message;

package com.oussamalamrabet.hotel.employee.service;

import com.oussamalamrabet.hotel.common.model.EmployeeUser;
import com.oussamalamrabet.hotel.common.model.Role;
import com.oussamalamrabet.hotel.employee.util.SessionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Service d'authentification pour les employés de l'hôtel.
 * Gère la validation des credentials et la création des sessions utilisateur.
 */
public class AuthenticationService {

    private static final Logger logger = LoggerFactory.getLogger(AuthenticationService.class);
    private static AuthenticationService instance;

    // Base de données simulée des utilisateurs (en production, ceci viendrait d'une vraie base de données)
    private final Map<String, EmployeeUser> users;

    private AuthenticationService() {
        this.users = new HashMap<>();
        initializeDefaultUsers();
    }

    public static synchronized AuthenticationService getInstance() {
        if (instance == null) {
            instance = new AuthenticationService();
        }
        return instance;
    }

    /**
     * Authentifie un utilisateur avec username et password
     * @param username nom d'utilisateur
     * @param password mot de passe
     * @return EmployeeUser si l'authentification réussit, null sinon
     */
    public EmployeeUser authenticate(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            logger.warn("Tentative d'authentification avec des credentials vides");
            return null;
        }

        String normalizedUsername = username.trim().toLowerCase();
        EmployeeUser user = users.get(normalizedUsername);

        if (user == null) {
            logger.warn("Utilisateur introuvable: {}", normalizedUsername);
            return null;
        }

        if (!user.isActif()) {
            logger.warn("Tentative de connexion avec un compte inactif: {}", normalizedUsername);
            return null;
        }

        if (validatePassword(password, user.getPassword())) {
            // Mise à jour de la dernière connexion
            user.setDernièreConnexion(LocalDateTime.now());
            logger.info("Authentification réussie pour: {}", normalizedUsername);
            return user;
        } else {
            logger.warn("Mot de passe incorrect pour: {}", normalizedUsername);
            return null;
        }
    }

    /**
     * Effectue la connexion complète d'un utilisateur
     * @param username nom d'utilisateur
     * @param password mot de passe
     * @return true si la connexion réussit, false sinon
     */
    public boolean login(String username, String password) {
        EmployeeUser user = authenticate(username, password);

        if (user != null) {
            SessionManager sessionManager = SessionManager.getInstance();
            sessionManager.login(user);
            logger.info("Session créée pour l'utilisateur: {}", user.getUsername());
            return true;
        }

        return false;
    }

    /**
     * Déconnecte l'utilisateur courant
     */
    public void logout() {
        SessionManager sessionManager = SessionManager.getInstance();
        if (sessionManager.isLoggedIn()) {
            EmployeeUser currentUser = sessionManager.getCurrentUser();
            logger.info("Déconnexion de l'utilisateur: {}", currentUser.getUsername());
        }
        sessionManager.logout();
    }

    /**
     * Vérifie si l'utilisateur courant est connecté
     * @return true si connecté, false sinon
     */
    public boolean isLoggedIn() {
        return SessionManager.getInstance().isLoggedIn();
    }

    /**
     * Récupère l'utilisateur actuellement connecté
     * @return EmployeeUser ou null si aucun utilisateur connecté
     */
    public EmployeeUser getCurrentUser() {
        SessionManager sessionManager = SessionManager.getInstance();
        return sessionManager.isLoggedIn() ? sessionManager.getCurrentUser() : null;
    }

    /**
     * Vérifie si l'utilisateur courant a une permission spécifique
     * @param permission la permission à vérifier
     * @return true si l'utilisateur a la permission, false sinon
     */
    public boolean hasPermission(String permission) {
        EmployeeUser currentUser = getCurrentUser();
        return currentUser != null && currentUser.hasPermission(permission);
    }

    /**
     * Vérifie si l'utilisateur courant a un rôle spécifique
     * @param roleName le nom du rôle à vérifier
     * @return true si l'utilisateur a le rôle, false sinon
     */
    public boolean hasRole(String roleName) {
        EmployeeUser currentUser = getCurrentUser();
        return currentUser != null && currentUser.hasRole(roleName);
    }

    /**
     * Valide un mot de passe (en production, on utiliserait un hash sécurisé)
     * @param inputPassword mot de passe saisi
     * @param storedPassword mot de passe stocké
     * @return true si les mots de passe correspondent
     */
    private boolean validatePassword(String inputPassword, String storedPassword) {
        // En production, on utiliserait BCrypt ou un autre algorithme de hashage sécurisé
        return inputPassword.equals(storedPassword);
    }

    /**
     * Initialise les utilisateurs par défaut pour les tests
     */
    private void initializeDefaultUsers() {
        // Administrateur
        EmployeeUser admin = createUser(1L, "admin", "admin123", "Admin", "Système",
                                       "admin@hotel.com", "0123456789", createAdminRole());
        users.put("admin", admin);

        // Réceptionniste
        EmployeeUser receptionniste = createUser(2L, "receptionniste", "recep123", "Réceptionniste", "Hôtel",
                                                "receptionniste@hotel.com", "0123456788", createReceptionnisteRole());
        users.put("receptionniste", receptionniste);

        // Manager
        EmployeeUser manager = createUser(3L, "manager", "manager123", "Manager", "Hôtel",
                                         "manager@hotel.com", "0123456787", createManagerRole());
        users.put("manager", manager);

        logger.info("Utilisateurs par défaut initialisés: {} comptes", users.size());
    }

    /**
     * Crée un utilisateur avec les paramètres donnés
     */
    private EmployeeUser createUser(Long id, String username, String password, String prenom, String nom,
                                   String email, String telephone, Role role) {
        EmployeeUser user = new EmployeeUser(username, prenom, nom, email);
        user.setId(id);
        user.setPassword(password);
        user.setTelephone(telephone);
        user.setRole(role);
        user.setActif(true);
        return user;
    }

    /**
     * Crée le rôle administrateur
     */
    private Role createAdminRole() {
        Role adminRole = new Role("ADMIN", "Administrateur");
        adminRole.setId(1L);
        adminRole.setDescription("Accès complet au système de gestion hôtelière");
        return adminRole;
    }

    /**
     * Crée le rôle réceptionniste
     */
    private Role createReceptionnisteRole() {
        Role receptionnisteRole = new Role("RECEPTIONNISTE", "Réceptionniste");
        receptionnisteRole.setId(2L);
        receptionnisteRole.setDescription("Gestion des clients, réservations et chambres");
        return receptionnisteRole;
    }

    /**
     * Crée le rôle manager
     */
    private Role createManagerRole() {
        Role managerRole = new Role("MANAGER", "Manager");
        managerRole.setId(3L);
        managerRole.setDescription("Gestion complète sauf administration système");
        return managerRole;
    }

    /**
     * Ajoute un nouvel utilisateur (pour l'administration)
     * @param user l'utilisateur à ajouter
     * @return true si ajouté avec succès, false si l'utilisateur existe déjà
     */
    public boolean addUser(EmployeeUser user) {
        if (user == null || user.getUsername() == null) {
            return false;
        }

        String normalizedUsername = user.getUsername().trim().toLowerCase();
        if (users.containsKey(normalizedUsername)) {
            logger.warn("Tentative d'ajout d'un utilisateur existant: {}", normalizedUsername);
            return false;
        }

        users.put(normalizedUsername, user);
        logger.info("Nouvel utilisateur ajouté: {}", normalizedUsername);
        return true;
    }

    /**
     * Met à jour un utilisateur existant
     * @param user l'utilisateur à mettre à jour
     * @return true si mis à jour avec succès, false sinon
     */
    public boolean updateUser(EmployeeUser user) {
        if (user == null || user.getUsername() == null) {
            return false;
        }

        String normalizedUsername = user.getUsername().trim().toLowerCase();
        if (!users.containsKey(normalizedUsername)) {
            logger.warn("Tentative de mise à jour d'un utilisateur inexistant: {}", normalizedUsername);
            return false;
        }

        users.put(normalizedUsername, user);
        logger.info("Utilisateur mis à jour: {}", normalizedUsername);
        return true;
    }

    /**
     * Récupère un utilisateur par son nom d'utilisateur
     * @param username le nom d'utilisateur
     * @return EmployeeUser ou null si non trouvé
     */
    public EmployeeUser getUserByUsername(String username) {
        if (username == null) {
            return null;
        }
        return users.get(username.trim().toLowerCase());
    }
}

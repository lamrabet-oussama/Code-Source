package com.oussamalamrabet.hotel.common.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class EmployeeUser implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String password; // En production, ceci devrait être hashé
    private String prenom;
    private String nom;
    private String email;
    private String telephone;
    private Role role;
    private boolean actif = true;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;
    private LocalDateTime dernièreConnexion;

    public EmployeeUser() {
        this.dateCreation = LocalDateTime.now();
        this.dateModification = LocalDateTime.now();
    }

    public EmployeeUser(String username, String prenom, String nom, String email) {
        this();
        this.username = username;
        this.prenom = prenom;
        this.nom = nom;
        this.email = email;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateModification() {
        return dateModification;
    }

    public void setDateModification(LocalDateTime dateModification) {
        this.dateModification = dateModification;
    }

    public LocalDateTime getDernièreConnexion() {
        return dernièreConnexion;
    }

    public void setDernièreConnexion(LocalDateTime dernièreConnexion) {
        this.dernièreConnexion = dernièreConnexion;
    }

    // Méthodes utilitaires
    public String getNomComplet() {
        return (prenom != null ? prenom : "") + " " + (nom != null ? nom : "");
    }

    public boolean hasPermission(String permission) {
        return role != null && role.hasPermission(permission);
    }

    public boolean hasRole(String roleName) {
        return role != null && roleName.equals(role.getNom());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EmployeeUser)) return false;
        EmployeeUser that = (EmployeeUser) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return getNomComplet() + " (" + username + ")";
    }
}

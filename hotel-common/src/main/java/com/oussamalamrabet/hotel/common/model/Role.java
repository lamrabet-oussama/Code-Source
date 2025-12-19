package com.oussamalamrabet.hotel.common.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Role implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String nom;
    private String libelle;
    private String description;
    private boolean actif = true;
    private LocalDateTime dateCreation;
    private LocalDateTime dateModification;

    public Role() {
        this.dateCreation = LocalDateTime.now();
        this.dateModification = LocalDateTime.now();
    }

    public Role(String nom, String libelle) {
        this();
        this.nom = nom;
        this.libelle = libelle;
    }

    // Getters et Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    // Méthodes utilitaires
    public boolean hasPermission(String permission) {
        // Logique simple : l'admin a toutes les permissions
        if ("ADMIN".equals(this.nom)) {
            return true;
        }

        // Pour d'autres rôles, on peut implémenter une logique plus complexe
        switch (this.nom) {
            case "RECEPTIONNISTE":
                return permission.equals("CLIENTS") || permission.equals("RESERVATIONS") || permission.equals("CHAMBRES");
            case "MANAGER":
                return permission.equals("CLIENTS") || permission.equals("RESERVATIONS") ||
                       permission.equals("CHAMBRES") || permission.equals("RAPPORT") || permission.equals("FACTURES");
            default:
                return false;
        }
    }

    public String name() {
        return this.nom;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Role)) return false;
        Role role = (Role) o;
        return id != null && id.equals(role.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }

    @Override
    public String toString() {
        return libelle != null ? libelle : nom;
    }
}

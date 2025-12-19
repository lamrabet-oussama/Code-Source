package com.oussamalamrabet.hotel.ejb.model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class SessionUtilisateur implements Serializable {
    private static final long serialVersionUID = 1L;

    private String sessionId;
    private Long utilisateurId;
    private String username;
    private String role;
    private LocalDateTime dateConnexion;
    private LocalDateTime derniereActivite;
    private String adresseIP;

    public SessionUtilisateur() {}

    public SessionUtilisateur(String sessionId, Long utilisateurId, String username, String role) {
        this.sessionId = sessionId;
        this.utilisateurId = utilisateurId;
        this.username = username;
        this.role = role;
        this.dateConnexion = LocalDateTime.now();
        this.derniereActivite = LocalDateTime.now();
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public Long getUtilisateurId() {
        return utilisateurId;
    }

    public void setUtilisateurId(Long utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public LocalDateTime getDateConnexion() {
        return dateConnexion;
    }

    public void setDateConnexion(LocalDateTime dateConnexion) {
        this.dateConnexion = dateConnexion;
    }

    public LocalDateTime getDerniereActivite() {
        return derniereActivite;
    }

    public void setDerniereActivite(LocalDateTime derniereActivite) {
        this.derniereActivite = derniereActivite;
    }

    public String getAdresseIP() {
        return adresseIP;
    }

    public void setAdresseIP(String adresseIP) {
        this.adresseIP = adresseIP;
    }
}


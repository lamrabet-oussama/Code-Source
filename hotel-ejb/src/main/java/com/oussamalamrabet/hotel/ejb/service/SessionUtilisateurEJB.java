package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.ejb.model.SessionUtilisateur;

import jakarta.ejb.Local;
import java.util.List;

@Local
public interface SessionUtilisateurEJB {

    SessionUtilisateur login(String username, String password, String adresseIP);

    void logout(String sessionId);

    boolean isSessionActive(String sessionId);

    SessionUtilisateur getSession(String sessionId);

    void updateDerniereActivite(String sessionId);

    List<SessionUtilisateur> getSessionsActives();

    void invaliderSessionsExpires();

    boolean verifierPermission(String sessionId, String permission);

    void changerMotDePasse(Long utilisateurId, String ancienMotDePasse, String nouveauMotDePasse);

    int getNombreSessionsActives();
}


package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.common.model.EmployeeUser;
import com.oussamalamrabet.hotel.ejb.model.SessionUtilisateur;

import jakarta.ejb.Local;
import java.util.List;

@Local
public interface SessionEmployeeEJB {

    SessionUtilisateur creerSession(EmployeeUser user, String adresseIP);

    void terminerSession(String sessionId);

    boolean isSessionActive(String sessionId);

    SessionUtilisateur getSession(String sessionId);

    void rafraichirSession(String sessionId);

    List<SessionUtilisateur> getSessionsActives();

    void nettoyerSessionsExpirees();

    boolean verifierPermission(String sessionId, String permission);

    EmployeeUser getEmployeeUser(String sessionId);
}


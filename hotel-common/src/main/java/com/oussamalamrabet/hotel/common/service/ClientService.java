package com.oussamalamrabet.hotel.common.service;

import com.oussamalamrabet.hotel.common.model.Client;
import com.oussamalamrabet.hotel.common.model.TypeClient;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Interface RMI pour la gestion des clients (GestionClientsRMI)
 */
public interface ClientService extends Remote {

    // ========== CRUD OPERATIONS ==========

    Client enregistrerClient(Client client) throws RemoteException;

    Client modifierClient(Client client) throws RemoteException;

    void supprimerClient(Long id) throws RemoteException;

    Client getClientById(Long id) throws RemoteException;

    List<Client> getAllClients() throws RemoteException;

    // ========== RECHERCHE ==========

    List<Client> rechercherClientParNom(String nom) throws RemoteException;

    List<Client> rechercherClientParPrenom(String prenom) throws RemoteException;

    List<Client> rechercherClientParNomComplet(String nom, String prenom) throws RemoteException;

    Client getClientByEmail(String email) throws RemoteException;

    Client getClientByCin(String cin) throws RemoteException;

    List<Client> rechercherClientParTelephone(String telephone) throws RemoteException;

    List<Client> rechercherClientParNationalite(String nationalite) throws RemoteException;

    // ========== FILTRAGE ==========

    List<Client> getClientsByType(TypeClient type) throws RemoteException;

    List<Client> getClientsActifs() throws RemoteException;

    List<Client> getClientsVIP() throws RemoteException;

    // ========== VALIDATION ==========

    boolean emailExiste(String email) throws RemoteException;

    boolean cinExiste(String cin) throws RemoteException;

    boolean validerClient(Client client) throws RemoteException;

    // ========== GESTION TYPE CLIENT ==========

    Client changerTypeClient(Long id, TypeClient nouveauType) throws RemoteException;

    void promouvoirClientVIP(Long id) throws RemoteException;

    // ========== STATISTIQUES ==========

    long compterClientsParType(TypeClient type) throws RemoteException;

    long compterTotalClients() throws RemoteException;

    List<Client> getTopClientsParReservations(int limit) throws RemoteException;
}

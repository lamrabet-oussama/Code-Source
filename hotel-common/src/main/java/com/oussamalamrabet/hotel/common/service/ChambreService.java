package com.oussamalamrabet.hotel.common.service;

import com.oussamalamrabet.hotel.common.model.Chambre;
import com.oussamalamrabet.hotel.common.model.StatutChambre;
import com.oussamalamrabet.hotel.common.model.TypeChambre;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;

/**
 * Interface RMI pour la gestion des chambres (GestionChambresRMI)
 */
public interface ChambreService extends Remote {

    // ========== CRUD OPERATIONS ==========

    /**
     * Créer une nouvelle chambre
     */
    Chambre creerChambre(Chambre chambre) throws RemoteException;

    /**
     * Mettre à jour une chambre existante
     */
    Chambre modifierChambre(Chambre chambre) throws RemoteException;

    /**
     * Supprimer une chambre
     */
    void supprimerChambre(Long id) throws RemoteException;

    /**
     * Récupérer une chambre par son ID
     */
    Chambre getChambreById(Long id) throws RemoteException;

    /**
     * Récupérer toutes les chambres
     */
    List<Chambre> getAllChambres() throws RemoteException;

    // ========== RECHERCHE ET FILTRAGE ==========

    /**
     * Récupérer les chambres par type
     */
    List<Chambre> getChambresByType(TypeChambre type) throws RemoteException;

    /**
     * Récupérer les chambres par statut
     */
    List<Chambre> getChambresByStatut(StatutChambre statut) throws RemoteException;

    /**
     * Récupérer les chambres par étage
     */
    List<Chambre> getChambresByEtage(int etage) throws RemoteException;

    /**
     * Récupérer les chambres par capacité minimale
     */
    List<Chambre> getChambresByCapacite(int capaciteMin) throws RemoteException;

    /**
     * Rechercher des chambres par critère
     */
    List<Chambre> rechercherChambres(String critere) throws RemoteException;

    // ========== DISPONIBILITE ==========

    /**
     * Récupérer les chambres disponibles
     */
    List<Chambre> getChambresDisponibles() throws RemoteException;

    /**
     * Récupérer les chambres disponibles pour une période
     */
    List<Chambre> getChambresDisponiblesPourPeriode(LocalDate dateDebut, LocalDate dateFin) throws RemoteException;

    /**
     * Vérifier la disponibilité d'une chambre pour une période
     */
    boolean verifierDisponibiliteChambre(Long chambreId, LocalDate dateDebut, LocalDate dateFin) throws RemoteException;

    /**
     * Récupérer le nombre de chambres disponibles
     */
    int getNombreChambresDisponibles() throws RemoteException;

    /**
     * Récupérer le nombre de chambres disponibles par type
     */
    int getNombreChambresDisponiblesParType(TypeChambre type) throws RemoteException;

    // ========== GESTION STATUT ==========

    /**
     * Changer le statut d'une chambre
     */
    Chambre changerStatutChambre(Long id, StatutChambre nouveauStatut) throws RemoteException;

    /**
     * Marquer une chambre comme occupée
     */
    void marquerChambreOccupee(Long id) throws RemoteException;

    /**
     * Marquer une chambre comme disponible
     */
    void marquerChambreDisponible(Long id) throws RemoteException;

    /**
     * Marquer une chambre en maintenance
     */
    void marquerChambreMaintenance(Long id) throws RemoteException;

    // ========== STATISTIQUES ==========

    /**
     * Compter le nombre de chambres par statut
     */
    long compterChambresParStatut(StatutChambre statut) throws RemoteException;

    /**
     * Compter le nombre de chambres par type
     */
    long compterChambresParType(TypeChambre type) throws RemoteException;

    /**
     * Récupérer le taux d'occupation
     */
    double getTauxOccupation() throws RemoteException;
}

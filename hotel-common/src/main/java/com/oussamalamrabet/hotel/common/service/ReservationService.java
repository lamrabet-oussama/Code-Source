package com.oussamalamrabet.hotel.common.service;

import com.oussamalamrabet.hotel.common.model.Reservation;
import com.oussamalamrabet.hotel.common.model.StatutReservation;
import com.oussamalamrabet.hotel.common.model.Chambre;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.io.Serializable;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

/**
 * Interface RMI pour la gestion des réservations (GestionReservationsRMI)
 */
public interface ReservationService extends Remote {

    // ========== CRUD OPERATIONS ==========

    Reservation creerReservation(Reservation reservation) throws RemoteException;

    Reservation modifierReservation(Reservation reservation) throws RemoteException;

    void supprimerReservation(Long id) throws RemoteException;

    Reservation getReservationById(Long id) throws RemoteException;

    List<Reservation> getAllReservations() throws RemoteException;

    // ========== GESTION STATUT ==========

    void annulerReservation(Long id) throws RemoteException;

    Reservation confirmerReservation(Long id) throws RemoteException;

    Reservation demarrerReservation(Long id) throws RemoteException;

    Reservation terminerReservation(Long id) throws RemoteException;

    Reservation changerStatutReservation(Long id, StatutReservation nouveauStatut) throws RemoteException;

    // ========== RECHERCHE ET FILTRAGE ==========

    List<Reservation> getReservationsByClient(Long clientId) throws RemoteException;

    List<Reservation> getReservationsByChambre(Long chambreId) throws RemoteException;

    List<Reservation> getReservationsByStatut(StatutReservation statut) throws RemoteException;

    List<Reservation> getReservationsPourPeriode(LocalDate dateDebut, LocalDate dateFin) throws RemoteException;

    List<Reservation> getReservationsEnCours() throws RemoteException;

    List<Reservation> getReservationsAVenir() throws RemoteException;

    List<Reservation> getReservationsPassees() throws RemoteException;

    List<Reservation> getReservationsParDate(LocalDate date) throws RemoteException;

    List<Reservation> getReservationsAujourdhui() throws RemoteException;

    // ========== DISPONIBILITE ==========

    boolean verifierDisponibilite(Long chambreId, LocalDate dateDebut, LocalDate dateFin) throws RemoteException;

    List<Chambre> getChambresDisponiblesPourReservation(LocalDate dateDebut, LocalDate dateFin) throws RemoteException;

    boolean verifierConflitReservation(Long chambreId, LocalDate dateDebut, LocalDate dateFin, Long reservationIdAExclure) throws RemoteException;

    List<LocalDate> getDatesOccupeesChambre(Long chambreId, LocalDate dateDebut, LocalDate dateFin) throws RemoteException;

    // ========== CALCULS ==========

    BigDecimal calculerMontantReservation(Long chambreId, LocalDate dateDebut, LocalDate dateFin) throws RemoteException;

    int calculerNombreNuits(LocalDate dateDebut, LocalDate dateFin) throws RemoteException;

    BigDecimal calculerMontantTotal(Reservation reservation) throws RemoteException;

    // ========== VALIDATION ==========

    boolean validerReservation(Reservation reservation) throws RemoteException;

    boolean validerDates(LocalDate dateDebut, LocalDate dateFin) throws RemoteException;

    boolean validerCapacite(Long chambreId, int nombrePersonnes) throws RemoteException;

    // ========== CHECK-IN / CHECK-OUT ==========

    Reservation effectuerCheckIn(Long id) throws RemoteException;

    Reservation effectuerCheckOut(Long id) throws RemoteException;

    List<Reservation> getReservationsPourCheckInAujourdhui() throws RemoteException;

    List<Reservation> getReservationsPourCheckOutAujourdhui() throws RemoteException;

    // ========== STATISTIQUES ==========

    long compterReservationsParStatut(StatutReservation statut) throws RemoteException;

    long compterReservationsPourPeriode(LocalDate dateDebut, LocalDate dateFin) throws RemoteException;

    long compterReservationsClient(Long clientId) throws RemoteException;

    BigDecimal calculerRevenuTotalPeriode(LocalDate dateDebut, LocalDate dateFin) throws RemoteException;

    double calculerTauxOccupationPeriode(LocalDate dateDebut, LocalDate dateFin) throws RemoteException;

    // ========== NOUVELLES MÉTHODES POUR VALIDATION ET GESTION DES CONFLITS ==========

    /**
     * Vérifier la disponibilité d'une chambre pour une période donnée
     */
    boolean verifierDisponibiliteChambre(Long chambreId, LocalDate dateDebut, LocalDate dateFin) throws RemoteException;

    /**
     * Obtenir les réservations conflictuelles pour une période donnée
     */
    List<Reservation> getReservationsConflictuelles(Long chambreId, LocalDate dateDebut, LocalDate dateFin) throws RemoteException;

    /**
     * Créer une réservation avec validation complète et gestion d'erreurs détaillée
     */
    Reservation creerReservationAvecValidation(Reservation reservation) throws RemoteException;

    /**
     * Modifier une réservation avec validation des conflits
     */
    Reservation modifierReservationAvecValidation(Reservation nouvelleReservation) throws RemoteException;

    /**
     * Annuler une réservation avec validation des règles business
     */
    Reservation annulerReservationAvecValidation(Long id, String motifAnnulation) throws RemoteException;
}

package com.oussamalamrabet.hotel.rmi.server.service;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.common.service.ReservationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class GestionReservationsRMIImpl extends UnicastRemoteObject implements ReservationService {
    private static final Logger logger = LoggerFactory.getLogger(GestionReservationsRMIImpl.class);
    private static final long serialVersionUID = 1L;

    private final Map<Long, Reservation> reservations = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public GestionReservationsRMIImpl() throws RemoteException {
        super();
        logger.info("GestionReservationsRMIImpl initialisé");
        initialiserDonneesTest();
    }

    private void initialiserDonneesTest() {
        try {
            // Création de clients de test (correspond aux clients créés dans GestionClientsRMIImpl)
            Client client1 = Client.builder()
                    .id(1L).nom("Alami").prenom("Mohammed")
                    .email("mohammed.alami@email.com")
                    .build();

            Client client2 = Client.builder()
                    .id(2L).nom("Benali").prenom("Fatima")
                    .email("fatima.benali@email.com")
                    .build();

            // Création de chambres de test
            Chambre chambre101 = Chambre.builder()
                    .id(1L).numero("101").etage(1)
                    .type(TypeChambre.SIMPLE)
                    .capacite(2).prixParNuit(BigDecimal.valueOf(250.0))
                    .build();

            Chambre chambre201 = Chambre.builder()
                    .id(2L).numero("201").etage(2)
                    .type(TypeChambre.DOUBLE)
                    .capacite(3).prixParNuit(BigDecimal.valueOf(350.0))
                    .build();

            Chambre chambre301 = Chambre.builder()
                    .id(3L).numero("301").etage(3)
                    .type(TypeChambre.SUITE)
                    .capacite(4).prixParNuit(BigDecimal.valueOf(500.0))
                    .build();

            // Réservations pour Mohammed Alami
            ajouterReservationTest(Reservation.builder()
                    .client(client1)
                    .chambre(chambre101)
                    .dateDebut(LocalDate.now().minusDays(30))
                    .dateFin(LocalDate.now().minusDays(27))
                    .statut(StatutReservation.TERMINEE)
                    .montantTotal(BigDecimal.valueOf(750.0)) // 3 nuits × 250 MAD
                    .nombrePersonnes(2)
                    .dateCreation(LocalDateTime.now().minusDays(35))
                    .commentaires("Séjour d'affaires")
                    .build());

            ajouterReservationTest(Reservation.builder()
                    .client(client1)
                    .chambre(chambre201)
                    .dateDebut(LocalDate.now().plusDays(15))
                    .dateFin(LocalDate.now().plusDays(18))
                    .statut(StatutReservation.CONFIRMEE)
                    .montantTotal(BigDecimal.valueOf(1050.0)) // 3 nuits × 350 MAD
                    .nombrePersonnes(2)
                    .dateCreation(LocalDateTime.now().minusDays(5))
                    .commentaires("Réservation confirmée")
                    .build());

            // Réservations pour Fatima Benali (client VIP)
            ajouterReservationTest(Reservation.builder()
                    .client(client2)
                    .chambre(chambre301)
                    .dateDebut(LocalDate.now().minusDays(15))
                    .dateFin(LocalDate.now().minusDays(12))
                    .statut(StatutReservation.TERMINEE)
                    .montantTotal(BigDecimal.valueOf(1500.0)) // 3 nuits × 500 MAD
                    .nombrePersonnes(2)
                    .dateCreation(LocalDateTime.now().minusDays(20))
                    .commentaires("Séjour VIP - Service premium")
                    .build());

            ajouterReservationTest(Reservation.builder()
                    .client(client2)
                    .chambre(chambre301)
                    .dateDebut(LocalDate.now().plusDays(30))
                    .dateFin(LocalDate.now().plusDays(35))
                    .statut(StatutReservation.CONFIRMEE)
                    .montantTotal(BigDecimal.valueOf(2500.0)) // 5 nuits × 500 MAD
                    .nombrePersonnes(4)
                    .dateCreation(LocalDateTime.now().minusDays(2))
                    .commentaires("Réservation suite VIP - Famille")
                    .build());

            // Réservation annulée pour test
            ajouterReservationTest(Reservation.builder()
                    .client(client1)
                    .chambre(chambre201)
                    .dateDebut(LocalDate.now().plusDays(5))
                    .dateFin(LocalDate.now().plusDays(7))
                    .statut(StatutReservation.ANNULEE)
                    .montantTotal(BigDecimal.valueOf(700.0)) // 2 nuits × 350 MAD
                    .nombrePersonnes(2)
                    .dateCreation(LocalDateTime.now().minusDays(10))
                    .commentaires("Annulée par le client")
                    .build());

            logger.info("✓ Données de test réservations créées: {} réservations", reservations.size());

        } catch (Exception e) {
            logger.error("Erreur initialisation données test réservations", e);
        }
    }

    private void ajouterReservationTest(Reservation reservation) {
        Long id = idGenerator.getAndIncrement();
        reservation.setId(id);
        reservations.put(id, reservation);
    }

    @Override
    public synchronized Reservation creerReservation(Reservation reservation) throws RemoteException {
        logger.info("Création réservation pour client ID: {}", reservation.getClient().getId());

        if (!validerReservation(reservation)) {
            throw new RemoteException("Réservation invalide");
        }

        if (!verifierDisponibilite(reservation.getChambre().getId(),
                reservation.getDateDebut(),
                reservation.getDateFin())) {
            throw new RemoteException("Chambre non disponible pour cette période");
        }

        reservation.setId(idGenerator.getAndIncrement());
        reservation.setDateCreation(LocalDateTime.now());
        reservation.setStatut(StatutReservation.EN_ATTENTE);

        BigDecimal montant = calculerMontantReservation(
                reservation.getChambre().getId(),
                reservation.getDateDebut(),
                reservation.getDateFin()
        );
        reservation.setMontantTotal(montant);

        reservations.put(reservation.getId(), reservation);
        return reservation;
    }

    @Override
    public synchronized Reservation modifierReservation(Reservation reservation) throws RemoteException {
        logger.info("Modification réservation ID: {}", reservation.getId());
        if (!reservations.containsKey(reservation.getId())) {
            throw new RemoteException("Réservation non trouvée: " + reservation.getId());
        }

        if (!verifierConflitReservation(
                reservation.getChambre().getId(),
                reservation.getDateDebut(),
                reservation.getDateFin(),
                reservation.getId())) {
            throw new RemoteException("Conflit avec une autre réservation");
        }

        reservations.put(reservation.getId(), reservation);
        return reservation;
    }

    @Override
    public synchronized void supprimerReservation(Long id) throws RemoteException {
        logger.info("Suppression réservation ID: {}", id);
        if (!reservations.containsKey(id)) {
            throw new RemoteException("Réservation non trouvée: " + id);
        }
        reservations.remove(id);
    }

    @Override
    public Reservation getReservationById(Long id) throws RemoteException {
        logger.debug("Récupération réservation ID: {}", id);
        Reservation reservation = reservations.get(id);
        if (reservation == null) {
            throw new RemoteException("Réservation non trouvée: " + id);
        }
        return reservation;
    }

    @Override
    public List<Reservation> getAllReservations() throws RemoteException {
        logger.debug("Récupération toutes réservations: {}", reservations.size());
        return new ArrayList<>(reservations.values());
    }

    @Override
    public synchronized void annulerReservation(Long id) throws RemoteException {
        logger.info("Annulation réservation ID: {}", id);
        changerStatutReservation(id, StatutReservation.ANNULEE);
    }

    @Override
    public synchronized Reservation confirmerReservation(Long id) throws RemoteException {
        logger.info("Confirmation réservation ID: {}", id);
        return changerStatutReservation(id, StatutReservation.CONFIRMEE);
    }

    @Override
    public synchronized Reservation demarrerReservation(Long id) throws RemoteException {
        logger.info("Démarrage réservation ID: {}", id);
        return changerStatutReservation(id, StatutReservation.EN_COURS);
    }

    @Override
    public synchronized Reservation terminerReservation(Long id) throws RemoteException {
        logger.info("Terminaison réservation ID: {}", id);
        return changerStatutReservation(id, StatutReservation.TERMINEE);
    }

    @Override
    public synchronized Reservation changerStatutReservation(Long id, StatutReservation nouveauStatut) throws RemoteException {
        Reservation reservation = getReservationById(id);
        reservation.setStatut(nouveauStatut);
        return modifierReservation(reservation);
    }

    @Override
    public List<Reservation> getReservationsByClient(Long clientId) throws RemoteException {
        return reservations.values().stream()
                .filter(r -> r.getClient().getId().equals(clientId))
                .collect(Collectors.toList());
    }

    /**
     * Vérifier la disponibilité d'une chambre pour une période donnée
     * avec gestion avancée des conflits
     */
    @Override
    public boolean verifierDisponibiliteChambre(Long chambreId, LocalDate dateDebut, LocalDate dateFin) throws RemoteException {
        logger.debug("Vérification disponibilité chambre {} du {} au {}", chambreId, dateDebut, dateFin);

        // Validation des paramètres
        if (chambreId == null || dateDebut == null || dateFin == null) {
            throw new RemoteException("Paramètres invalides pour la vérification de disponibilité");
        }

        if (dateDebut.isAfter(dateFin) || dateDebut.equals(dateFin)) {
            throw new RemoteException("La date de début doit être antérieure à la date de fin");
        }

        if (dateDebut.isBefore(LocalDate.now())) {
            throw new RemoteException("Impossible de réserver dans le passé");
        }

        return verifierConflitReservation(chambreId, dateDebut, dateFin, null);
    }

    /**
     * Obtenir les réservations conflictuelles pour une période donnée
     */
    @Override
    public List<Reservation> getReservationsConflictuelles(Long chambreId, LocalDate dateDebut, LocalDate dateFin) throws RemoteException {
        return reservations.values().stream()
                .filter(r -> r.getChambre().getId().equals(chambreId))
                .filter(r -> r.getStatut() != StatutReservation.ANNULEE)
                .filter(r -> !(r.getDateFin().isBefore(dateDebut) || r.getDateDebut().isAfter(dateFin)))
                .collect(Collectors.toList());
    }

    /**
     * Créer une réservation avec validation complète et gestion d'erreurs détaillée
     */
    @Override
    public synchronized Reservation creerReservationAvecValidation(Reservation reservation) throws RemoteException {
        logger.info("Création réservation avec validation complète");

        // Validation des données obligatoires
        if (reservation.getClient() == null || reservation.getClient().getId() == null) {
            throw new RemoteException("Client requis pour créer une réservation");
        }

        if (reservation.getChambre() == null || reservation.getChambre().getId() == null) {
            throw new RemoteException("Chambre requise pour créer une réservation");
        }

        // Vérification de disponibilité avec messages détaillés
        List<Reservation> conflits = getReservationsConflictuelles(
                reservation.getChambre().getId(),
                reservation.getDateDebut(),
                reservation.getDateFin()
        );

        if (!conflits.isEmpty()) {
            StringBuilder message = new StringBuilder("Chambre non disponible pour cette période.\n");
            message.append("Conflits détectés:\n");
            for (Reservation conflit : conflits) {
                message.append("- Réservation #").append(conflit.getId())
                        .append(" du ").append(conflit.getDateDebut())
                        .append(" au ").append(conflit.getDateFin())
                        .append(" (Client: ").append(conflit.getClient().getNom()).append(")\n");
            }
            throw new RemoteException(message.toString());
        }

        // Création de la réservation
        reservation.setId(idGenerator.getAndIncrement());
        reservation.setDateCreation(LocalDateTime.now());
        reservation.setStatut(StatutReservation.EN_ATTENTE);

        // Calcul du montant
        BigDecimal montant = calculerMontantReservation(
                reservation.getChambre().getId(),
                reservation.getDateDebut(),
                reservation.getDateFin()
        );
        reservation.setMontantTotal(montant);

        reservations.put(reservation.getId(), reservation);

        logger.info("✓ Réservation #{} créée avec succès - Client: {} - Chambre: {} - Montant: {} MAD",
                reservation.getId(),
                reservation.getClient().getNom(),
                reservation.getChambre().getNumero(),
                montant);

        return reservation;
    }

    /**
     * Modifier une réservation avec validation des conflits
     */
    @Override
    public synchronized Reservation modifierReservationAvecValidation(Reservation nouvelleReservation) throws RemoteException {
        logger.info("Modification réservation #{} avec validation", nouvelleReservation.getId());

        Reservation ancienneReservation = getReservationById(nouvelleReservation.getId());

        // Vérifier si on peut modifier selon le statut
        if (ancienneReservation.getStatut() == StatutReservation.TERMINEE) {
            throw new RemoteException("Impossible de modifier une réservation terminée");
        }

        if (ancienneReservation.getStatut() == StatutReservation.ANNULEE) {
            throw new RemoteException("Impossible de modifier une réservation annulée");
        }

        // Si changement de chambre ou de dates, vérifier les conflits
        boolean chambreChange = !ancienneReservation.getChambre().getId().equals(nouvelleReservation.getChambre().getId());
        boolean datesChangent = !ancienneReservation.getDateDebut().equals(nouvelleReservation.getDateDebut()) ||
                !ancienneReservation.getDateFin().equals(nouvelleReservation.getDateFin());

        if (chambreChange || datesChangent) {
            List<Reservation> conflits = getReservationsConflictuelles(
                    nouvelleReservation.getChambre().getId(),
                    nouvelleReservation.getDateDebut(),
                    nouvelleReservation.getDateFin()
            ).stream()
                    .filter(r -> !r.getId().equals(nouvelleReservation.getId())) // Exclure la réservation courante
                    .collect(Collectors.toList());

            if (!conflits.isEmpty()) {
                throw new RemoteException("Modification impossible: conflits détectés avec d'autres réservations");
            }
        }

        // Recalculer le montant si nécessaire
        if (chambreChange || datesChangent) {
            BigDecimal nouveauMontant = calculerMontantReservation(
                    nouvelleReservation.getChambre().getId(),
                    nouvelleReservation.getDateDebut(),
                    nouvelleReservation.getDateFin()
            );
            nouvelleReservation.setMontantTotal(nouveauMontant);
        }

        reservations.put(nouvelleReservation.getId(), nouvelleReservation);

        logger.info("✓ Réservation #{} modifiée avec succès", nouvelleReservation.getId());
        return nouvelleReservation;
    }

    /**
     * Annuler une réservation avec validation des règles business
     */
    @Override
    public synchronized Reservation annulerReservationAvecValidation(Long id, String motifAnnulation) throws RemoteException {
        logger.info("Annulation réservation #{} - Motif: {}", id, motifAnnulation);

        Reservation reservation = getReservationById(id);

        // Règles d'annulation
        if (reservation.getStatut() == StatutReservation.TERMINEE) {
            throw new RemoteException("Impossible d'annuler une réservation terminée");
        }

        if (reservation.getStatut() == StatutReservation.ANNULEE) {
            throw new RemoteException("Réservation déjà annulée");
        }

        // Vérifier le délai d'annulation (exemple: 24h avant)
        LocalDate limiteAnnulation = reservation.getDateDebut().minusDays(1);
        if (LocalDate.now().isAfter(limiteAnnulation)) {
            throw new RemoteException("Délai d'annulation dépassé. Annulation possible jusqu'à 24h avant l'arrivée");
        }

        reservation.setStatut(StatutReservation.ANNULEE);
        reservation.setCommentaires(
                (reservation.getCommentaires() != null ? reservation.getCommentaires() + "\n" : "") +
                        "ANNULÉE le " + LocalDate.now() + " - Motif: " + motifAnnulation
        );

        reservations.put(id, reservation);

        logger.info("✓ Réservation #{} annulée avec succès", id);
        return reservation;
    }

    // ========== IMPLÉMENTATION DES MÉTHODES MANQUANTES ==========

    @Override
    public List<Reservation> getReservationsByChambre(Long chambreId) throws RemoteException {
        logger.debug("Récupération réservations pour chambre ID: {}", chambreId);
        return reservations.values().stream()
                .filter(r -> r.getChambre().getId().equals(chambreId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Reservation> getReservationsByStatut(StatutReservation statut) throws RemoteException {
        logger.debug("Récupération réservations par statut: {}", statut);
        return reservations.values().stream()
                .filter(r -> r.getStatut() == statut)
                .collect(Collectors.toList());
    }

    @Override
    public List<Reservation> getReservationsPourPeriode(LocalDate dateDebut, LocalDate dateFin) throws RemoteException {
        logger.debug("Récupération réservations pour période: {} - {}", dateDebut, dateFin);
        return reservations.values().stream()
                .filter(r -> !(r.getDateFin().isBefore(dateDebut) || r.getDateDebut().isAfter(dateFin)))
                .collect(Collectors.toList());
    }

    @Override
    public List<Reservation> getReservationsEnCours() throws RemoteException {
        return getReservationsByStatut(StatutReservation.EN_COURS);
    }

    @Override
    public List<Reservation> getReservationsAVenir() throws RemoteException {
        LocalDate aujourd = LocalDate.now();
        return reservations.values().stream()
                .filter(r -> r.getDateDebut().isAfter(aujourd))
                .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE)
                .collect(Collectors.toList());
    }

    @Override
    public List<Reservation> getReservationsPassees() throws RemoteException {
        LocalDate aujourd = LocalDate.now();
        return reservations.values().stream()
                .filter(r -> r.getDateFin().isBefore(aujourd))
                .collect(Collectors.toList());
    }

    @Override
    public List<Reservation> getReservationsParDate(LocalDate date) throws RemoteException {
        return reservations.values().stream()
                .filter(r -> !r.getDateDebut().isAfter(date) && !r.getDateFin().isBefore(date))
                .collect(Collectors.toList());
    }

    @Override
    public List<Reservation> getReservationsAujourdhui() throws RemoteException {
        return getReservationsParDate(LocalDate.now());
    }

    @Override
    public boolean verifierDisponibilite(Long chambreId, LocalDate dateDebut, LocalDate dateFin) throws RemoteException {
        return verifierConflitReservation(chambreId, dateDebut, dateFin, null);
    }

    @Override
    public List<Chambre> getChambresDisponiblesPourReservation(LocalDate dateDebut, LocalDate dateFin) throws RemoteException {
        // Cette méthode nécessiterait l'accès au service des chambres
        // Pour l'instant, on retourne une liste vide
        logger.warn("getChambresDisponiblesPourReservation non implémentée - nécessite accès au service chambres");
        return new ArrayList<>();
    }

    @Override
    public boolean verifierConflitReservation(Long chambreId, LocalDate dateDebut, LocalDate dateFin, Long reservationIdAExclure) throws RemoteException {
        return reservations.values().stream()
                .filter(r -> r.getChambre().getId().equals(chambreId))
                .filter(r -> r.getStatut() != StatutReservation.ANNULEE)
                .filter(r -> reservationIdAExclure == null || !r.getId().equals(reservationIdAExclure))
                .noneMatch(r -> !(r.getDateFin().isBefore(dateDebut) || r.getDateDebut().isAfter(dateFin)));
    }

    @Override
    public List<LocalDate> getDatesOccupeesChambre(Long chambreId, LocalDate dateDebut, LocalDate dateFin) throws RemoteException {
        List<LocalDate> datesOccupees = new ArrayList<>();

        List<Reservation> reservationsChambre = getReservationsByChambre(chambreId).stream()
                .filter(r -> r.getStatut() != StatutReservation.ANNULEE)
                .collect(Collectors.toList());

        for (Reservation reservation : reservationsChambre) {
            LocalDate debut = reservation.getDateDebut().isAfter(dateDebut) ? reservation.getDateDebut() : dateDebut;
            LocalDate fin = reservation.getDateFin().isBefore(dateFin) ? reservation.getDateFin() : dateFin;

            LocalDate current = debut;
            while (!current.isAfter(fin)) {
                if (!datesOccupees.contains(current)) {
                    datesOccupees.add(current);
                }
                current = current.plusDays(1);
            }
        }

        return datesOccupees;
    }

    @Override
    public BigDecimal calculerMontantReservation(Long chambreId, LocalDate dateDebut, LocalDate dateFin) throws RemoteException {
        // Simulation du calcul - dans un vrai projet, récupérer le prix de la chambre
        long nombreNuits = ChronoUnit.DAYS.between(dateDebut, dateFin);
        BigDecimal prixParNuit = BigDecimal.valueOf(250.0); // Prix par défaut

        // Ajuster selon le type de chambre (simulation)
        if (chambreId == 2L) prixParNuit = BigDecimal.valueOf(350.0); // Double
        if (chambreId == 3L) prixParNuit = BigDecimal.valueOf(500.0); // Suite

        return prixParNuit.multiply(BigDecimal.valueOf(nombreNuits));
    }

    @Override
    public int calculerNombreNuits(LocalDate dateDebut, LocalDate dateFin) throws RemoteException {
        return (int) ChronoUnit.DAYS.between(dateDebut, dateFin);
    }

    @Override
    public BigDecimal calculerMontantTotal(Reservation reservation) throws RemoteException {
        return calculerMontantReservation(
                reservation.getChambre().getId(),
                reservation.getDateDebut(),
                reservation.getDateFin()
        );
    }

    @Override
    public boolean validerReservation(Reservation reservation) throws RemoteException {
        if (reservation == null) return false;
        if (reservation.getClient() == null || reservation.getClient().getId() == null) return false;
        if (reservation.getChambre() == null || reservation.getChambre().getId() == null) return false;
        if (reservation.getDateDebut() == null || reservation.getDateFin() == null) return false;
        if (reservation.getDateDebut().isAfter(reservation.getDateFin())) return false;
        if (reservation.getDateDebut().isBefore(LocalDate.now())) return false;
        return true;
    }

    @Override
    public boolean validerDates(LocalDate dateDebut, LocalDate dateFin) throws RemoteException {
        if (dateDebut == null || dateFin == null) return false;
        if (dateDebut.isAfter(dateFin) || dateDebut.equals(dateFin)) return false;
        return !dateDebut.isBefore(LocalDate.now());
    }

    @Override
    public boolean validerCapacite(Long chambreId, int nombrePersonnes) throws RemoteException {
        // Simulation - dans un vrai projet, récupérer la capacité de la chambre
        int capaciteMax = 2; // Capacité par défaut
        if (chambreId == 2L) capaciteMax = 3; // Double
        if (chambreId == 3L) capaciteMax = 4; // Suite

        return nombrePersonnes > 0 && nombrePersonnes <= capaciteMax;
    }

    @Override
    public Reservation effectuerCheckIn(Long id) throws RemoteException {
        logger.info("Check-in réservation ID: {}", id);
        return changerStatutReservation(id, StatutReservation.EN_COURS);
    }

    @Override
    public Reservation effectuerCheckOut(Long id) throws RemoteException {
        logger.info("Check-out réservation ID: {}", id);
        return changerStatutReservation(id, StatutReservation.TERMINEE);
    }

    @Override
    public List<Reservation> getReservationsPourCheckInAujourdhui() throws RemoteException {
        LocalDate aujourd = LocalDate.now();
        return reservations.values().stream()
                .filter(r -> r.getDateDebut().equals(aujourd))
                .filter(r -> r.getStatut() == StatutReservation.CONFIRMEE)
                .collect(Collectors.toList());
    }

    @Override
    public List<Reservation> getReservationsPourCheckOutAujourdhui() throws RemoteException {
        LocalDate aujourd = LocalDate.now();
        return reservations.values().stream()
                .filter(r -> r.getDateFin().equals(aujourd))
                .filter(r -> r.getStatut() == StatutReservation.EN_COURS)
                .collect(Collectors.toList());
    }

    @Override
    public long compterReservationsParStatut(StatutReservation statut) throws RemoteException {
        return reservations.values().stream()
                .filter(r -> r.getStatut() == statut)
                .count();
    }

    @Override
    public long compterReservationsPourPeriode(LocalDate dateDebut, LocalDate dateFin) throws RemoteException {
        return getReservationsPourPeriode(dateDebut, dateFin).size();
    }

    @Override
    public long compterReservationsClient(Long clientId) throws RemoteException {
        return getReservationsByClient(clientId).size();
    }

    @Override
    public BigDecimal calculerRevenuTotalPeriode(LocalDate dateDebut, LocalDate dateFin) throws RemoteException {
        return getReservationsPourPeriode(dateDebut, dateFin).stream()
                .filter(r -> r.getStatut() != StatutReservation.ANNULEE)
                .map(Reservation::getMontantTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public double calculerTauxOccupationPeriode(LocalDate dateDebut, LocalDate dateFin) throws RemoteException {
        long totalNuits = ChronoUnit.DAYS.between(dateDebut, dateFin);
        long totalChambres = 10; // Simulation - nombre total de chambres dans l'hôtel
        long totalNuitesPossibles = totalNuits * totalChambres;

        long nuitesOccupees = getReservationsPourPeriode(dateDebut, dateFin).stream()
                .filter(r -> r.getStatut() != StatutReservation.ANNULEE)
                .mapToLong(r -> ChronoUnit.DAYS.between(r.getDateDebut(), r.getDateFin()))
                .sum();

        return totalNuitesPossibles > 0 ? (double) nuitesOccupees / totalNuitesPossibles * 100.0 : 0.0;
    }

}
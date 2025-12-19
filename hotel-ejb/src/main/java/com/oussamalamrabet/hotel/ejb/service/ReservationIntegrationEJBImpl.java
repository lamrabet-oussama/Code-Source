package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.common.model.*;

import com.oussamalamrabet.hotel.ejb.integration.RMIServiceManager;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Stateless
@TransactionAttribute(TransactionAttributeType.REQUIRED)
public class ReservationIntegrationEJBImpl implements ReservationIntegrationEJB {

    private static final Logger logger = LoggerFactory.getLogger(ReservationIntegrationEJBImpl.class);

    @EJB
    private RMIServiceManager rmiServiceManager;

    @EJB
    private PaiementServiceImpl paiementService;

    @EJB
    private FacturationServiceImpl facturationService;

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public Reservation creerReservationComplete(Long clientId, Long chambreId, LocalDate dateDebut, LocalDate dateFin) {
        logger.info("Création réservation complète: client={}, chambre={}, {} à {}",
                clientId, chambreId, dateDebut, dateFin);

        try {
            var gestionChambresRMI = rmiServiceManager.getGestionChambresRMI();
            var gestionClientsRMI = rmiServiceManager.getGestionClientsRMI();
            var gestionReservationsRMI = rmiServiceManager.getGestionReservationsRMI();

            // Récupérer client et chambre via RMI
            Client client = gestionClientsRMI.getClientById(clientId);
            if (client == null) {
                throw new IllegalArgumentException("Client non trouvé: " + clientId);
            }

            Chambre chambre = gestionChambresRMI.getChambreById(chambreId);
            if (chambre == null) {
                throw new IllegalArgumentException("Chambre non trouvée: " + chambreId);
            }

            // Vérifier disponibilité via RMI
            if (!gestionReservationsRMI.verifierDisponibilite(chambreId, dateDebut, dateFin)) {
                throw new IllegalStateException("Chambre non disponible pour cette période");
            }

            // Créer la réservation via RMI
            Reservation reservation = Reservation.builder()
                    .client(client)
                    .chambre(chambre)
                    .dateDebut(dateDebut)
                    .dateFin(dateFin)
                    .nombrePersonnes(2)
                    .statut(StatutReservation.EN_ATTENTE)
                    .build();

            reservation = gestionReservationsRMI.creerReservation(reservation);

            // Marquer chambre occupée via RMI
            gestionChambresRMI.marquerChambreOccupee(chambreId);

            // Générer facture via EJB avec TVA 20%
            Facture facture;
            try {
                facture = facturationService.genererFacture(reservation, BigDecimal.valueOf(0.20));
            } catch (Exception e) {
                logger.error("Erreur lors de la génération de facture", e);
                throw new RuntimeException("Erreur lors de la génération de facture", e);
            }

            logger.info("Réservation complète créée: ID={}, Facture={}",
                    reservation.getId(), facture.getNumeroFacture());

            return reservation;

        } catch (RemoteException e) {
            logger.error("Erreur RMI lors de la création de réservation", e);
            throw new RuntimeException("Erreur de communication avec les services RMI", e);
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Chambre> getChambresDisponiblesAvecDetails(LocalDate dateDebut, LocalDate dateFin, TypeChambre type) {
        logger.info("Récupération chambres disponibles: {} à {}, type={}", dateDebut, dateFin, type);

        try {
            var gestionChambresRMI = rmiServiceManager.getGestionChambresRMI();

            List<Chambre> chambres = gestionChambresRMI.getChambresDisponiblesPourPeriode(dateDebut, dateFin);

            if (type != null) {
                chambres = chambres.stream()
                        .filter(c -> c.getType() == type)
                        .collect(Collectors.toList());
            }

            logger.info("{} chambre(s) disponible(s) trouvée(s)", chambres.size());
            return chambres;

        } catch (RemoteException e) {
            logger.error("Erreur RMI lors de la récupération des chambres", e);
            throw new RuntimeException("Erreur de communication avec ChambreService", e);
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public Map<String, Object> getDetailsReservationComplete(Long reservationId) {
        logger.info("Récupération détails complets réservation: {}", reservationId);

        try {
            var gestionReservationsRMI = rmiServiceManager.getGestionReservationsRMI();

            Reservation reservation = gestionReservationsRMI.getReservationById(reservationId);
            if (reservation == null) {
                throw new IllegalArgumentException("Réservation non trouvée: " + reservationId);
            }

            Map<String, Object> details = new HashMap<>();
            details.put("reservation", reservation);
            details.put("client", reservation.getClient());
            details.put("chambre", reservation.getChambre());

            // Récupérer facture via EJB
            Facture facture = null;
            try {
                facture = facturationService.getFactureByReservation(reservationId);
                details.put("facture", facture);
            } catch (Exception e) {
                logger.warn("Aucune facture trouvée pour la réservation {}: {}", reservationId, e.getMessage());
                details.put("facture", null);
            }

            // Récupérer paiements via EJB (utiliser factureId au lieu de reservationId)
            List<Paiement> paiements = new ArrayList<>(); // Temporaire - nécessiterait factureId
            details.put("paiements", paiements);

            BigDecimal totalPaye = BigDecimal.ZERO; // Temporaire
            details.put("totalPaye", totalPaye);

            logger.info("Détails réservation récupérés avec succès");
            return details;

        } catch (RemoteException e) {
            logger.error("Erreur RMI lors de la récupération des détails", e);
            throw new RuntimeException("Erreur de communication avec ReservationService", e);
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public boolean verifierEtReserverChambre(Long clientId, Long chambreId, LocalDate dateDebut, LocalDate dateFin) {
        logger.info("Vérification et réservation: client={}, chambre={}", clientId, chambreId);

        try {
            var gestionChambresRMI = rmiServiceManager.getGestionChambresRMI();
            var gestionClientsRMI = rmiServiceManager.getGestionClientsRMI();
            var gestionReservationsRMI = rmiServiceManager.getGestionReservationsRMI();

            // Vérifier existence client
            Client client = gestionClientsRMI.getClientById(clientId);
            if (client == null) {
                logger.warn("Client non trouvé: {}", clientId);
                return false;
            }

            // Vérifier existence et disponibilité chambre
            Chambre chambre = gestionChambresRMI.getChambreById(chambreId);
            if (chambre == null || chambre.getStatut() != StatutChambre.DISPONIBLE) {
                logger.warn("Chambre non disponible: {}", chambreId);
                return false;
            }

            // Vérifier disponibilité pour période
            if (!gestionReservationsRMI.verifierDisponibilite(chambreId, dateDebut, dateFin)) {
                logger.warn("Chambre occupée pour la période demandée");
                return false;
            }

            // Créer réservation
            Reservation reservation = creerReservationComplete(clientId, chambreId, dateDebut, dateFin);

            logger.info("Réservation créée avec succès: ID={}", reservation.getId());
            return true;

        } catch (RemoteException e) {
            logger.error("Erreur RMI lors de la vérification/réservation", e);
            return false;
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<Reservation> getReservationsClientAvecDetails(Long clientId) {
        logger.info("Récupération réservations client: {}", clientId);

        try {
            var gestionClientsRMI = rmiServiceManager.getGestionClientsRMI();
            var gestionReservationsRMI = rmiServiceManager.getGestionReservationsRMI();

            // Vérifier existence client
            Client client = gestionClientsRMI.getClientById(clientId);
            if (client == null) {
                throw new IllegalArgumentException("Client non trouvé: " + clientId);
            }

            // Récupérer réservations via RMI
            List<Reservation> reservations = gestionReservationsRMI.getReservationsByClient(clientId);

            logger.info("{} réservation(s) trouvée(s) pour client {}", reservations.size(), clientId);
            return reservations;

        } catch (RemoteException e) {
            logger.error("Erreur RMI lors de la récupération des réservations", e);
            throw new RuntimeException("Erreur de communication avec ReservationService", e);
        }
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void annulerReservationComplete(Long reservationId) {
        logger.info("Annulation complète réservation: {}", reservationId);

        try {
            var gestionReservationsRMI = rmiServiceManager.getGestionReservationsRMI();
            var gestionChambresRMI = rmiServiceManager.getGestionChambresRMI();

            // Récupérer réservation
            Reservation reservation = gestionReservationsRMI.getReservationById(reservationId);
            if (reservation == null) {
                throw new IllegalArgumentException("Réservation non trouvée: " + reservationId);
            }

            // Annuler réservation via RMI
            gestionReservationsRMI.annulerReservation(reservationId);

            // Libérer chambre via RMI
            gestionChambresRMI.marquerChambreDisponible(reservation.getChambre().getId());

            // Annuler facture via EJB
            Facture facture = null;
            try {
                facture = facturationService.getFactureByReservation(reservationId);
                if (facture != null) {
                    facturationService.annulerFacture(facture.getId(), "Annulation réservation");
                }
            } catch (Exception e) {
                logger.warn("Erreur lors de l'annulation de la facture: {}", e.getMessage());
            }

            // Annuler paiements via EJB si nécessaire
            if (facture != null) {
                try {
                    List<Paiement> paiements = paiementService.getPaiementsByFacture(facture.getId());
                    for (Paiement paiement : paiements) {
                        if (paiement.estActif()) {
                            paiementService.annulerPaiement(paiement.getId(), "Annulation réservation");
                        }
                    }
                } catch (Exception e) {
                    logger.warn("Erreur lors de l'annulation des paiements: {}", e.getMessage());
                }
            }

            logger.info("Réservation annulée complètement: {}", reservationId);

        } catch (RemoteException e) {
            logger.error("Erreur RMI lors de l'annulation", e);
            throw new RuntimeException("Erreur de communication avec les services RMI", e);
        }
    }
}


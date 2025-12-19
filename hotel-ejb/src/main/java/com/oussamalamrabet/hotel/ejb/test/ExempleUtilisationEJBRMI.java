package com.oussamalamrabet.hotel.ejb.test;

import com.oussamalamrabet.hotel.common.model.Chambre;
import com.oussamalamrabet.hotel.common.model.Reservation;
import com.oussamalamrabet.hotel.common.model.TypeChambre;
import com.oussamalamrabet.hotel.ejb.service.ReservationIntegrationEJB;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Stateless
public class ExempleUtilisationEJBRMI {

    private static final Logger logger = LoggerFactory.getLogger(ExempleUtilisationEJBRMI.class);

    @EJB
    private ReservationIntegrationEJB reservationIntegrationEJB;

    public void exempleRechercheChambreDisponible() {
        logger.info("=== EXEMPLE 1: Recherche chambres disponibles ===");

        LocalDate debut = LocalDate.now().plusDays(7);
        LocalDate fin = LocalDate.now().plusDays(10);

        List<Chambre> chambres = reservationIntegrationEJB.getChambresDisponiblesAvecDetails(
                debut, fin, TypeChambre.DOUBLE);

        logger.info("Chambres disponibles: {}", chambres.size());
        for (Chambre chambre : chambres) {
            logger.info("  - Chambre {} ({}) - {} MAD/nuit",
                    chambre.getNumero(),
                    chambre.getType().getLibelle(),
                    chambre.getPrixParNuit());
        }
    }

    public void exempleCreationReservationComplete() {
        logger.info("=== EXEMPLE 2: Création réservation complète ===");

        Long clientId = 1L;
        Long chambreId = 1L;
        LocalDate debut = LocalDate.now().plusDays(7);
        LocalDate fin = LocalDate.now().plusDays(10);

        try {
            Reservation reservation = reservationIntegrationEJB.creerReservationComplete(
                    clientId, chambreId, debut, fin);

            logger.info("Réservation créée avec succès:");
            logger.info("  - ID: {}", reservation.getId());
            logger.info("  - Client: {} {}",
                    reservation.getClient().getPrenom(),
                    reservation.getClient().getNom());
            logger.info("  - Chambre: {}", reservation.getChambre().getNumero());
            logger.info("  - Montant: {} MAD", reservation.getMontantTotal());

        } catch (Exception e) {
            logger.error("Erreur lors de la création de réservation", e);
        }
    }

    public void exempleDetailsReservation() {
        logger.info("=== EXEMPLE 3: Détails complets réservation ===");

        Long reservationId = 1L;

        try {
            Map<String, Object> details = reservationIntegrationEJB.getDetailsReservationComplete(reservationId);

            Reservation reservation = (Reservation) details.get("reservation");
            logger.info("Réservation #{}:", reservation.getId());
            logger.info("  - Statut: {}", reservation.getStatut().getLibelle());
            logger.info("  - Client: {} {}",
                    reservation.getClient().getPrenom(),
                    reservation.getClient().getNom());
            logger.info("  - Chambre: {}", reservation.getChambre().getNumero());
            logger.info("  - Période: {} au {}",
                    reservation.getDateDebut(),
                    reservation.getDateFin());

            logger.info("Facture: {}", details.get("facture"));
            logger.info("Paiements: {}", details.get("paiements"));
            logger.info("Total payé: {} MAD", details.get("totalPaye"));

        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des détails", e);
        }
    }

    public void exempleVerificationEtReservation() {
        logger.info("=== EXEMPLE 4: Vérification et réservation ===");

        Long clientId = 1L;
        Long chambreId = 2L;
        LocalDate debut = LocalDate.now().plusDays(14);
        LocalDate fin = LocalDate.now().plusDays(17);

        boolean reussie = reservationIntegrationEJB.verifierEtReserverChambre(
                clientId, chambreId, debut, fin);

        if (reussie) {
            logger.info("✓ Réservation effectuée avec succès");
        } else {
            logger.warn("✗ Réservation impossible (chambre non disponible)");
        }
    }

    public void exempleReservationsClient() {
        logger.info("=== EXEMPLE 5: Réservations d'un client ===");

        Long clientId = 1L;

        try {
            List<Reservation> reservations = reservationIntegrationEJB.getReservationsClientAvecDetails(clientId);

            logger.info("Client a {} réservation(s):", reservations.size());
            for (Reservation res : reservations) {
                logger.info("  - Rés. #{} - Chambre {} - {} au {} - Statut: {}",
                        res.getId(),
                        res.getChambre().getNumero(),
                        res.getDateDebut(),
                        res.getDateFin(),
                        res.getStatut().getLibelle());
            }

        } catch (Exception e) {
            logger.error("Erreur lors de la récupération des réservations", e);
        }
    }

    public void exempleAnnulationComplete() {
        logger.info("=== EXEMPLE 6: Annulation complète ===");

        Long reservationId = 1L;

        try {
            reservationIntegrationEJB.annulerReservationComplete(reservationId);
            logger.info("✓ Réservation annulée complètement (chambre libérée, facture annulée, paiements remboursés)");

        } catch (Exception e) {
            logger.error("Erreur lors de l'annulation", e);
        }
    }

    public void executerTousLesExemples() {
        logger.info("\n========== EXEMPLES D'UTILISATION EJB + RMI ==========\n");

        try {
            exempleRechercheChambreDisponible();
            Thread.sleep(1000);

            exempleCreationReservationComplete();
            Thread.sleep(1000);

            exempleDetailsReservation();
            Thread.sleep(1000);

            exempleVerificationEtReservation();
            Thread.sleep(1000);

            exempleReservationsClient();
            Thread.sleep(1000);

            exempleAnnulationComplete();

        } catch (InterruptedException e) {
            logger.error("Interruption", e);
        }

        logger.info("\n========== FIN DES EXEMPLES ==========\n");
    }
}


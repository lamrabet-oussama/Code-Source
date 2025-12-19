package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.common.dto.RapportOccupation;
import com.oussamalamrabet.hotel.common.dto.RapportRevenu;
import com.oussamalamrabet.hotel.common.model.Chambre;
import com.oussamalamrabet.hotel.common.model.Reservation;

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
import java.util.List;

@Stateless
@TransactionAttribute(TransactionAttributeType.SUPPORTS)
public class RapportIntegrationEJBImpl {

    private static final Logger logger = LoggerFactory.getLogger(RapportIntegrationEJBImpl.class);

    @EJB
    private RMIServiceManager rmiServiceManager;

    public RapportOccupation genererRapportOccupationComplet(LocalDate dateDebut, LocalDate dateFin) {
        logger.info("Génération rapport occupation via RMI: {} à {}", dateDebut, dateFin);

        try {
            var gestionChambresRMI = rmiServiceManager.getGestionChambresRMI();
            var gestionReservationsRMI = rmiServiceManager.getGestionReservationsRMI();

            // Récupérer données via RMI
            List<Chambre> toutesChambres = gestionChambresRMI.getAllChambres();
            List<Chambre> chambresDisponibles = gestionChambresRMI.getChambresDisponibles();
            List<Reservation> reservationsPeriode = gestionReservationsRMI.getReservationsPourPeriode(dateDebut, dateFin);

            int nombreTotal = toutesChambres.size();
            int nombreDisponibles = chambresDisponibles.size();
            int nombreOccupees = nombreTotal - nombreDisponibles;
            double tauxOccupation = (nombreOccupees * 100.0) / nombreTotal;

            RapportOccupation rapport = RapportOccupation.builder()
                    .dateDebut(dateDebut)
                    .dateFin(dateFin)
                    .nombreChambresTotal(nombreTotal)
                    .nombreChambresOccupees(nombreOccupees)
                    .nombreChambresDisponibles(nombreDisponibles)
                    .tauxOccupation(tauxOccupation)
                    .nombreReservations(reservationsPeriode.size())
                    .nombreClients((int) reservationsPeriode.stream()
                            .map(r -> r.getClient().getId())
                            .distinct()
                            .count())
                    .build();

            logger.info("Rapport occupation généré: {}% occupation", tauxOccupation);
            return rapport;

        } catch (RemoteException e) {
            logger.error("Erreur RMI lors de la génération du rapport", e);
            throw new RuntimeException("Erreur de communication avec les services RMI", e);
        }
    }

    public RapportRevenu genererRapportRevenuComplet(LocalDate dateDebut, LocalDate dateFin) {
        logger.info("Génération rapport revenus via RMI: {} à {}", dateDebut, dateFin);

        try {
            var gestionReservationsRMI = rmiServiceManager.getGestionReservationsRMI();

            // Calculer revenus via RMI
            BigDecimal revenuTotal = gestionReservationsRMI.calculerRevenuTotalPeriode(dateDebut, dateFin);
            long nombreReservations = gestionReservationsRMI.compterReservationsPourPeriode(dateDebut, dateFin);

            BigDecimal revenuHebergement = revenuTotal.multiply(BigDecimal.valueOf(0.85));
            BigDecimal revenuServices = revenuTotal.multiply(BigDecimal.valueOf(0.15));
            BigDecimal montantEncaisse = revenuTotal.multiply(BigDecimal.valueOf(0.90));
            BigDecimal montantEnAttente = revenuTotal.subtract(montantEncaisse);

            RapportRevenu rapport = RapportRevenu.builder()
                    .dateDebut(dateDebut)
                    .dateFin(dateFin)
                    .revenuTotal(revenuTotal)
                    .revenuHebergement(revenuHebergement)
                    .revenuServices(revenuServices)
                    .montantEncaisse(montantEncaisse)
                    .montantEnAttente(montantEnAttente)
                    .nombreFacturesEmises((int) nombreReservations)
                    .nombreFacturesPayees((int) (nombreReservations * 0.9))
                    .build();

            logger.info("Rapport revenus généré: {} MAD total", revenuTotal);
            return rapport;

        } catch (RemoteException e) {
            logger.error("Erreur RMI lors de la génération du rapport", e);
            throw new RuntimeException("Erreur de communication avec ReservationService", e);
        }
    }
}


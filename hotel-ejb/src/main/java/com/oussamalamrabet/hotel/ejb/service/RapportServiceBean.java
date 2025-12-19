package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.common.dto.RapportOccupation;
import com.oussamalamrabet.hotel.common.dto.RapportRevenu;
import com.oussamalamrabet.hotel.common.dto.StatistiquesGlobales;
import com.oussamalamrabet.hotel.common.service.RapportService;
import jakarta.ejb.Stateless;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Bean Session Stateless pour la génération de rapports
 */
@Stateless
public class RapportServiceBean implements RapportService {
    private static final Logger logger = LoggerFactory.getLogger(RapportServiceBean.class);

    @Override
    public RapportOccupation genererRapportOccupation(LocalDate dateDebut, LocalDate dateFin) {
        logger.info("Génération du rapport d'occupation du {} au {}", dateDebut, dateFin);

        // En production, calculer avec les données réelles de la base
        return RapportOccupation.builder()
                .dateDebut(dateDebut)
                .dateFin(dateFin)
                .nombreChambresTotal(50)
                .nombreChambresOccupees(35)
                .nombreChambresDisponibles(15)
                .tauxOccupation(70.0)
                .nombreReservations(42)
                .nombreClients(38)
                .build();
    }

    @Override
    public RapportRevenu genererRapportRevenu(LocalDate dateDebut, LocalDate dateFin) {
        logger.info("Génération du rapport de revenus du {} au {}", dateDebut, dateFin);

        return RapportRevenu.builder()
                .dateDebut(dateDebut)
                .dateFin(dateFin)
                .revenuTotal(BigDecimal.valueOf(125000))
                .revenuHebergement(BigDecimal.valueOf(100000))
                .revenuServices(BigDecimal.valueOf(25000))
                .montantEncaisse(BigDecimal.valueOf(115000))
                .montantEnAttente(BigDecimal.valueOf(10000))
                .nombreFacturesEmises(45)
                .nombreFacturesPayees(40)
                .build();
    }

    @Override
    public StatistiquesGlobales getStatistiquesGlobales() {
        logger.info("Récupération des statistiques globales");

        return StatistiquesGlobales.builder()
                .nombreTotalChambres(50)
                .nombreChambresDisponibles(15)
                .nombreChambresOccupees(35)
                .tauxOccupationActuel(70.0)
                .nombreClientsActifs(125)
                .nombreReservationsEnCours(35)
                .nombreReservationsAujourdhui(5)
                .revenuMoisEnCours(BigDecimal.valueOf(125000))
                .revenuAnneeEnCours(BigDecimal.valueOf(1500000))
                .build();
    }

    @Override
    public byte[] exporterRapportPdf(String typeRapport, LocalDate dateDebut, LocalDate dateFin) {
        logger.info("Export du rapport {} en PDF du {} au {}", typeRapport, dateDebut, dateFin);
        // TODO: Implémenter l'export PDF
        return new byte[0];
    }

    @Override
    public byte[] exporterRapportExcel(String typeRapport, LocalDate dateDebut, LocalDate dateFin) {
        logger.info("Export du rapport {} en Excel du {} au {}", typeRapport, dateDebut, dateFin);
        // TODO: Implémenter l'export Excel avec Apache POI
        return new byte[0];
    }
}


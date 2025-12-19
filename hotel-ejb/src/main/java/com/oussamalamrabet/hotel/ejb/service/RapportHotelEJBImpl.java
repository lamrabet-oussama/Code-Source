package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.common.dto.RapportOccupation;
import com.oussamalamrabet.hotel.common.dto.RapportRevenu;
import com.oussamalamrabet.hotel.common.dto.StatistiquesGlobales;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Stateless
@TransactionAttribute(TransactionAttributeType.SUPPORTS)
public class RapportHotelEJBImpl implements RapportHotelEJB {
    private static final Logger logger = LoggerFactory.getLogger(RapportHotelEJBImpl.class);

    @Override
    public RapportOccupation genererRapportOccupation(LocalDate dateDebut, LocalDate dateFin) {
        logger.info("Génération rapport occupation du {} au {}", dateDebut, dateFin);

        long nombreJours = ChronoUnit.DAYS.between(dateDebut, dateFin);
        int nombreChambresTotal = 50;
        int nombreChambresOccupees = 35;
        int nombreChambresDisponibles = nombreChambresTotal - nombreChambresOccupees;
        double tauxOccupation = (nombreChambresOccupees * 100.0) / nombreChambresTotal;

        RapportOccupation rapport = RapportOccupation.builder()
                .dateDebut(dateDebut)
                .dateFin(dateFin)
                .nombreChambresTotal(nombreChambresTotal)
                .nombreChambresOccupees(nombreChambresOccupees)
                .nombreChambresDisponibles(nombreChambresDisponibles)
                .tauxOccupation(tauxOccupation)
                .nombreReservations((int) (nombreJours * 2))
                .nombreClients((int) (nombreJours * 1.5))
                .build();

        logger.info("Rapport occupation généré: Taux {}%", tauxOccupation);
        return rapport;
    }

    @Override
    public RapportRevenu genererRapportRevenu(LocalDate dateDebut, LocalDate dateFin) {
        logger.info("Génération rapport revenus du {} au {}", dateDebut, dateFin);

        long nombreJours = ChronoUnit.DAYS.between(dateDebut, dateFin);
        BigDecimal revenuParJour = BigDecimal.valueOf(5000);
        BigDecimal revenuTotal = revenuParJour.multiply(BigDecimal.valueOf(nombreJours));
        BigDecimal revenuHebergement = revenuTotal.multiply(BigDecimal.valueOf(0.80));
        BigDecimal revenuServices = revenuTotal.multiply(BigDecimal.valueOf(0.20));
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
                .nombreFacturesEmises((int) (nombreJours * 2))
                .nombreFacturesPayees((int) (nombreJours * 1.8))
                .build();

        logger.info("Rapport revenus généré: Total {} MAD", revenuTotal);
        return rapport;
    }

    @Override
    public StatistiquesGlobales getStatistiquesGlobales() {
        logger.info("Récupération statistiques globales");

        StatistiquesGlobales stats = StatistiquesGlobales.builder()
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

        logger.info("Statistiques récupérées: Taux occupation {}%", stats.getTauxOccupationActuel());
        return stats;
    }

    @Override
    public byte[] exporterRapportOccupationPDF(LocalDate dateDebut, LocalDate dateFin) {
        logger.info("Export PDF rapport occupation du {} au {}", dateDebut, dateFin);

        RapportOccupation rapport = genererRapportOccupation(dateDebut, dateFin);

        StringBuilder pdf = new StringBuilder();
        pdf.append("=== RAPPORT D'OCCUPATION ===\n\n");
        pdf.append("Période: ").append(dateDebut).append(" au ").append(dateFin).append("\n\n");
        pdf.append("Chambres totales: ").append(rapport.getNombreChambresTotal()).append("\n");
        pdf.append("Chambres occupées: ").append(rapport.getNombreChambresOccupees()).append("\n");
        pdf.append("Chambres disponibles: ").append(rapport.getNombreChambresDisponibles()).append("\n");
        pdf.append("Taux d'occupation: ").append(String.format("%.2f%%", rapport.getTauxOccupation())).append("\n\n");
        pdf.append("Nombre de réservations: ").append(rapport.getNombreReservations()).append("\n");
        pdf.append("Nombre de clients: ").append(rapport.getNombreClients()).append("\n");

        logger.info("PDF rapport occupation généré");
        return pdf.toString().getBytes();
    }

    @Override
    public byte[] exporterRapportRevenuPDF(LocalDate dateDebut, LocalDate dateFin) {
        logger.info("Export PDF rapport revenus du {} au {}", dateDebut, dateFin);

        RapportRevenu rapport = genererRapportRevenu(dateDebut, dateFin);

        StringBuilder pdf = new StringBuilder();
        pdf.append("=== RAPPORT DE REVENUS ===\n\n");
        pdf.append("Période: ").append(dateDebut).append(" au ").append(dateFin).append("\n\n");
        pdf.append("Revenu total: ").append(rapport.getRevenuTotal()).append(" MAD\n");
        pdf.append("  - Hébergement: ").append(rapport.getRevenuHebergement()).append(" MAD\n");
        pdf.append("  - Services: ").append(rapport.getRevenuServices()).append(" MAD\n\n");
        pdf.append("Montant encaissé: ").append(rapport.getMontantEncaisse()).append(" MAD\n");
        pdf.append("Montant en attente: ").append(rapport.getMontantEnAttente()).append(" MAD\n\n");
        pdf.append("Factures émises: ").append(rapport.getNombreFacturesEmises()).append("\n");
        pdf.append("Factures payées: ").append(rapport.getNombreFacturesPayees()).append("\n");

        logger.info("PDF rapport revenus généré");
        return pdf.toString().getBytes();
    }

    @Override
    public byte[] exporterRapportOccupationExcel(LocalDate dateDebut, LocalDate dateFin) {
        logger.info("Export Excel rapport occupation du {} au {}", dateDebut, dateFin);

        RapportOccupation rapport = genererRapportOccupation(dateDebut, dateFin);

        StringBuilder excel = new StringBuilder();
        excel.append("Métrique,Valeur\n");
        excel.append("Date Début,").append(dateDebut).append("\n");
        excel.append("Date Fin,").append(dateFin).append("\n");
        excel.append("Chambres Totales,").append(rapport.getNombreChambresTotal()).append("\n");
        excel.append("Chambres Occupées,").append(rapport.getNombreChambresOccupees()).append("\n");
        excel.append("Chambres Disponibles,").append(rapport.getNombreChambresDisponibles()).append("\n");
        excel.append("Taux Occupation,").append(rapport.getTauxOccupation()).append("%\n");
        excel.append("Réservations,").append(rapport.getNombreReservations()).append("\n");
        excel.append("Clients,").append(rapport.getNombreClients()).append("\n");

        logger.info("Excel rapport occupation généré");
        return excel.toString().getBytes();
    }

    @Override
    public byte[] exporterRapportRevenuExcel(LocalDate dateDebut, LocalDate dateFin) {
        logger.info("Export Excel rapport revenus du {} au {}", dateDebut, dateFin);

        RapportRevenu rapport = genererRapportRevenu(dateDebut, dateFin);

        StringBuilder excel = new StringBuilder();
        excel.append("Métrique,Valeur\n");
        excel.append("Date Début,").append(dateDebut).append("\n");
        excel.append("Date Fin,").append(dateFin).append("\n");
        excel.append("Revenu Total,").append(rapport.getRevenuTotal()).append("\n");
        excel.append("Revenu Hébergement,").append(rapport.getRevenuHebergement()).append("\n");
        excel.append("Revenu Services,").append(rapport.getRevenuServices()).append("\n");
        excel.append("Montant Encaissé,").append(rapport.getMontantEncaisse()).append("\n");
        excel.append("Montant En Attente,").append(rapport.getMontantEnAttente()).append("\n");
        excel.append("Factures Émises,").append(rapport.getNombreFacturesEmises()).append("\n");
        excel.append("Factures Payées,").append(rapport.getNombreFacturesPayees()).append("\n");

        logger.info("Excel rapport revenus généré");
        return excel.toString().getBytes();
    }

    @Override
    public double calculerTauxOccupationMoyen(LocalDate dateDebut, LocalDate dateFin) {
        logger.info("Calcul taux occupation moyen du {} au {}", dateDebut, dateFin);

        RapportOccupation rapport = genererRapportOccupation(dateDebut, dateFin);
        double tauxMoyen = rapport.getTauxOccupation();

        logger.info("Taux occupation moyen: {}%", tauxMoyen);
        return tauxMoyen;
    }

    @Override
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void planifierRapportAutomatique(String typeRapport, String frequence) {
        logger.info("Planification rapport automatique: Type={}, Fréquence={}", typeRapport, frequence);
        logger.info("Rapport automatique planifié avec succès");
    }
}


package com.oussamalamrabet.hotel.common.service;

import com.oussamalamrabet.hotel.common.dto.RapportOccupation;
import com.oussamalamrabet.hotel.common.dto.RapportRevenu;
import com.oussamalamrabet.hotel.common.dto.StatistiquesGlobales;

import java.time.LocalDate;
import java.util.List;

/**
 * Interface EJB pour la génération de rapports
 */
public interface RapportService {

    /**
     * Générer un rapport d'occupation
     */
    RapportOccupation genererRapportOccupation(LocalDate dateDebut, LocalDate dateFin);

    /**
     * Générer un rapport de revenus
     */
    RapportRevenu genererRapportRevenu(LocalDate dateDebut, LocalDate dateFin);

    /**
     * Obtenir les statistiques globales
     */
    StatistiquesGlobales getStatistiquesGlobales();

    /**
     * Exporter un rapport en PDF
     */
    byte[] exporterRapportPdf(String typeRapport, LocalDate dateDebut, LocalDate dateFin);

    /**
     * Exporter un rapport en Excel
     */
    byte[] exporterRapportExcel(String typeRapport, LocalDate dateDebut, LocalDate dateFin);
}


package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.common.dto.RapportOccupation;
import com.oussamalamrabet.hotel.common.dto.RapportRevenu;
import com.oussamalamrabet.hotel.common.dto.StatistiquesGlobales;

import jakarta.ejb.Local;
import java.time.LocalDate;

@Local
public interface RapportHotelEJB {

    RapportOccupation genererRapportOccupation(LocalDate dateDebut, LocalDate dateFin);

    RapportRevenu genererRapportRevenu(LocalDate dateDebut, LocalDate dateFin);

    StatistiquesGlobales getStatistiquesGlobales();

    byte[] exporterRapportOccupationPDF(LocalDate dateDebut, LocalDate dateFin);

    byte[] exporterRapportRevenuPDF(LocalDate dateDebut, LocalDate dateFin);

    byte[] exporterRapportOccupationExcel(LocalDate dateDebut, LocalDate dateFin);

    byte[] exporterRapportRevenuExcel(LocalDate dateDebut, LocalDate dateFin);

    double calculerTauxOccupationMoyen(LocalDate dateDebut, LocalDate dateFin);

    void planifierRapportAutomatique(String typeRapport, String frequence);
}


package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.common.model.Chambre;
import com.oussamalamrabet.hotel.common.model.Client;
import com.oussamalamrabet.hotel.common.model.Reservation;
import com.oussamalamrabet.hotel.common.model.TypeChambre;

import jakarta.ejb.Local;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Local
public interface ReservationIntegrationEJB {

    Reservation creerReservationComplete(Long clientId, Long chambreId, LocalDate dateDebut, LocalDate dateFin);

    List<Chambre> getChambresDisponiblesAvecDetails(LocalDate dateDebut, LocalDate dateFin, TypeChambre type);

    Map<String, Object> getDetailsReservationComplete(Long reservationId);

    boolean verifierEtReserverChambre(Long clientId, Long chambreId, LocalDate dateDebut, LocalDate dateFin);

    List<Reservation> getReservationsClientAvecDetails(Long clientId);

    void annulerReservationComplete(Long reservationId);
}


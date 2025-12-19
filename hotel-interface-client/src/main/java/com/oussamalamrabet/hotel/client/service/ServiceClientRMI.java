package com.oussamalamrabet.hotel.client.service;

import com.oussamalamrabet.hotel.common.model.Chambre;
import com.oussamalamrabet.hotel.common.model.Client;
import com.oussamalamrabet.hotel.common.model.Reservation;
import com.oussamalamrabet.hotel.common.service.ChambreService;
import com.oussamalamrabet.hotel.common.service.ReservationService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDate;
import java.util.List;

public class ServiceClientRMI {

    private static final String RMI_HOST = "localhost";
    private static final int RMI_PORT = 1099;

    private ChambreService chambreService;
    private ReservationService reservationService;

    public ServiceClientRMI() {
        connecter();
    }

    private void connecter() {
        try {
            Registry registry = LocateRegistry.getRegistry(RMI_HOST, RMI_PORT);
            chambreService = (ChambreService) registry.lookup("GestionChambresRMI");
            reservationService = (ReservationService) registry.lookup("GestionReservationsRMI");
        } catch (RemoteException | NotBoundException e) {
            throw new RuntimeException("Erreur connexion RMI", e);
        }
    }

    public List<Chambre> getChambresDisponibles(LocalDate dateDebut, LocalDate dateFin) throws RemoteException {
        return chambreService.getChambresDisponiblesPourPeriode(dateDebut, dateFin);
    }

    public Reservation reserver(Chambre chambre, Client client, LocalDate dateDebut, LocalDate dateFin) throws RemoteException {
        Reservation reservation = Reservation.builder()
                .chambre(chambre)
                .client(client)
                .dateDebut(dateDebut)
                .dateFin(dateFin)
                .nombrePersonnes(1)
                .build();

        return reservationService.creerReservation(reservation);
    }
}


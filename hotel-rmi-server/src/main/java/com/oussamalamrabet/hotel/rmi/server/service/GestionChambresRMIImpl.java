package com.oussamalamrabet.hotel.rmi.server.service;

import com.oussamalamrabet.hotel.common.model.Chambre;
import com.oussamalamrabet.hotel.common.model.StatutChambre;
import com.oussamalamrabet.hotel.common.model.TypeChambre;
import com.oussamalamrabet.hotel.common.service.ChambreService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

public class GestionChambresRMIImpl extends UnicastRemoteObject implements ChambreService {
    private static final Logger logger = LoggerFactory.getLogger(GestionChambresRMIImpl.class);
    @java.io.Serial
    private static final long serialVersionUID = 1L;

    private final Map<Long, Chambre> chambres = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public GestionChambresRMIImpl() throws RemoteException {
        super();
        initialiserDonneesTest();
        logger.info("GestionChambresRMIImpl initialisé avec {} chambres", chambres.size());
    }

    private void initialiserDonneesTest() {
        try {
            creerChambre(Chambre.builder()
                    .numero("101").type(TypeChambre.SIMPLE)
                    .prixParNuit(java.math.BigDecimal.valueOf(500))
                    .capacite(1).statut(StatutChambre.DISPONIBLE)
                    .etage(1).description("Chambre simple confortable")
                    .build());

            creerChambre(Chambre.builder()
                    .numero("102").type(TypeChambre.SIMPLE)
                    .prixParNuit(java.math.BigDecimal.valueOf(500))
                    .capacite(1).statut(StatutChambre.DISPONIBLE)
                    .etage(1).description("Chambre simple avec balcon")
                    .build());

            creerChambre(Chambre.builder()
                    .numero("201").type(TypeChambre.DOUBLE)
                    .prixParNuit(java.math.BigDecimal.valueOf(800))
                    .capacite(2).statut(StatutChambre.DISPONIBLE)
                    .etage(2).description("Chambre double spacieuse")
                    .build());

            creerChambre(Chambre.builder()
                    .numero("202").type(TypeChambre.DOUBLE)
                    .prixParNuit(java.math.BigDecimal.valueOf(800))
                    .capacite(2).statut(StatutChambre.OCCUPEE)
                    .etage(2).description("Chambre double vue mer")
                    .build());

            creerChambre(Chambre.builder()
                    .numero("301").type(TypeChambre.SUITE)
                    .prixParNuit(java.math.BigDecimal.valueOf(1500))
                    .capacite(4).statut(StatutChambre.DISPONIBLE)
                    .etage(3).description("Suite luxueuse")
                    .build());

            creerChambre(Chambre.builder()
                    .numero("302").type(TypeChambre.SUITE_DELUXE)
                    .prixParNuit(java.math.BigDecimal.valueOf(2000))
                    .capacite(4).statut(StatutChambre.DISPONIBLE)
                    .etage(3).description("Suite deluxe avec jacuzzi")
                    .build());

            creerChambre(Chambre.builder()
                    .numero("401").type(TypeChambre.FAMILIALE)
                    .prixParNuit(java.math.BigDecimal.valueOf(1200))
                    .capacite(5).statut(StatutChambre.MAINTENANCE)
                    .etage(4).description("Chambre familiale")
                    .build());
        } catch (RemoteException e) {
            logger.error("Erreur initialisation données test", e);
        }
    }

    @Override
    public synchronized Chambre creerChambre(Chambre chambre) throws RemoteException {
        if (chambre == null) {
            throw new RemoteException("La chambre ne peut pas être null");
        }
        if (chambre.getNumero() == null || chambre.getNumero().trim().isEmpty()) {
            throw new RemoteException("Le numéro de chambre est obligatoire");
        }

        // Vérifier unicité du numéro
        boolean numeroExiste = chambres.values().stream()
                .anyMatch(c -> c.getNumero().equals(chambre.getNumero()));
        if (numeroExiste) {
            throw new RemoteException("Une chambre avec le numéro " + chambre.getNumero() + " existe déjà");
        }

        logger.info("Création chambre: {}", chambre.getNumero());
        chambre.setId(idGenerator.getAndIncrement());
        chambres.put(chambre.getId(), chambre);
        return chambre;
    }

    @Override
    public synchronized Chambre modifierChambre(Chambre chambre) throws RemoteException {
        if (chambre == null || chambre.getId() == null) {
            throw new RemoteException("Chambre invalide ou ID manquant");
        }
        if (!chambres.containsKey(chambre.getId())) {
            throw new RemoteException("Chambre non trouvée: " + chambre.getId());
        }

        // Vérifier unicité du numéro (sauf pour la chambre actuelle)
        boolean numeroExiste = chambres.values().stream()
                .anyMatch(c -> !c.getId().equals(chambre.getId()) && c.getNumero().equals(chambre.getNumero()));
        if (numeroExiste) {
            throw new RemoteException("Une autre chambre avec le numéro " + chambre.getNumero() + " existe déjà");
        }

        logger.info("Modification chambre ID: {} ({})", chambre.getId(), chambre.getNumero());
        chambres.put(chambre.getId(), chambre);
        return chambre;
    }

    @Override
    public synchronized void supprimerChambre(Long id) throws RemoteException {
        logger.info("Suppression chambre ID: {}", id);
        if (!chambres.containsKey(id)) {
            throw new RemoteException("Chambre non trouvée: " + id);
        }
        chambres.remove(id);
    }

    @Override
    public Chambre getChambreById(Long id) throws RemoteException {
        logger.debug("Récupération chambre ID: {}", id);
        Chambre chambre = chambres.get(id);
        if (chambre == null) {
            throw new RemoteException("Chambre non trouvée: " + id);
        }
        return chambre;
    }

    @Override
    public List<Chambre> getAllChambres() throws RemoteException {
        logger.debug("Récupération toutes chambres: {}", chambres.size());
        return new ArrayList<>(chambres.values());
    }

    @Override
    public List<Chambre> getChambresByType(TypeChambre type) throws RemoteException {
        return chambres.values().stream()
                .filter(c -> c.getType() == type)
                .collect(Collectors.toList());
    }

    @Override
    public List<Chambre> getChambresByStatut(StatutChambre statut) throws RemoteException {
        return chambres.values().stream()
                .filter(c -> c.getStatut() == statut)
                .collect(Collectors.toList());
    }

    @Override
    public List<Chambre> getChambresByEtage(int etage) throws RemoteException {
        return chambres.values().stream()
                .filter(c -> c.getEtage() == etage)
                .collect(Collectors.toList());
    }

    @Override
    public List<Chambre> getChambresByCapacite(int capaciteMin) throws RemoteException {
        return chambres.values().stream()
                .filter(c -> c.getCapacite() >= capaciteMin)
                .collect(Collectors.toList());
    }

    @Override
    public List<Chambre> rechercherChambres(String critere) throws RemoteException {
        String critereLower = critere.toLowerCase();
        return chambres.values().stream()
                .filter(c -> c.getNumero().toLowerCase().contains(critereLower) ||
                            c.getDescription().toLowerCase().contains(critereLower))
                .collect(Collectors.toList());
    }

    @Override
    public List<Chambre> getChambresDisponibles() throws RemoteException {
        return getChambresByStatut(StatutChambre.DISPONIBLE);
    }

    @Override
    public List<Chambre> getChambresDisponiblesPourPeriode(LocalDate dateDebut, LocalDate dateFin) throws RemoteException {
        logger.debug("Recherche chambres disponibles du {} au {}", dateDebut, dateFin);
        return getChambresDisponibles();
    }

    @Override
    public boolean verifierDisponibiliteChambre(Long chambreId, LocalDate dateDebut, LocalDate dateFin) throws RemoteException {
        Chambre chambre = getChambreById(chambreId);
        return chambre.getStatut() == StatutChambre.DISPONIBLE;
    }

    @Override
    public int getNombreChambresDisponibles() throws RemoteException {
        return (int) chambres.values().stream()
                .filter(c -> c.getStatut() == StatutChambre.DISPONIBLE)
                .count();
    }

    @Override
    public int getNombreChambresDisponiblesParType(TypeChambre type) throws RemoteException {
        return (int) chambres.values().stream()
                .filter(c -> c.getStatut() == StatutChambre.DISPONIBLE && c.getType() == type)
                .count();
    }

    @Override
    public synchronized Chambre changerStatutChambre(Long id, StatutChambre nouveauStatut) throws RemoteException {
        logger.info("Changement statut chambre ID {} vers {}", id, nouveauStatut);
        Chambre chambre = getChambreById(id);
        chambre.setStatut(nouveauStatut);
        return modifierChambre(chambre);
    }

    @Override
    public synchronized void marquerChambreOccupee(Long id) throws RemoteException {
        changerStatutChambre(id, StatutChambre.OCCUPEE);
    }

    @Override
    public synchronized void marquerChambreDisponible(Long id) throws RemoteException {
        changerStatutChambre(id, StatutChambre.DISPONIBLE);
    }

    @Override
    public synchronized void marquerChambreMaintenance(Long id) throws RemoteException {
        changerStatutChambre(id, StatutChambre.MAINTENANCE);
    }

    @Override
    public long compterChambresParStatut(StatutChambre statut) throws RemoteException {
        return chambres.values().stream()
                .filter(c -> c.getStatut() == statut)
                .count();
    }

    @Override
    public long compterChambresParType(TypeChambre type) throws RemoteException {
        return chambres.values().stream()
                .filter(c -> c.getType() == type)
                .count();
    }

    @Override
    public double getTauxOccupation() throws RemoteException {
        long total = chambres.size();
        if (total == 0) return 0.0;
        long occupees = compterChambresParStatut(StatutChambre.OCCUPEE);
        return (occupees * 100.0) / total;
    }
}


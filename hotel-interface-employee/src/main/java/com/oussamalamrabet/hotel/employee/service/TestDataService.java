package com.oussamalamrabet.hotel.employee.service;

import com.oussamalamrabet.hotel.common.model.Chambre;
import com.oussamalamrabet.hotel.common.model.TypeChambre;
import com.oussamalamrabet.hotel.common.model.StatutChambre;
import com.oussamalamrabet.hotel.common.model.Client;
import com.oussamalamrabet.hotel.common.model.Reservation;
import com.oussamalamrabet.hotel.common.model.Facture;
import com.oussamalamrabet.hotel.common.model.Paiement;
import com.oussamalamrabet.hotel.common.model.StatutFacture;
import com.oussamalamrabet.hotel.common.model.StatutPaiement;
import com.oussamalamrabet.hotel.common.model.TypePaiement;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalDateTime;

/**
 * Service de données de test pour les chambres.
 * Fournit des données en mémoire quand le serveur RMI n'est pas disponible.
 */
public class TestDataService {

    private static final Logger logger = LoggerFactory.getLogger(TestDataService.class);
    private static TestDataService instance;

    private final ObservableList<Chambre> chambres;
    private Long chambreIdGenerator = 1L;

    // Données de test pour les clients et réservations
    private final ObservableList<Client> clients;
    private final ObservableList<Reservation> reservations;
    private Long clientIdGenerator = 1L;
    private Long reservationIdGenerator = 1L;

    private TestDataService() {
        this.chambres = FXCollections.observableArrayList();
        this.clients = FXCollections.observableArrayList();
        this.reservations = FXCollections.observableArrayList();
        initializeTestData();
    }

    public static synchronized TestDataService getInstance() {
        if (instance == null) {
            instance = new TestDataService();
        }
        return instance;
    }

    /**
     * Initialise les données de test
     */
    private void initializeTestData() {
        logger.info("Initialisation des données de test...");

        // Création des chambres de test
        createTestChambre("101", TypeChambre.SIMPLE, new BigDecimal("120.00"), StatutChambre.DISPONIBLE, 2, "Chambre simple avec vue sur jardin", 1);
        createTestChambre("102", TypeChambre.SIMPLE, new BigDecimal("120.00"), StatutChambre.OCCUPEE, 2, "Chambre simple standard", 1);
        createTestChambre("201", TypeChambre.DOUBLE, new BigDecimal("180.00"), StatutChambre.DISPONIBLE, 4, "Chambre double avec balcon", 2);
        createTestChambre("202", TypeChambre.DOUBLE, new BigDecimal("180.00"), StatutChambre.MAINTENANCE, 4, "Chambre double en rénovation", 2);
        createTestChambre("301", TypeChambre.SUITE, new BigDecimal("350.00"), StatutChambre.DISPONIBLE, 6, "Suite luxueuse avec jacuzzi", 3);
        createTestChambre("302", TypeChambre.SUITE, new BigDecimal("350.00"), StatutChambre.OCCUPEE, 6, "Suite présidentielle", 3);
        createTestChambre("103", TypeChambre.SIMPLE, new BigDecimal("120.00"), StatutChambre.DISPONIBLE, 2, "Chambre simple proche réception", 1);
        createTestChambre("104", TypeChambre.SIMPLE, new BigDecimal("120.00"), StatutChambre.NETTOYAGE, 2, "Chambre simple en nettoyage", 1);
        createTestChambre("203", TypeChambre.DOUBLE, new BigDecimal("180.00"), StatutChambre.DISPONIBLE, 4, "Chambre double vue mer", 2);
        createTestChambre("204", TypeChambre.DOUBLE, new BigDecimal("180.00"), StatutChambre.OCCUPEE, 4, "Chambre double familiale", 2);

        logger.info("Données de test initialisées : {} chambres créées", chambres.size());

        // Initialiser les données de test pour clients et réservations
        initializeClientsAndReservations();
    }

    /**
     * Initialise les données de test pour clients et réservations
     */
    private void initializeClientsAndReservations() {
        // Création des clients de test
        createTestClient("Dupont", "Jean", "jean.dupont@example.com", "+212 6 12 34 56 78", "123 Rue de la Paix, Casablanca", "AB123456");
        createTestClient("Martin", "Sophie", "sophie.martin@example.com", "+212 6 23 45 67 89", "456 Avenue Mohammed V, Rabat", "CD789012");
        createTestClient("Bernard", "Michel", "michel.bernard@example.com", "+212 6 34 56 78 90", "789 Boulevard Hassan II, Fès", "EF345678");
        createTestClient("Dubois", "Claire", "claire.dubois@example.com", "+212 6 45 67 89 01", "321 Rue de l'Indépendance, Marrakech", "GH901234");
        createTestClient("Moreau", "Pierre", "pierre.moreau@example.com", "+212 6 56 78 90 12", "654 Avenue des FAR, Agadir", "IJ567890");

        // Création des réservations de test
        createTestReservation(1L, 1L, LocalDate.now().minusDays(5), LocalDate.now().minusDays(2), 2, new BigDecimal("360.00"), com.oussamalamrabet.hotel.common.model.StatutReservation.TERMINEE);
        createTestReservation(2L, 2L, LocalDate.now().minusDays(3), LocalDate.now().plusDays(1), 2, new BigDecimal("720.00"), com.oussamalamrabet.hotel.common.model.StatutReservation.EN_COURS);
        createTestReservation(3L, 5L, LocalDate.now().plusDays(2), LocalDate.now().plusDays(5), 2, new BigDecimal("1050.00"), com.oussamalamrabet.hotel.common.model.StatutReservation.CONFIRMEE);
        createTestReservation(4L, 6L, LocalDate.now().minusDays(1), LocalDate.now().plusDays(2), 4, new BigDecimal("1400.00"), com.oussamalamrabet.hotel.common.model.StatutReservation.EN_COURS);
        createTestReservation(5L, 9L, LocalDate.now().plusDays(7), LocalDate.now().plusDays(10), 2, new BigDecimal("540.00"), com.oussamalamrabet.hotel.common.model.StatutReservation.CONFIRMEE);

        logger.info("Données de test clients et réservations initialisées : {} clients, {} réservations", clients.size(), reservations.size());
    }

    /**
     * Crée une chambre de test
     */
    private void createTestChambre(String numero, TypeChambre type, BigDecimal prix, StatutChambre statut, int capacite, String description, int etage) {
        Chambre chambre = Chambre.builder()
                .id(chambreIdGenerator++)
                .numero(numero)
                .type(type)
                .prixParNuit(prix)
                .statut(statut)
                .capacite(capacite)
                .description(description)
                .etage(etage)
                .build();

        chambres.add(chambre);
    }

    /**
     * Crée un client de test
     */
    private void createTestClient(String nom, String prenom, String email, String telephone, String adresse, String cin) {
        Client client = Client.builder()
                .id(clientIdGenerator++)
                .nom(nom)
                .prenom(prenom)
                .email(email)
                .telephone(telephone)
                .adresse(adresse)
                .cin(cin)
                .dateNaissance(LocalDate.now().minusYears(25 + (int)(Math.random() * 30)))
                .nationalite("Marocaine")
                .typeClient(com.oussamalamrabet.hotel.common.model.TypeClient.PARTICULIER)
                .actif(true)
                .build();

        clients.add(client);
    }

    /**
     * Crée une réservation de test
     */
    private void createTestReservation(Long clientId, Long chambreId, LocalDate dateDebut, LocalDate dateFin, int nombrePersonnes, BigDecimal montant, com.oussamalamrabet.hotel.common.model.StatutReservation statut) {
        Client client = clients.stream().filter(c -> c.getId().equals(clientId)).findFirst().orElse(null);
        Chambre chambre = chambres.stream().filter(c -> c.getId().equals(chambreId)).findFirst().orElse(null);

        if (client != null && chambre != null) {
            Reservation reservation = Reservation.builder()
                    .id(reservationIdGenerator++)
                    .client(client)
                    .chambre(chambre)
                    .dateDebut(dateDebut)
                    .dateFin(dateFin)
                    .dateCreation(LocalDateTime.now().minusDays((int)(Math.random() * 10)))
                    .statut(statut)
                    .montantTotal(montant)
                    .nombrePersonnes(nombrePersonnes)
                    .commentaires("Réservation de test")
                    .build();

            reservations.add(reservation);
        }
    }

    /**
     * Récupère toutes les chambres de test
     */
    public ObservableList<Chambre> getChambres() {
        return FXCollections.unmodifiableObservableList(chambres);
    }

    /**
     * Ajoute une nouvelle chambre
     */
    public void ajouterChambre(Chambre chambre) {
        chambre = Chambre.builder()
                .id(chambreIdGenerator++)
                .numero(chambre.getNumero())
                .type(chambre.getType())
                .prixParNuit(chambre.getPrixParNuit())
                .statut(chambre.getStatut())
                .capacite(chambre.getCapacite())
                .description(chambre.getDescription())
                .etage(chambre.getEtage())
                .build();

        chambres.add(chambre);
        logger.info("Nouvelle chambre ajoutée : {}", chambre.getNumero());
    }

    /**
     * Met à jour une chambre existante
     */
    public void modifierChambre(Chambre chambre) {
        for (int i = 0; i < chambres.size(); i++) {
            if (chambres.get(i).getId().equals(chambre.getId())) {
                chambres.set(i, chambre);
                logger.info("Chambre modifiée : {}", chambre.getNumero());
                return;
            }
        }
    }

    /**
     * Supprime une chambre
     */
    public boolean supprimerChambre(Long id) {
        for (int i = 0; i < chambres.size(); i++) {
            if (chambres.get(i).getId().equals(id)) {
                Chambre chambre = chambres.remove(i);
                logger.info("Chambre supprimée : {}", chambre.getNumero());
                return true;
            }
        }
        return false;
    }

    /**
     * Trouve une chambre par ID
     */
    public Chambre trouverChambreParId(Long id) {
        return chambres.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    /**
     * Trouve une chambre par numéro
     */
    public Chambre trouverChambreParNumero(String numero) {
        return chambres.stream()
                .filter(c -> c.getNumero().equals(numero))
                .findFirst()
                .orElse(null);
    }

    /**
     * Filtre les chambres par critères
     */
    public ObservableList<Chambre> filtrerChambres(String searchText, TypeChambre type, StatutChambre statut, Integer etage) {
        return chambres.stream()
                .filter(c -> searchText == null || searchText.isEmpty() ||
                           c.getNumero().toLowerCase().contains(searchText.toLowerCase()) ||
                           (c.getDescription() != null && c.getDescription().toLowerCase().contains(searchText.toLowerCase())))
                .filter(c -> type == null || c.getType() == type)
                .filter(c -> statut == null || c.getStatut() == statut)
                .filter(c -> etage == null || c.getEtage() == etage)
                .collect(FXCollections::observableArrayList, ObservableList::add, ObservableList::addAll);
    }

    /**
     * Marque une chambre comme disponible
     */
    public void marquerChambreDisponible(Long id) {
        Chambre chambre = trouverChambreParId(id);
        if (chambre != null) {
            Chambre chambreModifiee = Chambre.builder()
                    .id(chambre.getId())
                    .numero(chambre.getNumero())
                    .type(chambre.getType())
                    .prixParNuit(chambre.getPrixParNuit())
                    .statut(StatutChambre.DISPONIBLE)
                    .capacite(chambre.getCapacite())
                    .description(chambre.getDescription())
                    .etage(chambre.getEtage())
                    .build();

            modifierChambre(chambreModifiee);
            logger.info("Chambre {} marquée comme disponible", chambre.getNumero());
        }
    }

    /**
     * Change le statut d'une chambre
     */
    public void changerStatutChambre(Long id, StatutChambre nouveauStatut) {
        Chambre chambre = trouverChambreParId(id);
        if (chambre != null) {
            Chambre chambreModifiee = Chambre.builder()
                    .id(chambre.getId())
                    .numero(chambre.getNumero())
                    .type(chambre.getType())
                    .prixParNuit(chambre.getPrixParNuit())
                    .statut(nouveauStatut)
                    .capacite(chambre.getCapacite())
                    .description(chambre.getDescription())
                    .etage(chambre.getEtage())
                    .build();

            modifierChambre(chambreModifiee);
            logger.info("Statut de la chambre {} changé vers : {}", chambre.getNumero(), nouveauStatut);
        }
    }

    /**
     * Récupère les clients de test (méthode simple pour l'instant)
     */
    public ObservableList<Client> getClients() {
        return FXCollections.unmodifiableObservableList(clients);
    }

    /**
     * Récupère toutes les réservations de test
     */
    public ObservableList<Reservation> getReservations() {
        return FXCollections.unmodifiableObservableList(reservations);
    }

    /**
     * Récupère les factures de test
     */
    public ObservableList<Facture> getFactures() {
        ObservableList<Facture> factures = FXCollections.observableArrayList();

        try {
            // Récupérer les clients de test pour créer les factures
            ObservableList<Client> clients = getClients();

            if (!clients.isEmpty()) {
                // Facture 1 - Payée
                Facture facture1 = Facture.builder()
                        .id(1L)
                        .numeroFacture("FAC-2024-001")
                        .client(clients.get(0)) // Jean Dupont
                        .dateEmission(LocalDateTime.now().minusDays(10))
                        .dateEcheance(LocalDateTime.now().minusDays(5))
                        .montantHT(new BigDecimal("200.00"))
                        .tauxTVA(new BigDecimal("0.20"))
                        .montantTVA(new BigDecimal("40.00"))
                        .montantTTC(new BigDecimal("240.00"))
                        .montantPaye(new BigDecimal("240.00"))
                        .montantRestant(BigDecimal.ZERO)
                        .statut(StatutFacture.PAYEE)
                        .notes("Séjour du 01/12/2024 au 03/12/2024")
                        .build();

                // Facture 2 - Impayée
                Facture facture2 = Facture.builder()
                        .id(2L)
                        .numeroFacture("FAC-2024-002")
                        .client(clients.get(1)) // Sophie Martin
                        .dateEmission(LocalDateTime.now().minusDays(5))
                        .dateEcheance(LocalDateTime.now().plusDays(25))
                        .montantHT(new BigDecimal("350.00"))
                        .tauxTVA(new BigDecimal("0.20"))
                        .montantTVA(new BigDecimal("70.00"))
                        .montantTTC(new BigDecimal("420.00"))
                        .montantPaye(BigDecimal.ZERO)
                        .montantRestant(new BigDecimal("420.00"))
                        .statut(StatutFacture.IMPAYEE)
                        .notes("Séjour du 28/11/2024 au 02/12/2024")
                        .build();

                // Facture 3 - Partiellement payée
                Facture facture3 = Facture.builder()
                        .id(3L)
                        .numeroFacture("FAC-2024-003")
                        .client(clients.get(2)) // Michel Bernard
                        .dateEmission(LocalDateTime.now().minusDays(7))
                        .dateEcheance(LocalDateTime.now().plusDays(23))
                        .montantHT(new BigDecimal("180.00"))
                        .tauxTVA(new BigDecimal("0.20"))
                        .montantTVA(new BigDecimal("36.00"))
                        .montantTTC(new BigDecimal("216.00"))
                        .montantPaye(new BigDecimal("100.00"))
                        .montantRestant(new BigDecimal("116.00"))
                        .statut(StatutFacture.PARTIELLEMENT_PAYEE)
                        .notes("Séjour du 25/11/2024 au 27/11/2024")
                        .build();

                factures.addAll(facture1, facture2, facture3);
                logger.info("Factures de test créées : {}", factures.size());
            }
        } catch (Exception e) {
            logger.warn("Erreur lors de la création des factures de test", e);
        }

        return factures;
    }

    /**
     * Récupère les paiements de test
     */
    public ObservableList<Paiement> getPaiements() {
        ObservableList<Paiement> paiements = FXCollections.observableArrayList();

        try {
            // Paiement 1 - Validé
            Paiement paiement1 = Paiement.builder()
                    .id(1L)
                    .numeroPaiement("PAY-2024-001")
                    .montant(new BigDecimal("240.00"))
                    .datePaiement(LocalDateTime.now().minusDays(5))
                    .typePaiement(TypePaiement.CARTE_BANCAIRE)
                    .valide(true)
                    .annule(false)
                    .notes("Paiement intégral facture FAC-2024-001")
                    .build();

            // Paiement 2 - Non validé (en attente)
            Paiement paiement2 = Paiement.builder()
                    .id(2L)
                    .numeroPaiement("PAY-2024-002")
                    .montant(new BigDecimal("100.00"))
                    .datePaiement(LocalDateTime.now().minusDays(2))
                    .typePaiement(TypePaiement.VIREMENT)
                    .valide(false)
                    .annule(false)
                    .notes("Paiement partiel facture FAC-2024-003")
                    .build();

            // Paiement 3 - Validé (partiel)
            Paiement paiement3 = Paiement.builder()
                    .id(3L)
                    .numeroPaiement("PAY-2024-003")
                    .montant(new BigDecimal("50.00"))
                    .datePaiement(LocalDateTime.now().minusDays(1))
                    .typePaiement(TypePaiement.ESPECES)
                    .valide(true)
                    .annule(false)
                    .notes("Acompte facture FAC-2024-002")
                    .build();

            paiements.addAll(paiement1, paiement2, paiement3);
            logger.info("Paiements de test créés : {}", paiements.size());
        } catch (Exception e) {
            logger.warn("Erreur lors de la création des paiements de test", e);
        }

        return paiements;
    }
}

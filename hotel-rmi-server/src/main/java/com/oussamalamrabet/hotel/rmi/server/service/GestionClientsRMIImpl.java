package com.oussamalamrabet.hotel.rmi.server.service;

import com.oussamalamrabet.hotel.common.model.Client;
import com.oussamalamrabet.hotel.common.model.TypeClient;
import com.oussamalamrabet.hotel.common.service.ClientService;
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

public class GestionClientsRMIImpl extends UnicastRemoteObject implements ClientService {
    private static final Logger logger = LoggerFactory.getLogger(GestionClientsRMIImpl.class);
    @java.io.Serial
    private static final long serialVersionUID = 1L;

    private final Map<Long, Client> clients = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public GestionClientsRMIImpl() throws RemoteException {
        super();
        initialiserDonneesTest();
        logger.info("GestionClientsRMIImpl initialisé avec {} clients", clients.size());
    }

    private void initialiserDonneesTest() {
        try {
            enregistrerClient(Client.builder()
                    .nom("Alami").prenom("Mohammed")
                    .email("mohammed.alami@email.com")
                    .telephone("0612345678")
                    .adresse("123 Rue Mohammed V, Casablanca")
                    .cin("AB123456")
                    .dateNaissance(LocalDate.of(1985, 5, 15))
                    .nationalite("Marocaine")
                    .typeClient(TypeClient.STANDARD)
                    .build());

            enregistrerClient(Client.builder()
                    .nom("Benali").prenom("Fatima")
                    .email("fatima.benali@email.com")
                    .telephone("0623456789")
                    .adresse("456 Avenue Hassan II, Rabat")
                    .cin("CD789012")
                    .dateNaissance(LocalDate.of(1990, 8, 20))
                    .nationalite("Marocaine")
                    .typeClient(TypeClient.VIP)
                    .build());

            enregistrerClient(Client.builder()
                    .nom("Martin").prenom("Jean")
                    .email("jean.martin@email.com")
                    .telephone("0634567890")
                    .adresse("789 Boulevard Zerktouni, Casablanca")
                    .cin("EF345678")
                    .dateNaissance(LocalDate.of(1982, 3, 10))
                    .nationalite("Française")
                    .typeClient(TypeClient.STANDARD)
                    .build());

            enregistrerClient(Client.builder()
                    .nom("El Idrissi").prenom("Karim")
                    .email("karim.elidrissi@email.com")
                    .telephone("0645678901")
                    .adresse("321 Rue de la Liberté, Marrakech")
                    .cin("GH901234")
                    .dateNaissance(LocalDate.of(1995, 11, 25))
                    .nationalite("Marocaine")
                    .typeClient(TypeClient.ENTREPRISE)
                    .build());
        } catch (RemoteException e) {
            logger.error("Erreur initialisation données test", e);
        }
    }

    @Override
    public synchronized Client enregistrerClient(Client client) throws RemoteException {
        if (client == null) {
            throw new RemoteException("Le client ne peut pas être null");
        }

        // Validation des champs obligatoires
        if (!validerClient(client)) {
            throw new RemoteException("Données client invalides");
        }

        // Vérifier unicité de l'email
        if (emailExiste(client.getEmail())) {
            throw new RemoteException("Un client avec cet email existe déjà: " + client.getEmail());
        }

        // Vérifier unicité du CIN si fourni
        if (client.getCin() != null && !client.getCin().trim().isEmpty() && cinExiste(client.getCin())) {
            throw new RemoteException("Un client avec ce CIN existe déjà: " + client.getCin());
        }

        logger.info("Enregistrement client: {} {} ({})", client.getPrenom(), client.getNom(), client.getEmail());
        client.setId(idGenerator.getAndIncrement());
        clients.put(client.getId(), client);
        return client;
    }

    @Override
    public synchronized Client modifierClient(Client client) throws RemoteException {
        if (client == null || client.getId() == null) {
            throw new RemoteException("Client invalide ou ID manquant");
        }
        if (!clients.containsKey(client.getId())) {
            throw new RemoteException("Client non trouvé: " + client.getId());
        }

        // Validation des données
        if (!validerClient(client)) {
            throw new RemoteException("Données client invalides");
        }

        // Vérifier unicité email (sauf pour le client actuel)
        Client existantEmail = getClientByEmail(client.getEmail());
        if (existantEmail != null && !existantEmail.getId().equals(client.getId())) {
            throw new RemoteException("Un autre client avec cet email existe déjà: " + client.getEmail());
        }

        // Vérifier unicité CIN (sauf pour le client actuel)
        if (client.getCin() != null && !client.getCin().trim().isEmpty()) {
            Client existantCin = getClientByCin(client.getCin());
            if (existantCin != null && !existantCin.getId().equals(client.getId())) {
                throw new RemoteException("Un autre client avec ce CIN existe déjà: " + client.getCin());
            }
        }

        logger.info("Modification client ID: {} ({} {})", client.getId(), client.getPrenom(), client.getNom());
        clients.put(client.getId(), client);
        return client;
    }

    @Override
    public synchronized void supprimerClient(Long id) throws RemoteException {
        logger.info("Suppression client ID: {}", id);
        if (!clients.containsKey(id)) {
            throw new RemoteException("Client non trouvé: " + id);
        }
        clients.remove(id);
    }

    @Override
    public Client getClientById(Long id) throws RemoteException {
        logger.debug("Récupération client ID: {}", id);
        Client client = clients.get(id);
        if (client == null) {
            throw new RemoteException("Client non trouvé: " + id);
        }
        return client;
    }

    @Override
    public List<Client> getAllClients() throws RemoteException {
        logger.debug("Récupération tous clients: {}", clients.size());
        return new ArrayList<>(clients.values());
    }

    @Override
    public List<Client> rechercherClientParNom(String nom) throws RemoteException {
        return clients.values().stream()
                .filter(c -> c.getNom().toLowerCase().contains(nom.toLowerCase()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Client> rechercherClientParPrenom(String prenom) throws RemoteException {
        return clients.values().stream()
                .filter(c -> c.getPrenom().toLowerCase().contains(prenom.toLowerCase()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Client> rechercherClientParNomComplet(String nom, String prenom) throws RemoteException {
        return clients.values().stream()
                .filter(c -> c.getNom().toLowerCase().contains(nom.toLowerCase()) &&
                            c.getPrenom().toLowerCase().contains(prenom.toLowerCase()))
                .collect(Collectors.toList());
    }

    @Override
    public Client getClientByEmail(String email) throws RemoteException {
        return clients.values().stream()
                .filter(c -> c.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);
    }

    @Override
    public Client getClientByCin(String cin) throws RemoteException {
        return clients.values().stream()
                .filter(c -> c.getCin() != null && c.getCin().equals(cin))
                .findFirst()
                .orElse(null);
    }

    @Override
    public List<Client> rechercherClientParTelephone(String telephone) throws RemoteException {
        return clients.values().stream()
                .filter(c -> c.getTelephone() != null && c.getTelephone().contains(telephone))
                .collect(Collectors.toList());
    }

    @Override
    public List<Client> rechercherClientParNationalite(String nationalite) throws RemoteException {
        return clients.values().stream()
                .filter(c -> c.getNationalite() != null &&
                            c.getNationalite().equalsIgnoreCase(nationalite))
                .collect(Collectors.toList());
    }

    @Override
    public List<Client> getClientsByType(TypeClient type) throws RemoteException {
        return clients.values().stream()
                .filter(c -> c.getTypeClient() == type)
                .collect(Collectors.toList());
    }

    @Override
    public List<Client> getClientsActifs() throws RemoteException {
        return new ArrayList<>(clients.values());
    }

    @Override
    public List<Client> getClientsVIP() throws RemoteException {
        return getClientsByType(TypeClient.VIP);
    }

    @Override
    public boolean emailExiste(String email) throws RemoteException {
        return clients.values().stream()
                .anyMatch(c -> c.getEmail().equalsIgnoreCase(email));
    }

    @Override
    public boolean cinExiste(String cin) throws RemoteException {
        return clients.values().stream()
                .anyMatch(c -> c.getCin() != null && c.getCin().equals(cin));
    }

    @Override
    public boolean validerClient(Client client) throws RemoteException {
        if (client == null) {
            return false;
        }

        // Nom obligatoire
        if (client.getNom() == null || client.getNom().trim().isEmpty()) {
            return false;
        }

        // Prénom obligatoire
        if (client.getPrenom() == null || client.getPrenom().trim().isEmpty()) {
            return false;
        }

        // Email obligatoire et format basique
        if (client.getEmail() == null || client.getEmail().trim().isEmpty()) {
            return false;
        }
        String email = client.getEmail().trim();
        if (!email.contains("@") || !email.contains(".") || email.length() < 5) {
            return false;
        }

        // Validation du type client
        if (client.getTypeClient() == null) {
            return false;
        }

        return true;
    }

    @Override
    public synchronized Client changerTypeClient(Long id, TypeClient nouveauType) throws RemoteException {
        logger.info("Changement type client ID {} vers {}", id, nouveauType);
        Client client = getClientById(id);
        client.setTypeClient(nouveauType);
        return modifierClient(client);
    }

    @Override
    public synchronized void promouvoirClientVIP(Long id) throws RemoteException {
        changerTypeClient(id, TypeClient.VIP);
    }

    @Override
    public long compterClientsParType(TypeClient type) throws RemoteException {
        return clients.values().stream()
                .filter(c -> c.getTypeClient() == type)
                .count();
    }

    @Override
    public long compterTotalClients() throws RemoteException {
        return clients.size();
    }

    @Override
    public List<Client> getTopClientsParReservations(int limit) throws RemoteException {
        return clients.values().stream()
                .limit(limit)
                .collect(Collectors.toList());
    }
}


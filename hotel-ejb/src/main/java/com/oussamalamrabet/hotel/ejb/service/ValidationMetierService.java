package com.oussamalamrabet.hotel.ejb.service;

import com.oussamalamrabet.hotel.common.model.*;
import com.oussamalamrabet.hotel.common.service.FacturationService;
import com.oussamalamrabet.hotel.common.service.PaiementService;
import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Stateless
@TransactionAttribute(TransactionAttributeType.SUPPORTS)
public class ValidationMetierService {
    private static final Logger logger = LoggerFactory.getLogger(ValidationMetierService.class);

    @EJB
    private FacturationService facturationService;

    @EJB
    private PaiementService paiementService;

    /**
     * Valide une réservation selon les règles métier
     */
    public List<String> validerReservation(Reservation reservation) {
        List<String> erreurs = new ArrayList<>();

        if (reservation == null) {
            erreurs.add("La réservation ne peut pas être nulle");
            return erreurs;
        }

        // Validation dates
        if (reservation.getDateDebut() == null || reservation.getDateFin() == null) {
            erreurs.add("Les dates de début et fin sont obligatoires");
        } else {
            if (reservation.getDateDebut().isAfter(reservation.getDateFin())) {
                erreurs.add("La date de début doit être antérieure à la date de fin");
            }

            if (reservation.getDateDebut().isBefore(LocalDate.now())) {
                erreurs.add("La date de début ne peut pas être dans le passé");
            }

            long duree = ChronoUnit.DAYS.between(reservation.getDateDebut(), reservation.getDateFin());
            if (duree > 365) {
                erreurs.add("La durée de séjour ne peut pas dépasser 365 jours");
            }

            if (duree < 1) {
                erreurs.add("La durée de séjour doit être d'au moins 1 jour");
            }
        }

        // Validation client
        if (reservation.getClient() == null) {
            erreurs.add("Le client est obligatoire");
        } else {
            erreurs.addAll(validerClient(reservation.getClient()));
        }

        // Validation chambre
        if (reservation.getChambre() == null) {
            erreurs.add("La chambre est obligatoire");
        } else {
            erreurs.addAll(validerChambre(reservation.getChambre()));

            // Validation capacité
            if (reservation.getNombrePersonnes() > reservation.getChambre().getCapacite()) {
                erreurs.add("Le nombre de personnes (" + reservation.getNombrePersonnes() +
                          ") dépasse la capacité de la chambre (" + reservation.getChambre().getCapacite() + ")");
            }
        }

        // Validation nombre de personnes
        if (reservation.getNombrePersonnes() <= 0) {
            erreurs.add("Le nombre de personnes doit être supérieur à 0");
        } else if (reservation.getNombrePersonnes() > 10) {
            erreurs.add("Le nombre de personnes ne peut pas dépasser 10 (pour les groupes, contacter la direction)");
        }

        // Validation montant
        if (reservation.getMontantTotal() == null || reservation.getMontantTotal().compareTo(BigDecimal.ZERO) <= 0) {
            erreurs.add("Le montant total doit être supérieur à 0");
        } else if (reservation.getMontantTotal().compareTo(BigDecimal.valueOf(50000)) > 0) {
            erreurs.add("Le montant total ne peut pas dépasser 50 000 MAD (validation manuelle requise)");
        }

        return erreurs;
    }

    /**
     * Valide un client selon les règles métier
     */
    public List<String> validerClient(Client client) {
        List<String> erreurs = new ArrayList<>();

        if (client == null) {
            erreurs.add("Le client ne peut pas être nul");
            return erreurs;
        }

        // Validation nom et prénom
        if (client.getNom() == null || client.getNom().trim().isEmpty()) {
            erreurs.add("Le nom du client est obligatoire");
        } else if (client.getNom().length() < 2) {
            erreurs.add("Le nom doit contenir au moins 2 caractères");
        } else if (client.getNom().length() > 50) {
            erreurs.add("Le nom ne peut pas dépasser 50 caractères");
        }

        if (client.getPrenom() == null || client.getPrenom().trim().isEmpty()) {
            erreurs.add("Le prénom du client est obligatoire");
        } else if (client.getPrenom().length() < 2) {
            erreurs.add("Le prénom doit contenir au moins 2 caractères");
        } else if (client.getPrenom().length() > 50) {
            erreurs.add("Le prénom ne peut pas dépasser 50 caractères");
        }

        // Validation email
        if (client.getEmail() == null || client.getEmail().trim().isEmpty()) {
            erreurs.add("L'email du client est obligatoire");
        } else if (!client.getEmail().matches("^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$")) {
            erreurs.add("L'email du client n'est pas valide");
        }

        // Validation téléphone
        if (client.getTelephone() != null && !client.getTelephone().trim().isEmpty()) {
            if (!client.getTelephone().matches("^(\\+212|0)[5-7]\\d{8}$")) {
                erreurs.add("Le numéro de téléphone n'est pas valide (format marocain attendu)");
            }
        }

        return erreurs;
    }

    /**
     * Valide une chambre selon les règles métier
     */
    public List<String> validerChambre(Chambre chambre) {
        List<String> erreurs = new ArrayList<>();

        if (chambre == null) {
            erreurs.add("La chambre ne peut pas être nulle");
            return erreurs;
        }

        // Validation numéro
        if (chambre.getNumero() == null || chambre.getNumero().trim().isEmpty()) {
            erreurs.add("Le numéro de chambre est obligatoire");
        } else if (!chambre.getNumero().matches("^\\d{3}$")) {
            erreurs.add("Le numéro de chambre doit être composé de 3 chiffres (ex: 101)");
        }

        // Validation capacité
        if (chambre.getCapacite() <= 0) {
            erreurs.add("La capacité de la chambre doit être supérieure à 0");
        } else if (chambre.getCapacite() > 8) {
            erreurs.add("La capacité de la chambre ne peut pas dépasser 8 personnes");
        }

        // Validation prix
        if (chambre.getPrixParNuit() == null || chambre.getPrixParNuit().compareTo(BigDecimal.ZERO) <= 0) {
            erreurs.add("Le prix par nuit doit être supérieur à 0");
        } else if (chambre.getPrixParNuit().compareTo(BigDecimal.valueOf(5000)) > 0) {
            erreurs.add("Le prix par nuit ne peut pas dépasser 5 000 MAD");
        } else if (chambre.getPrixParNuit().compareTo(BigDecimal.valueOf(100)) < 0) {
            erreurs.add("Le prix par nuit ne peut pas être inférieur à 100 MAD");
        }

        // Validation statut
        if (chambre.getStatut() == null) {
            erreurs.add("Le statut de la chambre est obligatoire");
        }

        return erreurs;
    }

    /**
     * Valide une facture selon les règles métier
     */
    public List<String> validerFacture(Facture facture) {
        List<String> erreurs = new ArrayList<>();

        if (facture == null) {
            erreurs.add("La facture ne peut pas être nulle");
            return erreurs;
        }

        // Validation montants
        if (facture.getMontantTTC() == null || facture.getMontantTTC().compareTo(BigDecimal.ZERO) <= 0) {
            erreurs.add("Le montant TTC doit être supérieur à 0");
        }

        if (facture.getMontantPaye() != null && facture.getMontantTTC() != null) {
            if (facture.getMontantPaye().compareTo(facture.getMontantTTC()) > 0) {
                erreurs.add("Le montant payé ne peut pas dépasser le montant total");
            }
        }

        // Validation TVA
        if (facture.getTauxTVA() != null) {
            if (facture.getTauxTVA().compareTo(BigDecimal.ZERO) < 0 ||
                facture.getTauxTVA().compareTo(BigDecimal.valueOf(0.50)) > 0) {
                erreurs.add("Le taux de TVA doit être entre 0% et 50%");
            }
        }

        return erreurs;
    }

    /**
     * Valide un paiement selon les règles métier
     */
    public List<String> validerPaiement(Paiement paiement) {
        List<String> erreurs = new ArrayList<>();

        if (paiement == null) {
            erreurs.add("Le paiement ne peut pas être nul");
            return erreurs;
        }

        // Validation montant
        if (paiement.getMontant() == null || paiement.getMontant().compareTo(BigDecimal.ZERO) <= 0) {
            erreurs.add("Le montant du paiement doit être supérieur à 0");
        } else if (paiement.getMontant().compareTo(BigDecimal.valueOf(100000)) > 0) {
            erreurs.add("Le montant du paiement ne peut pas dépasser 100 000 MAD (validation manuelle requise)");
        }

        // Validation type de paiement
        if (paiement.getTypePaiement() == null) {
            erreurs.add("Le type de paiement est obligatoire");
        }

        // Validations spécifiques selon le type de paiement
        if (paiement.getTypePaiement() == TypePaiement.CARTE_BANCAIRE ||
            paiement.getTypePaiement() == TypePaiement.CARTE_CREDIT) {
            if (paiement.getDerniers4ChiffresCarte() == null ||
                !paiement.getDerniers4ChiffresCarte().matches("\\d{4}")) {
                erreurs.add("Les 4 derniers chiffres de la carte sont obligatoires");
            }
        }

        if (paiement.getTypePaiement() == TypePaiement.CHEQUE) {
            if (paiement.getNumeroCheque() == null || paiement.getNumeroCheque().trim().isEmpty()) {
                erreurs.add("Le numéro de chèque est obligatoire");
            }
            if (paiement.getBanqueEmettrice() == null || paiement.getBanqueEmettrice().trim().isEmpty()) {
                erreurs.add("La banque émettrice du chèque est obligatoire");
            }
        }

        return erreurs;
    }

    /**
     * Valide la cohérence d'une transaction complète (réservation + facture + paiements)
     */
    @TransactionAttribute(TransactionAttributeType.SUPPORTS)
    public List<String> validerTransactionComplete(Reservation reservation, Facture facture, List<Paiement> paiements) {
        List<String> erreurs = new ArrayList<>();

        try {
            // Validation de chaque composant
            erreurs.addAll(validerReservation(reservation));
            erreurs.addAll(validerFacture(facture));

            if (paiements != null) {
                for (Paiement paiement : paiements) {
                    erreurs.addAll(validerPaiement(paiement));
                }
            }

            // Validation de la cohérence entre les composants
            if (facture != null && reservation != null) {
                if (!facture.getReservation().getId().equals(reservation.getId())) {
                    erreurs.add("La facture ne correspond pas à la réservation");
                }

                if (!facture.getClient().getId().equals(reservation.getClient().getId())) {
                    erreurs.add("Le client de la facture ne correspond pas au client de la réservation");
                }
            }

            // Validation de la cohérence des paiements
            if (paiements != null && facture != null) {
                BigDecimal totalPaiements = paiements.stream()
                        .filter(Paiement::estActif)
                        .map(Paiement::getMontant)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                if (totalPaiements.compareTo(facture.getMontantTTC()) > 0) {
                    erreurs.add("Le total des paiements dépasse le montant de la facture");
                }
            }

        } catch (Exception e) {
            logger.error("Erreur lors de la validation de transaction", e);
            erreurs.add("Erreur technique lors de la validation: " + e.getMessage());
        }

        return erreurs;
    }

    /**
     * Vérifie si une opération peut être exécutée selon les règles métier
     */
    public boolean peutExecuterOperation(String operation, Object objet, String utilisateur) {
        logger.debug("Vérification permission pour opération '{}' par utilisateur '{}'", operation, utilisateur);

        try {
            switch (operation.toLowerCase()) {
                case "modifier_reservation":
                    if (objet instanceof Reservation) {
                        Reservation reservation = (Reservation) objet;
                        return reservation.getStatut() == StatutReservation.EN_ATTENTE ||
                               reservation.getStatut() == StatutReservation.CONFIRMEE;
                    }
                    return false;

                case "annuler_facture":
                    if (objet instanceof Facture) {
                        Facture facture = (Facture) objet;
                        return facture.getStatut() != StatutFacture.PAYEE;
                    }
                    return false;

                case "rembourser_paiement":
                    if (objet instanceof Paiement) {
                        Paiement paiement = (Paiement) objet;
                        return paiement.estActif() && !paiement.isAnnule();
                    }
                    return false;

                default:
                    logger.warn("Opération inconnue: {}", operation);
                    return false;
            }
        } catch (Exception e) {
            logger.error("Erreur lors de la vérification des permissions", e);
            return false;
        }
    }
}

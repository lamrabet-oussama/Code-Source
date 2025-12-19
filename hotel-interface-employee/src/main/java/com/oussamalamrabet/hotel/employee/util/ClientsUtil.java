package com.oussamalamrabet.hotel.employee.util;

import com.oussamalamrabet.hotel.common.model.Client;
import com.oussamalamrabet.hotel.common.model.TypeClient;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.time.LocalDate;
import java.time.Period;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Utilitaires pour l'interface des clients
 */
public class ClientsUtil {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$"
    );

    /**
     * Formate l'affichage du type client avec icône appropriée
     */
    public static String formatTypeClient(TypeClient type) {
        if (type == null) return "N/A";

        return switch (type) {
            case STANDARD -> "👤 " + type.getLibelle();
            case VIP -> "⭐ " + type.getLibelle();
            case ENTREPRISE -> "🏢 " + type.getLibelle();
            default -> "❓ " + type.getLibelle();
        };
    }

    /**
     * Formate le nom complet du client
     */
    public static String formatNomComplet(Client client) {
        if (client == null) return "N/A";

        StringBuilder nom = new StringBuilder();
        if (client.getPrenom() != null && !client.getPrenom().trim().isEmpty()) {
            nom.append(client.getPrenom().trim());
        }
        if (client.getNom() != null && !client.getNom().trim().isEmpty()) {
            if (nom.length() > 0) nom.append(" ");
            nom.append(client.getNom().trim().toUpperCase());
        }

        return nom.length() > 0 ? nom.toString() : "N/A";
    }

    /**
     * Calcule l'âge d'un client à partir de sa date de naissance
     */
    public static String formatAge(LocalDate dateNaissance) {
        if (dateNaissance == null) return "N/A";

        int age = Period.between(dateNaissance, LocalDate.now()).getYears();
        return age + " ans";
    }

    /**
     * Formate le téléphone avec indicatif si marocain
     */
    public static String formatTelephone(String telephone) {
        if (telephone == null || telephone.trim().isEmpty()) return "N/A";

        String tel = telephone.trim();

        // Si commence par 0 et fait 10 chiffres, probablement marocain
        if (tel.matches("^0\\d{9}$")) {
            return "+212 " + tel.substring(1);
        }

        return tel;
    }

    /**
     * Valide les données d'un client
     */
    public static Optional<String> validerClient(Client client) {
        if (client == null) {
            return Optional.of("Client invalide");
        }

        // Nom obligatoire
        if (client.getNom() == null || client.getNom().trim().isEmpty()) {
            return Optional.of("Le nom est obligatoire");
        }

        // Prénom obligatoire
        if (client.getPrenom() == null || client.getPrenom().trim().isEmpty()) {
            return Optional.of("Le prénom est obligatoire");
        }

        // Email obligatoire et valide
        if (client.getEmail() == null || client.getEmail().trim().isEmpty()) {
            return Optional.of("L'email est obligatoire");
        }

        if (!EMAIL_PATTERN.matcher(client.getEmail().trim()).matches()) {
            return Optional.of("Format d'email invalide");
        }

        // Type client obligatoire
        if (client.getTypeClient() == null) {
            return Optional.of("Le type de client est obligatoire");
        }

        // Validation de la date de naissance si fournie
        if (client.getDateNaissance() != null) {
            LocalDate dateNaissance = client.getDateNaissance();
            LocalDate today = LocalDate.now();

            if (dateNaissance.isAfter(today)) {
                return Optional.of("La date de naissance ne peut pas être dans le futur");
            }

            long age = Period.between(dateNaissance, today).getYears();
            if (age > 120) {
                return Optional.of("Âge trop élevé (maximum 120 ans)");
            }
        }

        return Optional.empty(); // Pas d'erreur
    }

    /**
     * Affiche une confirmation de suppression
     */
    public static boolean confirmerSuppression(Client client) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Supprimer le client " + formatNomComplet(client));

        String details = String.format(
            "Êtes-vous sûr de vouloir supprimer ce client ?\n\n" +
            "Nom complet: %s\n" +
            "Email: %s\n" +
            "Type: %s\n" +
            "CIN: %s\n\n" +
            "⚠️ Cette action est irréversible et supprimera aussi l'historique de ses réservations.",
            formatNomComplet(client),
            client.getEmail() != null ? client.getEmail() : "N/A",
            client.getTypeClient() != null ? client.getTypeClient().getLibelle() : "N/A",
            client.getCin() != null ? client.getCin() : "N/A"
        );

        alert.setContentText(details);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /**
     * Affiche une confirmation de promotion VIP
     */
    public static boolean confirmerPromotionVIP(Client client) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Promotion VIP");
        alert.setHeaderText("Promouvoir " + formatNomComplet(client) + " en VIP");

        String message = String.format(
            "Voulez-vous promouvoir ce client au statut VIP ?\n\n" +
            "Client: %s\n" +
            "Email: %s\n" +
            "Type actuel: %s\n\n" +
            "✨ Les clients VIP bénéficient d'avantages spéciaux et d'un service prioritaire.",
            formatNomComplet(client),
            client.getEmail(),
            client.getTypeClient() != null ? client.getTypeClient().getLibelle() : "N/A"
        );

        alert.setContentText(message);

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /**
     * Génère un email suggéré basé sur le nom et prénom
     */
    public static String genererEmailSuggere(String prenom, String nom) {
        if (prenom == null || nom == null || prenom.trim().isEmpty() || nom.trim().isEmpty()) {
            return "";
        }

        String prenomClean = prenom.trim().toLowerCase().replaceAll("[^a-z]", "");
        String nomClean = nom.trim().toLowerCase().replaceAll("[^a-z]", "");

        return prenomClean + "." + nomClean + "@email.com";
    }

    /**
     * Formate l'adresse de manière compacte
     */
    public static String formatAdresseCompacte(String adresse) {
        if (adresse == null || adresse.trim().isEmpty()) {
            return "Adresse non renseignée";
        }

        String[] lignes = adresse.trim().split("\n");
        if (lignes.length > 1) {
            return lignes[0] + "...";
        }

        return adresse.length() > 50 ? adresse.substring(0, 47) + "..." : adresse;
    }

    /**
     * Détermine la couleur selon le type de client (pour CSS)
     */
    public static String getCouleurTypeClient(TypeClient type) {
        if (type == null) return "#6c757d";

        return switch (type) {
            case STANDARD -> "#495057";
            case VIP -> "#dc3545";
            case ENTREPRISE -> "#6f42c1";
            default -> "#6c757d";
        };
    }

    /**
     * Vérifie si un client est considéré comme "jeune" (moins de 30 ans)
     */
    public static boolean estClientJeune(LocalDate dateNaissance) {
        if (dateNaissance == null) return false;
        return Period.between(dateNaissance, LocalDate.now()).getYears() < 30;
    }

    /**
     * Vérifie si un client est considéré comme "senior" (plus de 65 ans)
     */
    public static boolean estClientSenior(LocalDate dateNaissance) {
        if (dateNaissance == null) return false;
        return Period.between(dateNaissance, LocalDate.now()).getYears() >= 65;
    }
}

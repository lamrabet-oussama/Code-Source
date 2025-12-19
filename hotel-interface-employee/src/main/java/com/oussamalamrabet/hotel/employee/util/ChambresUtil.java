package com.oussamalamrabet.hotel.employee.util;

import com.oussamalamrabet.hotel.common.model.Chambre;
import com.oussamalamrabet.hotel.common.model.StatutChambre;
import com.oussamalamrabet.hotel.common.model.TypeChambre;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Utilitaires pour l'interface des chambres
 */
public class ChambresUtil {

    /**
     * Formate l'affichage du statut avec couleur appropriée
     */
    public static String formatStatut(StatutChambre statut) {
        if (statut == null) return "N/A";
        
        return switch (statut) {
            case DISPONIBLE -> "✅ " + statut.getLibelle();
            case OCCUPEE -> "🔒 " + statut.getLibelle();
            case MAINTENANCE -> "🔧 " + statut.getLibelle();
            default -> "❓ " + statut.getLibelle();
        };
    }

    /**
     * Formate l'affichage du type de chambre
     */
    public static String formatType(TypeChambre type) {
        if (type == null) return "N/A";
        
        return switch (type) {
            case SIMPLE -> "🛏️ " + type.getLibelle();
            case DOUBLE -> "🛏️🛏️ " + type.getLibelle();
            case SUITE -> "🏨 " + type.getLibelle();
            case SUITE_DELUXE -> "🏨⭐ " + type.getLibelle();
            case FAMILIALE -> "👨‍👩‍👧‍👦 " + type.getLibelle();
            default -> "🏠 " + type.getLibelle();
        };
    }

    /**
     * Formate le prix avec la devise
     */
    public static String formatPrix(BigDecimal prix) {
        if (prix == null) return "N/A";
        return String.format("%.2f MAD", prix);
    }

    /**
     * Valide les données d'une chambre
     */
    public static Optional<String> validerChambre(Chambre chambre) {
        if (chambre == null) {
            return Optional.of("Chambre invalide");
        }
        
        if (chambre.getNumero() == null || chambre.getNumero().trim().isEmpty()) {
            return Optional.of("Le numéro de chambre est obligatoire");
        }
        
        if (chambre.getType() == null) {
            return Optional.of("Le type de chambre est obligatoire");
        }
        
        if (chambre.getPrixParNuit() == null || chambre.getPrixParNuit().compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.of("Le prix par nuit doit être supérieur à 0");
        }
        
        if (chambre.getCapacite() <= 0) {
            return Optional.of("La capacité doit être supérieure à 0");
        }
        
        if (chambre.getEtage() <= 0) {
            return Optional.of("L'étage doit être supérieur à 0");
        }
        
        return Optional.empty(); // Pas d'erreur
    }

    /**
     * Affiche une confirmation de suppression
     */
    public static boolean confirmerSuppression(Chambre chambre) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Supprimer la chambre " + chambre.getNumero());
        alert.setContentText(
            String.format("Êtes-vous sûr de vouloir supprimer cette chambre ?\n\n" +
                "Numéro: %s\n" +
                "Type: %s\n" +
                "Prix: %s\n\n" +
                "Cette action est irréversible.",
                chambre.getNumero(),
                chambre.getType() != null ? chambre.getType().getLibelle() : "N/A",
                formatPrix(chambre.getPrixParNuit()))
        );
        
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /**
     * Génère un numéro de chambre suggéré basé sur l'étage et le type
     */
    public static String genererNumeroSuggere(int etage, TypeChambre type, int position) {
        String prefix = String.valueOf(etage);
        String suffix = String.format("%02d", position);
        return prefix + suffix;
    }

    /**
     * Calcule la capacité recommandée selon le type
     */
    public static int getCapaciteRecommandee(TypeChambre type) {
        if (type == null) return 2;
        
        return switch (type) {
            case SIMPLE -> 1;
            case DOUBLE -> 2;
            case SUITE -> 4;
            case SUITE_DELUXE -> 4;
            case FAMILIALE -> 5;
            default -> 2;
        };
    }
}

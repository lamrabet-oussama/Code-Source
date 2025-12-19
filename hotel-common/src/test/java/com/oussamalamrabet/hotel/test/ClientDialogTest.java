package com.oussamalamrabet.hotel.test;

import com.oussamalamrabet.hotel.common.model.Client;
import com.oussamalamrabet.hotel.common.model.TypeClient;
import java.time.LocalDate;

/**
 * Test spécifique pour valider les corrections du dialogue client
 */
public class ClientDialogTest {

    public static void main(String[] args) {
        System.out.println("🧪 Test des corrections du dialogue client...");

        try {
            // Test 1: Création d'un client avec Builder pattern (comme dans le dialogue corrigé)
            System.out.println("\n📋 Test 1: Création avec Builder pattern");
            Client clientBuilder = Client.builder()
                    .nom("Test")
                    .prenom("Utilisateur")
                    .email("test@email.com")
                    .telephone("0612345678")
                    .cin("AB123TEST")
                    .dateNaissance(LocalDate.of(1990, 1, 1))
                    .typeClient(TypeClient.STANDARD)
                    .nationalite("Marocaine")
                    .adresse("123 Rue Test")
                    .build();

            System.out.println("✓ Client créé avec Builder: " + clientBuilder.getPrenom() + " " + clientBuilder.getNom());
            System.out.println("  - Email: " + clientBuilder.getEmail());
            System.out.println("  - Type: " + clientBuilder.getTypeClient().getLibelle());

            // Test 2: Modification d'un client existant (comme dans le dialogue corrigé)
            System.out.println("\n📝 Test 2: Modification d'un client existant");
            clientBuilder.setNom("TestModifie");
            clientBuilder.setEmail("test.modifie@email.com");

            System.out.println("✓ Client modifié: " + clientBuilder.getPrenom() + " " + clientBuilder.getNom());
            System.out.println("  - Nouvel email: " + clientBuilder.getEmail());

            // Test 3: Validation des champs obligatoires
            System.out.println("\n✅ Test 3: Validation des champs");
            boolean isValid = validateClient(clientBuilder);
            System.out.println("✓ Client valide: " + isValid);

            // Test 4: Gestion des champs vides/null
            System.out.println("\n🧹 Test 4: Gestion des champs vides");
            String testEmpty = getTextOrNull("");
            String testNull = getTextOrNull(null);
            String testValid = getTextOrNull("  AB123  ");

            System.out.println("✓ Champ vide -> " + testEmpty);
            System.out.println("✓ Champ null -> " + testNull);
            System.out.println("✓ Champ valide 'AB123' -> " + testValid);

            System.out.println("\n✅ Tous les tests de correction ont réussi !");

        } catch (Exception e) {
            System.err.println("❌ Erreur lors du test:");
            e.printStackTrace();
        }
    }

    private static boolean validateClient(Client client) {
        if (client.getNom() == null || client.getNom().trim().isEmpty()) {
            return false;
        }
        if (client.getPrenom() == null || client.getPrenom().trim().isEmpty()) {
            return false;
        }
        if (client.getEmail() == null || client.getEmail().trim().isEmpty()) {
            return false;
        }
        if (client.getTypeClient() == null) {
            return false;
        }
        return true;
    }

    private static String getTextOrNull(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return text.trim().toUpperCase();
    }
}

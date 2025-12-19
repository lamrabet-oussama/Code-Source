package com.oussamalamrabet.hotel.common.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String username;
    private String password;
    private String email;
    private Role role;
    private boolean actif;
    private LocalDateTime dateCreation;
    private LocalDateTime derniereConnexion;

    public enum Role {
        ADMIN("Administrateur", new String[]{"READ", "WRITE", "DELETE", "RAPPORT", "CONFIG"}),
        MANAGER("Manager", new String[]{"READ", "WRITE", "RAPPORT"}),
        RECEPTIONNISTE("Réceptionniste", new String[]{"READ", "WRITE"}),
        CLIENT("Client", new String[]{"READ", "RESERVE"});

        private final String libelle;
        private final String[] permissions;

        Role(String libelle, String[] permissions) {
            this.libelle = libelle;
            this.permissions = permissions;
        }

        public String getLibelle() {
            return libelle;
        }

        public String[] getPermissions() {
            return permissions;
        }

        public boolean hasPermission(String permission) {
            for (String p : permissions) {
                if (p.equals(permission)) {
                    return true;
                }
            }
            return false;
        }
    }
}


package com.oussamalamrabet.hotel.common.model;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
public class ClientUser extends User {
    private static final long serialVersionUID = 1L;

    private Long clientId;
    private String nom;
    private String prenom;
    private String cin;
    private String telephone;
}


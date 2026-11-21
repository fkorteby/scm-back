package com.simple_cabinet_medical.Backend.dto;

import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Critères de recherche avancée des patients.
 * Tous les champs sont optionnels : seuls les champs renseignés sont utilisés dans le filtre.
 */

@Setter
@Getter
public class PatientSearchCriteria {

    /** Cabinet (client) auquel appartiennent les patients. Null = tous les patients accessibles. */
    private Long clientId;

    private String nom;

    private String prenom;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateNaissance;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateNaissanceMin;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateNaissanceMax;

    private String numeroTel;

    /* Documents d'identification */

    private String cin;

    private String passport;

    private String numeroSecuriteSociale;

    private String acteNaissance;

    /* Situation familiale et assurance */

    private String situation;

    private Boolean assurance;
}

package com.simple_cabinet_medical.Backend.dto.ia;

public record TraitementHistoriqueDto(
        String medicament,   // nom commercial
        String dci,
        String dosage,
        String forme,
        String posologie,
        String duree
) {}
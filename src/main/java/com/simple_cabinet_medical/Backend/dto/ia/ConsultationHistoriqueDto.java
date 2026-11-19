package com.simple_cabinet_medical.Backend.dto.ia;

import java.time.LocalDate;
import java.util.List;

public record ConsultationHistoriqueDto(
        Long idConsultation,
        LocalDate dateConsultation,
        String motifConsultation,
        String resultatExamenClinique,
        String resultatExamenParacliniques,
        String diagnosticMedical,
        String catEvolution,
        List<TraitementHistoriqueDto> traitements
) {}

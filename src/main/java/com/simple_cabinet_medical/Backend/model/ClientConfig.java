package com.simple_cabinet_medical.Backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.rest.core.annotation.RestResource;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ClientConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idClientConfig;

    @OneToOne(mappedBy = "clientConfig")
    @JsonIgnore
    @RestResource(exported = false)
    private Client client;

    @Column(nullable = false)
    private String heureDebutTravail;
    @Column(nullable = false)
    private String heureFinTravail;
    @Column(nullable = false)
    private int dureeRendezVous;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentPrintMode documentPrintMode = DocumentPrintMode.PRINT;

    @Column(nullable = false)
    private boolean useDefaultMedicament = true;

    @Column(nullable = false)
    private boolean useDefaultForms = true;

    @Column(nullable = false)
    private boolean useDefaultDuree = true;

    @Column(nullable = false)
    private boolean useDefaultPosologie = true;

    @Column(nullable = false)
    private boolean useDefaultMotifs = true;

    @Column(nullable = false)
    private boolean useDefaultConduit = true;

    @Column(nullable = false)
    private boolean useDefaultParClinique = true;

    @Column(nullable = false)
    private boolean useDefaultOptionPatClinique = true;

    @Column(columnDefinition = "TEXT")
    private String htmlContent;

    @Column(columnDefinition = "TEXT")
    private String headerConfigJson;

    @Min(0)
    @Max(10)
    @Column(nullable = false)
    private int chatGptNbConsultations = 3;

//    @Column(columnDefinition = "TEXT")
//    private String chatGptPromptTemplate;
}

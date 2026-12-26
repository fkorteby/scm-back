package com.simple_cabinet_medical.Backend.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;


@Entity
public class OrdonnanceType extends BasedObject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idOrdonnanceType;

    @Column(nullable = false)
    private String name;

    // Les traitements sont gérés via leur propre ressource (/traitements).
    // READ_ONLY empêche un PATCH/POST de remplacer la collection managée par Hibernate
    // (sinon : "A collection with cascade=all-delete-orphan was no longer referenced").
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @OneToMany(mappedBy = "ordonnanceType", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Traitement> traitements = new HashSet<>();


    public OrdonnanceType(Long idOrdonnanceType, String name, Set<Traitement> traitements) {
        this.idOrdonnanceType = idOrdonnanceType;
        this.name = name;
        setTraitements(traitements);
    }

    public OrdonnanceType() {

    }

    public Long getIdOrdonnanceType() {
        return idOrdonnanceType;
    }

    public void setIdOrdonnanceType(Long idOrdonnanceType) {
        this.idOrdonnanceType = idOrdonnanceType;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Set<Traitement> getTraitements() {
        return traitements;
    }

    public void setTraitements(Set<Traitement> traitements) {
        if (traitements == this.traitements) {
            return;
        }
        if (this.traitements == null) {
            this.traitements = new HashSet<>();
        }
        this.traitements.clear();
        if (traitements != null) {
            traitements.forEach(this::addTraitement);
        }
    }

    public void addTraitement(Traitement traitement) {
        if (traitement == null) {
            return;
        }
        if (this.traitements == null) {
            this.traitements = new HashSet<>();
        }
        traitement.setOrdonnanceType(this);
        this.traitements.add(traitement);
    }

    public void removeTraitement(Traitement traitement) {
        if (this.traitements == null || traitement == null) {
            return;
        }
        traitement.setOrdonnanceType(null);
        this.traitements.remove(traitement);
    }
}

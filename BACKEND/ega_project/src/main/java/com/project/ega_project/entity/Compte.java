package com.project.ega_project.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.project.ega_project.model.TypeCompte;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Table(name = "comptes", 
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"numero_compte"})
    },
    indexes = {
        @jakarta.persistence.Index(name = "idx_compte_numero", columnList = "numero_compte"),
        @jakarta.persistence.Index(name = "idx_compte_client", columnList = "client_id"),
        @jakarta.persistence.Index(name = "idx_compte_type", columnList = "type_compte"),
        @jakarta.persistence.Index(name = "idx_compte_actif", columnList = "actif"),
        @jakarta.persistence.Index(name = "idx_compte_date_creation", columnList = "date_creation")
    }
)
public abstract class Compte {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_compte", nullable = false)
    private String numeroCompte;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_compte", nullable = false)
    private TypeCompte typeCompte;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    @DecimalMin(value = "0.0", inclusive = true)
    @Column(precision = 19, scale = 4)
    private BigDecimal solde = BigDecimal.ZERO;

    @Column(nullable = false)
    private Boolean actif = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false)
    private Client proprietaire;

    public Compte() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumeroCompte() {
        return numeroCompte;
    }

    public void setNumeroCompte(String numeroCompte) {
        this.numeroCompte = numeroCompte;
    }

    public TypeCompte getTypeCompte() {
        return typeCompte;
    }

    public void setTypeCompte(TypeCompte typeCompte) {
        this.typeCompte = typeCompte;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public BigDecimal getSolde() {
        return solde;
    }

    public void setSolde(BigDecimal solde) {
        this.solde = solde;
    }

    public Client getProprietaire() {
        return proprietaire;
    }

    public void setProprietaire(Client proprietaire) {
        this.proprietaire = proprietaire;
    }

    public Boolean getActif() {
        return actif;
    }

    public void setActif(Boolean actif) {
        this.actif = actif;
    }
}

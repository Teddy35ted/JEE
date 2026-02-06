package com.project.ega_project.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.project.ega_project.entity.Client;
import com.project.ega_project.entity.Compte;

public interface CompteRepository extends JpaRepository<Compte, Long> {
    Optional<Compte> findByNumeroCompte(String numeroCompte);
    
    // Alias pour IBAN (utilise numeroCompte)
    default Optional<Compte> findByNumeroIban(String numeroIban) {
        return findByNumeroCompte(numeroIban);
    }
    
    @Query("SELECT c FROM Compte c LEFT JOIN FETCH c.proprietaire WHERE c.proprietaire = :client")
    List<Compte> findByProprietaire(@Param("client") Client client);
    
    @Query("SELECT c FROM Compte c LEFT JOIN FETCH c.proprietaire WHERE c.proprietaire.id = :proprietaireId")
    List<Compte> findByProprietaireIdOptimized(@Param("proprietaireId") Long proprietaireId);
    
    // Projection DTO pour optimiser le chargement des comptes (sans charger toutes les relations)
    @Query("SELECT new map(c.id as id, c.numeroCompte as numeroCompte, c.typeCompte as typeCompte, " +
           "c.solde as solde, c.dateCreation as dateCreation, c.actif as actif, c.proprietaire.id as clientId) " +
           "FROM Compte c WHERE c.actif = true ORDER BY c.dateCreation DESC")
    List<java.util.Map<String, Object>> findAllComptesProjection();
    
    List<Compte> findByProprietaireId(Long proprietaireId);
    long countByActif(Boolean actif);
    
    // Méthodes pour la suppression en cascade
    void deleteByProprietaireId(Long proprietaireId);
}

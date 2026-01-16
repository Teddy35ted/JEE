package com.project.ega_project.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.project.ega_project.entity.Client;

public interface ClientRepository extends JpaRepository<Client, Long> {
    Optional<Client> findByEmail(String email);
    long countByActif(Boolean actif);
    
    // Requête optimisée avec LEFT JOIN FETCH pour éviter les requêtes N+1
    @Query("SELECT DISTINCT c FROM Client c LEFT JOIN FETCH c.utilisateur WHERE c.utilisateur.role <> com.project.ega_project.model.Role.ROLE_ADMIN OR c.utilisateur IS NULL")
    Page<Client> findAllClientsOptimized(Pageable pageable);
    
    // Compter uniquement les clients non-admin
    @Query("SELECT COUNT(DISTINCT c) FROM Client c LEFT JOIN c.utilisateur u WHERE u.role <> com.project.ega_project.model.Role.ROLE_ADMIN OR u IS NULL")
    long countNonAdminClients();
    
    // Compter les clients actifs non-admin
    @Query("SELECT COUNT(DISTINCT c) FROM Client c LEFT JOIN c.utilisateur u WHERE c.actif = :actif AND (u.role <> com.project.ega_project.model.Role.ROLE_ADMIN OR u IS NULL)")
    long countNonAdminClientsByActif(@Param("actif") Boolean actif);
    
    // Recherche optimisée avec fetch
    @Query("SELECT DISTINCT c FROM Client c LEFT JOIN FETCH c.utilisateur " +
           "WHERE (LOWER(c.nom) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(c.prenom) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(c.email) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Client> searchClientsOptimized(@Param("search") String search, Pageable pageable);
}

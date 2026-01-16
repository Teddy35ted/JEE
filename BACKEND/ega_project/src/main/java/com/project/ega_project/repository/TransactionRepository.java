package com.project.ega_project.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.project.ega_project.entity.Compte;
import com.project.ega_project.entity.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByCompteSource_NumeroCompteOrCompteDestination_NumeroCompte(String sourceIban, String destIban);
    List<Transaction> findByCompteSource_NumeroCompteAndDateTransactionBetween(String numeroIban, LocalDateTime start, LocalDateTime end);
    List<Transaction> findByCompteSourceInOrCompteDestinationInOrderByDateOperationDesc(List<Compte> comptes1, List<Compte> comptes2);
    
    /**
     * Recherche les transactions d'un compte (source ou destination) dans une période donnée
     * Utilise les IDs au lieu des numéros IBAN pour éviter les problèmes de LEFT JOIN
     */
    @Query("SELECT t FROM Transaction t WHERE " +
           "(t.compteSource.id = :compteId " +
           "OR (t.compteDestination IS NOT NULL AND t.compteDestination.id = :compteId)) " +
           "AND t.dateTransaction >= :start " +
           "AND t.dateTransaction <= :end " +
           "ORDER BY t.dateTransaction DESC")
    List<Transaction> findByCompteIdAndDateBetween(
        @Param("compteId") Long compteId,
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end
    );
    
    // Projection DTO pour optimiser le comptage des transactions
    @Query("SELECT COUNT(t) FROM Transaction t WHERE " +
           "t.dateTransaction >= :start AND t.dateTransaction <= :end")
    long countTransactionsBetweenDates(
        @Param("start") LocalDateTime start,
        @Param("end") LocalDateTime end
    );
    
    // Méthodes pour la suppression en cascade
    void deleteByCompteSourceId(Long compteId);
    void deleteByCompteDestinationId(Long compteId);
}

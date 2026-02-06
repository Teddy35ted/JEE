package com.project.ega_project.service;

import java.math.BigDecimal;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import com.project.ega_project.dto.DepotRequest;
import com.project.ega_project.dto.RetraitRequest;
import com.project.ega_project.dto.VirementRequest;
import com.project.ega_project.entity.Compte;
import com.project.ega_project.entity.Transaction;
import com.project.ega_project.entity.Utilisateur;
import com.project.ega_project.exception.BadRequestException;
import com.project.ega_project.exception.NotFoundException;
import com.project.ega_project.model.Role;
import com.project.ega_project.model.TransactionType;
import com.project.ega_project.repository.CompteRepository;
import com.project.ega_project.repository.TransactionRepository;
import com.project.ega_project.repository.UtilisateurRepository;

@Service
@Transactional
public class OperationService {
    
    private static final Logger log = LoggerFactory.getLogger(OperationService.class);
    
    private final CompteRepository compteRepository;
    private final TransactionRepository transactionRepository;
    private final UtilisateurRepository utilisateurRepository;

    public OperationService(CompteRepository compteRepository, TransactionRepository transactionRepository,
                           UtilisateurRepository utilisateurRepository) {
        this.compteRepository = compteRepository;
        this.transactionRepository = transactionRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    /**
     * Perform a deposit operation with ownership verification
     * @param req The deposit request
     * @param authenticatedUsername The username of the authenticated user
     */
    public void depot(DepotRequest req, String authenticatedUsername) {
        Compte compte = getCompte(req.numeroIban());
        verifierCompteActif(compte);
        verifierClientActif(compte);
        
        // SECURITY FIX: Verify ownership for non-admin users
        verifierProprietaire(compte, authenticatedUsername);
        
        if (req.montant().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Le montant du dépôt doit être positif");
        }
        if (req.montant().compareTo(new BigDecimal("1000000")) > 0) {
            throw new BadRequestException("Le montant du dépôt ne peut pas dépasser 1,000,000 FCFA");
        }
        
        compte.setSolde(compte.getSolde().add(req.montant()));
        compteRepository.save(compte);
        recordTransaction(TransactionType.DEPOT, req.montant(), compte, null, req.description());
        
        log.info("Depot effectué: {} sur compte {} par {}", req.montant(), req.numeroIban(), authenticatedUsername);
    }

    /**
     * Perform a withdrawal operation with ownership verification
     * @param req The withdrawal request
     * @param authenticatedUsername The username of the authenticated user
     */
    public void retrait(RetraitRequest req, String authenticatedUsername) {
        Compte compte = getCompte(req.numeroIban());
        verifierCompteActif(compte);
        verifierClientActif(compte);
        
        // SECURITY FIX: Verify ownership for non-admin users
        verifierProprietaire(compte, authenticatedUsername);
        
        if (req.montant().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Le montant du retrait doit être positif");
        }
        if (req.montant().compareTo(new BigDecimal("1000000")) > 0) {
            throw new BadRequestException("Le montant du retrait ne peut pas dépasser 1,000,000 FCFA");
        }
        if (compte.getSolde().compareTo(req.montant()) < 0) {
            throw new BadRequestException("Solde insuffisant pour le retrait");
        }
        
        compte.setSolde(compte.getSolde().subtract(req.montant()));
        compteRepository.save(compte);
        recordTransaction(TransactionType.RETRAIT, req.montant(), compte, null, req.description());
        
        log.info("Retrait effectué: {} sur compte {} par {}", req.montant(), req.numeroIban(), authenticatedUsername);
    }

    /**
     * Perform a transfer operation with ownership verification
     * Uses SERIALIZABLE isolation to prevent race conditions
     * @param req The transfer request
     * @param authenticatedUsername The username of the authenticated user
     */
    @Transactional(isolation = Isolation.SERIALIZABLE)
    public void virement(VirementRequest req, String authenticatedUsername) {
        if (req.sourceIban() == null || req.sourceIban().trim().isEmpty()) {
            throw new BadRequestException("L'IBAN source est obligatoire");
        }
        if (req.destinationIban() == null || req.destinationIban().trim().isEmpty()) {
            throw new BadRequestException("L'IBAN destination est obligatoire");
        }
        if (req.sourceIban().equals(req.destinationIban())) {
            throw new BadRequestException("Le compte source et destination doivent être différents");
        }
        if (req.montant().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Le montant du virement doit être positif");
        }
        if (req.montant().compareTo(new BigDecimal("1000000")) > 0) {
            throw new BadRequestException("Le montant du virement ne peut pas dépasser 1,000,000 FCFA");
        }
        
        Compte source = getCompte(req.sourceIban());
        Compte dest = getCompte(req.destinationIban());
        
        verifierCompteActif(source);
        verifierCompteActif(dest);
        verifierClientActif(source);
        verifierClientActif(dest);
        
        // SECURITY FIX: Verify ownership of source account for non-admin users
        verifierProprietaire(source, authenticatedUsername);
        
        if (source.getSolde().compareTo(req.montant()) < 0) {
            throw new BadRequestException("Solde insuffisant pour le virement");
        }
        
        source.setSolde(source.getSolde().subtract(req.montant()));
        dest.setSolde(dest.getSolde().add(req.montant()));
        compteRepository.save(source);
        compteRepository.save(dest);
        recordTransaction(TransactionType.VIREMENT, req.montant(), source, dest, req.description());
        
        log.info("Virement effectué: {} de {} vers {} par {}", req.montant(), req.sourceIban(), req.destinationIban(), authenticatedUsername);
    }

    private Compte getCompte(String iban) {
        if (iban == null || iban.trim().isEmpty()) {
            throw new BadRequestException("L'IBAN est obligatoire");
        }
        return compteRepository.findByNumeroCompte(iban.trim())
                .orElseThrow(() -> new NotFoundException("Compte non trouvé"));
    }

    private void verifierCompteActif(Compte compte) {
        if (compte.getActif() == null || !compte.getActif()) {
            throw new BadRequestException("Le compte est inactif. Aucune opération ne peut être effectuée.");
        }
    }

    private void verifierClientActif(Compte compte) {
        if (compte.getProprietaire() != null) {
            if (compte.getProprietaire().getActif() == null || !compte.getProprietaire().getActif()) {
                throw new BadRequestException("Le client propriétaire du compte est inactif. Aucune opération ne peut être effectuée.");
            }
        }
    }
    
    /**
     * SECURITY FIX: Verify that the authenticated user owns the account or is an admin
     * @param compte The account to verify
     * @param authenticatedUsername The username of the authenticated user
     */
    private void verifierProprietaire(Compte compte, String authenticatedUsername) {
        Utilisateur user = utilisateurRepository.findByUsername(authenticatedUsername)
                .orElseThrow(() -> new NotFoundException("Utilisateur non trouvé"));
        
        // Admins can perform operations on any account
        if (user.getRole() == Role.ROLE_ADMIN) {
            return;
        }
        
        // For clients, verify they own the account
        if (user.getClient() == null) {
            throw new BadRequestException("Aucun client associé à cet utilisateur");
        }
        
        if (compte.getProprietaire() == null ||
            !compte.getProprietaire().getId().equals(user.getClient().getId())) {
            log.warn("Tentative d'accès non autorisé au compte {} par l'utilisateur {}",
                    compte.getNumeroCompte(), authenticatedUsername);
            throw new BadRequestException("Vous n'êtes pas autorisé à effectuer des opérations sur ce compte");
        }
    }

    private void recordTransaction(TransactionType type, BigDecimal montant, Compte src, Compte dest, String desc) {
        Transaction t = new Transaction();
        t.setType(type);
        t.setMontant(montant);
        t.setCompteSource(src);
        t.setCompteDestination(dest);
        t.setDescription(desc);
        transactionRepository.save(t);
    }
}

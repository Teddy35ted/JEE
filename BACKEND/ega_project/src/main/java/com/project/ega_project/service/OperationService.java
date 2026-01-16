package com.project.ega_project.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.ega_project.dto.DepotRequest;
import com.project.ega_project.dto.RetraitRequest;
import com.project.ega_project.dto.VirementRequest;
import com.project.ega_project.entity.Compte;
import com.project.ega_project.entity.Transaction;
import com.project.ega_project.exception.BadRequestException;
import com.project.ega_project.exception.NotFoundException;
import com.project.ega_project.model.TransactionType;
import com.project.ega_project.repository.CompteRepository;
import com.project.ega_project.repository.TransactionRepository;

@Service
@Transactional
public class OperationService {
    private final CompteRepository compteRepository;
    private final TransactionRepository transactionRepository;

    public OperationService(CompteRepository compteRepository, TransactionRepository transactionRepository) {
        this.compteRepository = compteRepository;
        this.transactionRepository = transactionRepository;
    }

    public void depot(DepotRequest req) {
        Compte compte = getCompte(req.numeroIban());
        verifierCompteActif(compte);
        verifierClientActif(compte);
        
        if (req.montant().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Le montant du dépôt doit être positif");
        }
        if (req.montant().compareTo(new BigDecimal("1000000")) > 0) {
            throw new BadRequestException("Le montant du dépôt ne peut pas dépasser 1,000,000 FCFA");
        }
        
        compte.setSolde(compte.getSolde().add(req.montant()));
        compteRepository.save(compte);
        recordTransaction(TransactionType.DEPOT, req.montant(), compte, null, req.description());
    }

    public void retrait(RetraitRequest req) {
        Compte compte = getCompte(req.numeroIban());
        verifierCompteActif(compte);
        verifierClientActif(compte);
        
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
    }

    public void virement(VirementRequest req) {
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
        
        if (source.getSolde().compareTo(req.montant()) < 0) {
            throw new BadRequestException("Solde insuffisant pour le virement");
        }
        
        source.setSolde(source.getSolde().subtract(req.montant()));
        dest.setSolde(dest.getSolde().add(req.montant()));
        compteRepository.save(source);
        compteRepository.save(dest);
        recordTransaction(TransactionType.VIREMENT, req.montant(), source, dest, req.description());
    }

    private Compte getCompte(String iban) {
        return compteRepository.findByNumeroCompte(iban).orElseThrow(() -> new NotFoundException("Compte non trouvé"));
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

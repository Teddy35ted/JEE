package com.project.ega_project.service;

import java.security.SecureRandom;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.ega_project.dto.CompteDTO;
import com.project.ega_project.dto.CompteDetailDTO;
import com.project.ega_project.dto.CreateCompteRequest;
import com.project.ega_project.dto.TransactionDTO;
import com.project.ega_project.entity.Client;
import com.project.ega_project.entity.Compte;
import com.project.ega_project.entity.CompteCourant;
import com.project.ega_project.entity.CompteEpargne;
import com.project.ega_project.entity.Transaction;
import com.project.ega_project.exception.BadRequestException;
import com.project.ega_project.exception.NotFoundException;
import com.project.ega_project.repository.ClientRepository;
import com.project.ega_project.repository.CompteRepository;
import com.project.ega_project.repository.TransactionRepository;

@Service
@Transactional
public class CompteService {
    
    private static final Logger log = LoggerFactory.getLogger(CompteService.class);
    
    private final CompteRepository compteRepository;
    private final ClientRepository clientRepository;
    private final TransactionRepository transactionRepository;

    public CompteService(CompteRepository compteRepository, ClientRepository clientRepository, TransactionRepository transactionRepository) {
        this.compteRepository = compteRepository;
        this.clientRepository = clientRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<CompteDTO> listAll() {
        return compteRepository.findAll().stream()
                .filter(c -> c.getActif() != null && c.getActif())
                .map(this::toDto)
                .toList();
    }

    public CompteDTO getByIban(String numeroIban) {
        Compte c = compteRepository.findByNumeroCompte(numeroIban)
                .orElseThrow(() -> new NotFoundException("Compte non trouvé"));
        return toDto(c);
    }

    public CompteDetailDTO getDetailsByIban(String numeroIban) {
        // SECURITY FIX: Use proper logging instead of System.out
        log.debug("Fetching account details for IBAN: {}", numeroIban);
        
        Compte compte = compteRepository.findByNumeroCompte(numeroIban)
                .orElseThrow(() -> new NotFoundException("Compte non trouvé"));
        
        log.debug("Account found - ID: {}", compte.getId());
        
        // Récupérer l'historique des transactions
        List<Transaction> transactions = transactionRepository
                .findByCompteSource_NumeroCompteOrCompteDestination_NumeroCompte(numeroIban, numeroIban);
        
        log.debug("Found {} transactions for account", transactions.size());
        
        // Convertir en DTO
        List<TransactionDTO> historique = transactions.stream()
                .map(this::toTransactionDto)
                .sorted((t1, t2) -> t2.dateTransaction().compareTo(t1.dateTransaction()))
                .toList();
        
        Client proprietaire = compte.getProprietaire();
        
        CompteDetailDTO result = new CompteDetailDTO(
                compte.getId(),
                compte.getNumeroCompte(),
                compte.getTypeCompte(),
                compte.getDateCreation(),
                compte.getSolde(),
                proprietaire != null ? proprietaire.getId() : null,
                proprietaire != null ? proprietaire.getNom() : null,
                proprietaire != null ? proprietaire.getPrenom() : null,
                compte.getActif(),
                historique
        );
        
        log.debug("CompteDetailDTO created successfully");
        return result;
    }

    public List<CompteDTO> getByClient(Long clientId) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new NotFoundException("Client non trouvé"));
        
        List<Compte> comptes = compteRepository.findByProprietaire(client);
        
        return comptes.stream()
                .filter(c -> c.getActif() != null && c.getActif())
                .map(this::toDto)
                .toList();
    }

    public CompteDTO create(CreateCompteRequest req) {
        Client client = clientRepository.findById(req.clientId())
                .orElseThrow(() -> new NotFoundException("Client non trouvé"));
        
        // Vérifier que le client est actif avant de créer un compte
        if (client.getActif() == null || !client.getActif()) {
            throw new BadRequestException("Impossible de créer un compte pour un client inactif");
        }

        Compte compte = switch (req.typeCompte()) {
            case COURANT -> new CompteCourant();
            case EPARGNE -> new CompteEpargne();
        };
        
        String iban = generateUniqueIban();
        // Note: IbanUtil.validate() est retiré car iban4j ne supporte pas TG (Togo)
        // L'IBAN est généré manuellement au format togolais: TG53 + 24 chiffres
        compte.setNumeroCompte(iban);
        compte.setTypeCompte(req.typeCompte());
        compte.setProprietaire(client);
        compte.setActif(true);  // Par défaut, le compte est actif
        compte.setDateCreation(java.time.LocalDateTime.now());
        compte.setSolde(java.math.BigDecimal.ZERO);
        
        // Sauvegarder et forcer le flush pour obtenir l'ID
        Compte savedCompte = compteRepository.saveAndFlush(compte);
        
        return toDto(savedCompte);
    }

    public void close(String numeroIban) {
        if (numeroIban == null || numeroIban.trim().isEmpty()) {
            throw new BadRequestException("Le numéro IBAN est obligatoire");
        }
        
        Compte compte = compteRepository.findByNumeroCompte(numeroIban)
                .orElseThrow(() -> new NotFoundException("Compte non trouvé"));
        
        if (compte.getSolde() != null && compte.getSolde().signum() != 0) {
            throw new BadRequestException("Impossible de clôturer un compte avec un solde non nul. Solde actuel: " + compte.getSolde());
        }
        
        // Marquer comme inactif au lieu de supprimer pour conserver l'historique
        compte.setActif(false);
        compteRepository.save(compte);
    }

    private String generateUniqueIban() {
        String iban;
        int attempts = 0;
        do {
            // Générer un IBAN togolais (TG)
            // Format: TG53 XXXX XXXX XXXX XXXX XXXX (28 caractères)
            // TG = code pays Togo, 53 = clé de contrôle fixe, puis 24 chiffres
            String accountNumber = randomDigits(24);
            iban = "TG53" + accountNumber;
            attempts++;
            if (attempts > 10) throw new RuntimeException("Generation IBAN échouée");
        } while (compteRepository.findByNumeroCompte(iban).isPresent());
        return iban;
    }

    private String randomDigits(int length) {
        SecureRandom rnd = new SecureRandom();
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(rnd.nextInt(10));
        }
        return sb.toString();
    }

    private CompteDTO toDto(Compte c) {
        return new CompteDTO(c.getId(), c.getNumeroCompte(), c.getTypeCompte(), c.getDateCreation(), c.getSolde(),
                c.getProprietaire() != null ? c.getProprietaire().getId() : null);
    }

    private TransactionDTO toTransactionDto(Transaction t) {
        return new TransactionDTO(
                t.getId(),
                t.getType(),
                t.getMontant(),
                t.getDateTransaction(),
                t.getDescription(),
                t.getCompteSource() != null ? t.getCompteSource().getNumeroCompte() : null,
                t.getCompteDestination() != null ? t.getCompteDestination().getNumeroCompte() : null
        );
    }
}

package com.project.ega_project.web;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.project.ega_project.dto.AdminProfileDTO;
import com.project.ega_project.dto.ClientAdminDTO;
import com.project.ega_project.dto.UpdateAdminProfileRequest;
import com.project.ega_project.entity.Client;
import com.project.ega_project.entity.Compte;
import com.project.ega_project.entity.Transaction;
import com.project.ega_project.entity.Utilisateur;
import com.project.ega_project.repository.ClientRepository;
import com.project.ega_project.repository.CompteRepository;
import com.project.ega_project.repository.TransactionRepository;
import com.project.ega_project.repository.UtilisateurRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private CompteRepository compteRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    /**
     * Récupérer tous les clients avec pagination et informations optimisées
     */
    @GetMapping("/clients")
    @Cacheable(value = "adminClients", key = "#page + '-' + #size + '-' + #sortBy + '-' + #sortDir", unless = "#result == null")
    public ResponseEntity<Map<String, Object>> getAllClients(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("asc") 
            ? Sort.by(sortBy).ascending() 
            : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        
        // Utiliser la requête optimisée avec LEFT JOIN FETCH
        Page<Client> clientPage = clientRepository.findAllClientsOptimized(pageable);
        
        // Utiliser un DTO optimisé qui inclut le statut actif
        List<ClientAdminDTO> clients = clientPage.getContent().stream()
            .map(this::toAdminDTO)
            .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("clients", clients);
        response.put("currentPage", clientPage.getNumber());
        response.put("totalItems", clientPage.getTotalElements());
        response.put("totalPages", clientPage.getTotalPages());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Convertir Client en ClientAdminDTO (avec statut actif)
     */
    private ClientAdminDTO toAdminDTO(Client client) {
        return new ClientAdminDTO(
            client.getId(),
            client.getNom(),
            client.getPrenom(),
            client.getEmail(),
            client.getDateNaissance(),
            client.getSexe(),
            client.getAdresse(),
            client.getTelephone(),
            client.getNationalite(),
            client.getActif()
        );
    }

    /**
     * Récupérer les détails complets d'un client (avec comptes et transactions)
     */
    @GetMapping("/clients/{id}")
    public ResponseEntity<Map<String, Object>> getClientDetails(@PathVariable Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client non trouvé"));

        // Utiliser la requête optimisée avec fetch
        List<Compte> comptes = compteRepository.findByProprietaireIdOptimized(id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("client", client);
        response.put("comptes", comptes);

        return ResponseEntity.ok(response);
    }

    /**
     * Récupérer l'historique des transactions d'un client avec pagination
     */
    @GetMapping("/clients/{id}/activities")
    @Cacheable(value = "clientActivities", key = "#id + '-' + #page + '-' + #size", unless = "#result == null")
    public ResponseEntity<Map<String, Object>> getClientActivities(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        // Vérifier que le client existe
        clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client non trouvé"));

        // Utiliser la requête optimisée avec fetch
        List<Compte> comptes = compteRepository.findByProprietaireIdOptimized(id);
        
        if (comptes.isEmpty()) {
            Map<String, Object> emptyResponse = new HashMap<>();
            emptyResponse.put("activities", List.of());
            emptyResponse.put("currentPage", 0);
            emptyResponse.put("totalItems", 0);
            emptyResponse.put("totalPages", 0);
            return ResponseEntity.ok(emptyResponse);
        }

        // Récupérer toutes les transactions (limité pour la pagination manuelle)
        List<Transaction> allTransactions = transactionRepository
            .findByCompteSourceInOrCompteDestinationInOrderByDateOperationDesc(comptes, comptes);
        
        // Pagination manuelle
        int start = page * size;
        int end = Math.min(start + size, allTransactions.size());
        List<Transaction> paginatedTransactions = allTransactions.subList(start, end);
        
        Map<String, Object> response = new HashMap<>();
        response.put("activities", paginatedTransactions);
        response.put("currentPage", page);
        response.put("totalItems", allTransactions.size());
        response.put("totalPages", (int) Math.ceil((double) allTransactions.size() / size));

        return ResponseEntity.ok(response);
    }

    /**
     * Récupérer toutes les transactions avec pagination (endpoint optimisé pour admin)
     */
    @GetMapping("/transactions")
    @Cacheable(value = "adminTransactions", key = "#page + '-' + #size + '-' + #sortBy + '-' + #sortDir", unless = "#result == null")
    public ResponseEntity<Map<String, Object>> getAllTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size,
            @RequestParam(defaultValue = "dateOperation") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("asc") 
            ? Sort.by(sortBy).ascending() 
            : Sort.by(sortBy).descending();
        
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Transaction> transactionPage = transactionRepository.findAll(pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("transactions", transactionPage.getContent());
        response.put("currentPage", transactionPage.getNumber());
        response.put("totalItems", transactionPage.getTotalElements());
        response.put("totalPages", transactionPage.getTotalPages());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Activer un client
     */
    @PutMapping("/clients/{id}/activate")
    @CacheEvict(value = {"adminClients", "clientActivities", "adminStatistics"}, allEntries = true)
    public ResponseEntity<Map<String, String>> activateClient(@PathVariable Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client non trouvé"));

        client.setActif(true);
        clientRepository.save(client);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Client activé avec succès");
        response.put("clientId", String.valueOf(id));
        response.put("actif", "true");

        return ResponseEntity.ok(response);
    }

    /**
     * Désactiver un client
     */
    @PutMapping("/clients/{id}/deactivate")
    @CacheEvict(value = {"adminClients", "clientActivities", "adminStatistics"}, allEntries = true)
    public ResponseEntity<Map<String, String>> deactivateClient(@PathVariable Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client non trouvé"));

        // Empêcher la désactivation d'un compte admin par email
        if (client.getEmail() != null && 
            (client.getEmail().equalsIgnoreCase("tedkouevi601@gmail.com") || 
             client.getEmail().equalsIgnoreCase("admin@ega.com"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Impossible de désactiver un compte administrateur");
        }

        client.setActif(false);
        clientRepository.save(client);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Client désactivé avec succès");
        response.put("clientId", String.valueOf(id));
        response.put("actif", "false");

        return ResponseEntity.ok(response);
    }

    /**
     * Activer un compte
     */
    @PutMapping("/comptes/{iban}/activate")
    public ResponseEntity<Map<String, String>> activateAccount(@PathVariable String iban) {
        Compte compte = compteRepository.findByNumeroCompte(iban)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte non trouvé"));

        compte.setActif(true);
        compteRepository.save(compte);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Compte activé avec succès");
        response.put("iban", iban);
        response.put("actif", "true");

        return ResponseEntity.ok(response);
    }

    /**
     * Désactiver un compte
     */
    @PutMapping("/comptes/{iban}/deactivate")
    public ResponseEntity<Map<String, String>> deactivateAccount(@PathVariable String iban) {
        Compte compte = compteRepository.findByNumeroCompte(iban)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte non trouvé"));

        compte.setActif(false);
        compteRepository.save(compte);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Compte désactivé avec succès");
        response.put("iban", iban);
        response.put("actif", "false");

        return ResponseEntity.ok(response);
    }

    /**
     * Statistiques globales pour le dashboard admin
     */
    @GetMapping("/statistics")
    @Cacheable(value = "adminStatistics", unless = "#result == null")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        // Compter uniquement les clients non-admin (exclure les admins)
        long totalClients = clientRepository.countNonAdminClients();
        long clientsActifs = clientRepository.countNonAdminClientsByActif(true);
        long totalComptes = compteRepository.count();
        long comptesActifs = compteRepository.countByActif(true);
        long totalTransactions = transactionRepository.count();

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalClients", totalClients);
        stats.put("clientsActifs", clientsActifs);
        stats.put("clientsInactifs", totalClients - clientsActifs);
        stats.put("totalComptes", totalComptes);
        stats.put("comptesActifs", comptesActifs);
        stats.put("comptesInactifs", totalComptes - comptesActifs);
        stats.put("totalTransactions", totalTransactions);

        return ResponseEntity.ok(stats);
    }

    /**
     * Supprimer un client avec toutes ses données (vraie suppression)
     */
    @DeleteMapping("/clients/{id}")
    @Transactional
    @CacheEvict(value = {"adminClients", "clientActivities", "adminStatistics"}, allEntries = true)
    public ResponseEntity<Map<String, String>> deleteClient(@PathVariable Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client non trouvé"));

        // Empêcher la suppression d'un compte admin
        if (client.getEmail() != null && 
            (client.getEmail().equalsIgnoreCase("tedkouevi601@gmail.com") || 
             client.getEmail().equalsIgnoreCase("admin@ega.com"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Impossible de supprimer un compte administrateur");
        }

        // Supprimer toutes les transactions liées aux comptes du client
        List<Compte> comptes = compteRepository.findByProprietaireId(id);
        for (Compte compte : comptes) {
            // Supprimer les transactions où le compte est source
            transactionRepository.deleteByCompteSourceId(compte.getId());
            // Supprimer les transactions où le compte est destination
            transactionRepository.deleteByCompteDestinationId(compte.getId());
        }

        // Supprimer tous les comptes du client
        compteRepository.deleteByProprietaireId(id);

        // Supprimer le client
        clientRepository.deleteById(id);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Client supprimé définitivement avec succès");
        response.put("clientId", String.valueOf(id));

        return ResponseEntity.ok(response);
    }
    
    /**
     * Récupérer le profil de l'administrateur connecté
     */
    @GetMapping("/profile")
    public ResponseEntity<AdminProfileDTO> getAdminProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        Utilisateur utilisateur = utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvé"));
        
        Client client = utilisateur.getClient();
        if (client == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profil client non trouvé");
        }
        
        AdminProfileDTO profile = new AdminProfileDTO(
            utilisateur.getId(),
            client.getNom(),
            client.getPrenom(),
            utilisateur.getEmail(),
            utilisateur.getUsername(),
            client.getTelephone(),
            client.getAdresse()
        );
        
        return ResponseEntity.ok(profile);
    }
    
    /**
     * Mettre à jour le profil de l'administrateur connecté
     */
    @PutMapping("/profile")
    @Transactional
    public ResponseEntity<AdminProfileDTO> updateAdminProfile(@Valid @RequestBody UpdateAdminProfileRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        
        Utilisateur utilisateur = utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur non trouvé"));
        
        Client client = utilisateur.getClient();
        if (client == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profil client non trouvé");
        }
        
        // Mettre à jour les informations du client
        client.setNom(request.getNom());
        client.setPrenom(request.getPrenom());
        client.setTelephone(request.getTelephone());
        client.setAdresse(request.getAdresse());
        
        // Sauvegarder les modifications
        clientRepository.save(client);
        
        AdminProfileDTO profile = new AdminProfileDTO(
            utilisateur.getId(),
            client.getNom(),
            client.getPrenom(),
            utilisateur.getEmail(),
            utilisateur.getUsername(),
            client.getTelephone(),
            client.getAdresse()
        );
        
        return ResponseEntity.ok(profile);
    }
    
    /**
     * Activer ou désactiver un client
     */
    @PutMapping("/clients/{id}/toggle-status")
    @Transactional
    @CacheEvict(value = {"adminClients", "clientActivities", "adminStatistics"}, allEntries = true)
    public ResponseEntity<Map<String, Object>> toggleClientStatus(@PathVariable Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Client non trouvé"));
        
        // Empêcher la désactivation d'un compte admin
        if (client.getEmail() != null && 
            (client.getEmail().equalsIgnoreCase("tedkouevi601@gmail.com") || 
             client.getEmail().equalsIgnoreCase("admin@ega.com") ||
             client.getEmail().toLowerCase().contains("admin@"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Impossible de désactiver un compte administrateur");
        }
        
        // Inverser le statut actif
        boolean newStatus = !client.getActif();
        client.setActif(newStatus);
        clientRepository.save(client);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", newStatus ? "Client activé avec succès" : "Client désactivé avec succès");
        response.put("clientId", id);
        response.put("actif", newStatus);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Clôturer un compte bancaire
     */
    @PutMapping("/comptes/{numeroIban}/cloture")
    @Transactional
    @CacheEvict(value = {"adminClients", "clientActivities", "adminStatistics"}, allEntries = true)
    public ResponseEntity<Map<String, String>> cloturerCompte(@PathVariable String numeroIban) {
        Compte compte = compteRepository.findByNumeroIban(numeroIban)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Compte non trouvé"));
        
        if (!compte.getActif()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ce compte est déjà clôturé");
        }
        
        // Vérifier que le solde est à zéro ou proche de zéro
        if (compte.getSolde().abs().compareTo(new BigDecimal("0.01")) > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, 
                "Impossible de clôturer un compte avec un solde non nul. Solde actuel: " + compte.getSolde() + " FCFA");
        }
        
        // Clôturer le compte
        compte.setActif(false);
        compteRepository.save(compte);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Compte clôturé avec succès");
        response.put("numeroIban", numeroIban);
        response.put("statut", "CLOTURE");
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Récupérer les statistiques d'activité pour le graphique (par mois)
     */
    @GetMapping("/statistics/activity")
    public ResponseEntity<List<Map<String, Object>>> getActivityStatistics(
            @RequestParam(defaultValue = "12") int months) {
        
        java.time.LocalDateTime endDate = java.time.LocalDateTime.now();
        java.time.LocalDateTime startDate = endDate.minusMonths(months);
        
        List<Transaction> transactions = transactionRepository.findAll().stream()
            .filter(t -> {
                java.time.LocalDateTime transactionDate = t.getDateOperation();
                return transactionDate.isAfter(startDate) && transactionDate.isBefore(endDate);
            })
            .collect(Collectors.toList());
        
        // Grouper par mois
        Map<String, Long> activityByMonth = new HashMap<>();
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM");
        
        for (Transaction transaction : transactions) {
            String monthKey = transaction.getDateOperation().format(formatter);
            activityByMonth.put(monthKey, activityByMonth.getOrDefault(monthKey, 0L) + 1);
        }
        
        // Trier par date et créer la liste de résultats
        List<Map<String, Object>> activityData = activityByMonth.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(entry -> {
                Map<String, Object> data = new HashMap<>();
                data.put("month", entry.getKey());
                data.put("count", entry.getValue());
                return data;
            })
            .collect(Collectors.toList());
        
        return ResponseEntity.ok(activityData);
    }
}

package com.project.ega_project.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.ega_project.dto.ClientDTO;
import com.project.ega_project.dto.CreateClientRequest;
import com.project.ega_project.dto.UpdateClientRequest;
import com.project.ega_project.entity.Client;
import com.project.ega_project.entity.Utilisateur;
import com.project.ega_project.exception.NotFoundException;
import com.project.ega_project.model.Role;
import com.project.ega_project.repository.ClientRepository;
import com.project.ega_project.repository.UtilisateurRepository;

@Service
@Transactional
public class ClientService {
    
    private static final Logger log = LoggerFactory.getLogger(ClientService.class);
    
    private final ClientRepository clientRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public ClientService(ClientRepository clientRepository, UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        this.clientRepository = clientRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<ClientDTO> listAll() {
        return clientRepository.findAll().stream()
                .filter(client -> client.getUtilisateur() == null ||
                        client.getUtilisateur().getRole() != com.project.ega_project.model.Role.ROLE_ADMIN)
                .map(this::toDto)
                .toList();
    }

    public ClientDTO get(Long id) {
        log.debug("Fetching client with ID: {}", id);
        Client client = clientRepository.findById(id).orElseThrow(() -> new NotFoundException("Client non trouvé"));
        ClientDTO dto = toDto(client);
        log.debug("Client found: {}", dto.nom());
        return dto;
    }

    public Client findEntity(Long id) {
        return clientRepository.findById(id).orElseThrow(() -> new NotFoundException("Client non trouvé"));
    }

    public ClientDTO create(CreateClientRequest req) {
        if (req.nom() == null || req.nom().trim().isEmpty()) {
            throw new com.project.ega_project.exception.BadRequestException("Le nom est obligatoire");
        }
        if (req.prenom() == null || req.prenom().trim().isEmpty()) {
            throw new com.project.ega_project.exception.BadRequestException("Le prénom est obligatoire");
        }
        if (req.email() == null || req.email().trim().isEmpty()) {
            throw new com.project.ega_project.exception.BadRequestException("L'email est obligatoire");
        }
        if (req.username() == null || req.username().trim().isEmpty()) {
            throw new com.project.ega_project.exception.BadRequestException("Le nom d'utilisateur est obligatoire");
        }
        if (req.password() == null || req.password().length() < 6) {
            throw new com.project.ega_project.exception.BadRequestException("Le mot de passe doit contenir au moins 6 caractères");
        }
        if (req.username().contains(" ")) {
            throw new com.project.ega_project.exception.BadRequestException("Le nom d'utilisateur ne peut pas contenir d'espaces");
        }
        if (utilisateurRepository.findByUsername(req.username()).isPresent()) {
            throw new com.project.ega_project.exception.BadRequestException("Nom d'utilisateur déjà pris");
        }
        if (utilisateurRepository.existsByEmail(req.email())) {
            throw new com.project.ega_project.exception.BadRequestException("Email déjà utilisé");
        }

        Client c = new Client();
        c.setNom(req.nom().trim());
        c.setPrenom(req.prenom().trim());
        c.setDateNaissance(req.dateNaissance());
        c.setSexe(req.sexe());
        c.setAdresse(req.adresse() != null ? req.adresse().trim() : null);
        c.setTelephone(req.telephone() != null ? req.telephone().trim() : null);
        c.setEmail(req.email().trim());
        c.setNationalite(req.nationalite() != null ? req.nationalite().trim() : null);
        c.setActif(true);
        Client savedClient = clientRepository.save(c);

        Utilisateur user = new Utilisateur();
        user.setUsername(req.username().trim());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setEmail(req.email().trim());
        user.setRole(Role.ROLE_CLIENT);
        user.setClient(savedClient);
        user.setEnabled(true);
        utilisateurRepository.save(user);

        return toDto(savedClient);
    }

    @CacheEvict(value = {"adminClients", "clientActivities", "adminStatistics", "clientDetails"}, allEntries = true)
    public ClientDTO update(Long id, UpdateClientRequest req) {
        log.debug("Updating client with ID: {}", id);
        Client c = findEntity(id);
        log.debug("Client before update: {} {}", c.getNom(), c.getPrenom());
        
        if (req.nom() == null || req.nom().trim().isEmpty()) {
            throw new com.project.ega_project.exception.BadRequestException("Le nom est obligatoire");
        }
        if (req.prenom() == null || req.prenom().trim().isEmpty()) {
            throw new com.project.ega_project.exception.BadRequestException("Le prénom est obligatoire");
        }
        if (req.email() == null || req.email().trim().isEmpty()) {
            throw new com.project.ega_project.exception.BadRequestException("L'email est obligatoire");
        }
        
        c.setNom(req.nom().trim());
        c.setPrenom(req.prenom().trim());
        c.setDateNaissance(req.dateNaissance());
        c.setSexe(req.sexe());
        c.setAdresse(req.adresse() != null ? req.adresse().trim() : null);
        c.setTelephone(req.telephone() != null ? req.telephone().trim() : null);
        c.setEmail(req.email().trim());
        c.setNationalite(req.nationalite() != null ? req.nationalite().trim() : null);
        
        Client saved = clientRepository.save(c);
        log.debug("Client after update: {} {}", saved.getNom(), saved.getPrenom());
        ClientDTO dto = toDto(saved);
        return dto;
    }

    @CacheEvict(value = {"adminClients", "clientActivities", "adminStatistics", "clientDetails"}, allEntries = true)
    public void delete(Long id) {
        clientRepository.delete(findEntity(id));
    }

    private ClientDTO toDto(Client c) {
        return new ClientDTO(
            c.getId(), 
            c.getNom(), 
            c.getPrenom(), 
            c.getEmail(), 
            c.getDateNaissance(), 
            c.getSexe(), 
            c.getAdresse(), 
            c.getTelephone(), 
            c.getNationalite()
        );
    }
}

package com.project.ega_project.service;

import java.util.List;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.ega_project.dto.ClientDTO;
import com.project.ega_project.dto.CreateClientRequest;
import com.project.ega_project.entity.Client;
import com.project.ega_project.exception.NotFoundException;
import com.project.ega_project.repository.ClientRepository;

@Service
@Transactional
public class ClientService {
    private final ClientRepository clientRepository;

    public ClientService(ClientRepository clientRepository) {
        this.clientRepository = clientRepository;
    }

    public List<ClientDTO> listAll() {
        return clientRepository.findAll().stream()
                .filter(client -> client.getUtilisateur() == null || 
                        client.getUtilisateur().getRole() != com.project.ega_project.model.Role.ROLE_ADMIN)
                .map(this::toDto)
                .toList();
    }

    public ClientDTO get(Long id) {
        System.out.println("ClientService.get(): Récupération du client ID: " + id);
        Client client = clientRepository.findById(id).orElseThrow(() -> new NotFoundException("Client non trouvé"));
        ClientDTO dto = toDto(client);
        System.out.println("ClientService.get(): Client trouvé: " + dto);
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
        
        Client c = new Client();
        c.setNom(req.nom().trim());
        c.setPrenom(req.prenom().trim());
        c.setDateNaissance(req.dateNaissance());
        c.setSexe(req.sexe());
        c.setAdresse(req.adresse() != null ? req.adresse().trim() : null);
        c.setTelephone(req.telephone() != null ? req.telephone().trim() : null);
        c.setEmail(req.email().trim());
        c.setNationalite(req.nationalite() != null ? req.nationalite().trim() : null);
        return toDto(clientRepository.save(c));
    }

    @CacheEvict(value = {"adminClients", "clientActivities", "adminStatistics", "clientDetails"}, allEntries = true)
    public ClientDTO update(Long id, CreateClientRequest req) {
        System.out.println("ClientService.update(): Début mise à jour du client ID: " + id);
        System.out.println("ClientService.update(): Données reçues: " + req);
        Client c = findEntity(id);
        System.out.println("ClientService.update(): Client avant modification: " + c.getNom() + " " + c.getPrenom());
        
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
        System.out.println("ClientService.update(): Client après modification: " + saved.getNom() + " " + saved.getPrenom());
        ClientDTO dto = toDto(saved);
        System.out.println("ClientService.update(): DTO renvoyé: " + dto);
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

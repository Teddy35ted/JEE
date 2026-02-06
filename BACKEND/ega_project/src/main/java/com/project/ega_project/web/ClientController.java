package com.project.ega_project.web;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.ega_project.dto.ClientDTO;
import com.project.ega_project.dto.CreateClientRequest;
import com.project.ega_project.dto.UpdateClientRequest;
import com.project.ega_project.entity.Utilisateur;
import com.project.ega_project.exception.NotFoundException;
import com.project.ega_project.repository.UtilisateurRepository;
import com.project.ega_project.service.ClientService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clients")
public class ClientController {
    private final ClientService clientService;
    private final UtilisateurRepository utilisateurRepository;

    public ClientController(ClientService clientService, UtilisateurRepository utilisateurRepository) {
        this.clientService = clientService;
        this.utilisateurRepository = utilisateurRepository;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ClientDTO>> listAll() {
        return ResponseEntity.ok(clientService.listAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClientDTO> get(@PathVariable Long id) {
        return ResponseEntity.ok(clientService.get(id));
    }

    @GetMapping("/me")
    public ResponseEntity<ClientDTO> me(Authentication authentication) {
        Utilisateur u = utilisateurRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NotFoundException("Utilisateur non trouvé"));
        
        if (u.getClient() == null) {
            throw new NotFoundException("Aucun client associé à cet utilisateur");
        }
        
        return ResponseEntity.ok(clientService.get(u.getClient().getId()));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClientDTO> create(@Valid @RequestBody CreateClientRequest req) {
        return ResponseEntity.ok(clientService.create(req));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ClientDTO> update(@PathVariable Long id, @Valid @RequestBody UpdateClientRequest req) {
        return ResponseEntity.ok(clientService.update(id, req));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        clientService.delete(id);
        return ResponseEntity.noContent().build();
    }
}

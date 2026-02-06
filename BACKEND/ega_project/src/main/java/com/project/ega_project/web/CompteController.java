package com.project.ega_project.web;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.ega_project.dto.CompteDTO;
import com.project.ega_project.dto.CompteDetailDTO;
import com.project.ega_project.dto.CreateCompteRequest;
import com.project.ega_project.entity.Utilisateur;
import com.project.ega_project.exception.NotFoundException;
import com.project.ega_project.repository.UtilisateurRepository;
import com.project.ega_project.service.CompteService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/comptes")
public class CompteController {
    private final CompteService compteService;
    private final UtilisateurRepository utilisateurRepository;

    public CompteController(CompteService compteService, UtilisateurRepository utilisateurRepository) {
        this.compteService = compteService;
        this.utilisateurRepository = utilisateurRepository;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")  // SECURITY FIX: Only admins can list all accounts
    public ResponseEntity<List<CompteDTO>> listAll() {
        return ResponseEntity.ok(compteService.listAll());
    }

    @GetMapping("/{numeroIban}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")  // SECURITY FIX: Require authentication
    public ResponseEntity<CompteDTO> get(@PathVariable String numeroIban, Authentication authentication) {
        CompteDTO compte = compteService.getByIban(numeroIban);
        
        // SECURITY FIX: Verify ownership for non-admin users
        Utilisateur u = utilisateurRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NotFoundException("Utilisateur non trouvé"));
        
        if (u.getRole() != null && u.getRole().name().equals("ROLE_CLIENT")) {
            if (u.getClient() == null) {
                throw new NotFoundException("Aucun client associé à cet utilisateur");
            }
            if (!compte.clientId().equals(u.getClient().getId())) {
                throw new NotFoundException("Ce compte ne vous appartient pas");
            }
        }
        
        return ResponseEntity.ok(compte);
    }

    @GetMapping("/{numeroIban}/details")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")
    public ResponseEntity<CompteDetailDTO> getDetails(@PathVariable String numeroIban, Authentication authentication) {
        CompteDetailDTO details = compteService.getDetailsByIban(numeroIban);
        
        // Si c'est un CLIENT, vérifier qu'il accède à son propre compte
        Utilisateur u = utilisateurRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NotFoundException("Utilisateur non trouvé"));
        
        if (u.getRole() != null && u.getRole().name().equals("ROLE_CLIENT")) {
            if (u.getClient() == null) {
                throw new NotFoundException("Aucun client associé à cet utilisateur");
            }
            if (!details.clientId().equals(u.getClient().getId())) {
                throw new NotFoundException("Ce compte ne vous appartient pas");
            }
        }
        
        return ResponseEntity.ok(details);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CompteDTO> create(@Valid @RequestBody CreateCompteRequest req) {
        return ResponseEntity.ok(compteService.create(req));
    }

    @PostMapping("/me")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<CompteDTO> createMyAccount(@Valid @RequestBody CreateCompteRequest req, Authentication authentication) {
        Utilisateur u = utilisateurRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NotFoundException("Utilisateur non trouvé"));
        if (u.getClient() == null) {
            throw new NotFoundException("Aucun client associé à cet utilisateur");
        }
        // Forcer le clientId à être celui de l'utilisateur connecté pour éviter qu'un client crée un compte pour un autre
        CreateCompteRequest safeRequest = new CreateCompteRequest(req.typeCompte(), u.getClient().getId());
        return ResponseEntity.ok(compteService.create(safeRequest));
    }

    @GetMapping("/client/{clientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")  // SECURITY FIX: Require authentication
    public ResponseEntity<List<CompteDTO>> comptesByClient(@PathVariable Long clientId, Authentication authentication) {
        // SECURITY FIX: Verify ownership for non-admin users
        Utilisateur u = utilisateurRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NotFoundException("Utilisateur non trouvé"));
        
        if (u.getRole() != null && u.getRole().name().equals("ROLE_CLIENT")) {
            if (u.getClient() == null) {
                throw new NotFoundException("Aucun client associé à cet utilisateur");
            }
            if (!clientId.equals(u.getClient().getId())) {
                throw new NotFoundException("Vous ne pouvez pas accéder aux comptes d'un autre client");
            }
        }
        
        return ResponseEntity.ok(compteService.getByClient(clientId));
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('ADMIN', 'CLIENT')")  // SECURITY FIX: Require authentication
    public ResponseEntity<List<CompteDTO>> myComptes(Authentication authentication) {
        Utilisateur u = utilisateurRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NotFoundException("Utilisateur non trouvé"));
        if (u.getClient() == null) {
            throw new NotFoundException("Aucun client associé à cet utilisateur");
        }
        return ResponseEntity.ok(compteService.getByClient(u.getClient().getId()));
    }

    @DeleteMapping("/{numeroIban}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> close(@PathVariable String numeroIban) {
        compteService.close(numeroIban);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/me/{numeroIban}")
    @PreAuthorize("hasRole('CLIENT')")
    public ResponseEntity<Void> closeMyAccount(@PathVariable String numeroIban, Authentication authentication) {
        Utilisateur u = utilisateurRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new NotFoundException("Utilisateur non trouvé"));
        if (u.getClient() == null) {
            throw new NotFoundException("Aucun client associé à cet utilisateur");
        }
        // Vérifier que le compte appartient bien à l'utilisateur connecté
        CompteDTO compte = compteService.getByIban(numeroIban);
        if (!compte.clientId().equals(u.getClient().getId())) {
            throw new NotFoundException("Ce compte ne vous appartient pas");
        }
        compteService.close(numeroIban);
        return ResponseEntity.noContent().build();
    }
}

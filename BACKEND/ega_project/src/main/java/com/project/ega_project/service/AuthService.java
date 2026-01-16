package com.project.ega_project.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.ega_project.dto.JwtResponse;
import com.project.ega_project.dto.RegisterRequest;
import com.project.ega_project.entity.Client;
import com.project.ega_project.entity.Utilisateur;
import com.project.ega_project.exception.BadRequestException;
import com.project.ega_project.model.Role;
import com.project.ega_project.model.Sexe;
import com.project.ega_project.repository.ClientRepository;
import com.project.ega_project.repository.UtilisateurRepository;
import com.project.ega_project.security.JwtService;

@Service
@Transactional
public class AuthService {
    private final UtilisateurRepository utilisateurRepository;
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UtilisateurRepository utilisateurRepository, ClientRepository clientRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.utilisateurRepository = utilisateurRepository;
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public JwtResponse register(RegisterRequest req) {
        if (req.username() == null || req.username().trim().isEmpty()) {
            throw new BadRequestException("Le nom d'utilisateur est obligatoire");
        }
        if (req.username().contains(" ")) {
            throw new BadRequestException("Le nom d'utilisateur ne peut pas contenir d'espaces");
        }
        if (req.password() == null || req.password().length() < 6) {
            throw new BadRequestException("Le mot de passe doit contenir au moins 6 caractères");
        }
        if (utilisateurRepository.findByUsername(req.username()).isPresent()) {
            throw new BadRequestException("Nom d'utilisateur déjà pris");
        }
        // Vérifier que l'email n'est pas l'email réservé de l'admin
        if ("tedkouevi601@gmail.com".equalsIgnoreCase(req.email())) {
            throw new BadRequestException("Cet email est réservé et ne peut pas être utilisé");
        }
        if (utilisateurRepository.existsByEmail(req.email())) {
            throw new BadRequestException("Email déjà utilisé");
        }
        
        Client client = new Client();
        client.setNom(req.nom());
        client.setPrenom(req.prenom());
        client.setDateNaissance(req.dateNaissance());
        client.setSexe(Sexe.valueOf(req.sexe()));  // Conversion String -> Enum
        client.setAdresse(req.adresse());
        client.setTelephone(req.telephone());
        client.setEmail(req.email());
        client.setNationalite(req.nationalite());
        client.setActif(true);  // Par défaut, le client est actif
        clientRepository.save(client);

        Utilisateur user = new Utilisateur();
        user.setUsername(req.username());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setEmail(req.email());
        user.setRole(Role.ROLE_CLIENT);
        user.setClient(client);
        user.setEnabled(true);
        utilisateurRepository.save(user);

        String token = jwtService.generateToken(user.getUsername(), user.getRole(), user.getEmail());
        
        return new JwtResponse(
            token,
            "Bearer",
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole().name()
        );
    }

    public JwtResponse login(String username, String password) {
        Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(username, password));
        var principal = auth.getName();
        var user = utilisateurRepository.findByUsername(principal)
                .orElseThrow(() -> new BadRequestException("Utilisateur non trouvé"));
        
        // Vérifier que l'utilisateur est activé
        if (!user.isEnabled()) {
            throw new BadRequestException("Votre compte utilisateur a été désactivé. Contactez l'administrateur.");
        }
        
        // Vérifier que le client associé est actif (sauf pour les admins)
        if (user.getRole() == Role.ROLE_CLIENT && user.getClient() != null && !user.getClient().getActif()) {
            throw new BadRequestException("Votre compte client a été désactivé. Contactez l'administrateur.");
        }
        
        String token = jwtService.generateToken(principal, user.getRole(), user.getEmail());
        
        return new JwtResponse(
            token,
            "Bearer",
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getRole().name()
        );
    }
}

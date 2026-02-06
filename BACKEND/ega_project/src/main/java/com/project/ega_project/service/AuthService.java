package com.project.ega_project.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.ega_project.dto.ChangePasswordRequest;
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
    
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    
    private final UtilisateurRepository utilisateurRepository;
    private final ClientRepository clientRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JavaMailSender mailSender;

    public AuthService(UtilisateurRepository utilisateurRepository, ClientRepository clientRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService, JavaMailSender mailSender) {
        this.utilisateurRepository = utilisateurRepository;
        this.clientRepository = clientRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.mailSender = mailSender;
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

    /**
     * Change the password for the authenticated user
     * @param username The username of the authenticated user
     * @param req The password change request containing current and new passwords
     */
    public void changePassword(String username, ChangePasswordRequest req) {
        // Validate that new password and confirmation match
        if (!req.newPassword().equals(req.confirmPassword())) {
            throw new BadRequestException("Le nouveau mot de passe et la confirmation ne correspondent pas");
        }
        
        // Validate new password is different from current
        if (req.currentPassword().equals(req.newPassword())) {
            throw new BadRequestException("Le nouveau mot de passe doit être différent de l'ancien");
        }
        
        // Find the user
        Utilisateur user = utilisateurRepository.findByUsername(username)
                .orElseThrow(() -> new BadRequestException("Utilisateur non trouvé"));
        
        // Verify current password
        if (!passwordEncoder.matches(req.currentPassword(), user.getPassword())) {
            log.warn("Tentative de changement de mot de passe avec un mot de passe incorrect pour l'utilisateur: {}", username);
            throw new BadRequestException("Le mot de passe actuel est incorrect");
        }
        
        // Update password
        user.setPassword(passwordEncoder.encode(req.newPassword()));
        utilisateurRepository.save(user);
        
        log.info("Mot de passe modifié avec succès pour l'utilisateur: {}", username);
    }

    public void forgotPassword(String email) {
        Utilisateur user = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("Aucun compte trouvé avec cet email"));

        // Generate reset token
        String resetToken = java.util.UUID.randomUUID().toString();
        user.setResetToken(resetToken);
        user.setResetTokenExpiry(java.time.LocalDateTime.now().plusHours(1)); // Token valid for 1 hour
        utilisateurRepository.save(user);

        // Send email
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(email);
            message.setSubject("Réinitialisation de votre mot de passe - EGA Banking");
            message.setText("Bonjour,\n\n" +
                    "Vous avez demandé la réinitialisation de votre mot de passe.\n\n" +
                    "Cliquez sur le lien suivant pour réinitialiser votre mot de passe :\n" +
                    "http://localhost:4200/reset-password?token=" + resetToken + "\n\n" +
                    "Ce lien est valide pendant 1 heure.\n\n" +
                    "Si vous n'avez pas demandé cette réinitialisation, ignorez cet email.\n\n" +
                    "Cordialement,\n" +
                    "L'équipe EGA Banking");

            mailSender.send(message);
            log.info("Email de réinitialisation envoyé à: {}", email);
        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de l'email de réinitialisation", e);
            throw new BadRequestException("Erreur lors de l'envoi de l'email. Veuillez réessayer plus tard.");
        }
    }

    public void resetPassword(String token, String newPassword, String confirmPassword) {
        if (!newPassword.equals(confirmPassword)) {
            throw new BadRequestException("Le mot de passe et la confirmation ne correspondent pas");
        }

        if (newPassword.length() < 6) {
            throw new BadRequestException("Le mot de passe doit contenir au moins 6 caractères");
        }

        Utilisateur user = utilisateurRepository.findByResetToken(token)
                .orElseThrow(() -> new BadRequestException("Token invalide"));

        if (user.getResetTokenExpiry().isBefore(java.time.LocalDateTime.now())) {
            throw new BadRequestException("Le token a expiré");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        utilisateurRepository.save(user);

        log.info("Mot de passe réinitialisé avec succès pour l'utilisateur: {}", user.getUsername());
    }

    /**
     * Réinitialisation simplifiée du mot de passe
     * Vérifie que l'email existe, puis permet de changer le mot de passe directement
     */
    public void simpleResetPassword(String email, String newPassword, String confirmPassword) {
        // Vérifier que les mots de passe correspondent
        if (!newPassword.equals(confirmPassword)) {
            throw new BadRequestException("Le mot de passe et la confirmation ne correspondent pas");
        }

        // Vérifier la longueur minimale
        if (newPassword.length() < 6) {
            throw new BadRequestException("Le mot de passe doit contenir au moins 6 caractères");
        }

        // Vérifier que l'email existe et appartient à un client
        Utilisateur user = utilisateurRepository.findByEmail(email)
                .orElseThrow(() -> new BadRequestException("Aucun compte client trouvé avec cet email. Veuillez vérifier l'adresse email."));

        // Vérifier que c'est bien un client (pas un admin)
        if (user.getRole() != Role.ROLE_CLIENT) {
            throw new BadRequestException("Cette fonctionnalité est réservée aux clients uniquement");
        }

        // Mettre à jour le mot de passe
        user.setPassword(passwordEncoder.encode(newPassword));
        
        // Nettoyer les tokens de réinitialisation s'ils existent
        user.setResetToken(null);
        user.setResetTokenExpiry(null);
        
        utilisateurRepository.save(user);

        log.info("Mot de passe réinitialisé avec succès pour le client avec email: {}", email);
    }
}

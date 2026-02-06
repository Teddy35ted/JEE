package com.project.ega_project.web;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.ega_project.dto.ChangePasswordRequest;
import com.project.ega_project.dto.ForgotPasswordRequest;
import com.project.ega_project.dto.JwtResponse;
import com.project.ega_project.dto.LoginRequest;
import com.project.ega_project.dto.RegisterRequest;
import com.project.ega_project.dto.ResetPasswordRequest;
import com.project.ega_project.dto.SimpleResetPasswordRequest;
import com.project.ega_project.entity.Utilisateur;
import com.project.ega_project.model.Role;
import com.project.ega_project.repository.UtilisateurRepository;
import com.project.ega_project.security.JwtService;
import com.project.ega_project.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final AuthService authService;
    private final JwtService jwtService;
    private final UtilisateurRepository utilisateurRepository;

    public AuthController(AuthService authService, JwtService jwtService, UtilisateurRepository utilisateurRepository) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.utilisateurRepository = utilisateurRepository;
    }

    @PostMapping("/register")
    public ResponseEntity<JwtResponse> register(@Valid @RequestBody RegisterRequest req) {
        var result = authService.register(req);
        return ResponseEntity.ok(new JwtResponse(
            result.token(),
            "Bearer",
            result.id(),
            result.username(),
            result.email(),
            result.role()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest req) {
        var result = authService.login(req.username(), req.password());
        return ResponseEntity.ok(new JwtResponse(
            result.token(),
            "Bearer",
            result.id(),
            result.username(),
            result.email(),
            result.role()
        ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<JwtResponse> refresh(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader != null && authHeader.startsWith("Bearer ") ? authHeader.substring(7) : null;
        
        if (token == null) {
            return ResponseEntity.badRequest().build();
        }
        
        try {
            String username = jwtService.extractUsername(token);
            String role = jwtService.extractRole(token);
            String email = jwtService.extractEmail(token);
            
            if (username == null || role == null || email == null) {
                return ResponseEntity.badRequest().build();
            }
            
            // SECURITY FIX: Validate that the token is still valid
            if (!jwtService.isTokenValid(token, username)) {
                log.warn("Token refresh attempted with invalid/expired token for user: {}", username);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            // SECURITY FIX: Verify user still exists and is enabled
            Utilisateur user = utilisateurRepository.findByUsername(username).orElse(null);
            if (user == null) {
                log.warn("Token refresh attempted for non-existent user: {}", username);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            if (!user.isEnabled()) {
                log.warn("Token refresh attempted for disabled user: {}", username);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            // SECURITY FIX: Verify client is still active (for non-admin users)
            if (user.getRole() == Role.ROLE_CLIENT && user.getClient() != null && !user.getClient().getActif()) {
                log.warn("Token refresh attempted for user with inactive client: {}", username);
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            
            String newToken = jwtService.generateToken(username, Role.valueOf(role), email);
            return ResponseEntity.ok(new JwtResponse(
                newToken,
                "Bearer",
                user.getId(),
                username,
                email,
                role
            ));
        } catch (Exception e) {
            log.error("Error during token refresh", e);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }

    @PostMapping("/change-password")
    @PreAuthorize("hasRole('CLIENT') or hasRole('ADMIN')")
    public ResponseEntity<String> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = auth.getName();
            authService.changePassword(username, req);
            return ResponseEntity.ok("Mot de passe changé avec succès");
        } catch (Exception e) {
            log.error("Error changing password", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@Valid @RequestBody ForgotPasswordRequest req) {
        try {
            authService.forgotPassword(req.email());
            return ResponseEntity.ok("Un email de réinitialisation a été envoyé à votre adresse email");
        } catch (Exception e) {
            log.error("Error sending forgot password email", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@Valid @RequestBody ResetPasswordRequest req) {
        try {
            authService.resetPassword(req.token(), req.newPassword(), req.confirmPassword());
            return ResponseEntity.ok("Mot de passe réinitialisé avec succès");
        } catch (Exception e) {
            log.error("Error resetting password", e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /**
     * Endpoint simplifié pour réinitialiser le mot de passe
     * Vérifie que l'email existe, puis permet de changer le mot de passe directement
     */
    @PostMapping("/simple-reset-password")
    public ResponseEntity<String> simpleResetPassword(@Valid @RequestBody SimpleResetPasswordRequest req) {
        try {
            authService.simpleResetPassword(req.email(), req.newPassword(), req.confirmPassword());
            return ResponseEntity.ok("Mot de passe réinitialisé avec succès ! Vous pouvez maintenant vous connecter avec votre nouveau mot de passe.");
        } catch (Exception e) {
            log.error("Error resetting password: {}", e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}

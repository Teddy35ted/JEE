package com.project.ega_project.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Requête simplifiée pour réinitialiser le mot de passe
 * Demande l'email, vérifie qu'il existe, et permet de changer le mot de passe directement
 */
public record SimpleResetPasswordRequest(
        @NotBlank(message = "L'email est requis")
        @Email(message = "L'email doit être valide")
        String email,
        
        @NotBlank(message = "Le nouveau mot de passe est requis")
        @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
        String newPassword,
        
        @NotBlank(message = "La confirmation du mot de passe est requise")
        String confirmPassword
) {
}

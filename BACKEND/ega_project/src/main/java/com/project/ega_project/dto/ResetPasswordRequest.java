package com.project.ega_project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ResetPasswordRequest(
    @NotBlank(message = "Le token est obligatoire")
    String token,

    @NotBlank(message = "Le nouveau mot de passe est obligatoire")
    @Size(min = 6, message = "Le mot de passe doit contenir au moins 6 caractères")
    String newPassword,

    @NotBlank(message = "La confirmation est obligatoire")
    String confirmPassword
) {}
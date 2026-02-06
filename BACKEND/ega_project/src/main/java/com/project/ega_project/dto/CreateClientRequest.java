package com.project.ega_project.dto;

import java.time.LocalDate;

import com.project.ega_project.model.Sexe;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;

public record CreateClientRequest(
        @NotBlank(message = "Le nom est obligatoire") String nom,
        @NotBlank(message = "Le prénom est obligatoire") String prenom,
        @NotNull(message = "La date de naissance est obligatoire")
        @Past(message = "La date de naissance doit être dans le passé") LocalDate dateNaissance,
        @NotNull(message = "Le sexe est obligatoire") Sexe sexe,
        String adresse,
        @Pattern(regexp = "^(?:\\+?\\d{1,3})? ?(?:\\d{2}[ -]?){4,6}\\d{2}$", message = "Format de téléphone invalide") String telephone,
        @NotBlank(message = "L'email est obligatoire")
        @Email(message = "Format d'email invalide") String email,
        String nationalite,
        @NotBlank(message = "Le nom d'utilisateur est obligatoire") String username,
        @NotBlank(message = "Le mot de passe est obligatoire") String password
) {}

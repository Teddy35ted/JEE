package com.project.ega_project.dto;

import java.time.LocalDate;

import com.project.ega_project.model.Sexe;

public record ClientDTO(
        Long id,
        String nom,
        String prenom,
        String email,
        LocalDate dateNaissance,
        Sexe sexe,
        String adresse,
        String telephone,
        String nationalite
) {}

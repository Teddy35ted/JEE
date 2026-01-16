package com.project.ega_project.dto;

import java.time.LocalDate;

import com.project.ega_project.model.Sexe;

/**
 * DTO optimisé pour la liste des clients côté admin
 * Inclut le statut actif contrairement au ClientDTO standard
 */
public record ClientAdminDTO(
        Long id,
        String nom,
        String prenom,
        String email,
        LocalDate dateNaissance,
        Sexe sexe,
        String adresse,
        String telephone,
        String nationalite,
        Boolean actif
) {}

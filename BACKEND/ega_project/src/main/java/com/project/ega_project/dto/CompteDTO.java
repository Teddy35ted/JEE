package com.project.ega_project.dto;

import com.project.ega_project.model.TypeCompte;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CompteDTO(
        Long id,
        String numeroIban,
        TypeCompte typeCompte,
        LocalDateTime dateCreation,
        BigDecimal solde,
        Long clientId
) {}

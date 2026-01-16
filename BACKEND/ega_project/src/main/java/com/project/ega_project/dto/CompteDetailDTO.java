package com.project.ega_project.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.project.ega_project.model.TypeCompte;

public record CompteDetailDTO(
        Long id,
        String numeroIban,
        TypeCompte typeCompte,
        LocalDateTime dateCreation,
        BigDecimal solde,
        Long clientId,
        String clientNom,
        String clientPrenom,
        Boolean actif,
        List<TransactionDTO> historique
) {}

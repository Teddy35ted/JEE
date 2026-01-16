package com.project.ega_project.dto;

import com.project.ega_project.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionDTO(
        Long id,
        TransactionType type,
        BigDecimal montant,
        LocalDateTime dateTransaction,
        String description,
        String compteSourceIban,
        String compteDestinationIban
) {}

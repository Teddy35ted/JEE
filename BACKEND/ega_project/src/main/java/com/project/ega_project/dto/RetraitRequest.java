package com.project.ega_project.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;

public record RetraitRequest(
        @NotBlank(message = "Le numéro IBAN est obligatoire")
        String numeroIban,
        @DecimalMin(value = "0.01", message = "Le montant doit être supérieur à 0")
        @DecimalMax(value = "1000000.00", message = "Le montant ne peut pas dépasser 1,000,000 FCFA")
        BigDecimal montant,
        String description
) {}

package com.project.ega_project.dto;

import com.project.ega_project.model.TypeCompte;
import jakarta.validation.constraints.NotNull;

public record CreateCompteRequest(
        @NotNull TypeCompte typeCompte,
        @NotNull Long clientId
) {}

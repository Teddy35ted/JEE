package com.project.ega_project.dto;

public record JwtResponse(
    String token,
    String tokenType,
    Long id,
    String username,
    String email,
    String role
) {}

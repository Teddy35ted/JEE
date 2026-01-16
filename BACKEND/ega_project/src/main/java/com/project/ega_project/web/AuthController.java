package com.project.ega_project.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.ega_project.dto.JwtResponse;
import com.project.ega_project.dto.LoginRequest;
import com.project.ega_project.dto.RegisterRequest;
import com.project.ega_project.security.JwtService;
import com.project.ega_project.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;

    public AuthController(AuthService authService, JwtService jwtService) {
        this.authService = authService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<JwtResponse> register(@Valid @RequestBody RegisterRequest req) {
        var result = authService.register(req);
        return ResponseEntity.ok(new JwtResponse(
            result.token(),
            "Bearer",
            result.id(),
            result.username(),
            result.email(),
            result.role()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest req) {
        var result = authService.login(req.username(), req.password());
        return ResponseEntity.ok(new JwtResponse(
            result.token(),
            "Bearer",
            result.id(),
            result.username(),
            result.email(),
            result.role()
        ));
    }

    @PostMapping("/refresh")
    public ResponseEntity<JwtResponse> refresh(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader != null && authHeader.startsWith("Bearer ") ? authHeader.substring(7) : null;
        String username = token != null ? jwtService.extractUsername(token) : null;
        String role = token != null ? jwtService.extractRole(token) : null;
        String email = token != null ? jwtService.extractEmail(token) : null;
        if (username == null || role == null || email == null) {
            return ResponseEntity.badRequest().build();
        }
        String newToken = jwtService.generateToken(username, com.project.ega_project.model.Role.valueOf(role), email);
        return ResponseEntity.ok(new JwtResponse(
            newToken,
            "Bearer",
            null, // id pas disponible dans refresh
            username,
            email,
            role
        ));
    }
}

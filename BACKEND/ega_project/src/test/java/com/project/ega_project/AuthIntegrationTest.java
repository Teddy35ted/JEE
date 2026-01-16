package com.project.ega_project;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.project.ega_project.dto.JwtResponse;
import com.project.ega_project.dto.RegisterRequest;
import com.project.ega_project.service.AuthService;

@SpringBootTest
@ActiveProfiles("test")
public class AuthIntegrationTest {

    @Autowired
    private AuthService authService;

    @Test
    public void testRegisterAndLogin() {
        // Test inscription
        RegisterRequest registerReq = new RegisterRequest(
            "testuser",
            "password123",
            "test@example.com",
            "Test",
            "User",
            java.time.LocalDate.of(1990, 1, 1),
            "M",
            "Test Address",
            "123456789",
            "Test"
        );

        JwtResponse registerResponse = authService.register(registerReq);
        
        assertNotNull(registerResponse.token());
        assertEquals("Bearer", registerResponse.tokenType());
        assertEquals("testuser", registerResponse.username());
        assertEquals("test@example.com", registerResponse.email());
        assertEquals("ROLE_CLIENT", registerResponse.role());

        // Test login
        JwtResponse loginResponse = authService.login("testuser", "password123");
        
        assertNotNull(loginResponse.token());
        assertEquals("Bearer", loginResponse.tokenType());
        assertEquals("testuser", loginResponse.username());
        assertEquals("test@example.com", loginResponse.email());
        assertEquals("ROLE_CLIENT", loginResponse.role());
    }
}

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
        // Use a unique username to avoid conflicts with existing data
        String uniqueUsername = "testuser" + System.currentTimeMillis();
        String uniqueEmail = "test" + System.currentTimeMillis() + "@example.com";
        
        RegisterRequest registerReq = new RegisterRequest(
            uniqueUsername,
            "password123",
            uniqueEmail,
            "Test",
            "User",
            java.time.LocalDate.of(1990, 1, 1),
            "M",
            "Test Address",
            "+33 06 12 34 56 78",  // Valid phone number format
            "Test"
        );

        JwtResponse registerResponse = authService.register(registerReq);
        
        assertNotNull(registerResponse.token());
        assertEquals("Bearer", registerResponse.tokenType());
        assertEquals(uniqueUsername, registerResponse.username());
        assertEquals(uniqueEmail, registerResponse.email());
        assertEquals("ROLE_CLIENT", registerResponse.role());

        // Test login
        JwtResponse loginResponse = authService.login(uniqueUsername, "password123");
        
        assertNotNull(loginResponse.token());
        assertEquals("Bearer", loginResponse.tokenType());
        assertEquals(uniqueUsername, loginResponse.username());
        assertEquals(uniqueEmail, loginResponse.email());
        assertEquals("ROLE_CLIENT", loginResponse.role());
    }
}

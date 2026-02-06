package com.project.ega_project.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Configuration properties for the application
 * This class validates all custom application properties
 */
@Configuration
@ConfigurationProperties(prefix = "app")
@Validated
public class AppConfigProperties {
    
    /**
     * JWT configuration
     */
    private Jwt jwt = new Jwt();
    
    /**
     * CORS configuration
     */
    private Cors cors = new Cors();
    
    public Jwt getJwt() {
        return jwt;
    }
    
    public void setJwt(Jwt jwt) {
        this.jwt = jwt;
    }
    
    public Cors getCors() {
        return cors;
    }
    
    public void setCors(Cors cors) {
        this.cors = cors;
    }
    
    public static class Jwt {
        /**
         * Secret key for JWT signing (should be at least 256 bits in base64)
         */
        @NotBlank(message = "JWT secret is required")
        private String secret;
        
        /**
         * JWT token expiration time in milliseconds (default: 24 hours)
         */
        @NotNull(message = "JWT expiration time is required")
        private Long expirationMs = 86400000L;
        
        public String getSecret() {
            return secret;
        }
        
        public void setSecret(String secret) {
            this.secret = secret;
        }
        
        public Long getExpirationMs() {
            return expirationMs;
        }
        
        public void setExpirationMs(Long expirationMs) {
            this.expirationMs = expirationMs;
        }
    }
    
    public static class Cors {
        /**
         * Allowed origins for CORS (comma-separated list)
         */
        @NotBlank(message = "CORS allowed origins is required")
        private String allowedOrigins = "http://localhost:4200";
        
        public String getAllowedOrigins() {
            return allowedOrigins;
        }
        
        public void setAllowedOrigins(String allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }
    }
}

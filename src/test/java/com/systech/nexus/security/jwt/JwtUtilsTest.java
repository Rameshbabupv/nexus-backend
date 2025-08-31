package com.systech.nexus.security.jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for JwtUtils
 * Tests JWT token generation, validation, and parsing functionality
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("JwtUtils Tests")
class JwtUtilsTest {

    private JwtUtils jwtUtils;
    private UserPrincipal testUserPrincipal;

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        
        // Set test JWT secret and expiration via reflection
        ReflectionTestUtils.setField(jwtUtils, "jwtSecret", "testSecretKeyForJWTTokenGenerationAndValidationInNexusHRMSApplication");
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 86400000); // 24 hours
        ReflectionTestUtils.setField(jwtUtils, "jwtRefreshExpirationMs", 604800000); // 7 days

        // Create test user principal
        UUID userId = UUID.randomUUID();
        UUID employeeId = UUID.randomUUID();
        Set<String> roles = Set.of("EMPLOYEE", "USER");
        
        testUserPrincipal = new UserPrincipal(
                userId,
                "john.doe@company.com",
                "hashedPassword",
                employeeId,
                roles,
                true,
                true,
                List.of(new SimpleGrantedAuthority("ROLE_EMPLOYEE"), new SimpleGrantedAuthority("ROLE_USER"))
        );
    }

    @Test
    @DisplayName("Should generate valid JWT token from UserPrincipal")
    void shouldGenerateValidJwtTokenFromUserPrincipal() {
        // When
        String token = jwtUtils.generateTokenFromUserPrincipal(testUserPrincipal);

        // Then
        assertThat(token).isNotNull();
        assertThat(token).isNotEmpty();
        assertThat(token.split("\\.")).hasSize(3); // JWT has 3 parts: header.payload.signature
        assertThat(jwtUtils.validateJwtToken(token)).isTrue();
    }

    @Test
    @DisplayName("Should generate valid refresh token")
    void shouldGenerateValidRefreshToken() {
        // When
        String refreshToken = jwtUtils.generateRefreshToken(testUserPrincipal);

        // Then
        assertThat(refreshToken).isNotNull();
        assertThat(refreshToken).isNotEmpty();
        assertThat(refreshToken.split("\\.")).hasSize(3);
        assertThat(jwtUtils.validateJwtToken(refreshToken)).isTrue();
    }

    @Test
    @DisplayName("Should extract email from JWT token")
    void shouldExtractEmailFromJwtToken() {
        // Given
        String token = jwtUtils.generateTokenFromUserPrincipal(testUserPrincipal);

        // When
        String extractedEmail = jwtUtils.getEmailFromJwtToken(token);

        // Then
        assertThat(extractedEmail).isEqualTo("john.doe@company.com");
    }

    @Test
    @DisplayName("Should extract user ID from JWT token")
    void shouldExtractUserIdFromJwtToken() {
        // Given
        String token = jwtUtils.generateTokenFromUserPrincipal(testUserPrincipal);

        // When
        String extractedUserId = jwtUtils.getUserIdFromJwtToken(token);

        // Then
        assertThat(extractedUserId).isEqualTo(testUserPrincipal.getId().toString());
    }

    @Test
    @DisplayName("Should extract employee ID from JWT token")
    void shouldExtractEmployeeIdFromJwtToken() {
        // Given
        String token = jwtUtils.generateTokenFromUserPrincipal(testUserPrincipal);

        // When
        String extractedEmployeeId = jwtUtils.getEmployeeIdFromJwtToken(token);

        // Then
        assertThat(extractedEmployeeId).isEqualTo(testUserPrincipal.getEmployeeId().toString());
    }

    @Test
    @DisplayName("Should extract roles from JWT token")
    void shouldExtractRolesFromJwtToken() {
        // Given
        String token = jwtUtils.generateTokenFromUserPrincipal(testUserPrincipal);

        // When
        List<String> extractedRoles = jwtUtils.getRolesFromJwtToken(token);

        // Then
        assertThat(extractedRoles).containsExactlyInAnyOrder("EMPLOYEE", "USER");
    }

    @Test
    @DisplayName("Should validate correct JWT token")
    void shouldValidateCorrectJwtToken() {
        // Given
        String token = jwtUtils.generateTokenFromUserPrincipal(testUserPrincipal);

        // When & Then
        assertThat(jwtUtils.validateJwtToken(token)).isTrue();
    }

    @Test
    @DisplayName("Should reject invalid JWT token")
    void shouldRejectInvalidJwtToken() {
        // Given
        String invalidToken = "invalid.jwt.token";

        // When & Then
        assertThat(jwtUtils.validateJwtToken(invalidToken)).isFalse();
    }

    @Test
    @DisplayName("Should reject malformed JWT token")
    void shouldRejectMalformedJwtToken() {
        // Given
        String malformedToken = "malformed-token";

        // When & Then
        assertThat(jwtUtils.validateJwtToken(malformedToken)).isFalse();
    }

    @Test
    @DisplayName("Should detect non-expired token")
    void shouldDetectNonExpiredToken() {
        // Given
        String token = jwtUtils.generateTokenFromUserPrincipal(testUserPrincipal);

        // When & Then
        assertThat(jwtUtils.isTokenExpired(token)).isFalse();
    }

    @Test
    @DisplayName("Should detect expired token")
    void shouldDetectExpiredToken() {
        // Given - Create JWT with very short expiration (1ms)
        ReflectionTestUtils.setField(jwtUtils, "jwtExpirationMs", 1);
        String token = jwtUtils.generateTokenFromUserPrincipal(testUserPrincipal);
        
        // Wait for token to expire
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // When & Then
        assertThat(jwtUtils.isTokenExpired(token)).isTrue();
        assertThat(jwtUtils.validateJwtToken(token)).isFalse();
    }

    @Test
    @DisplayName("Should get expiration date from JWT token")
    void shouldGetExpirationDateFromJwtToken() {
        // Given
        Date beforeGeneration = new Date();
        String token = jwtUtils.generateTokenFromUserPrincipal(testUserPrincipal);
        Date afterGeneration = new Date();

        // When
        Date expirationDate = jwtUtils.getExpirationDateFromJwtToken(token);

        // Then
        assertThat(expirationDate).isNotNull();
        assertThat(expirationDate).isAfter(beforeGeneration);
        assertThat(expirationDate).isAfter(afterGeneration);
        
        // Should be approximately 24 hours from generation
        long timeDiff = expirationDate.getTime() - afterGeneration.getTime();
        assertThat(timeDiff).isBetween(86390000L, 86410000L); // ~24 hours with small tolerance
    }

    @Test
    @DisplayName("Should handle null token gracefully")
    void shouldHandleNullTokenGracefully() {
        // When & Then
        assertThat(jwtUtils.validateJwtToken(null)).isFalse();
        assertThat(jwtUtils.isTokenExpired(null)).isTrue();
        
        assertThatThrownBy(() -> jwtUtils.getEmailFromJwtToken(null))
                .isInstanceOf(Exception.class);
    }

    @Test
    @DisplayName("Should handle empty token gracefully")
    void shouldHandleEmptyTokenGracefully() {
        // When & Then
        assertThat(jwtUtils.validateJwtToken("")).isFalse();
        assertThat(jwtUtils.isTokenExpired("")).isTrue();
        
        assertThatThrownBy(() -> jwtUtils.getEmailFromJwtToken(""))
                .isInstanceOf(Exception.class);
    }
}
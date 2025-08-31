package com.systech.nexus.graphql.input;

import jakarta.validation.constraints.NotBlank;

/**
 * GraphQL Input type for refreshing JWT tokens
 * Corresponds to RefreshTokenInput in GraphQL schema
 */
public class RefreshTokenInput {

    @NotBlank(message = "Refresh token is required")
    private String refreshToken;

    // Default constructor
    public RefreshTokenInput() {}

    // Constructor for tests
    public RefreshTokenInput(String refreshToken) {
        this.refreshToken = refreshToken;
    }

    // Getters and Setters
    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
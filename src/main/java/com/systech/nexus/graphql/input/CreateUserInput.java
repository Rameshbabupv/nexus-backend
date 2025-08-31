package com.systech.nexus.graphql.input;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

/**
 * GraphQL Input type for creating users
 * Corresponds to CreateUserInput in GraphQL schema
 */
public class CreateUserInput {

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @NotBlank(message = "Temporary password is required")
    @Size(min = 8, max = 50, message = "Password must be between 8 and 50 characters")
    private String temporaryPassword;

    @NotNull(message = "Employee ID is required")
    private UUID employeeId;

    @NotEmpty(message = "At least one role is required")
    private Set<String> roles;

    // Default constructor
    public CreateUserInput() {}

    // Constructor for tests
    public CreateUserInput(String email, String temporaryPassword, UUID employeeId, Set<String> roles) {
        this.email = email;
        this.temporaryPassword = temporaryPassword;
        this.employeeId = employeeId;
        this.roles = roles;
    }

    // Getters and Setters
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTemporaryPassword() {
        return temporaryPassword;
    }

    public void setTemporaryPassword(String temporaryPassword) {
        this.temporaryPassword = temporaryPassword;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(UUID employeeId) {
        this.employeeId = employeeId;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }
}
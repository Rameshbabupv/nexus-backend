package com.systech.nexus.graphql.input;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;
import java.util.UUID;

/**
 * GraphQL Input type for updating users
 * Corresponds to UpdateUserInput in GraphQL schema
 */
public class UpdateUserInput {

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 100, message = "Email must not exceed 100 characters")
    private String email;

    @NotNull(message = "Employee ID is required")
    private UUID employeeId;

    @NotEmpty(message = "At least one role is required")
    private Set<String> roles;

    // Default constructor
    public UpdateUserInput() {}

    // Constructor for tests
    public UpdateUserInput(String email, UUID employeeId, Set<String> roles) {
        this.email = email;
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
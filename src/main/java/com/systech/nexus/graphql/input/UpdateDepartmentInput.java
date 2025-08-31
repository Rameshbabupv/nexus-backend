package com.systech.nexus.graphql.input;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

/**
 * GraphQL Input type for updating departments
 * Corresponds to UpdateDepartmentInput in GraphQL schema
 */
public class UpdateDepartmentInput {

    @NotBlank(message = "Department name is required")
    @Size(max = 100, message = "Department name must not exceed 100 characters")
    private String name;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    private UUID managerId;

    // Default constructor
    public UpdateDepartmentInput() {}

    // Constructor for tests
    public UpdateDepartmentInput(String name, String description, UUID managerId) {
        this.name = name;
        this.description = description;
        this.managerId = managerId;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public UUID getManagerId() {
        return managerId;
    }

    public void setManagerId(UUID managerId) {
        this.managerId = managerId;
    }
}
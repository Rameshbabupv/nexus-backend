package com.systech.nexus.graphql.input;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * GraphQL Input type for creating permissions
 * Corresponds to CreatePermissionInput in GraphQL schema
 */
public class CreatePermissionInput {

    @NotBlank(message = "Permission name is required")
    @Size(max = 100, message = "Permission name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Permission code is required")
    @Size(max = 50, message = "Permission code must not exceed 50 characters")
    @Pattern(regexp = "^[a-z_]+:[a-z_]+$", message = "Permission code must follow format 'resource:action' (lowercase with underscores)")
    private String code;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String description;

    @NotBlank(message = "Category is required")
    @Size(max = 50, message = "Category must not exceed 50 characters")
    @Pattern(regexp = "^[A-Z_]+$", message = "Category must contain only uppercase letters and underscores")
    private String category;

    // Default constructor
    public CreatePermissionInput() {}

    // Constructor for tests
    public CreatePermissionInput(String name, String code, String description, String category) {
        this.name = name;
        this.code = code;
        this.description = description;
        this.category = category;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
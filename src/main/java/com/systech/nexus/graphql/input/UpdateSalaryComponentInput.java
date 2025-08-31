package com.systech.nexus.graphql.input;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * GraphQL Input type for updating salary components
 * Corresponds to UpdateSalaryComponentInput in GraphQL schema
 */
public class UpdateSalaryComponentInput {

    @NotBlank(message = "Salary component name is required")
    @Size(max = 100, message = "Salary component name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Salary component code is required")
    @Size(max = 20, message = "Salary component code must not exceed 20 characters")
    @Pattern(regexp = "^[A-Z_]+$", message = "Salary component code must contain only uppercase letters and underscores")
    private String code;

    @NotBlank(message = "Component type is required")
    @Pattern(regexp = "^(EARNING|DEDUCTION)$", message = "Component type must be either 'EARNING' or 'DEDUCTION'")
    private String componentType;

    private Boolean isTaxable = true;

    private Boolean isPercentage = false;

    private BigDecimal defaultPercentage;

    // Default constructor
    public UpdateSalaryComponentInput() {}

    // Constructor for tests
    public UpdateSalaryComponentInput(String name, String code, String componentType,
                                     Boolean isTaxable, Boolean isPercentage, BigDecimal defaultPercentage) {
        this.name = name;
        this.code = code;
        this.componentType = componentType;
        this.isTaxable = isTaxable;
        this.isPercentage = isPercentage;
        this.defaultPercentage = defaultPercentage;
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

    public String getComponentType() {
        return componentType;
    }

    public void setComponentType(String componentType) {
        this.componentType = componentType;
    }

    public Boolean getIsTaxable() {
        return isTaxable;
    }

    public void setIsTaxable(Boolean isTaxable) {
        this.isTaxable = isTaxable;
    }

    public Boolean getIsPercentage() {
        return isPercentage;
    }

    public void setIsPercentage(Boolean isPercentage) {
        this.isPercentage = isPercentage;
    }

    public BigDecimal getDefaultPercentage() {
        return defaultPercentage;
    }

    public void setDefaultPercentage(BigDecimal defaultPercentage) {
        this.defaultPercentage = defaultPercentage;
    }
}
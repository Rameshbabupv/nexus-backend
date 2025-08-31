package com.systech.nexus.graphql.input;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/**
 * GraphQL Input type for updating leave types
 * Corresponds to UpdateLeaveTypeInput in GraphQL schema
 */
public class UpdateLeaveTypeInput {

    @NotBlank(message = "Leave type name is required")
    @Size(max = 100, message = "Leave type name must not exceed 100 characters")
    private String name;

    @NotBlank(message = "Leave type code is required")
    @Size(max = 20, message = "Leave type code must not exceed 20 characters")
    @Pattern(regexp = "^[A-Z_]+$", message = "Leave type code must contain only uppercase letters and underscores")
    private String code;

    @Size(max = 500, message = "Description must not exceed 500 characters")
    private String description;

    @Positive(message = "Max days per year must be positive")
    private Integer maxDaysPerYear;

    @NotNull(message = "Carry forward allowed flag is required")
    private Boolean carryForwardAllowed;

    @Positive(message = "Max carry forward days must be positive")
    private Integer maxCarryForwardDays;

    @NotNull(message = "Requires medical certificate flag is required")
    private Boolean requiresMedicalCertificate;

    @NotNull(message = "Is paid flag is required")
    private Boolean isPaid;

    // Default constructor
    public UpdateLeaveTypeInput() {}

    // Constructor for tests
    public UpdateLeaveTypeInput(String name, String code, String description, Integer maxDaysPerYear,
                               Boolean carryForwardAllowed, Integer maxCarryForwardDays,
                               Boolean requiresMedicalCertificate, Boolean isPaid) {
        this.name = name;
        this.code = code;
        this.description = description;
        this.maxDaysPerYear = maxDaysPerYear;
        this.carryForwardAllowed = carryForwardAllowed;
        this.maxCarryForwardDays = maxCarryForwardDays;
        this.requiresMedicalCertificate = requiresMedicalCertificate;
        this.isPaid = isPaid;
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

    public Integer getMaxDaysPerYear() {
        return maxDaysPerYear;
    }

    public void setMaxDaysPerYear(Integer maxDaysPerYear) {
        this.maxDaysPerYear = maxDaysPerYear;
    }

    public Boolean getCarryForwardAllowed() {
        return carryForwardAllowed;
    }

    public void setCarryForwardAllowed(Boolean carryForwardAllowed) {
        this.carryForwardAllowed = carryForwardAllowed;
    }

    public Integer getMaxCarryForwardDays() {
        return maxCarryForwardDays;
    }

    public void setMaxCarryForwardDays(Integer maxCarryForwardDays) {
        this.maxCarryForwardDays = maxCarryForwardDays;
    }

    public Boolean getRequiresMedicalCertificate() {
        return requiresMedicalCertificate;
    }

    public void setRequiresMedicalCertificate(Boolean requiresMedicalCertificate) {
        this.requiresMedicalCertificate = requiresMedicalCertificate;
    }

    public Boolean getIsPaid() {
        return isPaid;
    }

    public void setIsPaid(Boolean isPaid) {
        this.isPaid = isPaid;
    }
}
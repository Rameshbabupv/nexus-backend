package com.systech.nexus.payroll.entity;

import com.systech.nexus.common.entity.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * SalaryComponent entity for payroll_mgmt schema
 * Represents salary components like Basic, HRA, DA, PF, etc.
 */
@Entity
@Table(name = "salary_components", schema = "payroll_mgmt")
public class SalaryComponent extends BaseEntity {

    @NotBlank
    @Size(max = 100)
    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @NotBlank
    @Size(max = 20)
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code; // BASIC, HRA, DA, etc.

    @NotBlank
    @Size(max = 20)
    @Column(name = "component_type", nullable = false, length = 20)
    private String componentType; // EARNING, DEDUCTION

    @Column(name = "is_taxable")
    private Boolean isTaxable = true;

    @Column(name = "is_percentage")
    private Boolean isPercentage = false;

    @Column(name = "default_percentage", precision = 5, scale = 2)
    private BigDecimal defaultPercentage;

    @Column(name = "is_active")
    private Boolean isActive = true;

    // Constructors
    public SalaryComponent() {}

    public SalaryComponent(String name, String code, String componentType, Boolean isTaxable) {
        this.name = name;
        this.code = code;
        this.componentType = componentType;
        this.isTaxable = isTaxable;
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

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    // Utility methods
    public boolean isEarning() {
        return "EARNING".equals(this.componentType);
    }

    public boolean isDeduction() {
        return "DEDUCTION".equals(this.componentType);
    }
}
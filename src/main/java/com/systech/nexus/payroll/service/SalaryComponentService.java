package com.systech.nexus.payroll.service;

import com.systech.nexus.payroll.entity.SalaryComponent;
import com.systech.nexus.payroll.repository.SalaryComponentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service class for SalaryComponent entity
 * Contains business logic for salary component management
 */
@Service
@Transactional
public class SalaryComponentService {

    private final SalaryComponentRepository salaryComponentRepository;

    @Autowired
    public SalaryComponentService(SalaryComponentRepository salaryComponentRepository) {
        this.salaryComponentRepository = salaryComponentRepository;
    }

    /**
     * Get all active salary components
     */
    @Transactional(readOnly = true)
    public List<SalaryComponent> getAllActiveSalaryComponents() {
        return salaryComponentRepository.findByIsActiveTrue();
    }

    /**
     * Get salary component by ID
     */
    @Transactional(readOnly = true)
    public Optional<SalaryComponent> getSalaryComponentById(UUID id) {
        return salaryComponentRepository.findById(id);
    }

    /**
     * Get salary component by code
     */
    @Transactional(readOnly = true)
    public Optional<SalaryComponent> getSalaryComponentByCode(String code) {
        return salaryComponentRepository.findByCode(code);
    }

    /**
     * Get earning components
     */
    @Transactional(readOnly = true)
    public List<SalaryComponent> getEarningComponents() {
        return salaryComponentRepository.findEarningComponents();
    }

    /**
     * Get deduction components
     */
    @Transactional(readOnly = true)
    public List<SalaryComponent> getDeductionComponents() {
        return salaryComponentRepository.findDeductionComponents();
    }

    /**
     * Get taxable components
     */
    @Transactional(readOnly = true)
    public List<SalaryComponent> getTaxableComponents() {
        return salaryComponentRepository.findByIsTaxableTrueAndIsActiveTrue();
    }

    /**
     * Create new salary component
     */
    public SalaryComponent createSalaryComponent(String name, String code, String componentType,
                                               Boolean isTaxable, Boolean isPercentage,
                                               BigDecimal defaultPercentage) {
        // Validate salary component code uniqueness
        if (salaryComponentRepository.existsByCode(code)) {
            throw new IllegalArgumentException("Salary component with code '" + code + "' already exists");
        }

        // Validate code format
        validateSalaryComponentCode(code);
        
        // Validate component type
        validateComponentType(componentType);

        // Validate percentage logic
        if (isPercentage && defaultPercentage == null) {
            throw new IllegalArgumentException("Default percentage is required for percentage-based components");
        }

        if (!isPercentage && defaultPercentage != null) {
            throw new IllegalArgumentException("Default percentage should not be set for fixed amount components");
        }

        SalaryComponent component = new SalaryComponent(name, code, componentType, isTaxable);
        component.setIsPercentage(isPercentage);
        component.setDefaultPercentage(defaultPercentage);
        
        return salaryComponentRepository.save(component);
    }

    /**
     * Update salary component
     */
    public SalaryComponent updateSalaryComponent(UUID id, String name, String code, String componentType,
                                               Boolean isTaxable, Boolean isPercentage,
                                               BigDecimal defaultPercentage) {
        SalaryComponent component = salaryComponentRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Salary component not found with id: " + id));

        // Check code uniqueness if code is changed
        if (!component.getCode().equals(code) && salaryComponentRepository.existsByCode(code)) {
            throw new IllegalArgumentException("Salary component with code '" + code + "' already exists");
        }

        // Validate code format
        validateSalaryComponentCode(code);
        
        // Validate component type
        validateComponentType(componentType);

        // Validate percentage logic
        if (isPercentage && defaultPercentage == null) {
            throw new IllegalArgumentException("Default percentage is required for percentage-based components");
        }

        if (!isPercentage && defaultPercentage != null) {
            throw new IllegalArgumentException("Default percentage should not be set for fixed amount components");
        }

        component.setName(name);
        component.setCode(code);
        component.setComponentType(componentType);
        component.setIsTaxable(isTaxable);
        component.setIsPercentage(isPercentage);
        component.setDefaultPercentage(defaultPercentage);

        return salaryComponentRepository.save(component);
    }

    /**
     * Deactivate salary component
     */
    public void deactivateSalaryComponent(UUID id) {
        SalaryComponent component = salaryComponentRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Salary component not found with id: " + id));

        // Prevent deactivating mandatory components
        if (isMandatoryComponent(component.getCode())) {
            throw new IllegalStateException("Cannot deactivate mandatory component: " + component.getCode());
        }

        component.setIsActive(false);
        salaryComponentRepository.save(component);
    }

    /**
     * Activate salary component
     */
    public void activateSalaryComponent(UUID id) {
        SalaryComponent component = salaryComponentRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Salary component not found with id: " + id));

        component.setIsActive(true);
        salaryComponentRepository.save(component);
    }

    /**
     * Get mandatory components
     */
    @Transactional(readOnly = true)
    public List<SalaryComponent> getMandatoryComponents() {
        return salaryComponentRepository.findMandatoryComponents();
    }

    /**
     * Get standard deduction components
     */
    @Transactional(readOnly = true)
    public List<SalaryComponent> getStandardDeductions() {
        return salaryComponentRepository.findStandardDeductions();
    }

    /**
     * Validate salary component code format
     */
    private void validateSalaryComponentCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Salary component code cannot be empty");
        }

        if (code.length() > 20) {
            throw new IllegalArgumentException("Salary component code cannot exceed 20 characters");
        }

        // Code should be uppercase letters and underscores
        if (!code.matches("^[A-Z_]+$")) {
            throw new IllegalArgumentException("Salary component code must contain only uppercase letters and underscores");
        }
    }

    /**
     * Validate component type
     */
    private void validateComponentType(String componentType) {
        if (!List.of("EARNING", "DEDUCTION").contains(componentType)) {
            throw new IllegalArgumentException("Component type must be either 'EARNING' or 'DEDUCTION'");
        }
    }

    /**
     * Check if component is mandatory (cannot be deactivated)
     */
    private boolean isMandatoryComponent(String code) {
        return List.of("BASIC", "HRA").contains(code);
    }

    /**
     * Check if component is percentage-based
     */
    @Transactional(readOnly = true)
    public boolean isPercentageBased(UUID componentId) {
        return salaryComponentRepository.findById(componentId)
            .map(SalaryComponent::getIsPercentage)
            .orElse(false);
    }

    /**
     * Get default percentage for component
     */
    @Transactional(readOnly = true)
    public BigDecimal getDefaultPercentage(UUID componentId) {
        return salaryComponentRepository.findById(componentId)
            .map(SalaryComponent::getDefaultPercentage)
            .orElse(null);
    }

    /**
     * Check if component is taxable
     */
    @Transactional(readOnly = true)
    public boolean isTaxable(UUID componentId) {
        return salaryComponentRepository.findById(componentId)
            .map(SalaryComponent::getIsTaxable)
            .orElse(true);
    }
}
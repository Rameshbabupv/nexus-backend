package com.systech.nexus.graphql.resolver;

import com.systech.nexus.graphql.input.CreateSalaryComponentInput;
import com.systech.nexus.graphql.input.UpdateSalaryComponentInput;
import com.systech.nexus.payroll.entity.SalaryComponent;
import com.systech.nexus.payroll.service.SalaryComponentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.UUID;

/**
 * GraphQL Resolver for SalaryComponent operations
 * Implementation following TDD approach - minimal code to pass tests
 */
@Controller
public class SalaryComponentResolver {

    private final SalaryComponentService salaryComponentService;

    @Autowired
    public SalaryComponentResolver(SalaryComponentService salaryComponentService) {
        this.salaryComponentService = salaryComponentService;
    }

    /**
     * Get all salary components query
     */
    @QueryMapping
    public List<SalaryComponent> salaryComponents() {
        return salaryComponentService.getAllActiveSalaryComponents();
    }

    /**
     * Get salary component by ID query
     */
    @QueryMapping
    public SalaryComponent salaryComponent(@Argument UUID id) {
        return salaryComponentService.getSalaryComponentById(id).orElse(null);
    }

    /**
     * Get salary component by code query
     */
    @QueryMapping
    public SalaryComponent salaryComponentByCode(@Argument String code) {
        return salaryComponentService.getSalaryComponentByCode(code).orElse(null);
    }

    /**
     * Get earning components query
     */
    @QueryMapping
    public List<SalaryComponent> earningComponents() {
        return salaryComponentService.getEarningComponents();
    }

    /**
     * Get deduction components query
     */
    @QueryMapping
    public List<SalaryComponent> deductionComponents() {
        return salaryComponentService.getDeductionComponents();
    }

    /**
     * Create salary component mutation
     */
    @MutationMapping
    public SalaryComponent createSalaryComponent(@Argument CreateSalaryComponentInput input) {
        return salaryComponentService.createSalaryComponent(
            input.getName(),
            input.getCode(),
            input.getComponentType(),
            input.getIsTaxable(),
            input.getIsPercentage(),
            input.getDefaultPercentage()
        );
    }

    /**
     * Update salary component mutation
     */
    @MutationMapping
    public SalaryComponent updateSalaryComponent(@Argument UUID id, @Argument UpdateSalaryComponentInput input) {
        return salaryComponentService.updateSalaryComponent(
            id,
            input.getName(),
            input.getCode(),
            input.getComponentType(),
            input.getIsTaxable(),
            input.getIsPercentage(),
            input.getDefaultPercentage()
        );
    }

    /**
     * Deactivate salary component mutation
     */
    @MutationMapping
    public Boolean deactivateSalaryComponent(@Argument UUID id) {
        salaryComponentService.deactivateSalaryComponent(id);
        return true;
    }

    /**
     * Activate salary component mutation
     */
    @MutationMapping
    public Boolean activateSalaryComponent(@Argument UUID id) {
        salaryComponentService.activateSalaryComponent(id);
        return true;
    }

    // Helper methods for tests
    public List<SalaryComponent> getSalaryComponents() {
        return salaryComponents();
    }

    public SalaryComponent getSalaryComponent(UUID id) {
        return salaryComponent(id);
    }

    public SalaryComponent getSalaryComponentByCode(String code) {
        return salaryComponentByCode(code);
    }

    public List<SalaryComponent> getEarningComponents() {
        return earningComponents();
    }

    public List<SalaryComponent> getDeductionComponents() {
        return deductionComponents();
    }

    public List<SalaryComponent> getTaxableComponents() {
        return salaryComponentService.getTaxableComponents();
    }
}
package com.systech.nexus.payroll.repository;

import com.systech.nexus.payroll.entity.SalaryComponent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for SalaryComponent entity
 * Provides CRUD operations and custom queries for salary components
 */
@Repository
public interface SalaryComponentRepository extends JpaRepository<SalaryComponent, UUID> {

    /**
     * Find salary component by code
     */
    Optional<SalaryComponent> findByCode(String code);

    /**
     * Find salary component by name (case-insensitive)
     */
    Optional<SalaryComponent> findByNameIgnoreCase(String name);

    /**
     * Check if code exists
     */
    boolean existsByCode(String code);

    /**
     * Find all active salary components
     */
    List<SalaryComponent> findByIsActiveTrue();

    /**
     * Find components by type (EARNING or DEDUCTION)
     */
    List<SalaryComponent> findByComponentTypeAndIsActiveTrue(String componentType);

    /**
     * Find taxable components
     */
    List<SalaryComponent> findByIsTaxableTrueAndIsActiveTrue();

    /**
     * Find non-taxable components
     */
    List<SalaryComponent> findByIsTaxableFalseAndIsActiveTrue();

    /**
     * Find percentage-based components
     */
    List<SalaryComponent> findByIsPercentageTrueAndIsActiveTrue();

    /**
     * Find fixed amount components
     */
    List<SalaryComponent> findByIsPercentageFalseAndIsActiveTrue();

    /**
     * Find earning components
     */
    @Query("SELECT sc FROM SalaryComponent sc WHERE sc.componentType = 'EARNING' AND sc.isActive = true ORDER BY sc.name")
    List<SalaryComponent> findEarningComponents();

    /**
     * Find deduction components
     */
    @Query("SELECT sc FROM SalaryComponent sc WHERE sc.componentType = 'DEDUCTION' AND sc.isActive = true ORDER BY sc.name")
    List<SalaryComponent> findDeductionComponents();

    /**
     * Find components with default percentage
     */
    List<SalaryComponent> findByDefaultPercentageIsNotNullAndIsActiveTrue();

    /**
     * Count components by type
     */
    @Query("SELECT sc.componentType, COUNT(sc) FROM SalaryComponent sc WHERE sc.isActive = true GROUP BY sc.componentType")
    List<Object[]> countComponentsByType();

    /**
     * Find mandatory components (typically basic salary components)
     */
    @Query("SELECT sc FROM SalaryComponent sc WHERE sc.code IN ('BASIC', 'HRA') AND sc.isActive = true")
    List<SalaryComponent> findMandatoryComponents();

    /**
     * Find standard deduction components
     */
    @Query("SELECT sc FROM SalaryComponent sc WHERE sc.code IN ('PF', 'PT', 'IT') AND sc.isActive = true")
    List<SalaryComponent> findStandardDeductions();
}
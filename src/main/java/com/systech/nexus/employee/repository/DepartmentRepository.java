package com.systech.nexus.employee.repository;

import com.systech.nexus.employee.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Department entity
 * Provides CRUD operations and custom queries for departments
 */
@Repository
public interface DepartmentRepository extends JpaRepository<Department, UUID> {

    /**
     * Find all active departments
     */
    List<Department> findByIsActiveTrue();

    /**
     * Find department by name (case-insensitive)
     */
    Optional<Department> findByNameIgnoreCase(String name);

    /**
     * Check if department name exists (for uniqueness validation)
     */
    boolean existsByNameIgnoreCase(String name);

    /**
     * Find departments by manager
     */
    List<Department> findByManagerId(UUID managerId);

    /**
     * Find departments with employee count
     */
    @Query("SELECT d FROM Department d LEFT JOIN FETCH d.employees WHERE d.isActive = true")
    List<Department> findActiveDepartmentsWithEmployees();

    /**
     * Count active departments
     */
    long countByIsActiveTrue();

    /**
     * Find departments without managers
     */
    List<Department> findByManagerIdIsNullAndIsActiveTrue();
}
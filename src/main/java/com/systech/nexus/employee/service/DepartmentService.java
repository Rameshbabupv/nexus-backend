package com.systech.nexus.employee.service;

import com.systech.nexus.employee.entity.Department;
import com.systech.nexus.employee.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service class for Department entity
 * Contains business logic for department operations
 */
@Service
@Transactional
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    @Autowired
    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    /**
     * Get all active departments
     */
    @Transactional(readOnly = true)
    public List<Department> getAllActiveDepartments() {
        return departmentRepository.findByIsActiveTrue();
    }

    /**
     * Get department by ID
     */
    @Transactional(readOnly = true)
    public Optional<Department> getDepartmentById(UUID id) {
        return departmentRepository.findById(id);
    }

    /**
     * Get department by name
     */
    @Transactional(readOnly = true)
    public Optional<Department> getDepartmentByName(String name) {
        return departmentRepository.findByNameIgnoreCase(name);
    }

    /**
     * Create new department
     */
    public Department createDepartment(String name, String description, UUID managerId) {
        // Validate department name uniqueness
        if (departmentRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("Department with name '" + name + "' already exists");
        }

        Department department = new Department(name, description);
        department.setManagerId(managerId);
        
        return departmentRepository.save(department);
    }

    /**
     * Update department
     */
    public Department updateDepartment(UUID id, String name, String description, UUID managerId) {
        Department department = departmentRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Department not found with id: " + id));

        // Check name uniqueness if name is changed
        if (!department.getName().equalsIgnoreCase(name) && 
            departmentRepository.existsByNameIgnoreCase(name)) {
            throw new IllegalArgumentException("Department with name '" + name + "' already exists");
        }

        department.setName(name);
        department.setDescription(description);
        department.setManagerId(managerId);

        return departmentRepository.save(department);
    }

    /**
     * Deactivate department (soft delete)
     */
    public void deactivateDepartment(UUID id) {
        Department department = departmentRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Department not found with id: " + id));

        // Check if department has active employees
        long employeeCount = departmentRepository.countActiveEmployeesByDepartment(id);
        if (employeeCount > 0) {
            throw new IllegalStateException("Cannot deactivate department with active employees. " +
                "Please reassign " + employeeCount + " employees first.");
        }

        department.setIsActive(false);
        departmentRepository.save(department);
    }

    /**
     * Activate department
     */
    public void activateDepartment(UUID id) {
        Department department = departmentRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Department not found with id: " + id));

        department.setIsActive(true);
        departmentRepository.save(department);
    }

    /**
     * Get departments managed by specific manager
     */
    @Transactional(readOnly = true)
    public List<Department> getDepartmentsByManager(UUID managerId) {
        return departmentRepository.findByManagerId(managerId);
    }

    /**
     * Get departments without managers
     */
    @Transactional(readOnly = true)
    public List<Department> getDepartmentsWithoutManager() {
        return departmentRepository.findByManagerIdIsNullAndIsActiveTrue();
    }

    /**
     * Get department count
     */
    @Transactional(readOnly = true)
    public long getActiveDepartmentCount() {
        return departmentRepository.countByIsActiveTrue();
    }

    /**
     * Validate department exists and is active
     */
    @Transactional(readOnly = true)
    public boolean isDepartmentActiveAndExists(UUID id) {
        return departmentRepository.findById(id)
            .map(Department::getIsActive)
            .orElse(false);
    }
}
package com.systech.nexus.employee.service;

import com.systech.nexus.employee.entity.Employee;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service interface for Employee operations
 * Defines business logic contract for employee management
 */
public interface EmployeeService {
    
    /**
     * Get all active employees
     */
    List<Employee> getAllActiveEmployees();
    
    /**
     * Get employee by ID
     */
    Optional<Employee> getEmployeeById(UUID id);
    
    /**
     * Get employee by employee code
     */
    Optional<Employee> getEmployeeByEmployeeCode(String employeeCode);
    
    /**
     * Get employee by email
     */
    Optional<Employee> getEmployeeByEmail(String email);
    
    /**
     * Get employees by department
     */
    List<Employee> getEmployeesByDepartment(UUID departmentId);
    
    /**
     * Get employees by role
     */
    List<Employee> getEmployeesByRole(UUID roleId);
    
    /**
     * Search employees by name (first name or last name)
     */
    List<Employee> searchEmployeesByName(String searchTerm);
    
    /**
     * Create new employee
     */
    Employee createEmployee(String firstName, String lastName, String email, String employeeCode,
                          UUID departmentId, UUID roleId, LocalDate hireDate, BigDecimal salary);
    
    /**
     * Update existing employee
     */
    Employee updateEmployee(UUID id, String firstName, String lastName, String email, String employeeCode,
                          UUID departmentId, UUID roleId, BigDecimal salary);
    
    /**
     * Deactivate employee (soft delete)
     */
    void deactivateEmployee(UUID id);
    
    /**
     * Activate employee
     */
    void activateEmployee(UUID id);
    
    /**
     * Get active employee count
     */
    long getActiveEmployeeCount();
    
    /**
     * Get employee count by department
     */
    long getEmployeeCountByDepartment(UUID departmentId);
    
    /**
     * Get employees hired within date range
     */
    List<Employee> getEmployeesHiredInDateRange(LocalDate startDate, LocalDate endDate);
    
    /**
     * Get employees within salary range
     */
    List<Employee> getEmployeesWithSalaryRange(BigDecimal minSalary, BigDecimal maxSalary);
}
package com.systech.nexus.employee.service;

import com.systech.nexus.employee.entity.Employee;
import com.systech.nexus.employee.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service implementation for Employee operations
 * Contains business logic for employee management
 */
@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentService departmentService;

    @Autowired
    public EmployeeServiceImpl(EmployeeRepository employeeRepository, DepartmentService departmentService) {
        this.employeeRepository = employeeRepository;
        this.departmentService = departmentService;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> getAllActiveEmployees() {
        return employeeRepository.findByIsActiveTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Employee> getEmployeeById(UUID id) {
        return employeeRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Employee> getEmployeeByEmployeeCode(String employeeCode) {
        return employeeRepository.findByEmployeeCodeIgnoreCase(employeeCode);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Employee> getEmployeeByEmail(String email) {
        return employeeRepository.findByEmailIgnoreCase(email);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> getEmployeesByDepartment(UUID departmentId) {
        return employeeRepository.findByDepartmentIdAndIsActiveTrue(departmentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> getEmployeesByRole(UUID roleId) {
        return employeeRepository.findByRoleIdAndIsActiveTrue(roleId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> searchEmployeesByName(String searchTerm) {
        return employeeRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCase(
                searchTerm, searchTerm);
    }

    @Override
    public Employee createEmployee(String firstName, String lastName, String email, String employeeCode,
                                 UUID departmentId, UUID roleId, LocalDate hireDate, BigDecimal salary) {
        // Validate unique constraints
        validateUniqueEmployeeCode(employeeCode);
        validateUniqueEmail(email);
        
        // Validate business rules
        validateDepartmentExists(departmentId);
        validateHireDate(hireDate);
        validateSalary(salary);

        Employee employee = new Employee(firstName, lastName, email, employeeCode, departmentId, roleId);
        employee.setHireDate(hireDate);
        employee.setSalary(salary);
        employee.setIsActive(true);

        return employeeRepository.save(employee);
    }

    @Override
    public Employee updateEmployee(UUID id, String firstName, String lastName, String email, String employeeCode,
                                 UUID departmentId, UUID roleId, BigDecimal salary) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with id: " + id));

        // Validate unique constraints if changed
        if (!employee.getEmployeeCode().equalsIgnoreCase(employeeCode)) {
            validateUniqueEmployeeCode(employeeCode);
        }
        
        if (!employee.getEmail().equalsIgnoreCase(email)) {
            validateUniqueEmail(email);
        }

        // Validate business rules
        validateDepartmentExists(departmentId);
        validateSalary(salary);

        // Update employee fields
        employee.setFirstName(firstName);
        employee.setLastName(lastName);
        employee.setEmail(email);
        employee.setEmployeeCode(employeeCode);
        employee.setDepartmentId(departmentId);
        employee.setRoleId(roleId);
        employee.setSalary(salary);

        return employeeRepository.save(employee);
    }

    @Override
    public void deactivateEmployee(UUID id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with id: " + id));

        // Business rule: Check if employee has pending leave requests
        if (hasActiveDependencies(id)) {
            throw new IllegalStateException("Cannot deactivate employee with active dependencies " +
                    "(pending leave requests, incomplete attendance records, etc.)");
        }

        employee.setIsActive(false);
        employee.setTerminationDate(LocalDate.now());
        employeeRepository.save(employee);
    }

    @Override
    public void activateEmployee(UUID id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Employee not found with id: " + id));

        employee.setIsActive(true);
        employee.setTerminationDate(null); // Clear termination date
        employeeRepository.save(employee);
    }

    @Override
    @Transactional(readOnly = true)
    public long getActiveEmployeeCount() {
        return employeeRepository.countByIsActiveTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public long getEmployeeCountByDepartment(UUID departmentId) {
        return employeeRepository.countByDepartmentIdAndIsActiveTrue(departmentId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> getEmployeesHiredInDateRange(LocalDate startDate, LocalDate endDate) {
        return employeeRepository.findByHireDateBetweenAndIsActiveTrue(startDate, endDate);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Employee> getEmployeesWithSalaryRange(BigDecimal minSalary, BigDecimal maxSalary) {
        return employeeRepository.findBySalaryBetweenAndIsActiveTrue(minSalary, maxSalary);
    }

    // Private validation methods
    private void validateUniqueEmployeeCode(String employeeCode) {
        if (employeeRepository.existsByEmployeeCodeIgnoreCase(employeeCode)) {
            throw new IllegalArgumentException("Employee code '" + employeeCode + "' already exists");
        }
    }

    private void validateUniqueEmail(String email) {
        if (employeeRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email '" + email + "' already exists");
        }
    }

    private void validateDepartmentExists(UUID departmentId) {
        if (!departmentService.isDepartmentActiveAndExists(departmentId)) {
            throw new IllegalArgumentException("Department not found or inactive with id: " + departmentId);
        }
    }

    private void validateHireDate(LocalDate hireDate) {
        if (hireDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Hire date cannot be in the future");
        }
        
        // Business rule: Hire date cannot be more than 10 years ago
        if (hireDate.isBefore(LocalDate.now().minusYears(10))) {
            throw new IllegalArgumentException("Hire date cannot be more than 10 years ago");
        }
    }

    private void validateSalary(BigDecimal salary) {
        if (salary.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Salary must be positive");
        }
        
        // Business rule: Maximum salary validation
        BigDecimal maxSalary = new BigDecimal("10000000"); // 10 million
        if (salary.compareTo(maxSalary) > 0) {
            throw new IllegalArgumentException("Salary cannot exceed " + maxSalary);
        }
    }

    private boolean hasActiveDependencies(UUID employeeId) {
        // Check for active dependencies like pending leave requests, incomplete attendance records, etc.
        // This would involve checking other services/repositories
        // For now, return false - this should be implemented based on actual business requirements
        return false;
    }
}
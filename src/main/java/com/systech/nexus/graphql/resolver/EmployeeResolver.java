package com.systech.nexus.graphql.resolver;

import com.systech.nexus.graphql.input.CreateEmployeeInput;
import com.systech.nexus.graphql.input.UpdateEmployeeInput;
import com.systech.nexus.employee.entity.Employee;
import com.systech.nexus.employee.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.UUID;

/**
 * GraphQL Resolver for Employee operations
 * Implementation following TDD approach - minimal code to pass tests
 */
@Controller
public class EmployeeResolver {

    private final EmployeeService employeeService;

    @Autowired
    public EmployeeResolver(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /**
     * Get all employees query
     */
    @QueryMapping
    public List<Employee> employees() {
        return employeeService.getAllActiveEmployees();
    }

    /**
     * Get employee by ID query
     */
    @QueryMapping
    public Employee employee(@Argument UUID id) {
        return employeeService.getEmployeeById(id).orElse(null);
    }

    /**
     * Get employee by employee code query
     */
    @QueryMapping
    public Employee employeeByCode(@Argument String code) {
        return employeeService.getEmployeeByEmployeeCode(code).orElse(null);
    }

    /**
     * Get employees by department query
     */
    @QueryMapping
    public List<Employee> employeesByDepartment(@Argument UUID departmentId) {
        return employeeService.getEmployeesByDepartment(departmentId);
    }

    /**
     * Get employees by role query
     */
    @QueryMapping
    public List<Employee> employeesByRole(@Argument UUID roleId) {
        return employeeService.getEmployeesByRole(roleId);
    }

    /**
     * Search employees by name query
     */
    @QueryMapping
    public List<Employee> searchEmployees(@Argument String searchTerm) {
        return employeeService.searchEmployeesByName(searchTerm);
    }

    /**
     * Create employee mutation
     */
    @MutationMapping
    public Employee createEmployee(@Argument CreateEmployeeInput input) {
        return employeeService.createEmployee(
            input.getFirstName(),
            input.getLastName(),
            input.getEmail(),
            input.getEmployeeCode(),
            input.getDepartmentId(),
            input.getRoleId(),
            input.getHireDate(),
            input.getSalary()
        );
    }

    /**
     * Update employee mutation
     */
    @MutationMapping
    public Employee updateEmployee(@Argument UUID id, @Argument UpdateEmployeeInput input) {
        return employeeService.updateEmployee(
            id,
            input.getFirstName(),
            input.getLastName(),
            input.getEmail(),
            input.getEmployeeCode(),
            input.getDepartmentId(),
            input.getRoleId(),
            input.getSalary()
        );
    }

    /**
     * Deactivate employee mutation
     */
    @MutationMapping
    public Boolean deactivateEmployee(@Argument UUID id) {
        employeeService.deactivateEmployee(id);
        return true;
    }

    /**
     * Activate employee mutation
     */
    @MutationMapping
    public Boolean activateEmployee(@Argument UUID id) {
        employeeService.activateEmployee(id);
        return true;
    }

    // Helper methods for tests
    public List<Employee> getEmployees() {
        return employees();
    }

    public Employee getEmployee(UUID id) {
        return employee(id);
    }

    public Employee getEmployeeByCode(String code) {
        return employeeByCode(code);
    }

    public List<Employee> getEmployeesByDepartment(UUID departmentId) {
        return employeesByDepartment(departmentId);
    }

    public List<Employee> getEmployeesByRole(UUID roleId) {
        return employeesByRole(roleId);
    }
}
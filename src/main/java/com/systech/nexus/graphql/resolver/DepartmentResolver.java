package com.systech.nexus.graphql.resolver;

import com.systech.nexus.employee.entity.Department;
import com.systech.nexus.employee.service.DepartmentService;
import com.systech.nexus.graphql.input.CreateDepartmentInput;
import com.systech.nexus.graphql.input.UpdateDepartmentInput;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.UUID;

/**
 * GraphQL Resolver for Department operations
 * Implementation following TDD approach - minimal code to pass tests
 */
@Controller
public class DepartmentResolver {

    private final DepartmentService departmentService;

    @Autowired
    public DepartmentResolver(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    /**
     * Get all departments query
     */
    @QueryMapping
    public List<Department> departments() {
        return departmentService.getAllActiveDepartments();
    }

    /**
     * Get department by ID query
     */
    @QueryMapping
    public Department department(@Argument UUID id) {
        return departmentService.getDepartmentById(id).orElse(null);
    }

    /**
     * Get department by name query
     */
    @QueryMapping
    public Department departmentByName(@Argument String name) {
        return departmentService.getDepartmentByName(name).orElse(null);
    }

    /**
     * Create department mutation
     */
    @MutationMapping
    public Department createDepartment(@Argument CreateDepartmentInput input) {
        return departmentService.createDepartment(
            input.getName(),
            input.getDescription(),
            input.getManagerId()
        );
    }

    /**
     * Update department mutation
     */
    @MutationMapping
    public Department updateDepartment(@Argument UUID id, @Argument UpdateDepartmentInput input) {
        return departmentService.updateDepartment(
            id,
            input.getName(),
            input.getDescription(),
            input.getManagerId()
        );
    }

    /**
     * Deactivate department mutation
     */
    @MutationMapping
    public Boolean deactivateDepartment(@Argument UUID id) {
        departmentService.deactivateDepartment(id);
        return true;
    }

    /**
     * Activate department mutation
     */
    @MutationMapping
    public Boolean activateDepartment(@Argument UUID id) {
        departmentService.activateDepartment(id);
        return true;
    }

    /**
     * Field resolver for employee count
     */
    @SchemaMapping(typeName = "Department")
    public Integer employeeCount(Department department) {
        return department.getEmployees() != null ? department.getEmployees().size() : 0;
    }

    // Helper method for tests
    public List<Department> getDepartments() {
        return departments();
    }

    public Department getDepartment(UUID id) {
        return department(id);
    }

    public Department getDepartmentByName(String name) {
        return departmentByName(name);
    }
}
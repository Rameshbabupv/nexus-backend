package com.systech.nexus.graphql.resolver;

import com.systech.nexus.graphql.input.CreateEmployeeInput;
import com.systech.nexus.graphql.input.UpdateEmployeeInput;
import com.systech.nexus.employee.entity.Employee;
import com.systech.nexus.employee.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

/**
 * TDD Tests for EmployeeResolver - RED Phase
 * These tests will initially fail because EmployeeResolver doesn't exist yet
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("EmployeeResolver TDD Tests - RED Phase")
class EmployeeResolverTest {

    @Mock
    private EmployeeService employeeService;

    private EmployeeResolver employeeResolver;

    private Employee testEmployee;
    private UUID testId;
    private UUID departmentId;
    private UUID roleId;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        departmentId = UUID.randomUUID();
        roleId = UUID.randomUUID();
        
        testEmployee = new Employee("John", "Doe", "john.doe@company.com", "EMP001", departmentId, roleId);
        testEmployee.setId(testId);
        testEmployee.setIsActive(true);
        testEmployee.setHireDate(LocalDate.of(2023, 1, 15));
        testEmployee.setSalary(new BigDecimal("75000.00"));
        
        // This will fail initially because EmployeeResolver doesn't exist yet
        employeeResolver = new EmployeeResolver(employeeService);
    }

    @Nested
    @DisplayName("Query Resolver Tests")
    class QueryResolverTests {

        @Test
        @DisplayName("Should get all employees")
        void shouldGetAllEmployees() {
            // Given
            List<Employee> expectedEmployees = List.of(testEmployee);
            given(employeeService.getAllActiveEmployees()).willReturn(expectedEmployees);

            // When - This will fail initially because getEmployees() method doesn't exist
            List<Employee> result = employeeResolver.getEmployees();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0)).isEqualTo(testEmployee);
            verify(employeeService).getAllActiveEmployees();
        }

        @Test
        @DisplayName("Should get employee by ID")
        void shouldGetEmployeeById() {
            // Given
            given(employeeService.getEmployeeById(testId)).willReturn(Optional.of(testEmployee));

            // When - This will fail initially because getEmployee() method doesn't exist
            Employee result = employeeResolver.getEmployee(testId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testEmployee);
            verify(employeeService).getEmployeeById(testId);
        }

        @Test
        @DisplayName("Should return null when employee not found by ID")
        void shouldReturnNullWhenEmployeeNotFoundById() {
            // Given
            given(employeeService.getEmployeeById(testId)).willReturn(Optional.empty());

            // When
            Employee result = employeeResolver.getEmployee(testId);

            // Then
            assertThat(result).isNull();
            verify(employeeService).getEmployeeById(testId);
        }

        @Test
        @DisplayName("Should get employee by employee code")
        void shouldGetEmployeeByEmployeeCode() {
            // Given
            String employeeCode = "EMP001";
            given(employeeService.getEmployeeByEmployeeCode(employeeCode)).willReturn(Optional.of(testEmployee));

            // When - This will fail initially because getEmployeeByCode() method doesn't exist
            Employee result = employeeResolver.getEmployeeByCode(employeeCode);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testEmployee);
            verify(employeeService).getEmployeeByEmployeeCode(employeeCode);
        }

        @Test
        @DisplayName("Should get employees by department")
        void shouldGetEmployeesByDepartment() {
            // Given
            List<Employee> departmentEmployees = List.of(testEmployee);
            given(employeeService.getEmployeesByDepartment(departmentId)).willReturn(departmentEmployees);

            // When - This will fail initially because getEmployeesByDepartment() method doesn't exist
            List<Employee> result = employeeResolver.getEmployeesByDepartment(departmentId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getDepartmentId()).isEqualTo(departmentId);
            verify(employeeService).getEmployeesByDepartment(departmentId);
        }

        @Test
        @DisplayName("Should get employees by role")
        void shouldGetEmployeesByRole() {
            // Given
            List<Employee> roleEmployees = List.of(testEmployee);
            given(employeeService.getEmployeesByRole(roleId)).willReturn(roleEmployees);

            // When - This will fail initially because getEmployeesByRole() method doesn't exist
            List<Employee> result = employeeResolver.getEmployeesByRole(roleId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getRoleId()).isEqualTo(roleId);
            verify(employeeService).getEmployeesByRole(roleId);
        }

        @Test
        @DisplayName("Should search employees by name")
        void shouldSearchEmployeesByName() {
            // Given
            String searchTerm = "John";
            List<Employee> searchResults = List.of(testEmployee);
            given(employeeService.searchEmployeesByName(searchTerm)).willReturn(searchResults);

            // When - This will fail initially because searchEmployees() method doesn't exist
            List<Employee> result = employeeResolver.searchEmployees(searchTerm);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getFirstName()).contains("John");
            verify(employeeService).searchEmployeesByName(searchTerm);
        }
    }

    @Nested
    @DisplayName("Mutation Resolver Tests")
    class MutationResolverTests {

        @Test
        @DisplayName("Should create employee")
        void shouldCreateEmployee() {
            // Given
            CreateEmployeeInput input = new CreateEmployeeInput("Jane", "Smith", "jane.smith@company.com", 
                "EMP002", departmentId, roleId, LocalDate.of(2023, 6, 1), new BigDecimal("80000.00"));
            given(employeeService.createEmployee(
                input.getFirstName(), input.getLastName(), input.getEmail(), input.getEmployeeCode(),
                input.getDepartmentId(), input.getRoleId(), input.getHireDate(), input.getSalary()
            )).willReturn(testEmployee);

            // When - This will fail initially because createEmployee() method doesn't exist
            Employee result = employeeResolver.createEmployee(input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testEmployee);
            verify(employeeService).createEmployee(
                input.getFirstName(), input.getLastName(), input.getEmail(), input.getEmployeeCode(),
                input.getDepartmentId(), input.getRoleId(), input.getHireDate(), input.getSalary()
            );
        }

        @Test
        @DisplayName("Should update employee")
        void shouldUpdateEmployee() {
            // Given
            UpdateEmployeeInput input = new UpdateEmployeeInput("John", "Doe Updated", "john.doe.updated@company.com",
                "EMP001", departmentId, roleId, new BigDecimal("85000.00"));
            given(employeeService.updateEmployee(
                testId, input.getFirstName(), input.getLastName(), input.getEmail(), input.getEmployeeCode(),
                input.getDepartmentId(), input.getRoleId(), input.getSalary()
            )).willReturn(testEmployee);

            // When - This will fail initially because updateEmployee() method doesn't exist
            Employee result = employeeResolver.updateEmployee(testId, input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testEmployee);
            verify(employeeService).updateEmployee(
                testId, input.getFirstName(), input.getLastName(), input.getEmail(), input.getEmployeeCode(),
                input.getDepartmentId(), input.getRoleId(), input.getSalary()
            );
        }

        @Test
        @DisplayName("Should deactivate employee")
        void shouldDeactivateEmployee() {
            // Given
            doNothing().when(employeeService).deactivateEmployee(testId);

            // When - This will fail initially because deactivateEmployee() method doesn't exist
            Boolean result = employeeResolver.deactivateEmployee(testId);

            // Then
            assertThat(result).isTrue();
            verify(employeeService).deactivateEmployee(testId);
        }

        @Test
        @DisplayName("Should activate employee")
        void shouldActivateEmployee() {
            // Given
            doNothing().when(employeeService).activateEmployee(testId);

            // When - This will fail initially because activateEmployee() method doesn't exist
            Boolean result = employeeResolver.activateEmployee(testId);

            // Then
            assertThat(result).isTrue();
            verify(employeeService).activateEmployee(testId);
        }
    }

    @Nested
    @DisplayName("Business Logic Tests")
    class BusinessLogicTests {

        @Test
        @DisplayName("Should handle employee with department and role relationships")
        void shouldHandleEmployeeWithDepartmentAndRole() {
            // Given
            given(employeeService.getEmployeeById(testId)).willReturn(Optional.of(testEmployee));

            // When
            Employee result = employeeResolver.getEmployee(testId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getDepartmentId()).isEqualTo(departmentId);
            assertThat(result.getRoleId()).isEqualTo(roleId);
        }

        @Test
        @DisplayName("Should handle service exceptions gracefully")
        void shouldHandleServiceExceptionsGracefully() {
            // Given
            given(employeeService.getEmployeeById(testId))
                .willThrow(new RuntimeException("Database error"));

            // When & Then - Should propagate the exception
            assertThatThrownBy(() -> employeeResolver.getEmployee(testId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Database error");
        }

        @Test
        @DisplayName("Should validate unique employee code constraint")
        void shouldValidateUniqueEmployeeCodeConstraint() {
            // Given
            CreateEmployeeInput input = new CreateEmployeeInput("Jane", "Smith", "jane.smith@company.com",
                "EMP001", departmentId, roleId, LocalDate.of(2023, 6, 1), new BigDecimal("80000.00"));
            given(employeeService.createEmployee(
                input.getFirstName(), input.getLastName(), input.getEmail(), input.getEmployeeCode(),
                input.getDepartmentId(), input.getRoleId(), input.getHireDate(), input.getSalary()
            )).willThrow(new IllegalArgumentException("Employee code EMP001 already exists"));

            // When & Then
            assertThatThrownBy(() -> employeeResolver.createEmployee(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Employee code EMP001 already exists");
        }
    }
}
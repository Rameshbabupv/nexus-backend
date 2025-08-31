package com.systech.nexus.graphql.resolver;

import com.systech.nexus.employee.entity.Department;
import com.systech.nexus.employee.service.DepartmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

/**
 * TDD Tests for DepartmentResolver
 * Following Test-First approach - these tests will initially fail
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DepartmentResolver TDD Tests")
class DepartmentResolverTest {

    @Mock
    private DepartmentService departmentService;

    private DepartmentResolver departmentResolver;

    private Department testDepartment;
    private UUID testId;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testDepartment = new Department("Engineering", "Software Engineering Department");
        testDepartment.setId(testId);
        testDepartment.setIsActive(true);
        
        // This will fail initially because DepartmentResolver doesn't exist yet
        departmentResolver = new DepartmentResolver(departmentService);
    }

    @Nested
    @DisplayName("Query Resolver Tests")
    class QueryResolverTests {

        @Test
        @DisplayName("Should get all departments")
        void shouldGetAllDepartments() {
            // Given
            List<Department> expectedDepartments = List.of(testDepartment);
            given(departmentService.getAllActiveDepartments()).willReturn(expectedDepartments);

            // When - This will fail initially because getDepartments() method doesn't exist
            List<Department> result = departmentResolver.getDepartments();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0)).isEqualTo(testDepartment);
            verify(departmentService).getAllActiveDepartments();
        }

        @Test
        @DisplayName("Should get department by ID")
        void shouldGetDepartmentById() {
            // Given
            given(departmentService.getDepartmentById(testId)).willReturn(Optional.of(testDepartment));

            // When - This will fail initially because getDepartment() method doesn't exist
            Department result = departmentResolver.getDepartment(testId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testDepartment);
            verify(departmentService).getDepartmentById(testId);
        }

        @Test
        @DisplayName("Should return null when department not found by ID")
        void shouldReturnNullWhenDepartmentNotFoundById() {
            // Given
            given(departmentService.getDepartmentById(testId)).willReturn(Optional.empty());

            // When
            Department result = departmentResolver.getDepartment(testId);

            // Then
            assertThat(result).isNull();
            verify(departmentService).getDepartmentById(testId);
        }

        @Test
        @DisplayName("Should get department by name")
        void shouldGetDepartmentByName() {
            // Given
            String departmentName = "Engineering";
            given(departmentService.getDepartmentByName(departmentName)).willReturn(Optional.of(testDepartment));

            // When - This will fail initially because getDepartmentByName() method doesn't exist
            Department result = departmentResolver.getDepartmentByName(departmentName);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testDepartment);
            verify(departmentService).getDepartmentByName(departmentName);
        }
    }

    @Nested
    @DisplayName("Mutation Resolver Tests")
    class MutationResolverTests {

        @Test
        @DisplayName("Should create department")
        void shouldCreateDepartment() {
            // Given
            CreateDepartmentInput input = new CreateDepartmentInput("Marketing", "Marketing Department", null);
            given(departmentService.createDepartment(input.getName(), input.getDescription(), input.getManagerId()))
                .willReturn(testDepartment);

            // When - This will fail initially because createDepartment() method doesn't exist
            Department result = departmentResolver.createDepartment(input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testDepartment);
            verify(departmentService).createDepartment(input.getName(), input.getDescription(), input.getManagerId());
        }

        @Test
        @DisplayName("Should update department")
        void shouldUpdateDepartment() {
            // Given
            UpdateDepartmentInput input = new UpdateDepartmentInput("Updated Department", "Updated Description", null);
            given(departmentService.updateDepartment(testId, input.getName(), input.getDescription(), input.getManagerId()))
                .willReturn(testDepartment);

            // When - This will fail initially because updateDepartment() method doesn't exist
            Department result = departmentResolver.updateDepartment(testId, input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testDepartment);
            verify(departmentService).updateDepartment(testId, input.getName(), input.getDescription(), input.getManagerId());
        }

        @Test
        @DisplayName("Should deactivate department")
        void shouldDeactivateDepartment() {
            // Given
            doNothing().when(departmentService).deactivateDepartment(testId);

            // When - This will fail initially because deactivateDepartment() method doesn't exist
            Boolean result = departmentResolver.deactivateDepartment(testId);

            // Then
            assertThat(result).isTrue();
            verify(departmentService).deactivateDepartment(testId);
        }

        @Test
        @DisplayName("Should activate department")
        void shouldActivateDepartment() {
            // Given
            doNothing().when(departmentService).activateDepartment(testId);

            // When - This will fail initially because activateDepartment() method doesn't exist
            Boolean result = departmentResolver.activateDepartment(testId);

            // Then
            assertThat(result).isTrue();
            verify(departmentService).activateDepartment(testId);
        }
    }

    @Nested
    @DisplayName("Field Resolver Tests")
    class FieldResolverTests {

        @Test
        @DisplayName("Should get employee count for department")
        void shouldGetEmployeeCountForDepartment() {
            // Given
            testDepartment.setEmployees(List.of()); // Mock empty employees list

            // When - This will fail initially because employeeCount() method doesn't exist
            Integer result = departmentResolver.employeeCount(testDepartment);

            // Then
            assertThat(result).isEqualTo(0);
        }
    }

    /**
     * Input classes for testing - these will need to be created
     */
    public static class CreateDepartmentInput {
        private String name;
        private String description;
        private UUID managerId;

        public CreateDepartmentInput(String name, String description, UUID managerId) {
            this.name = name;
            this.description = description;
            this.managerId = managerId;
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
        public UUID getManagerId() { return managerId; }
    }

    public static class UpdateDepartmentInput {
        private String name;
        private String description;
        private UUID managerId;

        public UpdateDepartmentInput(String name, String description, UUID managerId) {
            this.name = name;
            this.description = description;
            this.managerId = managerId;
        }

        public String getName() { return name; }
        public String getDescription() { return description; }
        public UUID getManagerId() { return managerId; }
    }
}
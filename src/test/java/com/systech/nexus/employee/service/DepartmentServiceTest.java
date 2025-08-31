package com.systech.nexus.employee.service;

import com.systech.nexus.employee.entity.Department;
import com.systech.nexus.employee.repository.DepartmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

/**
 * Unit tests for DepartmentService
 * Following TDD principles with comprehensive test coverage
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("DepartmentService Unit Tests")
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @InjectMocks
    private DepartmentService departmentService;

    private Department testDepartment;
    private UUID testId;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        testDepartment = new Department("Engineering", "Software Engineering Department");
        testDepartment.setId(testId);
        testDepartment.setIsActive(true);
    }

    @Nested
    @DisplayName("Create Department Tests")
    class CreateDepartmentTests {

        @Test
        @DisplayName("Should create department successfully with valid data")
        void shouldCreateDepartmentSuccessfully() {
            // Given
            String name = "Human Resources";
            String description = "HR Department";
            UUID managerId = UUID.randomUUID();

            given(departmentRepository.existsByNameIgnoreCase(name)).willReturn(false);
            given(departmentRepository.save(any(Department.class))).willReturn(testDepartment);

            // When
            Department result = departmentService.createDepartment(name, description, managerId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result.getName()).isEqualTo(testDepartment.getName());
            verify(departmentRepository).existsByNameIgnoreCase(name);
            verify(departmentRepository).save(any(Department.class));
        }

        @Test
        @DisplayName("Should throw exception when department name already exists")
        void shouldThrowExceptionWhenNameExists() {
            // Given
            String existingName = "Engineering";
            given(departmentRepository.existsByNameIgnoreCase(existingName)).willReturn(true);

            // When & Then
            assertThatThrownBy(() -> 
                departmentService.createDepartment(existingName, "Description", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Department with name 'Engineering' already exists");

            verify(departmentRepository, never()).save(any(Department.class));
        }

        @Test
        @DisplayName("Should create department with null manager")
        void shouldCreateDepartmentWithNullManager() {
            // Given
            String name = "Finance";
            String description = "Finance Department";
            
            given(departmentRepository.existsByNameIgnoreCase(name)).willReturn(false);
            given(departmentRepository.save(any(Department.class))).willReturn(testDepartment);

            // When
            Department result = departmentService.createDepartment(name, description, null);

            // Then
            assertThat(result).isNotNull();
            verify(departmentRepository).save(argThat(dept -> dept.getManagerId() == null));
        }
    }

    @Nested
    @DisplayName("Get Department Tests")
    class GetDepartmentTests {

        @Test
        @DisplayName("Should return all active departments")
        void shouldReturnAllActiveDepartments() {
            // Given
            List<Department> activeDepartments = List.of(testDepartment);
            given(departmentRepository.findByIsActiveTrue()).willReturn(activeDepartments);

            // When
            List<Department> result = departmentService.getAllActiveDepartments();

            // Then
            assertThat(result).hasSize(1);
            assertThat(result.get(0)).isEqualTo(testDepartment);
            verify(departmentRepository).findByIsActiveTrue();
        }

        @Test
        @DisplayName("Should return department by ID when exists")
        void shouldReturnDepartmentByIdWhenExists() {
            // Given
            given(departmentRepository.findById(testId)).willReturn(Optional.of(testDepartment));

            // When
            Optional<Department> result = departmentService.getDepartmentById(testId);

            // Then
            assertThat(result).isPresent();
            assertThat(result.get()).isEqualTo(testDepartment);
            verify(departmentRepository).findById(testId);
        }

        @Test
        @DisplayName("Should return empty when department not found by ID")
        void shouldReturnEmptyWhenDepartmentNotFound() {
            // Given
            UUID nonExistentId = UUID.randomUUID();
            given(departmentRepository.findById(nonExistentId)).willReturn(Optional.empty());

            // When
            Optional<Department> result = departmentService.getDepartmentById(nonExistentId);

            // Then
            assertThat(result).isEmpty();
            verify(departmentRepository).findById(nonExistentId);
        }

        @Test
        @DisplayName("Should return department by name (case insensitive)")
        void shouldReturnDepartmentByNameCaseInsensitive() {
            // Given
            String searchName = "ENGINEERING";
            given(departmentRepository.findByNameIgnoreCase(searchName)).willReturn(Optional.of(testDepartment));

            // When
            Optional<Department> result = departmentService.getDepartmentByName(searchName);

            // Then
            assertThat(result).isPresent();
            assertThat(result.get()).isEqualTo(testDepartment);
            verify(departmentRepository).findByNameIgnoreCase(searchName);
        }
    }

    @Nested
    @DisplayName("Update Department Tests")
    class UpdateDepartmentTests {

        @Test
        @DisplayName("Should update department successfully")
        void shouldUpdateDepartmentSuccessfully() {
            // Given
            String newName = "Software Engineering";
            String newDescription = "Updated description";
            UUID newManagerId = UUID.randomUUID();

            given(departmentRepository.findById(testId)).willReturn(Optional.of(testDepartment));
            given(departmentRepository.existsByNameIgnoreCase(newName)).willReturn(false);
            given(departmentRepository.save(any(Department.class))).willReturn(testDepartment);

            // When
            Department result = departmentService.updateDepartment(testId, newName, newDescription, newManagerId);

            // Then
            assertThat(result).isNotNull();
            verify(departmentRepository).findById(testId);
            verify(departmentRepository).save(any(Department.class));
        }

        @Test
        @DisplayName("Should throw exception when department not found for update")
        void shouldThrowExceptionWhenDepartmentNotFoundForUpdate() {
            // Given
            UUID nonExistentId = UUID.randomUUID();
            given(departmentRepository.findById(nonExistentId)).willReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> 
                departmentService.updateDepartment(nonExistentId, "Name", "Description", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Department not found with id:");

            verify(departmentRepository, never()).save(any(Department.class));
        }

        @Test
        @DisplayName("Should throw exception when updated name already exists")
        void shouldThrowExceptionWhenUpdatedNameExists() {
            // Given
            String existingName = "Marketing";
            
            given(departmentRepository.findById(testId)).willReturn(Optional.of(testDepartment));
            given(departmentRepository.existsByNameIgnoreCase(existingName)).willReturn(true);

            // When & Then
            assertThatThrownBy(() -> 
                departmentService.updateDepartment(testId, existingName, "Description", null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Department with name 'Marketing' already exists");

            verify(departmentRepository, never()).save(any(Department.class));
        }
    }

    @Nested
    @DisplayName("Deactivate Department Tests")
    class DeactivateDepartmentTests {

        @Test
        @DisplayName("Should deactivate department when no active employees")
        void shouldDeactivateDepartmentWhenNoActiveEmployees() {
            // Given
            given(departmentRepository.findById(testId)).willReturn(Optional.of(testDepartment));
            given(departmentRepository.countActiveEmployeesByDepartment(testId)).willReturn(0L);

            // When
            departmentService.deactivateDepartment(testId);

            // Then
            verify(departmentRepository).findById(testId);
            verify(departmentRepository).countActiveEmployeesByDepartment(testId);
            verify(departmentRepository).save(argThat(dept -> !dept.getIsActive()));
        }

        @Test
        @DisplayName("Should throw exception when department has active employees")
        void shouldThrowExceptionWhenDepartmentHasActiveEmployees() {
            // Given
            given(departmentRepository.findById(testId)).willReturn(Optional.of(testDepartment));
            given(departmentRepository.countActiveEmployeesByDepartment(testId)).willReturn(5L);

            // When & Then
            assertThatThrownBy(() -> departmentService.deactivateDepartment(testId))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cannot deactivate department with active employees")
                .hasMessageContaining("5 employees");

            verify(departmentRepository, never()).save(any(Department.class));
        }

        @Test
        @DisplayName("Should throw exception when department not found for deactivation")
        void shouldThrowExceptionWhenDepartmentNotFoundForDeactivation() {
            // Given
            UUID nonExistentId = UUID.randomUUID();
            given(departmentRepository.findById(nonExistentId)).willReturn(Optional.empty());

            // When & Then
            assertThatThrownBy(() -> departmentService.deactivateDepartment(nonExistentId))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Department not found with id:");

            verify(departmentRepository, never()).save(any(Department.class));
        }
    }

    @Nested
    @DisplayName("Business Logic Tests")
    class BusinessLogicTests {

        @Test
        @DisplayName("Should return true when department is active and exists")
        void shouldReturnTrueWhenDepartmentIsActiveAndExists() {
            // Given
            testDepartment.setIsActive(true);
            given(departmentRepository.findById(testId)).willReturn(Optional.of(testDepartment));

            // When
            boolean result = departmentService.isDepartmentActiveAndExists(testId);

            // Then
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return false when department is inactive")
        void shouldReturnFalseWhenDepartmentIsInactive() {
            // Given
            testDepartment.setIsActive(false);
            given(departmentRepository.findById(testId)).willReturn(Optional.of(testDepartment));

            // When
            boolean result = departmentService.isDepartmentActiveAndExists(testId);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should return false when department does not exist")
        void shouldReturnFalseWhenDepartmentDoesNotExist() {
            // Given
            given(departmentRepository.findById(testId)).willReturn(Optional.empty());

            // When
            boolean result = departmentService.isDepartmentActiveAndExists(testId);

            // Then
            assertThat(result).isFalse();
        }

        @Test
        @DisplayName("Should get active department count")
        void shouldGetActiveDepartmentCount() {
            // Given
            long expectedCount = 10L;
            given(departmentRepository.countByIsActiveTrue()).willReturn(expectedCount);

            // When
            long actualCount = departmentService.getActiveDepartmentCount();

            // Then
            assertThat(actualCount).isEqualTo(expectedCount);
            verify(departmentRepository).countByIsActiveTrue();
        }
    }
}
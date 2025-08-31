package com.systech.nexus.employee.repository;

import com.systech.nexus.TestConfiguration;
import com.systech.nexus.employee.entity.Department;
import com.systech.nexus.employee.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration tests for DepartmentRepository using TestContainers
 * Tests actual database interactions with PostgreSQL
 */
@DataJpaTest
@Testcontainers
@ActiveProfiles("test")
@Import(TestConfiguration.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@DisplayName("DepartmentRepository Integration Tests")
class DepartmentRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private DepartmentRepository departmentRepository;

    private Department engineeringDept;
    private Department hrDept;
    private Department inactiveDept;

    @BeforeEach
    void setUp() {
        // Clear any existing data
        entityManager.clear();
        
        // Create test departments
        engineeringDept = new Department("Engineering", "Software Engineering Department");
        engineeringDept.setIsActive(true);
        
        hrDept = new Department("Human Resources", "HR Department");  
        hrDept.setIsActive(true);
        
        inactiveDept = new Department("Old Department", "Inactive department");
        inactiveDept.setIsActive(false);

        // Persist test data
        entityManager.persistAndFlush(engineeringDept);
        entityManager.persistAndFlush(hrDept);
        entityManager.persistAndFlush(inactiveDept);
    }

    @Nested
    @DisplayName("Find Active Departments Tests")
    class FindActiveDepartmentsTests {

        @Test
        @DisplayName("Should find all active departments")
        void shouldFindAllActiveDepartments() {
            // When
            List<Department> activeDepartments = departmentRepository.findByIsActiveTrue();

            // Then
            assertThat(activeDepartments).hasSize(2);
            assertThat(activeDepartments)
                .extracting(Department::getName)
                .containsExactlyInAnyOrder("Engineering", "Human Resources");
            assertThat(activeDepartments)
                .allMatch(Department::getIsActive);
        }

        @Test
        @DisplayName("Should return empty list when no active departments exist")
        void shouldReturnEmptyListWhenNoActiveDepartments() {
            // Given - deactivate all departments
            engineeringDept.setIsActive(false);
            hrDept.setIsActive(false);
            entityManager.persistAndFlush(engineeringDept);
            entityManager.persistAndFlush(hrDept);

            // When
            List<Department> activeDepartments = departmentRepository.findByIsActiveTrue();

            // Then
            assertThat(activeDepartments).isEmpty();
        }
    }

    @Nested
    @DisplayName("Find By Name Tests")
    class FindByNameTests {

        @Test
        @DisplayName("Should find department by exact name")
        void shouldFindDepartmentByExactName() {
            // When
            Optional<Department> found = departmentRepository.findByNameIgnoreCase("Engineering");

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getName()).isEqualTo("Engineering");
            assertThat(found.get().getDescription()).isEqualTo("Software Engineering Department");
        }

        @Test
        @DisplayName("Should find department by name ignoring case")
        void shouldFindDepartmentByNameIgnoringCase() {
            // When
            Optional<Department> found = departmentRepository.findByNameIgnoreCase("ENGINEERING");

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getName()).isEqualTo("Engineering");
        }

        @Test
        @DisplayName("Should return empty when department name not found")
        void shouldReturnEmptyWhenDepartmentNameNotFound() {
            // When
            Optional<Department> found = departmentRepository.findByNameIgnoreCase("Marketing");

            // Then
            assertThat(found).isEmpty();
        }

        @Test
        @DisplayName("Should find inactive department by name")
        void shouldFindInactiveDepartmentByName() {
            // When
            Optional<Department> found = departmentRepository.findByNameIgnoreCase("Old Department");

            // Then
            assertThat(found).isPresent();
            assertThat(found.get().getIsActive()).isFalse();
        }
    }

    @Nested
    @DisplayName("Name Existence Tests")
    class NameExistenceTests {

        @Test
        @DisplayName("Should return true when department name exists")
        void shouldReturnTrueWhenDepartmentNameExists() {
            // When
            boolean exists = departmentRepository.existsByNameIgnoreCase("Engineering");

            // Then
            assertThat(exists).isTrue();
        }

        @Test
        @DisplayName("Should return true when department name exists with different case")
        void shouldReturnTrueWhenDepartmentNameExistsWithDifferentCase() {
            // When
            boolean exists = departmentRepository.existsByNameIgnoreCase("human resources");

            // Then
            assertThat(exists).isTrue();
        }

        @Test
        @DisplayName("Should return false when department name does not exist")
        void shouldReturnFalseWhenDepartmentNameDoesNotExist() {
            // When
            boolean exists = departmentRepository.existsByNameIgnoreCase("Marketing");

            // Then
            assertThat(exists).isFalse();
        }

        @Test
        @DisplayName("Should return true for inactive department name")
        void shouldReturnTrueForInactiveDepartmentName() {
            // When
            boolean exists = departmentRepository.existsByNameIgnoreCase("Old Department");

            // Then
            assertThat(exists).isTrue();
        }
    }

    @Nested
    @DisplayName("Manager Relationship Tests")
    class ManagerRelationshipTests {

        @Test
        @DisplayName("Should find departments without managers")
        void shouldFindDepartmentsWithoutManagers() {
            // When
            List<Department> depts = departmentRepository.findByManagerIdIsNullAndIsActiveTrue();

            // Then
            assertThat(depts).hasSize(2);
            assertThat(depts)
                .allMatch(dept -> dept.getManagerId() == null)
                .allMatch(Department::getIsActive);
        }

        @Test
        @DisplayName("Should find departments by manager")
        void shouldFindDepartmentsByManager() {
            // Given - create an employee and assign as manager
            Employee manager = createTestEmployee("john.doe@example.com", "EMP001");
            UUID managerId = manager.getId();
            
            engineeringDept.setManagerId(managerId);
            entityManager.persistAndFlush(engineeringDept);

            // When
            List<Department> depts = departmentRepository.findByManagerId(managerId);

            // Then
            assertThat(depts).hasSize(1);
            assertThat(depts.get(0).getName()).isEqualTo("Engineering");
            assertThat(depts.get(0).getManagerId()).isEqualTo(managerId);
        }

        @Test
        @DisplayName("Should return empty list when no departments for manager")
        void shouldReturnEmptyListWhenNoDepartmentsForManager() {
            // Given
            UUID nonExistentManagerId = UUID.randomUUID();

            // When
            List<Department> depts = departmentRepository.findByManagerId(nonExistentManagerId);

            // Then
            assertThat(depts).isEmpty();
        }
    }

    @Nested
    @DisplayName("Count Tests")
    class CountTests {

        @Test
        @DisplayName("Should count active departments correctly")
        void shouldCountActiveDepartmentsCorrectly() {
            // When
            long count = departmentRepository.countByIsActiveTrue();

            // Then
            assertThat(count).isEqualTo(2L);
        }

        @Test
        @DisplayName("Should return zero when no active departments")
        void shouldReturnZeroWhenNoActiveDepartments() {
            // Given - deactivate all departments
            engineeringDept.setIsActive(false);
            hrDept.setIsActive(false);
            entityManager.persistAndFlush(engineeringDept);
            entityManager.persistAndFlush(hrDept);

            // When
            long count = departmentRepository.countByIsActiveTrue();

            // Then
            assertThat(count).isEqualTo(0L);
        }
    }

    @Nested
    @DisplayName("Custom Query Tests")
    class CustomQueryTests {

        @Test
        @DisplayName("Should find active departments with employees using fetch join")
        void shouldFindActiveDepartmentsWithEmployees() {
            // Given - add employees to departments
            Employee emp1 = createTestEmployee("emp1@example.com", "EMP001");
            Employee emp2 = createTestEmployee("emp2@example.com", "EMP002");
            
            emp1.setDepartment(engineeringDept);
            emp2.setDepartment(engineeringDept);
            
            entityManager.persistAndFlush(emp1);
            entityManager.persistAndFlush(emp2);

            // When
            List<Department> depts = departmentRepository.findActiveDepartmentsWithEmployees();

            // Then
            assertThat(depts).hasSize(2);
            
            // Find engineering department and verify employees are loaded
            Department engDept = depts.stream()
                .filter(d -> d.getName().equals("Engineering"))
                .findFirst()
                .orElseThrow();
                
            assertThat(engDept.getEmployees()).hasSize(2);
        }
    }

    /**
     * Helper method to create test employees
     */
    private Employee createTestEmployee(String email, String employeeCode) {
        Employee employee = new Employee(employeeCode, "Test", "Employee", email, 
            LocalDate.now(), UUID.randomUUID());
        return entityManager.persistAndFlush(employee);
    }
}
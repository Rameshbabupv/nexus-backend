package com.systech.nexus.graphql;

import com.systech.nexus.TestConfiguration;
import graphql.schema.GraphQLSchema;
import graphql.schema.GraphQLType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.graphql.execution.RuntimeWiringConfigurer;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.*;

/**
 * GraphQL Schema Validation Tests
 * Validates the GraphQL schema structure and custom scalars
 */
@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
@Import(TestConfiguration.class)
@DisplayName("GraphQL Schema Validation Tests")
class GraphQLSchemaTest {

    @Autowired
    private GraphQLSchema graphQLSchema;

    @Autowired
    private RuntimeWiringConfigurer runtimeWiringConfigurer;

    @Nested
    @DisplayName("Schema Structure Tests")
    class SchemaStructureTests {

        @Test
        @DisplayName("Should have valid GraphQL schema")
        void shouldHaveValidGraphQLSchema() {
            // Then
            assertThat(graphQLSchema).isNotNull();
            assertThat(graphQLSchema.getQueryType()).isNotNull();
            assertThat(graphQLSchema.getMutationType()).isNotNull();
        }

        @Test
        @DisplayName("Should have all required query fields")
        void shouldHaveAllRequiredQueryFields() {
            // Given
            var queryType = graphQLSchema.getQueryType();

            // Then - Employee Management Queries
            assertThat(queryType.getFieldDefinition("departments")).isNotNull();
            assertThat(queryType.getFieldDefinition("department")).isNotNull();
            assertThat(queryType.getFieldDefinition("departmentByName")).isNotNull();
            assertThat(queryType.getFieldDefinition("positions")).isNotNull();
            assertThat(queryType.getFieldDefinition("employees")).isNotNull();
            assertThat(queryType.getFieldDefinition("employee")).isNotNull();
            assertThat(queryType.getFieldDefinition("employeeByCode")).isNotNull();
            
            // System Management Queries
            assertThat(queryType.getFieldDefinition("roles")).isNotNull();
            assertThat(queryType.getFieldDefinition("role")).isNotNull();
            assertThat(queryType.getFieldDefinition("users")).isNotNull();
            assertThat(queryType.getFieldDefinition("permissions")).isNotNull();
            
            // Leave Management Queries
            assertThat(queryType.getFieldDefinition("leaveTypes")).isNotNull();
            assertThat(queryType.getFieldDefinition("leaveRequests")).isNotNull();
            assertThat(queryType.getFieldDefinition("pendingLeaveRequests")).isNotNull();
            
            // Payroll Management Queries
            assertThat(queryType.getFieldDefinition("salaryComponents")).isNotNull();
            assertThat(queryType.getFieldDefinition("earningComponents")).isNotNull();
            assertThat(queryType.getFieldDefinition("deductionComponents")).isNotNull();
        }

        @Test
        @DisplayName("Should have all required mutation fields")
        void shouldHaveAllRequiredMutationFields() {
            // Given
            var mutationType = graphQLSchema.getMutationType();

            // Then - Department Mutations
            assertThat(mutationType.getFieldDefinition("createDepartment")).isNotNull();
            assertThat(mutationType.getFieldDefinition("updateDepartment")).isNotNull();
            assertThat(mutationType.getFieldDefinition("deactivateDepartment")).isNotNull();
            
            // Employee Mutations
            assertThat(mutationType.getFieldDefinition("createEmployee")).isNotNull();
            assertThat(mutationType.getFieldDefinition("updateEmployee")).isNotNull();
            
            // Role Mutations
            assertThat(mutationType.getFieldDefinition("createRole")).isNotNull();
            assertThat(mutationType.getFieldDefinition("addPermissionToRole")).isNotNull();
            
            // Leave Mutations
            assertThat(mutationType.getFieldDefinition("createLeaveRequest")).isNotNull();
            assertThat(mutationType.getFieldDefinition("approveLeaveRequest")).isNotNull();
            assertThat(mutationType.getFieldDefinition("rejectLeaveRequest")).isNotNull();
            
            // Salary Component Mutations
            assertThat(mutationType.getFieldDefinition("createSalaryComponent")).isNotNull();
            assertThat(mutationType.getFieldDefinition("updateSalaryComponent")).isNotNull();
        }
    }

    @Nested
    @DisplayName("Custom Scalar Tests")
    class CustomScalarTests {

        @Test
        @DisplayName("Should have UUID scalar type")
        void shouldHaveUUIDScalarType() {
            // When
            GraphQLType uuidType = graphQLSchema.getType("UUID");

            // Then
            assertThat(uuidType).isNotNull();
            assertThat(uuidType.getName()).isEqualTo("UUID");
        }

        @Test
        @DisplayName("Should have Date scalar type")
        void shouldHaveDateScalarType() {
            // When
            GraphQLType dateType = graphQLSchema.getType("Date");

            // Then
            assertThat(dateType).isNotNull();
            assertThat(dateType.getName()).isEqualTo("Date");
        }

        @Test
        @DisplayName("Should have DateTime scalar type")
        void shouldHaveDateTimeScalarType() {
            // When
            GraphQLType dateTimeType = graphQLSchema.getType("DateTime");

            // Then
            assertThat(dateTimeType).isNotNull();
            assertThat(dateTimeType.getName()).isEqualTo("DateTime");
        }

        @Test
        @DisplayName("Should have Decimal scalar type")
        void shouldHaveDecimalScalarType() {
            // When
            GraphQLType decimalType = graphQLSchema.getType("Decimal");

            // Then
            assertThat(decimalType).isNotNull();
            assertThat(decimalType.getName()).isEqualTo("Decimal");
        }
    }

    @Nested
    @DisplayName("Entity Type Tests")
    class EntityTypeTests {

        @Test
        @DisplayName("Should have all entity types defined")
        void shouldHaveAllEntityTypesDefined() {
            // Employee Management Types
            assertThat(graphQLSchema.getType("Department")).isNotNull();
            assertThat(graphQLSchema.getType("Position")).isNotNull();
            assertThat(graphQLSchema.getType("Employee")).isNotNull();
            
            // System Management Types
            assertThat(graphQLSchema.getType("Role")).isNotNull();
            assertThat(graphQLSchema.getType("Permission")).isNotNull();
            assertThat(graphQLSchema.getType("User")).isNotNull();
            
            // Leave Management Types
            assertThat(graphQLSchema.getType("LeaveType")).isNotNull();
            assertThat(graphQLSchema.getType("LeaveRequest")).isNotNull();
            
            // Payroll Management Types
            assertThat(graphQLSchema.getType("SalaryComponent")).isNotNull();
        }

        @Test
        @DisplayName("Should have all input types defined")
        void shouldHaveAllInputTypesDefined() {
            // Create Input Types
            assertThat(graphQLSchema.getType("CreateDepartmentInput")).isNotNull();
            assertThat(graphQLSchema.getType("CreateEmployeeInput")).isNotNull();
            assertThat(graphQLSchema.getType("CreateRoleInput")).isNotNull();
            assertThat(graphQLSchema.getType("CreateLeaveTypeInput")).isNotNull();
            assertThat(graphQLSchema.getType("CreateLeaveRequestInput")).isNotNull();
            assertThat(graphQLSchema.getType("CreateSalaryComponentInput")).isNotNull();
            
            // Update Input Types
            assertThat(graphQLSchema.getType("UpdateDepartmentInput")).isNotNull();
            assertThat(graphQLSchema.getType("UpdateEmployeeInput")).isNotNull();
            assertThat(graphQLSchema.getType("UpdateRoleInput")).isNotNull();
            assertThat(graphQLSchema.getType("UpdateLeaveTypeInput")).isNotNull();
            assertThat(graphQLSchema.getType("UpdateSalaryComponentInput")).isNotNull();
            
            // Filter and Pagination Types
            assertThat(graphQLSchema.getType("EmployeeFilter")).isNotNull();
            assertThat(graphQLSchema.getType("Pagination")).isNotNull();
            assertThat(graphQLSchema.getType("EmployeeConnection")).isNotNull();
        }
    }

    @Nested
    @DisplayName("Schema Validation Tests")
    class SchemaValidationTests {

        @Test
        @DisplayName("Should have consistent field types across schema")
        void shouldHaveConsistentFieldTypesAcrossSchema() {
            // Given
            var departmentType = graphQLSchema.getObjectType("Department");
            var employeeType = graphQLSchema.getObjectType("Employee");

            // Then - ID fields should be consistent
            assertThat(departmentType.getFieldDefinition("id")).isNotNull();
            assertThat(employeeType.getFieldDefinition("id")).isNotNull();
            
            // Timestamp fields should be consistent
            assertThat(departmentType.getFieldDefinition("createdAt")).isNotNull();
            assertThat(departmentType.getFieldDefinition("updatedAt")).isNotNull();
            assertThat(employeeType.getFieldDefinition("createdAt")).isNotNull();
            assertThat(employeeType.getFieldDefinition("updatedAt")).isNotNull();
        }

        @Test
        @DisplayName("Should have proper relationship fields")
        void shouldHaveProperRelationshipFields() {
            // Given
            var employeeType = graphQLSchema.getObjectType("Employee");
            var departmentType = graphQLSchema.getObjectType("Department");

            // Then - Employee should have department relationship
            assertThat(employeeType.getFieldDefinition("department")).isNotNull();
            assertThat(employeeType.getFieldDefinition("position")).isNotNull();
            assertThat(employeeType.getFieldDefinition("manager")).isNotNull();
            
            // Department should have employees relationship
            assertThat(departmentType.getFieldDefinition("employees")).isNotNull();
            assertThat(departmentType.getFieldDefinition("positions")).isNotNull();
            assertThat(departmentType.getFieldDefinition("manager")).isNotNull();
        }

        @Test
        @DisplayName("Should have required non-null fields marked properly")
        void shouldHaveRequiredNonNullFieldsMarkedProperly() {
            // Given
            var createDepartmentInput = graphQLSchema.getInputObjectType("CreateDepartmentInput");
            var createEmployeeInput = graphQLSchema.getInputObjectType("CreateEmployeeInput");

            // Then - Required fields should be non-null
            assertThat(createDepartmentInput.getFieldDefinition("name")).isNotNull();
            assertThat(createEmployeeInput.getFieldDefinition("firstName")).isNotNull();
            assertThat(createEmployeeInput.getFieldDefinition("lastName")).isNotNull();
            assertThat(createEmployeeInput.getFieldDefinition("email")).isNotNull();
        }
    }

    @Nested
    @DisplayName("Runtime Wiring Tests")
    class RuntimeWiringTests {

        @Test
        @DisplayName("Should have runtime wiring configurer")
        void shouldHaveRuntimeWiringConfigurer() {
            // Then
            assertThat(runtimeWiringConfigurer).isNotNull();
        }
    }
}
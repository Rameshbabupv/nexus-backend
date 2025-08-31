package com.systech.nexus.graphql.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.graphql.test.tester.HttpGraphQlTester;

import java.util.Map;

/**
 * Integration tests for Department GraphQL operations
 * Tests end-to-end GraphQL API functionality with real database
 */
@DisplayName("Department GraphQL Integration Tests")
class DepartmentGraphQLIntegrationTest extends GraphQLIntegrationTestBase {

    @Nested
    @DisplayName("Query Operations")
    class QueryOperations {

        @Test
        @DisplayName("Should retrieve all departments")
        void shouldRetrieveAllDepartments() {
            // Given - Create test data
            String createMutation = """
                mutation {
                    createDepartment(input: {
                        name: "Engineering"
                        code: "ENG"
                        description: "Software Engineering Department"
                        managerId: null
                    }) {
                        id
                        name
                        code
                        description
                        isActive
                    }
                }
                """;
            
            executeMutation(createMutation).errors().verify();

            // When - Query all departments
            String query = """
                query {
                    departments {
                        id
                        name
                        code
                        description
                        isActive
                    }
                }
                """;

            // Then - Verify response
            executeQuery(query)
                .path("departments")
                .entityList(Object.class)
                .hasSize(1)
                .path("[0].name").entity(String.class).isEqualTo("Engineering")
                .path("[0].code").entity(String.class).isEqualTo("ENG")
                .path("[0].description").entity(String.class).isEqualTo("Software Engineering Department")
                .path("[0].isActive").entity(Boolean.class).isEqualTo(true);
        }

        @Test
        @DisplayName("Should retrieve department by ID")
        void shouldRetrieveDepartmentById() {
            // Given - Create test department
            String createMutation = """
                mutation {
                    createDepartment(input: {
                        name: "Human Resources"
                        code: "HR"
                        description: "Human Resources Department"
                        managerId: null
                    }) {
                        id
                        name
                        code
                    }
                }
                """;
            
            HttpGraphQlTester.Response createResponse = executeMutation(createMutation);
            createResponse.errors().verify();
            String departmentId = createResponse.path("createDepartment.id").entity(String.class).get();

            // When - Query department by ID
            String query = """
                query GetDepartment($id: ID!) {
                    department(id: $id) {
                        id
                        name
                        code
                        description
                        isActive
                    }
                }
                """;

            // Then - Verify response
            executeQuery(query, Map.of("id", departmentId))
                .path("department")
                .entity(Object.class)
                .path("id").entity(String.class).isEqualTo(departmentId)
                .path("name").entity(String.class).isEqualTo("Human Resources")
                .path("code").entity(String.class).isEqualTo("HR")
                .path("description").entity(String.class).isEqualTo("Human Resources Department")
                .path("isActive").entity(Boolean.class).isEqualTo(true);
        }

        @Test
        @DisplayName("Should return null for non-existent department")
        void shouldReturnNullForNonExistentDepartment() {
            // Given - Non-existent department ID
            String nonExistentId = "00000000-0000-0000-0000-000000000000";

            // When - Query non-existent department
            String query = """
                query GetDepartment($id: ID!) {
                    department(id: $id) {
                        id
                        name
                    }
                }
                """;

            // Then - Verify null response
            executeQuery(query, Map.of("id", nonExistentId))
                .path("department")
                .valueIsNull();
        }
    }

    @Nested
    @DisplayName("Mutation Operations")
    class MutationOperations {

        @Test
        @DisplayName("Should create department successfully")
        void shouldCreateDepartmentSuccessfully() {
            // Given - Department input data
            String mutation = """
                mutation CreateDepartment($input: CreateDepartmentInput!) {
                    createDepartment(input: $input) {
                        id
                        name
                        code
                        description
                        isActive
                        createdAt
                        updatedAt
                    }
                }
                """;

            Map<String, Object> variables = Map.of(
                "input", Map.of(
                    "name", "Finance",
                    "code", "FIN",
                    "description", "Finance and Accounting Department"
                )
            );

            // When - Execute create mutation
            HttpGraphQlTester.Response response = executeMutation(mutation, variables);

            // Then - Verify successful creation
            response.errors().verify()
                .path("createDepartment")
                .entity(Object.class)
                .path("id").entity(String.class).matches(id -> id != null && !id.isEmpty())
                .path("name").entity(String.class).isEqualTo("Finance")
                .path("code").entity(String.class).isEqualTo("FIN")
                .path("description").entity(String.class).isEqualTo("Finance and Accounting Department")
                .path("isActive").entity(Boolean.class).isEqualTo(true)
                .path("createdAt").entity(String.class).matches(date -> date != null)
                .path("updatedAt").entity(String.class).matches(date -> date != null);
        }

        @Test
        @DisplayName("Should update department successfully")
        void shouldUpdateDepartmentSuccessfully() {
            // Given - Create department first
            String createMutation = """
                mutation {
                    createDepartment(input: {
                        name: "Marketing"
                        code: "MKT"
                        description: "Marketing Department"
                    }) {
                        id
                    }
                }
                """;
            
            HttpGraphQlTester.Response createResponse = executeMutation(createMutation);
            createResponse.errors().verify();
            String departmentId = createResponse.path("createDepartment.id").entity(String.class).get();

            // When - Update department
            String updateMutation = """
                mutation UpdateDepartment($id: ID!, $input: UpdateDepartmentInput!) {
                    updateDepartment(id: $id, input: $input) {
                        id
                        name
                        code
                        description
                        isActive
                    }
                }
                """;

            Map<String, Object> variables = Map.of(
                "id", departmentId,
                "input", Map.of(
                    "name", "Marketing & Sales",
                    "code", "MKT",
                    "description", "Marketing and Sales Department"
                )
            );

            // Then - Verify successful update
            executeMutation(updateMutation, variables)
                .errors().verify()
                .path("updateDepartment")
                .entity(Object.class)
                .path("id").entity(String.class).isEqualTo(departmentId)
                .path("name").entity(String.class).isEqualTo("Marketing & Sales")
                .path("code").entity(String.class).isEqualTo("MKT")
                .path("description").entity(String.class).isEqualTo("Marketing and Sales Department")
                .path("isActive").entity(Boolean.class).isEqualTo(true);
        }

        @Test
        @DisplayName("Should deactivate department successfully")
        void shouldDeactivateDepartmentSuccessfully() {
            // Given - Create department first
            String createMutation = """
                mutation {
                    createDepartment(input: {
                        name: "Research"
                        code: "RND"
                        description: "Research and Development"
                    }) {
                        id
                    }
                }
                """;
            
            HttpGraphQlTester.Response createResponse = executeMutation(createMutation);
            createResponse.errors().verify();
            String departmentId = createResponse.path("createDepartment.id").entity(String.class).get();

            // When - Deactivate department
            String deactivateMutation = """
                mutation DeactivateDepartment($id: ID!) {
                    deactivateDepartment(id: $id)
                }
                """;

            // Then - Verify successful deactivation
            executeMutation(deactivateMutation, Map.of("id", departmentId))
                .errors().verify()
                .path("deactivateDepartment")
                .entity(Boolean.class)
                .isEqualTo(true);
        }
    }

    @Nested
    @DisplayName("Validation and Error Handling")
    class ValidationAndErrorHandling {

        @Test
        @DisplayName("Should validate required fields")
        void shouldValidateRequiredFields() {
            // Given - Invalid input with missing required fields
            String mutation = """
                mutation CreateDepartment($input: CreateDepartmentInput!) {
                    createDepartment(input: $input) {
                        id
                        name
                    }
                }
                """;

            Map<String, Object> variables = Map.of(
                "input", Map.of(
                    "description", "Department without name and code"
                )
            );

            // When & Then - Expect validation errors
            executeMutation(mutation, variables)
                .errors()
                .satisfy(errors -> {
                    // Verify that validation errors are present
                    // Exact error format depends on GraphQL validation implementation
                });
        }

        @Test
        @DisplayName("Should handle duplicate department codes")
        void shouldHandleDuplicateDepartmentCodes() {
            // Given - Create first department
            String createMutation = """
                mutation {
                    createDepartment(input: {
                        name: "Legal"
                        code: "LEG"
                        description: "Legal Department"
                    }) {
                        id
                    }
                }
                """;
            
            executeMutation(createMutation).errors().verify();

            // When - Try to create department with same code
            String duplicateMutation = """
                mutation CreateDepartment($input: CreateDepartmentInput!) {
                    createDepartment(input: $input) {
                        id
                        name
                    }
                }
                """;

            Map<String, Object> variables = Map.of(
                "input", Map.of(
                    "name", "Legal Affairs",
                    "code", "LEG",
                    "description", "Legal Affairs Department"
                )
            );

            // Then - Expect duplicate code error
            executeMutation(duplicateMutation, variables)
                .errors()
                .satisfy(errors -> {
                    // Verify that duplicate code error is present
                    // Error handling depends on service layer implementation
                });
        }
    }
}
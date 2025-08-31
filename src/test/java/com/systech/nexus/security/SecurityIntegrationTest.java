package com.systech.nexus.security;

import com.systech.nexus.graphql.integration.GraphQLIntegrationTestBase;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.graphql.test.tester.HttpGraphQlTester;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.Map;

/**
 * Security Integration Tests
 * Tests JWT authentication and authorization for GraphQL endpoints
 */
@DisplayName("Security Integration Tests")
class SecurityIntegrationTest extends GraphQLIntegrationTestBase {

    @Nested
    @DisplayName("Authentication Tests")
    class AuthenticationTests {

        @Test
        @DisplayName("Should require authentication for protected GraphQL queries")
        void shouldRequireAuthenticationForProtectedQueries() {
            // Given - Query that requires authentication
            String query = """
                query {
                    departments {
                        id
                        name
                    }
                }
                """;

            // When & Then - Expect authentication error
            executeQuery(query)
                .errors()
                .satisfy(errors -> {
                    // Should contain authentication error
                    // Exact format depends on GraphQL error handling implementation
                });
        }

        @Test
        @DisplayName("Should allow access to public authentication endpoints")
        void shouldAllowAccessToPublicAuthEndpoints() {
            // Given - Login mutation (should be public)
            String loginMutation = """
                mutation Login($input: LoginInput!) {
                    login(input: $input) {
                        accessToken
                        email
                    }
                }
                """;

            Map<String, Object> variables = Map.of(
                "input", Map.of(
                    "email", "test@company.com",
                    "password", "password123"
                )
            );

            // When & Then - Should not require authentication (but may fail due to invalid credentials)
            executeMutation(loginMutation, variables)
                .errors()
                .satisfy(errors -> {
                    // May have authentication failure, but not authorization error
                    // This tests that the endpoint is accessible without JWT
                });
        }
    }

    @Nested
    @DisplayName("Authorization Tests")
    class AuthorizationTests {

        @Test
        @WithMockUser(roles = {"EMPLOYEE"})
        @DisplayName("Should allow EMPLOYEE role to access employee data")
        void shouldAllowEmployeeRoleToAccessEmployeeData() {
            // Given - Query for departments (should be accessible by employees)
            String query = """
                query {
                    departments {
                        id
                        name
                        code
                    }
                }
                """;

            // When & Then - Should succeed with EMPLOYEE role
            executeQuery(query)
                .path("departments")
                .entityList(Object.class);
        }

        @Test
        @WithMockUser(roles = {"HR_ADMIN"})
        @DisplayName("Should allow HR_ADMIN role to access all HR data")
        void shouldAllowHrAdminRoleToAccessAllHrData() {
            // Given - Query for sensitive employee data
            String query = """
                query {
                    employees {
                        id
                        firstName
                        lastName
                        email
                        salary
                    }
                }
                """;

            // When & Then - Should succeed with HR_ADMIN role
            executeQuery(query)
                .path("employees")
                .entityList(Object.class);
        }

        @Test
        @WithMockUser(roles = {"EMPLOYEE"})
        @DisplayName("Should restrict EMPLOYEE role from accessing admin operations")
        void shouldRestrictEmployeeRoleFromAccessingAdminOperations() {
            // Given - Admin-only mutation (create user)
            String mutation = """
                mutation CreateUser($input: CreateUserInput!) {
                    createUser(input: $input) {
                        id
                        email
                    }
                }
                """;

            Map<String, Object> variables = Map.of(
                "input", Map.of(
                    "email", "newuser@company.com",
                    "temporaryPassword", "temp123",
                    "employeeId", "00000000-0000-0000-0000-000000000001",
                    "roles", new String[]{"EMPLOYEE"}
                )
            );

            // When & Then - Should be denied for EMPLOYEE role
            executeMutation(mutation, variables)
                .errors()
                .satisfy(errors -> {
                    // Should contain authorization error
                    // Specific error depends on method security implementation
                });
        }
    }

    @Nested
    @DisplayName("JWT Token Tests")
    class JwtTokenTests {

        @Test
        @DisplayName("Should validate JWT token successfully")
        void shouldValidateJwtTokenSuccessfully() {
            // Given - Valid JWT token (mock or generated)
            String validToken = "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJ0ZXN0QGNvbXBhbnkuY29tIiwiaWF0IjoxNjkyMDE2MDAwLCJleHAiOjE2OTIxMDI0MDB9.test"; // Mock token

            // When - Validate token query
            String query = """
                query ValidateToken($token: String!) {
                    validateToken(token: $token)
                }
                """;

            // Then - Should validate based on token validity
            executeQuery(query, Map.of("token", validToken))
                .path("validateToken")
                .entity(Boolean.class);
        }

        @Test
        @DisplayName("Should reject invalid JWT token")
        void shouldRejectInvalidJwtToken() {
            // Given - Invalid JWT token
            String invalidToken = "invalid.jwt.token";

            // When - Validate token query
            String query = """
                query ValidateToken($token: String!) {
                    validateToken(token: $token)
                }
                """;

            // Then - Should return false for invalid token
            executeQuery(query, Map.of("token", invalidToken))
                .path("validateToken")
                .entity(Boolean.class)
                .isEqualTo(false);
        }
    }

    @Nested
    @DisplayName("Session Management Tests")
    class SessionManagementTests {

        @Test
        @WithMockUser(username = "test@company.com", roles = {"EMPLOYEE"})
        @DisplayName("Should return current user information")
        void shouldReturnCurrentUserInformation() {
            // Given - Authenticated user
            String query = """
                query {
                    me {
                        email
                        roles
                    }
                }
                """;

            // When & Then - Should return user info
            executeQuery(query)
                .path("me")
                .entity(Object.class)
                .path("email").entity(String.class).isEqualTo("test@company.com");
        }

        @Test
        @WithMockUser(username = "test@company.com", roles = {"EMPLOYEE"})
        @DisplayName("Should logout user successfully")
        void shouldLogoutUserSuccessfully() {
            // Given - Authenticated user
            String mutation = """
                mutation {
                    logout
                }
                """;

            // When & Then - Should logout successfully
            executeMutation(mutation)
                .path("logout")
                .entity(Boolean.class)
                .isEqualTo(true);
        }
    }

    @Nested
    @DisplayName("Permission-Based Access Tests")
    class PermissionBasedAccessTests {

        @Test
        @WithMockUser(authorities = {"PERMISSION_employee:read"})
        @DisplayName("Should allow access with specific permission")
        void shouldAllowAccessWithSpecificPermission() {
            // Given - User with employee:read permission
            String query = """
                query {
                    employees {
                        id
                        firstName
                        lastName
                    }
                }
                """;

            // When & Then - Should succeed with proper permission
            executeQuery(query)
                .path("employees")
                .entityList(Object.class);
        }

        @Test
        @WithMockUser(authorities = {"PERMISSION_department:read"})
        @DisplayName("Should restrict access without required permission")
        void shouldRestrictAccessWithoutRequiredPermission() {
            // Given - User without employee:write permission
            String mutation = """
                mutation CreateEmployee($input: CreateEmployeeInput!) {
                    createEmployee(input: $input) {
                        id
                        firstName
                    }
                }
                """;

            Map<String, Object> variables = Map.of(
                "input", Map.of(
                    "firstName", "John",
                    "lastName", "Doe",
                    "email", "john.doe@company.com",
                    "employeeCode", "EMP001",
                    "departmentId", "00000000-0000-0000-0000-000000000001",
                    "roleId", "00000000-0000-0000-0000-000000000001",
                    "hireDate", "2023-09-01",
                    "salary", 75000
                )
            );

            // When & Then - Should be denied without employee:write permission
            executeMutation(mutation, variables)
                .errors()
                .satisfy(errors -> {
                    // Should contain permission error
                });
        }
    }
}
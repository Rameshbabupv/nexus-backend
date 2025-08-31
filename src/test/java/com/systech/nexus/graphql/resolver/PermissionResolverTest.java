package com.systech.nexus.graphql.resolver;

import com.systech.nexus.graphql.input.CreatePermissionInput;
import com.systech.nexus.graphql.input.UpdatePermissionInput;
import com.systech.nexus.system.entity.Permission;
import com.systech.nexus.system.service.PermissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

/**
 * TDD Tests for PermissionResolver - RED Phase
 * These tests will initially fail because PermissionResolver doesn't exist yet
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PermissionResolver TDD Tests - RED Phase")
class PermissionResolverTest {

    @Mock
    private PermissionService permissionService;

    private PermissionResolver permissionResolver;

    private Permission testPermission;
    private UUID testId;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        
        testPermission = new Permission("READ_EMPLOYEE", "employee:read", "Read employee information");
        testPermission.setId(testId);
        testPermission.setIsActive(true);
        testPermission.setCategory("EMPLOYEE_MANAGEMENT");
        
        // This will fail initially because PermissionResolver doesn't exist yet
        permissionResolver = new PermissionResolver(permissionService);
    }

    @Nested
    @DisplayName("Query Resolver Tests")
    class QueryResolverTests {

        @Test
        @DisplayName("Should get all permissions")
        void shouldGetAllPermissions() {
            // Given
            List<Permission> expectedPermissions = List.of(testPermission);
            given(permissionService.getAllActivePermissions()).willReturn(expectedPermissions);

            // When - This will fail initially because getPermissions() method doesn't exist
            List<Permission> result = permissionResolver.getPermissions();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0)).isEqualTo(testPermission);
            verify(permissionService).getAllActivePermissions();
        }

        @Test
        @DisplayName("Should get permission by ID")
        void shouldGetPermissionById() {
            // Given
            given(permissionService.getPermissionById(testId)).willReturn(Optional.of(testPermission));

            // When - This will fail initially because getPermission() method doesn't exist
            Permission result = permissionResolver.getPermission(testId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testPermission);
            verify(permissionService).getPermissionById(testId);
        }

        @Test
        @DisplayName("Should return null when permission not found by ID")
        void shouldReturnNullWhenPermissionNotFoundById() {
            // Given
            given(permissionService.getPermissionById(testId)).willReturn(Optional.empty());

            // When
            Permission result = permissionResolver.getPermission(testId);

            // Then
            assertThat(result).isNull();
            verify(permissionService).getPermissionById(testId);
        }

        @Test
        @DisplayName("Should get permission by code")
        void shouldGetPermissionByCode() {
            // Given
            String code = "employee:read";
            given(permissionService.getPermissionByCode(code)).willReturn(Optional.of(testPermission));

            // When - This will fail initially because getPermissionByCode() method doesn't exist
            Permission result = permissionResolver.getPermissionByCode(code);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testPermission);
            verify(permissionService).getPermissionByCode(code);
        }

        @Test
        @DisplayName("Should get permissions by category")
        void shouldGetPermissionsByCategory() {
            // Given
            String category = "EMPLOYEE_MANAGEMENT";
            List<Permission> categoryPermissions = List.of(testPermission);
            given(permissionService.getPermissionsByCategory(category)).willReturn(categoryPermissions);

            // When - This will fail initially because getPermissionsByCategory() method doesn't exist
            List<Permission> result = permissionResolver.getPermissionsByCategory(category);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0).getCategory()).isEqualTo(category);
            verify(permissionService).getPermissionsByCategory(category);
        }

        @Test
        @DisplayName("Should get permissions by role")
        void shouldGetPermissionsByRole() {
            // Given
            String roleName = "HR_ADMIN";
            List<Permission> rolePermissions = List.of(testPermission);
            given(permissionService.getPermissionsByRole(roleName)).willReturn(rolePermissions);

            // When - This will fail initially because getPermissionsByRole() method doesn't exist
            List<Permission> result = permissionResolver.getPermissionsByRole(roleName);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            verify(permissionService).getPermissionsByRole(roleName);
        }

        @Test
        @DisplayName("Should get user permissions")
        void shouldGetUserPermissions() {
            // Given
            UUID userId = UUID.randomUUID();
            Set<Permission> userPermissions = Set.of(testPermission);
            given(permissionService.getUserPermissions(userId)).willReturn(userPermissions);

            // When - This will fail initially because getUserPermissions() method doesn't exist
            Set<Permission> result = permissionResolver.getUserPermissions(userId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            verify(permissionService).getUserPermissions(userId);
        }
    }

    @Nested
    @DisplayName("Mutation Resolver Tests")
    class MutationResolverTests {

        @Test
        @DisplayName("Should create permission")
        void shouldCreatePermission() {
            // Given
            CreatePermissionInput input = new CreatePermissionInput("WRITE_EMPLOYEE", "employee:write", 
                "Write employee information", "EMPLOYEE_MANAGEMENT");
            given(permissionService.createPermission(
                input.getName(), input.getCode(), input.getDescription(), input.getCategory()
            )).willReturn(testPermission);

            // When - This will fail initially because createPermission() method doesn't exist
            Permission result = permissionResolver.createPermission(input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testPermission);
            verify(permissionService).createPermission(
                input.getName(), input.getCode(), input.getDescription(), input.getCategory()
            );
        }

        @Test
        @DisplayName("Should update permission")
        void shouldUpdatePermission() {
            // Given
            UpdatePermissionInput input = new UpdatePermissionInput("READ_EMPLOYEE_UPDATED", "employee:read", 
                "Read employee information - updated", "EMPLOYEE_MANAGEMENT");
            given(permissionService.updatePermission(
                testId, input.getName(), input.getCode(), input.getDescription(), input.getCategory()
            )).willReturn(testPermission);

            // When - This will fail initially because updatePermission() method doesn't exist
            Permission result = permissionResolver.updatePermission(testId, input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testPermission);
            verify(permissionService).updatePermission(
                testId, input.getName(), input.getCode(), input.getDescription(), input.getCategory()
            );
        }

        @Test
        @DisplayName("Should assign permission to role")
        void shouldAssignPermissionToRole() {
            // Given
            String roleName = "HR_ADMIN";
            given(permissionService.assignPermissionToRole(testId, roleName)).willReturn(true);

            // When - This will fail initially because assignPermissionToRole() method doesn't exist
            Boolean result = permissionResolver.assignPermissionToRole(testId, roleName);

            // Then
            assertThat(result).isTrue();
            verify(permissionService).assignPermissionToRole(testId, roleName);
        }

        @Test
        @DisplayName("Should revoke permission from role")
        void shouldRevokePermissionFromRole() {
            // Given
            String roleName = "EMPLOYEE";
            given(permissionService.revokePermissionFromRole(testId, roleName)).willReturn(true);

            // When - This will fail initially because revokePermissionFromRole() method doesn't exist
            Boolean result = permissionResolver.revokePermissionFromRole(testId, roleName);

            // Then
            assertThat(result).isTrue();
            verify(permissionService).revokePermissionFromRole(testId, roleName);
        }

        @Test
        @DisplayName("Should deactivate permission")
        void shouldDeactivatePermission() {
            // Given
            doNothing().when(permissionService).deactivatePermission(testId);

            // When - This will fail initially because deactivatePermission() method doesn't exist
            Boolean result = permissionResolver.deactivatePermission(testId);

            // Then
            assertThat(result).isTrue();
            verify(permissionService).deactivatePermission(testId);
        }

        @Test
        @DisplayName("Should activate permission")
        void shouldActivatePermission() {
            // Given
            doNothing().when(permissionService).activatePermission(testId);

            // When - This will fail initially because activatePermission() method doesn't exist
            Boolean result = permissionResolver.activatePermission(testId);

            // Then
            assertThat(result).isTrue();
            verify(permissionService).activatePermission(testId);
        }
    }

    @Nested
    @DisplayName("Security and Business Logic Tests")
    class SecurityAndBusinessLogicTests {

        @Test
        @DisplayName("Should check if user has specific permission")
        void shouldCheckIfUserHasSpecificPermission() {
            // Given
            UUID userId = UUID.randomUUID();
            String permissionCode = "employee:read";
            given(permissionService.hasPermission(userId, permissionCode)).willReturn(true);

            // When - This will fail initially because hasPermission() method doesn't exist
            Boolean result = permissionResolver.hasPermission(userId, permissionCode);

            // Then
            assertThat(result).isTrue();
            verify(permissionService).hasPermission(userId, permissionCode);
        }

        @Test
        @DisplayName("Should handle service exceptions gracefully")
        void shouldHandleServiceExceptionsGracefully() {
            // Given
            given(permissionService.getPermissionById(testId))
                .willThrow(new RuntimeException("Database error"));

            // When & Then - Should propagate the exception
            assertThatThrownBy(() -> permissionResolver.getPermission(testId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Database error");
        }

        @Test
        @DisplayName("Should validate unique permission code constraint")
        void shouldValidateUniquePermissionCodeConstraint() {
            // Given
            CreatePermissionInput input = new CreatePermissionInput("READ_EMPLOYEE", "employee:read",
                "Read employee information", "EMPLOYEE_MANAGEMENT");
            given(permissionService.createPermission(
                input.getName(), input.getCode(), input.getDescription(), input.getCategory()
            )).willThrow(new IllegalArgumentException("Permission code employee:read already exists"));

            // When & Then
            assertThatThrownBy(() -> permissionResolver.createPermission(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Permission code employee:read already exists");
        }

        @Test
        @DisplayName("Should validate role permissions hierarchy")
        void shouldValidateRolePermissionsHierarchy() {
            // Given
            String restrictedRole = "EMPLOYEE";
            given(permissionService.assignPermissionToRole(testId, restrictedRole))
                .willThrow(new IllegalStateException("Cannot assign admin permission to employee role"));

            // When & Then
            assertThatThrownBy(() -> permissionResolver.assignPermissionToRole(testId, restrictedRole))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Cannot assign admin permission to employee role");
        }
    }
}
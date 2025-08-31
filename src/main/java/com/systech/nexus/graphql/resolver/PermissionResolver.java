package com.systech.nexus.graphql.resolver;

import com.systech.nexus.graphql.input.CreatePermissionInput;
import com.systech.nexus.graphql.input.UpdatePermissionInput;
import com.systech.nexus.system.entity.Permission;
import com.systech.nexus.system.service.PermissionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * GraphQL Resolver for Permission operations
 * Implementation following TDD approach - minimal code to pass tests
 */
@Controller
public class PermissionResolver {

    private final PermissionService permissionService;

    @Autowired
    public PermissionResolver(PermissionService permissionService) {
        this.permissionService = permissionService;
    }

    /**
     * Get all permissions query
     */
    @QueryMapping
    public List<Permission> permissions() {
        return permissionService.getAllActivePermissions();
    }

    /**
     * Get permission by ID query
     */
    @QueryMapping
    public Permission permission(@Argument UUID id) {
        return permissionService.getPermissionById(id).orElse(null);
    }

    /**
     * Get permission by code query
     */
    @QueryMapping
    public Permission permissionByCode(@Argument String code) {
        return permissionService.getPermissionByCode(code).orElse(null);
    }

    /**
     * Get permissions by category query
     */
    @QueryMapping
    public List<Permission> permissionsByCategory(@Argument String category) {
        return permissionService.getPermissionsByCategory(category);
    }

    /**
     * Get permissions by role query
     */
    @QueryMapping
    public List<Permission> permissionsByRole(@Argument String role) {
        return permissionService.getPermissionsByRole(role);
    }

    /**
     * Get user permissions query
     */
    @QueryMapping
    public Set<Permission> userPermissions(@Argument UUID userId) {
        return permissionService.getUserPermissions(userId);
    }

    /**
     * Check if user has specific permission query
     */
    @QueryMapping
    public Boolean hasPermission(@Argument UUID userId, @Argument String permissionCode) {
        return permissionService.hasPermission(userId, permissionCode);
    }

    /**
     * Create permission mutation
     */
    @MutationMapping
    public Permission createPermission(@Argument CreatePermissionInput input) {
        return permissionService.createPermission(
            input.getName(),
            input.getCode(),
            input.getDescription(),
            input.getCategory()
        );
    }

    /**
     * Update permission mutation
     */
    @MutationMapping
    public Permission updatePermission(@Argument UUID id, @Argument UpdatePermissionInput input) {
        return permissionService.updatePermission(
            id,
            input.getName(),
            input.getCode(),
            input.getDescription(),
            input.getCategory()
        );
    }

    /**
     * Assign permission to role mutation
     */
    @MutationMapping
    public Boolean assignPermissionToRole(@Argument UUID permissionId, @Argument String roleName) {
        return permissionService.assignPermissionToRole(permissionId, roleName);
    }

    /**
     * Revoke permission from role mutation
     */
    @MutationMapping
    public Boolean revokePermissionFromRole(@Argument UUID permissionId, @Argument String roleName) {
        return permissionService.revokePermissionFromRole(permissionId, roleName);
    }

    /**
     * Deactivate permission mutation
     */
    @MutationMapping
    public Boolean deactivatePermission(@Argument UUID id) {
        permissionService.deactivatePermission(id);
        return true;
    }

    /**
     * Activate permission mutation
     */
    @MutationMapping
    public Boolean activatePermission(@Argument UUID id) {
        permissionService.activatePermission(id);
        return true;
    }

    // Helper methods for tests
    public List<Permission> getPermissions() {
        return permissions();
    }

    public Permission getPermission(UUID id) {
        return permission(id);
    }

    public Permission getPermissionByCode(String code) {
        return permissionByCode(code);
    }

    public List<Permission> getPermissionsByCategory(String category) {
        return permissionsByCategory(category);
    }

    public List<Permission> getPermissionsByRole(String role) {
        return permissionsByRole(role);
    }

    public Set<Permission> getUserPermissions(UUID userId) {
        return userPermissions(userId);
    }
}
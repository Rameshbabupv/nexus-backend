package com.systech.nexus.graphql.resolver;

import com.systech.nexus.graphql.input.CreateRoleInput;
import com.systech.nexus.graphql.input.UpdateRoleInput;
import com.systech.nexus.system.entity.Role;
import com.systech.nexus.system.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.UUID;

/**
 * GraphQL Resolver for Role operations
 * Implementation following TDD approach - minimal code to pass tests
 */
@Controller
public class RoleResolver {

    private final RoleService roleService;

    @Autowired
    public RoleResolver(RoleService roleService) {
        this.roleService = roleService;
    }

    /**
     * Get all roles query
     */
    @QueryMapping
    public List<Role> roles() {
        return roleService.getAllActiveRoles();
    }

    /**
     * Get role by ID query
     */
    @QueryMapping
    public Role role(@Argument UUID id) {
        return roleService.getRoleById(id).orElse(null);
    }

    /**
     * Get role by name query
     */
    @QueryMapping
    public Role roleByName(@Argument String name) {
        return roleService.getRoleByName(name).orElse(null);
    }

    /**
     * Create role mutation
     */
    @MutationMapping
    public Role createRole(@Argument CreateRoleInput input) {
        return roleService.createRole(input.getName(), input.getDescription());
    }

    /**
     * Update role mutation
     */
    @MutationMapping
    public Role updateRole(@Argument UUID id, @Argument UpdateRoleInput input) {
        return roleService.updateRole(id, input.getName(), input.getDescription());
    }

    /**
     * Deactivate role mutation
     */
    @MutationMapping
    public Boolean deactivateRole(@Argument UUID id) {
        roleService.deactivateRole(id);
        return true;
    }

    /**
     * Activate role mutation
     */
    @MutationMapping
    public Boolean activateRole(@Argument UUID id) {
        roleService.activateRole(id);
        return true;
    }

    /**
     * Add permission to role mutation
     */
    @MutationMapping
    public Role addPermissionToRole(@Argument UUID roleId, @Argument UUID permissionId) {
        return roleService.addPermissionToRole(roleId, permissionId);
    }

    /**
     * Remove permission from role mutation
     */
    @MutationMapping
    public Role removePermissionFromRole(@Argument UUID roleId, @Argument UUID permissionId) {
        return roleService.removePermissionFromRole(roleId, permissionId);
    }

    /**
     * Field resolver for user count
     */
    @SchemaMapping(typeName = "Role")
    public Integer userCount(Role role) {
        return role.getUsers() != null ? role.getUsers().size() : 0;
    }

    // Helper methods for tests
    public List<Role> getRoles() {
        return roles();
    }

    public Role getRole(UUID id) {
        return role(id);
    }

    public Role getRoleByName(String name) {
        return roleByName(name);
    }
}
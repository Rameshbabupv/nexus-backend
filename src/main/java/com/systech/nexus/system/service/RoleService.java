package com.systech.nexus.system.service;

import com.systech.nexus.system.entity.Permission;
import com.systech.nexus.system.entity.Role;
import com.systech.nexus.system.repository.PermissionRepository;
import com.systech.nexus.system.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service class for Role entity
 * Contains business logic for role management and RBAC
 */
@Service
@Transactional
public class RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Autowired
    public RoleService(RoleRepository roleRepository, PermissionRepository permissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
    }

    /**
     * Get all active roles
     */
    @Transactional(readOnly = true)
    public List<Role> getAllActiveRoles() {
        return roleRepository.findByIsActiveTrue();
    }

    /**
     * Get role by ID
     */
    @Transactional(readOnly = true)
    public Optional<Role> getRoleById(UUID id) {
        return roleRepository.findById(id);
    }

    /**
     * Get role by name
     */
    @Transactional(readOnly = true)
    public Optional<Role> getRoleByName(String name) {
        return roleRepository.findByName(name);
    }

    /**
     * Get roles with their permissions
     */
    @Transactional(readOnly = true)
    public List<Role> getActiveRolesWithPermissions() {
        return roleRepository.findActiveRolesWithPermissions();
    }

    /**
     * Create new role
     */
    public Role createRole(String name, String description) {
        // Validate role name uniqueness
        if (roleRepository.existsByName(name)) {
            throw new IllegalArgumentException("Role with name '" + name + "' already exists");
        }

        // Validate role name format
        validateRoleName(name);

        Role role = new Role(name, description);
        return roleRepository.save(role);
    }

    /**
     * Update role
     */
    public Role updateRole(UUID id, String name, String description) {
        Role role = roleRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Role not found with id: " + id));

        // Check name uniqueness if name is changed
        if (!role.getName().equals(name) && roleRepository.existsByName(name)) {
            throw new IllegalArgumentException("Role with name '" + name + "' already exists");
        }

        // Validate role name format
        validateRoleName(name);

        role.setName(name);
        role.setDescription(description);

        return roleRepository.save(role);
    }

    /**
     * Deactivate role
     */
    public void deactivateRole(UUID id) {
        Role role = roleRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Role not found with id: " + id));

        // Prevent deactivating system critical roles
        if (isSystemCriticalRole(role.getName())) {
            throw new IllegalStateException("Cannot deactivate system critical role: " + role.getName());
        }

        role.setIsActive(false);
        roleRepository.save(role);
    }

    /**
     * Activate role
     */
    public void activateRole(UUID id) {
        Role role = roleRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Role not found with id: " + id));

        role.setIsActive(true);
        roleRepository.save(role);
    }

    /**
     * Add permission to role
     */
    public Role addPermissionToRole(UUID roleId, UUID permissionId) {
        Role role = roleRepository.findById(roleId)
            .orElseThrow(() -> new IllegalArgumentException("Role not found with id: " + roleId));

        Permission permission = permissionRepository.findById(permissionId)
            .orElseThrow(() -> new IllegalArgumentException("Permission not found with id: " + permissionId));

        role.addPermission(permission);
        return roleRepository.save(role);
    }

    /**
     * Remove permission from role
     */
    public Role removePermissionFromRole(UUID roleId, UUID permissionId) {
        Role role = roleRepository.findById(roleId)
            .orElseThrow(() -> new IllegalArgumentException("Role not found with id: " + roleId));

        Permission permission = permissionRepository.findById(permissionId)
            .orElseThrow(() -> new IllegalArgumentException("Permission not found with id: " + permissionId));

        role.removePermission(permission);
        return roleRepository.save(role);
    }

    /**
     * Get roles by user ID
     */
    @Transactional(readOnly = true)
    public List<Role> getRolesByUserId(UUID userId) {
        return roleRepository.findRolesByUserId(userId);
    }

    /**
     * Get roles that have specific permission
     */
    @Transactional(readOnly = true)
    public List<Role> getRolesWithPermission(String permissionName) {
        return roleRepository.findRolesWithPermission(permissionName);
    }

    /**
     * Validate role name format
     */
    private void validateRoleName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Role name cannot be empty");
        }

        if (name.length() > 50) {
            throw new IllegalArgumentException("Role name cannot exceed 50 characters");
        }

        // Role names should be uppercase with underscores
        if (!name.matches("^[A-Z_]+$")) {
            throw new IllegalArgumentException("Role name must contain only uppercase letters and underscores");
        }
    }

    /**
     * Check if role is system critical (cannot be deactivated)
     */
    private boolean isSystemCriticalRole(String roleName) {
        return List.of("SYSTEM_ADMIN", "HR_ADMIN").contains(roleName);
    }

    /**
     * Get default roles for new employees
     */
    @Transactional(readOnly = true)
    public List<Role> getDefaultEmployeeRoles() {
        return roleRepository.findByName("EMPLOYEE")
            .map(List::of)
            .orElse(List.of());
    }
}
package com.systech.nexus.system.repository;

import com.systech.nexus.system.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Permission entity
 * Provides CRUD operations and custom queries for permissions
 */
@Repository
public interface PermissionRepository extends JpaRepository<Permission, UUID> {

    /**
     * Find permission by name
     */
    Optional<Permission> findByName(String name);

    /**
     * Check if permission name exists
     */
    boolean existsByName(String name);

    /**
     * Find permissions by resource
     */
    List<Permission> findByResource(String resource);

    /**
     * Find permissions by action
     */
    List<Permission> findByAction(String action);

    /**
     * Find permissions by resource and action
     */
    List<Permission> findByResourceAndAction(String resource, String action);

    /**
     * Find all permissions for a specific user (through roles)
     */
    @Query("SELECT DISTINCT p FROM Permission p " +
           "JOIN p.roles r " +
           "JOIN r.users u " +
           "WHERE u.id = :userId AND r.isActive = true")
    List<Permission> findPermissionsByUserId(@Param("userId") UUID userId);

    /**
     * Find permissions by role
     */
    @Query("SELECT p FROM Permission p JOIN p.roles r WHERE r.id = :roleId")
    List<Permission> findPermissionsByRoleId(@Param("roleId") UUID roleId);

    /**
     * Group permissions by resource
     */
    @Query("SELECT p.resource, COUNT(p) FROM Permission p GROUP BY p.resource")
    List<Object[]> countPermissionsByResource();

    /**
     * Find permissions that are not assigned to any role
     */
    @Query("SELECT p FROM Permission p WHERE p.roles IS EMPTY")
    List<Permission> findUnassignedPermissions();

    /**
     * Check if user has specific permission
     */
    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN true ELSE false END " +
           "FROM Permission p " +
           "JOIN p.roles r " +
           "JOIN r.users u " +
           "WHERE u.id = :userId AND p.name = :permissionName AND r.isActive = true")
    boolean hasUserPermission(@Param("userId") UUID userId, @Param("permissionName") String permissionName);
}
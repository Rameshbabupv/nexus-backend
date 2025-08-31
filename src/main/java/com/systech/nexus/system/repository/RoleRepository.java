package com.systech.nexus.system.repository;

import com.systech.nexus.system.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for Role entity
 * Provides CRUD operations and custom queries for user roles
 */
@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {

    /**
     * Find role by name
     */
    Optional<Role> findByName(String name);

    /**
     * Check if role name exists
     */
    boolean existsByName(String name);

    /**
     * Find all active roles
     */
    List<Role> findByIsActiveTrue();

    /**
     * Find roles with permissions
     */
    @Query("SELECT r FROM Role r LEFT JOIN FETCH r.permissions WHERE r.isActive = true")
    List<Role> findActiveRolesWithPermissions();

    /**
     * Find roles by user ID
     */
    @Query("SELECT r FROM Role r JOIN r.users u WHERE u.id = :userId AND r.isActive = true")
    List<Role> findRolesByUserId(@Param("userId") UUID userId);

    /**
     * Find roles that have specific permission
     */
    @Query("SELECT r FROM Role r JOIN r.permissions p WHERE p.name = :permissionName AND r.isActive = true")
    List<Role> findRolesWithPermission(@Param("permissionName") String permissionName);

    /**
     * Count users per role
     */
    @Query("SELECT r.name, COUNT(u) FROM Role r LEFT JOIN r.users u WHERE r.isActive = true GROUP BY r.name")
    List<Object[]> countUsersByRole();

    /**
     * Find system admin roles
     */
    List<Role> findByNameContainingIgnoreCaseAndIsActiveTrue(String namePattern);
}
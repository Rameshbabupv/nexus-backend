package com.systech.nexus.system.repository;

import com.systech.nexus.system.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for User entity
 * Extends JpaRepository for basic CRUD operations and defines custom queries
 */
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    
    // Basic finder methods
    List<User> findByIsActiveTrue();
    
    Optional<User> findByEmailIgnoreCase(String email);
    
    Optional<User> findByEmployeeId(UUID employeeId);
    
    // Role-based queries
    List<User> findByRolesContaining(String role);
    
    List<User> findByRolesContainingAndIsActiveTrue(String role);
    
    long countByRolesContainingAndIsActiveTrue(String role);
    
    // Authentication-related queries
    @Query("SELECT u FROM User u WHERE u.email = :email AND u.isActive = true")
    Optional<User> findActiveUserByEmail(@Param("email") String email);
    
    @Query("SELECT u FROM User u WHERE u.firstLoginCompleted = false AND u.isActive = true")
    List<User> findUsersWithPendingFirstLogin();
    
    @Query("SELECT u FROM User u WHERE u.lastLoginAt IS NULL AND u.isActive = true")
    List<User> findUsersWhoNeverLoggedIn();
    
    @Query("SELECT u FROM User u WHERE u.lastLoginAt < :cutoffDate AND u.isActive = true")
    List<User> findInactiveUsersSince(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    // Security queries
    @Query("SELECT u FROM User u WHERE u.passwordChangedAt < :cutoffDate AND u.isActive = true")
    List<User> findUsersWithOldPasswords(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    @Query("SELECT u FROM User u WHERE " +
           "SIZE(u.roles) > 0 AND :role MEMBER OF u.roles AND u.isActive = true")
    List<User> findActiveUsersByRole(@Param("role") String role);
    
    // Existence checks
    boolean existsByEmailIgnoreCase(String email);
    
    boolean existsByEmployeeId(UUID employeeId);
    
    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END " +
           "FROM User u WHERE :role MEMBER OF u.roles AND u.isActive = true AND u.id != :excludeUserId")
    boolean existsOtherActiveUserWithRole(@Param("role") String role, @Param("excludeUserId") UUID excludeUserId);
    
    // Count queries
    long countByIsActiveTrue();
    
    @Query("SELECT COUNT(u) FROM User u WHERE :role MEMBER OF u.roles AND u.isActive = true")
    long countActiveUsersByRole(@Param("role") String role);
    
    // Employee relationship queries
    @Query("SELECT u FROM User u " +
           "JOIN Employee e ON u.employeeId = e.id " +
           "WHERE e.departmentId = :departmentId AND u.isActive = true")
    List<User> findUsersByDepartment(@Param("departmentId") UUID departmentId);
    
    @Query("SELECT u FROM User u " +
           "JOIN Employee e ON u.employeeId = e.id " +
           "WHERE e.roleId = :roleId AND u.isActive = true")
    List<User> findUsersByEmployeeRole(@Param("roleId") UUID roleId);
    
    // Audit queries
    @Query("SELECT u FROM User u WHERE u.createdAt BETWEEN :startDate AND :endDate")
    List<User> findUsersCreatedBetween(@Param("startDate") LocalDateTime startDate, 
                                      @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT u FROM User u WHERE u.updatedAt > :since ORDER BY u.updatedAt DESC")
    List<User> findRecentlyUpdatedUsers(@Param("since") LocalDateTime since);
    
    // Complex business queries
    @Query("SELECT u FROM User u WHERE " +
           "u.isActive = true AND u.firstLoginCompleted = true AND " +
           "u.lastLoginAt > :recentCutoff")
    List<User> findActiveEngagedUsers(@Param("recentCutoff") LocalDateTime recentCutoff);
    
    @Query("SELECT u FROM User u WHERE " +
           "u.isActive = true AND " +
           "(u.firstLoginCompleted = false OR u.lastLoginAt < :inactiveCutoff)")
    List<User> findDisengagedUsers(@Param("inactiveCutoff") LocalDateTime inactiveCutoff);
    
    // Bulk operations support
    @Query("SELECT u.id FROM User u WHERE u.lastLoginAt < :cutoffDate AND u.isActive = true")
    List<UUID> findInactiveUserIds(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    @Query("UPDATE User u SET u.isActive = false WHERE u.id IN :userIds")
    int deactivateUsersByIds(@Param("userIds") List<UUID> userIds);
    
    // Statistics queries
    @Query("SELECT COUNT(u), u.roles FROM User u WHERE u.isActive = true GROUP BY u.roles")
    List<Object[]> getUserCountByRole();
    
    @Query("SELECT DATE(u.createdAt), COUNT(u) FROM User u " +
           "WHERE u.createdAt >= :since GROUP BY DATE(u.createdAt) ORDER BY DATE(u.createdAt)")
    List<Object[]> getUserCreationStats(@Param("since") LocalDateTime since);
    
    // Search and filtering
    @Query("SELECT u FROM User u WHERE " +
           "(LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
           "u.isActive = true")
    List<User> searchActiveUsers(@Param("searchTerm") String searchTerm);
    
    @Query("SELECT u FROM User u " +
           "JOIN Employee e ON u.employeeId = e.id WHERE " +
           "(LOWER(e.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(e.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
           "u.isActive = true")
    List<User> searchActiveUsersWithEmployee(@Param("searchTerm") String searchTerm);
}
package com.systech.nexus.system.service;

import com.systech.nexus.system.entity.User;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Service interface for User operations
 * Defines business logic contract for user management and authentication
 */
public interface UserService {
    
    /**
     * Get all active users
     */
    List<User> getAllActiveUsers();
    
    /**
     * Get user by ID
     */
    Optional<User> getUserById(UUID id);
    
    /**
     * Get user by email
     */
    Optional<User> getUserByEmail(String email);
    
    /**
     * Get user by employee ID
     */
    Optional<User> getUserByEmployeeId(UUID employeeId);
    
    /**
     * Get users by role
     */
    List<User> getUsersByRole(String role);
    
    /**
     * Get current authenticated user
     */
    Optional<User> getCurrentUser();
    
    /**
     * Create new user
     */
    User createUser(String email, String temporaryPassword, UUID employeeId, Set<String> roles);
    
    /**
     * Update existing user
     */
    User updateUser(UUID id, String email, UUID employeeId, Set<String> roles);
    
    /**
     * Change user password
     */
    boolean changePassword(UUID id, String currentPassword, String newPassword);
    
    /**
     * Reset user password (admin operation)
     */
    String resetPassword(UUID id);
    
    /**
     * Complete first login and set permanent password
     */
    boolean completeFirstLogin(UUID id, String newPassword);
    
    /**
     * Deactivate user
     */
    void deactivateUser(UUID id);
    
    /**
     * Activate user
     */
    void activateUser(UUID id);
    
    /**
     * Update last login timestamp
     */
    void updateLastLogin(UUID id);
    
    /**
     * Check if user has specific role
     */
    boolean hasRole(UUID id, String role);
    
    /**
     * Add role to user
     */
    void addRoleToUser(UUID id, String role);
    
    /**
     * Remove role from user
     */
    void removeRoleFromUser(UUID id, String role);
    
    /**
     * Generate temporary password
     */
    String generateTemporaryPassword();
    
    /**
     * Validate password strength
     */
    boolean isValidPassword(String password);
}
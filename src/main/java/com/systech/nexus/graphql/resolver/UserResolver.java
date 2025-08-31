package com.systech.nexus.graphql.resolver;

import com.systech.nexus.graphql.input.ChangePasswordInput;
import com.systech.nexus.graphql.input.CreateUserInput;
import com.systech.nexus.graphql.input.UpdateUserInput;
import com.systech.nexus.system.entity.User;
import com.systech.nexus.system.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.UUID;

/**
 * GraphQL Resolver for User operations
 * Implementation following TDD approach - minimal code to pass tests
 */
@Controller
public class UserResolver {

    private final UserService userService;

    @Autowired
    public UserResolver(UserService userService) {
        this.userService = userService;
    }

    /**
     * Get all users query
     */
    @QueryMapping
    public List<User> users() {
        return userService.getAllActiveUsers();
    }

    /**
     * Get user by ID query
     */
    @QueryMapping
    public User user(@Argument UUID id) {
        return userService.getUserById(id).orElse(null);
    }

    /**
     * Get user by email query
     */
    @QueryMapping
    public User userByEmail(@Argument String email) {
        return userService.getUserByEmail(email).orElse(null);
    }

    /**
     * Get user by employee ID query
     */
    @QueryMapping
    public User userByEmployeeId(@Argument UUID employeeId) {
        return userService.getUserByEmployeeId(employeeId).orElse(null);
    }

    /**
     * Get users by role query
     */
    @QueryMapping
    public List<User> usersByRole(@Argument String role) {
        return userService.getUsersByRole(role);
    }

    /**
     * Get current user context query
     */
    @QueryMapping
    public User currentUser() {
        return userService.getCurrentUser().orElse(null);
    }

    /**
     * Create user mutation
     */
    @MutationMapping
    public User createUser(@Argument CreateUserInput input) {
        return userService.createUser(
            input.getEmail(),
            input.getTemporaryPassword(),
            input.getEmployeeId(),
            input.getRoles()
        );
    }

    /**
     * Update user mutation
     */
    @MutationMapping
    public User updateUser(@Argument UUID id, @Argument UpdateUserInput input) {
        return userService.updateUser(
            id,
            input.getEmail(),
            input.getEmployeeId(),
            input.getRoles()
        );
    }

    /**
     * Change user password mutation
     */
    @MutationMapping
    public Boolean changePassword(@Argument UUID id, @Argument ChangePasswordInput input) {
        return userService.changePassword(id, input.getCurrentPassword(), input.getNewPassword());
    }

    /**
     * Reset user password mutation
     */
    @MutationMapping
    public String resetPassword(@Argument UUID id) {
        return userService.resetPassword(id);
    }

    /**
     * Complete first login mutation
     */
    @MutationMapping
    public Boolean completeFirstLogin(@Argument UUID id, @Argument String newPassword) {
        return userService.completeFirstLogin(id, newPassword);
    }

    /**
     * Deactivate user mutation
     */
    @MutationMapping
    public Boolean deactivateUser(@Argument UUID id) {
        userService.deactivateUser(id);
        return true;
    }

    /**
     * Activate user mutation
     */
    @MutationMapping
    public Boolean activateUser(@Argument UUID id) {
        userService.activateUser(id);
        return true;
    }

    // Helper methods for tests
    public List<User> getUsers() {
        return users();
    }

    public User getUser(UUID id) {
        return user(id);
    }

    public User getUserByEmail(String email) {
        return userByEmail(email);
    }

    public User getUserByEmployeeId(UUID employeeId) {
        return userByEmployeeId(employeeId);
    }

    public List<User> getUsersByRole(String role) {
        return usersByRole(role);
    }
}
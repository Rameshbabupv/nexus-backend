package com.systech.nexus.graphql.resolver;

import com.systech.nexus.graphql.input.CreateUserInput;
import com.systech.nexus.graphql.input.UpdateUserInput;
import com.systech.nexus.graphql.input.ChangePasswordInput;
import com.systech.nexus.system.entity.User;
import com.systech.nexus.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.*;

/**
 * TDD Tests for UserResolver - RED Phase
 * These tests will initially fail because UserResolver doesn't exist yet
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserResolver TDD Tests - RED Phase")
class UserResolverTest {

    @Mock
    private UserService userService;

    private UserResolver userResolver;

    private User testUser;
    private UUID testId;
    private UUID employeeId;

    @BeforeEach
    void setUp() {
        testId = UUID.randomUUID();
        employeeId = UUID.randomUUID();
        
        testUser = new User("john.doe@company.com", "hashedPassword123", employeeId);
        testUser.setId(testId);
        testUser.setIsActive(true);
        testUser.setFirstLoginCompleted(true);
        testUser.setLastLoginAt(LocalDateTime.of(2023, 8, 30, 10, 30));
        testUser.setRoles(Set.of("USER", "EMPLOYEE"));
        
        // This will fail initially because UserResolver doesn't exist yet
        userResolver = new UserResolver(userService);
    }

    @Nested
    @DisplayName("Query Resolver Tests")
    class QueryResolverTests {

        @Test
        @DisplayName("Should get all users")
        void shouldGetAllUsers() {
            // Given
            List<User> expectedUsers = List.of(testUser);
            given(userService.getAllActiveUsers()).willReturn(expectedUsers);

            // When - This will fail initially because getUsers() method doesn't exist
            List<User> result = userResolver.getUsers();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            assertThat(result.get(0)).isEqualTo(testUser);
            verify(userService).getAllActiveUsers();
        }

        @Test
        @DisplayName("Should get user by ID")
        void shouldGetUserById() {
            // Given
            given(userService.getUserById(testId)).willReturn(Optional.of(testUser));

            // When - This will fail initially because getUser() method doesn't exist
            User result = userResolver.getUser(testId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testUser);
            verify(userService).getUserById(testId);
        }

        @Test
        @DisplayName("Should return null when user not found by ID")
        void shouldReturnNullWhenUserNotFoundById() {
            // Given
            given(userService.getUserById(testId)).willReturn(Optional.empty());

            // When
            User result = userResolver.getUser(testId);

            // Then
            assertThat(result).isNull();
            verify(userService).getUserById(testId);
        }

        @Test
        @DisplayName("Should get user by email")
        void shouldGetUserByEmail() {
            // Given
            String email = "john.doe@company.com";
            given(userService.getUserByEmail(email)).willReturn(Optional.of(testUser));

            // When - This will fail initially because getUserByEmail() method doesn't exist
            User result = userResolver.getUserByEmail(email);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testUser);
            verify(userService).getUserByEmail(email);
        }

        @Test
        @DisplayName("Should get user by employee ID")
        void shouldGetUserByEmployeeId() {
            // Given
            given(userService.getUserByEmployeeId(employeeId)).willReturn(Optional.of(testUser));

            // When - This will fail initially because getUserByEmployeeId() method doesn't exist
            User result = userResolver.getUserByEmployeeId(employeeId);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testUser);
            verify(userService).getUserByEmployeeId(employeeId);
        }

        @Test
        @DisplayName("Should get users by role")
        void shouldGetUsersByRole() {
            // Given
            String role = "ADMIN";
            List<User> roleUsers = List.of(testUser);
            given(userService.getUsersByRole(role)).willReturn(roleUsers);

            // When - This will fail initially because getUsersByRole() method doesn't exist
            List<User> result = userResolver.getUsersByRole(role);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).hasSize(1);
            verify(userService).getUsersByRole(role);
        }

        @Test
        @DisplayName("Should get current user context")
        void shouldGetCurrentUserContext() {
            // Given
            given(userService.getCurrentUser()).willReturn(Optional.of(testUser));

            // When - This will fail initially because currentUser() method doesn't exist
            User result = userResolver.currentUser();

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testUser);
            verify(userService).getCurrentUser();
        }
    }

    @Nested
    @DisplayName("Mutation Resolver Tests")
    class MutationResolverTests {

        @Test
        @DisplayName("Should create user")
        void shouldCreateUser() {
            // Given
            CreateUserInput input = new CreateUserInput("jane.smith@company.com", "TempPassword123", 
                employeeId, Set.of("USER", "EMPLOYEE"));
            given(userService.createUser(
                input.getEmail(), input.getTemporaryPassword(), input.getEmployeeId(), input.getRoles()
            )).willReturn(testUser);

            // When - This will fail initially because createUser() method doesn't exist
            User result = userResolver.createUser(input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testUser);
            verify(userService).createUser(
                input.getEmail(), input.getTemporaryPassword(), input.getEmployeeId(), input.getRoles()
            );
        }

        @Test
        @DisplayName("Should update user")
        void shouldUpdateUser() {
            // Given
            UpdateUserInput input = new UpdateUserInput("john.doe.updated@company.com", 
                employeeId, Set.of("USER", "ADMIN"));
            given(userService.updateUser(
                testId, input.getEmail(), input.getEmployeeId(), input.getRoles()
            )).willReturn(testUser);

            // When - This will fail initially because updateUser() method doesn't exist
            User result = userResolver.updateUser(testId, input);

            // Then
            assertThat(result).isNotNull();
            assertThat(result).isEqualTo(testUser);
            verify(userService).updateUser(
                testId, input.getEmail(), input.getEmployeeId(), input.getRoles()
            );
        }

        @Test
        @DisplayName("Should change user password")
        void shouldChangeUserPassword() {
            // Given
            ChangePasswordInput input = new ChangePasswordInput("oldPassword123", "newPassword456");
            given(userService.changePassword(testId, input.getCurrentPassword(), input.getNewPassword()))
                .willReturn(true);

            // When - This will fail initially because changePassword() method doesn't exist
            Boolean result = userResolver.changePassword(testId, input);

            // Then
            assertThat(result).isTrue();
            verify(userService).changePassword(testId, input.getCurrentPassword(), input.getNewPassword());
        }

        @Test
        @DisplayName("Should reset user password")
        void shouldResetUserPassword() {
            // Given
            String newTempPassword = "TempReset123";
            given(userService.resetPassword(testId)).willReturn(newTempPassword);

            // When - This will fail initially because resetPassword() method doesn't exist
            String result = userResolver.resetPassword(testId);

            // Then
            assertThat(result).isEqualTo(newTempPassword);
            verify(userService).resetPassword(testId);
        }

        @Test
        @DisplayName("Should deactivate user")
        void shouldDeactivateUser() {
            // Given
            doNothing().when(userService).deactivateUser(testId);

            // When - This will fail initially because deactivateUser() method doesn't exist
            Boolean result = userResolver.deactivateUser(testId);

            // Then
            assertThat(result).isTrue();
            verify(userService).deactivateUser(testId);
        }

        @Test
        @DisplayName("Should activate user")
        void shouldActivateUser() {
            // Given
            doNothing().when(userService).activateUser(testId);

            // When - This will fail initially because activateUser() method doesn't exist
            Boolean result = userResolver.activateUser(testId);

            // Then
            assertThat(result).isTrue();
            verify(userService).activateUser(testId);
        }
    }

    @Nested
    @DisplayName("Security and Business Logic Tests")
    class SecurityAndBusinessLogicTests {

        @Test
        @DisplayName("Should handle first login completion")
        void shouldHandleFirstLoginCompletion() {
            // Given
            String newPassword = "UserSetPassword123";
            given(userService.completeFirstLogin(testId, newPassword)).willReturn(true);

            // When - This will fail initially because completeFirstLogin() method doesn't exist
            Boolean result = userResolver.completeFirstLogin(testId, newPassword);

            // Then
            assertThat(result).isTrue();
            verify(userService).completeFirstLogin(testId, newPassword);
        }

        @Test
        @DisplayName("Should handle service exceptions gracefully")
        void shouldHandleServiceExceptionsGracefully() {
            // Given
            given(userService.getUserById(testId))
                .willThrow(new RuntimeException("Database error"));

            // When & Then - Should propagate the exception
            assertThatThrownBy(() -> userResolver.getUser(testId))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Database error");
        }

        @Test
        @DisplayName("Should validate unique email constraint")
        void shouldValidateUniqueEmailConstraint() {
            // Given
            CreateUserInput input = new CreateUserInput("john.doe@company.com", "TempPassword123",
                employeeId, Set.of("USER", "EMPLOYEE"));
            given(userService.createUser(
                input.getEmail(), input.getTemporaryPassword(), input.getEmployeeId(), input.getRoles()
            )).willThrow(new IllegalArgumentException("Email john.doe@company.com already exists"));

            // When & Then
            assertThatThrownBy(() -> userResolver.createUser(input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email john.doe@company.com already exists");
        }

        @Test
        @DisplayName("Should validate password change with wrong current password")
        void shouldValidatePasswordChangeWithWrongCurrentPassword() {
            // Given
            ChangePasswordInput input = new ChangePasswordInput("wrongPassword", "newPassword456");
            given(userService.changePassword(testId, input.getCurrentPassword(), input.getNewPassword()))
                .willThrow(new IllegalArgumentException("Current password is incorrect"));

            // When & Then
            assertThatThrownBy(() -> userResolver.changePassword(testId, input))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Current password is incorrect");
        }
    }
}
package com.systech.nexus.system.service;

import com.systech.nexus.system.entity.User;
import com.systech.nexus.system.repository.UserRepository;
import com.systech.nexus.employee.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Service implementation for User operations
 * Contains business logic for user management and authentication
 */
@Service
@Transactional
public class UserServiceImpl implements UserService, UserDetailsService {

    private final UserRepository userRepository;
    private final EmployeeService employeeService;
    private final PasswordEncoder passwordEncoder;
    
    // Password validation pattern: minimum 8 characters, at least one uppercase, lowercase, number, and special character
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
        "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$"
    );
    
    private static final String TEMP_PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789!@#$%";
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Autowired
    public UserServiceImpl(UserRepository userRepository, EmployeeService employeeService, 
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.employeeService = employeeService;
        this.passwordEncoder = passwordEncoder;
    }

    // UserDetailsService implementation for Spring Security
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        return com.systech.nexus.security.jwt.UserPrincipal.create(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllActiveUsers() {
        return userRepository.findByIsActiveTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getUserById(UUID id) {
        return userRepository.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getUserByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getUserByEmployeeId(UUID employeeId) {
        return userRepository.findByEmployeeId(employeeId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getUsersByRole(String role) {
        return userRepository.findByRolesContaining(role);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof com.systech.nexus.security.jwt.UserPrincipal) {
            com.systech.nexus.security.jwt.UserPrincipal userPrincipal = 
                (com.systech.nexus.security.jwt.UserPrincipal) authentication.getPrincipal();
            return getUserById(userPrincipal.getId());
        }
        return Optional.empty();
    }

    @Override
    public User createUser(String email, String temporaryPassword, UUID employeeId, Set<String> roles) {
        // Validate unique constraints
        validateUniqueEmail(email);
        validateUniqueEmployeeId(employeeId);
        
        // Validate business rules
        validateEmployeeExists(employeeId);
        validateRoles(roles);
        validatePassword(temporaryPassword);

        // Create user with hashed password
        User user = new User(email, passwordEncoder.encode(temporaryPassword), employeeId);
        user.setRoles(roles);
        user.setIsActive(true);
        user.setFirstLoginCompleted(false); // User must change password on first login
        user.setCreatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    @Override
    public User updateUser(UUID id, String email, UUID employeeId, Set<String> roles) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        // Validate unique constraints if changed
        if (!user.getEmail().equalsIgnoreCase(email)) {
            validateUniqueEmail(email);
        }
        
        if (!user.getEmployeeId().equals(employeeId)) {
            validateUniqueEmployeeId(employeeId);
            validateEmployeeExists(employeeId);
        }

        // Validate business rules
        validateRoles(roles);

        // Update user fields
        user.setEmail(email);
        user.setEmployeeId(employeeId);
        user.setRoles(roles);
        user.setUpdatedAt(LocalDateTime.now());

        return userRepository.save(user);
    }

    @Override
    public boolean changePassword(UUID id, String currentPassword, String newPassword) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        // Verify current password
        if (!passwordEncoder.matches(currentPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        // Validate new password
        validatePassword(newPassword);

        // Update password
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setPasswordChangedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);
        return true;
    }

    @Override
    public String resetPassword(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        // Generate temporary password
        String temporaryPassword = generateTemporaryPassword();
        
        // Update user with new temporary password
        user.setPasswordHash(passwordEncoder.encode(temporaryPassword));
        user.setFirstLoginCompleted(false); // Force password change on next login
        user.setPasswordChangedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);
        
        return temporaryPassword;
    }

    @Override
    public boolean completeFirstLogin(UUID id, String newPassword) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        if (user.getFirstLoginCompleted()) {
            throw new IllegalStateException("First login has already been completed for this user");
        }

        // Validate new password
        validatePassword(newPassword);

        // Update password and mark first login as completed
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setFirstLoginCompleted(true);
        user.setPasswordChangedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);
        return true;
    }

    @Override
    public void deactivateUser(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        // Business rule: Cannot deactivate last admin user
        if (isLastAdminUser(user)) {
            throw new IllegalStateException("Cannot deactivate the last admin user in the system");
        }

        user.setIsActive(false);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Override
    public void activateUser(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        user.setIsActive(true);
        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Override
    public void updateLastLogin(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasRole(UUID id, String role) {
        return userRepository.findById(id)
                .map(user -> user.getRoles().contains(role))
                .orElse(false);
    }

    @Override
    public void addRoleToUser(UUID id, String role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        Set<String> roles = user.getRoles();
        roles.add(role);
        user.setRoles(roles);
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);
    }

    @Override
    public void removeRoleFromUser(UUID id, String role) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + id));

        // Business rule: Cannot remove last admin role
        if ("SYSTEM_ADMIN".equals(role) && isLastAdminUser(user)) {
            throw new IllegalStateException("Cannot remove admin role from the last admin user");
        }

        Set<String> roles = user.getRoles();
        roles.remove(role);
        user.setRoles(roles);
        user.setUpdatedAt(LocalDateTime.now());

        userRepository.save(user);
    }

    @Override
    public String generateTemporaryPassword() {
        StringBuilder password = new StringBuilder(12);
        for (int i = 0; i < 12; i++) {
            password.append(TEMP_PASSWORD_CHARS.charAt(SECURE_RANDOM.nextInt(TEMP_PASSWORD_CHARS.length())));
        }
        return password.toString();
    }

    @Override
    public boolean isValidPassword(String password) {
        return password != null && PASSWORD_PATTERN.matcher(password).matches();
    }

    // Private validation methods
    private void validateUniqueEmail(String email) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email '" + email + "' already exists");
        }
    }

    private void validateUniqueEmployeeId(UUID employeeId) {
        if (userRepository.existsByEmployeeId(employeeId)) {
            throw new IllegalArgumentException("User already exists for employee ID: " + employeeId);
        }
    }

    private void validateEmployeeExists(UUID employeeId) {
        if (employeeService.getEmployeeById(employeeId).isEmpty()) {
            throw new IllegalArgumentException("Employee not found with id: " + employeeId);
        }
    }

    private void validateRoles(Set<String> roles) {
        if (roles == null || roles.isEmpty()) {
            throw new IllegalArgumentException("At least one role is required");
        }

        // Validate role names (should be from predefined set)
        Set<String> validRoles = Set.of("SYSTEM_ADMIN", "HR_ADMIN", "MANAGER", "EMPLOYEE", "USER");
        for (String role : roles) {
            if (!validRoles.contains(role)) {
                throw new IllegalArgumentException("Invalid role: " + role);
            }
        }
    }

    private void validatePassword(String password) {
        if (!isValidPassword(password)) {
            throw new IllegalArgumentException("Password must be at least 8 characters long and contain " +
                    "at least one uppercase letter, one lowercase letter, one number, and one special character");
        }
    }

    private boolean isLastAdminUser(User user) {
        if (!user.getRoles().contains("SYSTEM_ADMIN")) {
            return false;
        }

        long adminCount = userRepository.countByRolesContainingAndIsActiveTrue("SYSTEM_ADMIN");
        return adminCount <= 1;
    }
}
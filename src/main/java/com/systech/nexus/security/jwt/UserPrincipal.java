package com.systech.nexus.security.jwt;

import com.systech.nexus.system.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * UserPrincipal class implementing UserDetails for Spring Security
 * Represents the authenticated user with roles and permissions
 */
public class UserPrincipal implements UserDetails {
    
    private UUID id;
    private String email;
    private String password;
    private UUID employeeId;
    private Set<String> roles;
    private boolean isActive;
    private boolean firstLoginCompleted;
    private Collection<? extends GrantedAuthority> authorities;

    public UserPrincipal(UUID id, String email, String password, UUID employeeId, 
                        Set<String> roles, boolean isActive, boolean firstLoginCompleted,
                        Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.employeeId = employeeId;
        this.roles = roles;
        this.isActive = isActive;
        this.firstLoginCompleted = firstLoginCompleted;
        this.authorities = authorities;
    }

    /**
     * Create UserPrincipal from User entity
     */
    public static UserPrincipal create(User user) {
        List<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());

        return new UserPrincipal(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getEmployeeId(),
                user.getRoles(),
                user.getIsActive(),
                user.getFirstLoginCompleted(),
                authorities
        );
    }

    /**
     * Create UserPrincipal with additional permissions
     */
    public static UserPrincipal create(User user, Set<String> permissions) {
        List<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());

        // Add permissions as authorities
        permissions.stream()
                .map(permission -> new SimpleGrantedAuthority("PERMISSION_" + permission))
                .forEach(authorities::add);

        return new UserPrincipal(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getEmployeeId(),
                user.getRoles(),
                user.getIsActive(),
                user.getFirstLoginCompleted(),
                authorities
        );
    }

    // Getters
    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public UUID getEmployeeId() {
        return employeeId;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public boolean isFirstLoginCompleted() {
        return firstLoginCompleted;
    }

    // UserDetails implementation
    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return isActive;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        UserPrincipal that = (UserPrincipal) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
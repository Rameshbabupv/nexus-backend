package com.systech.nexus.graphql.resolver;

import com.systech.nexus.graphql.input.LoginInput;
import com.systech.nexus.graphql.input.RefreshTokenInput;
import com.systech.nexus.graphql.payload.JwtResponse;
import com.systech.nexus.security.jwt.JwtUtils;
import com.systech.nexus.security.jwt.UserPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;

/**
 * GraphQL Resolver for Authentication operations
 * Handles login, logout, token refresh, and authentication queries
 */
@Controller
public class AuthResolver {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    /**
     * User login mutation
     */
    @MutationMapping
    public JwtResponse login(@Argument LoginInput input) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(input.getEmail(), input.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        String jwt = jwtUtils.generateJwtToken(authentication);
        String refreshToken = jwtUtils.generateRefreshToken(userPrincipal);

        return new JwtResponse(
                jwt,
                refreshToken,
                "Bearer",
                userPrincipal.getId(),
                userPrincipal.getEmail(),
                userPrincipal.getEmployeeId(),
                userPrincipal.getRoles(),
                userPrincipal.isFirstLoginCompleted()
        );
    }

    /**
     * Refresh JWT token mutation
     */
    @MutationMapping
    public JwtResponse refreshToken(@Argument RefreshTokenInput input) {
        String refreshToken = input.getRefreshToken();
        
        if (jwtUtils.validateJwtToken(refreshToken)) {
            String email = jwtUtils.getEmailFromJwtToken(refreshToken);
            String userId = jwtUtils.getUserIdFromJwtToken(refreshToken);
            String employeeId = jwtUtils.getEmployeeIdFromJwtToken(refreshToken);
            
            // Create new access token
            UserPrincipal userPrincipal = UserPrincipal.create(
                java.util.UUID.fromString(userId),
                email,
                employeeId != null ? java.util.UUID.fromString(employeeId) : null,
                jwtUtils.getRolesFromJwtToken(refreshToken)
            );
            
            String newJwt = jwtUtils.generateTokenFromUserPrincipal(userPrincipal);
            
            return new JwtResponse(
                    newJwt,
                    refreshToken, // Keep same refresh token
                    "Bearer",
                    userPrincipal.getId(),
                    userPrincipal.getEmail(),
                    userPrincipal.getEmployeeId(),
                    userPrincipal.getRoles(),
                    true // Assume completed since they have valid refresh token
            );
        } else {
            throw new RuntimeException("Invalid refresh token");
        }
    }

    /**
     * User logout mutation
     */
    @MutationMapping
    public Boolean logout() {
        SecurityContextHolder.clearContext();
        return true;
    }

    /**
     * Get current authenticated user query
     */
    @QueryMapping
    public UserPrincipal me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            return (UserPrincipal) authentication.getPrincipal();
        }
        
        return null;
    }

    /**
     * Validate JWT token query
     */
    @QueryMapping
    public Boolean validateToken(@Argument String token) {
        return jwtUtils.validateJwtToken(token);
    }
}
package com.systech.nexus.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * Database Configuration for NEXUS HRMS
 * Configures JPA repositories, auditing, and database-related beans
 */
@Configuration
@EnableJpaRepositories(basePackages = {
    "com.systech.nexus.employee.repository",
    "com.systech.nexus.system.repository",
    "com.systech.nexus.leave.repository",
    "com.systech.nexus.attendance.repository",
    "com.systech.nexus.payroll.repository"
})
@EnableJpaAuditing(auditorAwareRef = "auditorProvider")
public class DatabaseConfig {

    /**
     * Database Connection Properties
     */
    @Bean
    @ConfigurationProperties(prefix = "spring.datasource")
    public DatabaseProperties databaseProperties() {
        return new DatabaseProperties();
    }

    /**
     * Auditor Provider for JPA Auditing
     * Automatically populates createdBy and lastModifiedBy fields
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return new AuditorAwareImpl();
    }

    /**
     * Custom AuditorAware implementation
     * Gets current user from Security Context
     */
    public static class AuditorAwareImpl implements AuditorAware<String> {
        
        @Override
        public Optional<String> getCurrentAuditor() {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated()) {
                return Optional.of("SYSTEM");
            }
            
            if (authentication.getPrincipal() instanceof com.systech.nexus.security.jwt.UserPrincipal) {
                com.systech.nexus.security.jwt.UserPrincipal userPrincipal = 
                    (com.systech.nexus.security.jwt.UserPrincipal) authentication.getPrincipal();
                return Optional.of(userPrincipal.getEmail());
            }
            
            return Optional.of(authentication.getName());
        }
    }

    /**
     * Database Connection Properties Class
     */
    public static class DatabaseProperties {
        private String url;
        private String username;
        private String password;
        private String driverClassName;
        private int maximumPoolSize = 20;
        private int minimumIdle = 5;
        private long connectionTimeout = 30000;
        private long idleTimeout = 600000;
        private long maxLifetime = 1800000;

        // Getters and Setters
        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getDriverClassName() {
            return driverClassName;
        }

        public void setDriverClassName(String driverClassName) {
            this.driverClassName = driverClassName;
        }

        public int getMaximumPoolSize() {
            return maximumPoolSize;
        }

        public void setMaximumPoolSize(int maximumPoolSize) {
            this.maximumPoolSize = maximumPoolSize;
        }

        public int getMinimumIdle() {
            return minimumIdle;
        }

        public void setMinimumIdle(int minimumIdle) {
            this.minimumIdle = minimumIdle;
        }

        public long getConnectionTimeout() {
            return connectionTimeout;
        }

        public void setConnectionTimeout(long connectionTimeout) {
            this.connectionTimeout = connectionTimeout;
        }

        public long getIdleTimeout() {
            return idleTimeout;
        }

        public void setIdleTimeout(long idleTimeout) {
            this.idleTimeout = idleTimeout;
        }

        public long getMaxLifetime() {
            return maxLifetime;
        }

        public void setMaxLifetime(long maxLifetime) {
            this.maxLifetime = maxLifetime;
        }
    }
}
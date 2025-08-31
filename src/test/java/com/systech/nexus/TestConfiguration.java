package com.systech.nexus;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.utility.DockerImageName;

/**
 * Test configuration for NEXUS HRMS tests
 * Sets up TestContainers PostgreSQL for integration tests
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestConfiguration {

    /**
     * PostgreSQL TestContainer for integration tests
     * Uses service connection for automatic configuration
     */
    @Bean
    @ServiceConnection
    @Container
    static PostgreSQLContainer<?> postgreSQLContainer() {
        return new PostgreSQLContainer<>(DockerImageName.parse("postgres:15-alpine"))
                .withDatabaseName("nexus_test")
                .withUsername("test")
                .withPassword("test")
                .withReuse(true); // Reuse container across test classes
    }
}
package com.systech.nexus.graphql.integration;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.tester.AutoConfigureHttpGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.HttpGraphQlTester;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Base class for GraphQL integration tests
 * Uses TestContainers for PostgreSQL database testing
 * Provides common setup for all GraphQL endpoint integration tests
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureHttpGraphQlTester
@ActiveProfiles("test")
@Testcontainers
@Transactional
public abstract class GraphQLIntegrationTestBase {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("nexus_test")
            .withUsername("test")
            .withPassword("test");

    @Autowired
    protected HttpGraphQlTester graphQlTester;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "create-drop");
        registry.add("spring.jpa.show-sql", () -> "true");
    }

    @BeforeEach
    void setUp() {
        // Common setup for all integration tests
        // Database will be reset between tests due to @Transactional
    }

    /**
     * Helper method to execute GraphQL queries
     */
    protected HttpGraphQlTester.Response executeQuery(String query) {
        return graphQlTester.document(query).execute();
    }

    /**
     * Helper method to execute GraphQL mutations
     */
    protected HttpGraphQlTester.Response executeMutation(String mutation) {
        return graphQlTester.document(mutation).execute();
    }

    /**
     * Helper method to execute GraphQL queries with variables
     */
    protected HttpGraphQlTester.Response executeQuery(String query, Object variables) {
        return graphQlTester.document(query).variables(variables).execute();
    }

    /**
     * Helper method to execute GraphQL mutations with variables
     */
    protected HttpGraphQlTester.Response executeMutation(String mutation, Object variables) {
        return graphQlTester.document(mutation).variables(variables).execute();
    }
}
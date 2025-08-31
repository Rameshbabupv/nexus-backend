package com.systech.nexus.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.interceptor.TransactionAttributeSource;
import org.springframework.transaction.interceptor.TransactionInterceptor;
import org.springframework.transaction.support.TransactionTemplate;

import jakarta.persistence.EntityManagerFactory;

/**
 * Transaction Configuration for the NEXUS HRMS application
 * Configures declarative transaction management with JPA
 */
@Configuration
@EnableTransactionManagement
public class TransactionConfig {

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    /**
     * JPA Transaction Manager configuration
     * Manages transactions for JPA operations
     */
    @Bean
    public PlatformTransactionManager transactionManager() {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory);
        
        // Configure transaction manager properties
        transactionManager.setGlobalRollbackOnParticipationFailure(false);
        transactionManager.setNestedTransactionAllowed(true);
        transactionManager.setRollbackOnCommitFailure(true);
        
        return transactionManager;
    }

    /**
     * Transaction Template for programmatic transaction management
     * Useful for complex transaction scenarios
     */
    @Bean
    public TransactionTemplate transactionTemplate(PlatformTransactionManager transactionManager) {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        
        // Configure default transaction properties
        template.setTimeout(30); // 30 seconds timeout
        template.setReadOnly(false);
        
        return template;
    }

    /**
     * Read-only Transaction Template
     * Optimized for read-only operations
     */
    @Bean
    public TransactionTemplate readOnlyTransactionTemplate(PlatformTransactionManager transactionManager) {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        
        template.setTimeout(60); // Longer timeout for read operations
        template.setReadOnly(true);
        
        return template;
    }

    /**
     * Transaction Interceptor for method-level transaction control
     * Provides programmatic transaction attribute configuration
     */
    @Bean
    public TransactionInterceptor transactionInterceptor(PlatformTransactionManager transactionManager,
                                                        TransactionAttributeSource transactionAttributeSource) {
        TransactionInterceptor interceptor = new TransactionInterceptor();
        interceptor.setTransactionManager(transactionManager);
        interceptor.setTransactionAttributeSource(transactionAttributeSource);
        
        return interceptor;
    }
}
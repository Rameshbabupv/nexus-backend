package com.systech.nexus;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * NEXUS Backend HRMS - Spring Boot Application
 * 
 * Monolithic HRMS application with GraphQL API
 * Designed for small-to-medium organizations
 * 
 * Architecture: Single PostgreSQL database with 6 schemas
 * - employee_mgmt: Employee data and organizational structure
 * - attendance_mgmt: Time tracking and attendance records  
 * - leave_mgmt: Leave requests, policies, and approvals
 * - payroll_mgmt: Salary, payroll processing, and tax data
 * - system_mgmt: Users, roles, and system configuration
 * - audit_mgmt: Audit trails and change tracking
 */
@SpringBootApplication
@EnableJpaAuditing
public class NexusApplication {

    public static void main(String[] args) {
        SpringApplication.run(NexusApplication.class, args);
    }
}
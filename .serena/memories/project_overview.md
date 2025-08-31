# NEXUS Backend HRMS - Project Overview

## Purpose
NEXUS Backend is a modern Spring Boot 3.x monolithic HRMS (Human Resource Management System) designed for small-to-medium organizations. It provides comprehensive HR management capabilities through a GraphQL API.

## Tech Stack
- **Framework**: Spring Boot 3.2.0 with Java 17
- **Database**: PostgreSQL 15+ with 6 schemas (employee_mgmt, attendance_mgmt, leave_mgmt, payroll_mgmt, system_mgmt, audit_mgmt)
- **API**: GraphQL with Spring GraphQL
- **Security**: Spring Security with JWT authentication
- **Database Migrations**: Flyway
- **Testing**: JUnit 5, TestContainers, MockMvc
- **Build Tool**: Maven
- **Development Tools**: Spring Boot DevTools for hot reload

## Core Modules
The monolithic application is organized into functional modules:
- **Employee Management**: Employee data, departments, positions
- **Attendance Management**: Time tracking and attendance records
- **Leave Management**: Leave requests, policies, approvals
- **Payroll Management**: Salary, payroll processing, tax data
- **System Management**: Users, roles, permissions, configuration
- **Common**: Shared utilities and base entities

## Key Features
- GraphQL API with GraphiQL interface at `/graphiql`
- JWT-based authentication and authorization
- Comprehensive audit logging with BaseEntity
- UUID-based primary keys
- Soft delete patterns
- Role-based access control (RBAC)
- Database schema validation with Flyway
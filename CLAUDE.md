# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

NEXUS Backend is a modern Spring Boot 3.x microservices architecture for HRMS built with Java 17+, PostgreSQL 15+, and GraphQL. The project follows Domain-Driven Design principles with comprehensive testing using JUnit 5 and TestContainers.

## Development Commands

### Environment Setup
```bash
# Build all modules
mvn clean install

# Start specific service
mvn spring-boot:run -pl nexus-employee-service

# Start with dev profile
mvn spring-boot:run -pl nexus-gateway -Dspring-boot.run.profiles=dev

# Database migrations
mvn flyway:migrate -pl nexus-employee-service
```

### Testing
```bash
# Run all tests
mvn test

# Run integration tests
mvn verify

# Run tests for specific service
mvn test -pl nexus-employee-service

# Run single test class
mvn test -Dtest=EmployeeServiceTest -pl nexus-employee-service
```

### Development Tools
```bash
# Hot reload development
mvn spring-boot:run -Dspring-boot.run.addResources=true

# Build container images
mvn spring-boot:build-image

# Run with Podman Compose
podman-compose -f docker-compose/docker-compose.dev.yml up -d
```

## Architecture & Structure

### Microservices Architecture
The system uses a microservices pattern with the following services:

- **nexus-gateway**: API Gateway using Spring Cloud Gateway
- **nexus-employee-service**: Employee management with GraphQL API
- **nexus-attendance-service**: Attendance tracking with biometric integration
- **nexus-leave-service**: Leave management with approval workflows
- **nexus-payroll-service**: Payroll processing with tax calculations
- **nexus-admin-service**: User management and system configuration
- **nexus-notification-service**: Multi-channel notifications (email, SMS, push)
- **nexus-reporting-service**: Report generation with multiple formats
- **nexus-common**: Shared utilities and base configurations

### Technology Stack
- **Framework**: Spring Boot 3.2+ with Java 17
- **Database**: PostgreSQL 15+ with Flyway migrations
- **API**: GraphQL with Spring GraphQL
- **Security**: Spring Security with JWT authentication
- **Testing**: JUnit 5, TestContainers, MockMvc
- **Build**: Maven multi-module project
- **Containerization**: Podman for development and deployment

### Database Design
- PostgreSQL with proper indexing and UUID primary keys
- Flyway migrations in `src/main/resources/db/migration/`
- Soft deletes implemented where appropriate
- Comprehensive foreign key relationships and constraints

## Development Patterns

### Service Layer Structure
Each microservice follows this pattern:
```
src/main/java/com/systech/nexus/{service}/
├── {Service}Application.java          # Spring Boot main class
├── controller/                        # GraphQL controllers
├── service/                          # Business logic layer
├── repository/                       # Data access layer
├── model/                           # JPA entities
├── dto/                             # Input/output DTOs
├── config/                          # Service configuration
└── exception/                       # Custom exceptions
```

### GraphQL Implementation
- Schema-first approach with `schema.graphql` files
- Controllers use `@QueryMapping` and `@MutationMapping` annotations
- Data loaders prevent N+1 query problems
- Pagination implemented with Connection/Edge pattern

### Security Configuration
- JWT-based authentication with Spring Security
- Method-level security using `@PreAuthorize`
- Role-based access control (RBAC)
- GraphQL-specific security filters

### Testing Strategy
- Unit tests with Mockito for service layer
- Integration tests with TestContainers for PostgreSQL
- GraphQL API tests using GraphQlTester
- Security tests with `@WithMockUser`

## Database Schemas

Database schemas are documented in `/docs/database-schemas/`:
- Service-specific schema files (01-employee-service-schema.sql, etc.)
- Common extensions and functions in `/common/`
- Sample data scripts for development

## Key Configuration Files

- **pom.xml**: Parent POM with dependency management
- **application.yml**: Service-specific configuration
- **application-dev.yml**: Development environment settings
- **.env.example**: Environment variables template
- **docker-compose/*.yml**: Container orchestration for different environments

## Development Workflow

1. **Service Development**: Create entities, repositories, services, then GraphQL controllers
2. **Database Migrations**: Use Flyway for schema changes in `db/migration/`
3. **Testing**: Write unit tests first, then integration tests
4. **Security**: Apply method-level security annotations
5. **Documentation**: Update GraphQL schemas and API documentation

## Prerequisites

- **Java**: OpenJDK 17+ (LTS recommended)
- **Maven**: 3.9.0 or higher
- **PostgreSQL**: 15.0 or higher
- **Podman**: 4.0+ (preferred over Docker)
- **IDE**: IntelliJ IDEA Ultimate (recommended with Spring Boot, GraphQL, and Database Navigator plugins)

## Environment Variables

Key environment variables (see .env.example):
```bash
DB_HOST=localhost
DB_PORT=5432
DB_NAME=nexus_hrms_dev
DB_USERNAME=nexus_user
DB_PASSWORD=nexus_password
JWT_SECRET=your-secret-key-here
```

## Important Notes

- This is a greenfield project - no existing implementation yet, only comprehensive documentation
- Follow Domain-Driven Design principles for service boundaries
- All services must implement proper audit logging and soft deletes
- GraphQL schemas should be designed frontend-first based on UI requirements
- Use TestContainers for database integration tests to ensure consistent test environments
- All microservices are independent and can be deployed separately
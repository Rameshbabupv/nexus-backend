# NEXUS Backend - Architecture & Structure

## Application Architecture
**Type**: Monolithic Spring Boot application (not microservices as initially described in CLAUDE.md)
**Pattern**: Layered architecture with clear separation of concerns

## Directory Structure
```
nexus-backend/
├── src/main/java/com/systech/nexus/
│   ├── NexusApplication.java           # Main Spring Boot application
│   ├── attendance/                     # Attendance management module
│   ├── employee/                       # Employee management module
│   │   ├── entity/                     # JPA entities (Employee, Department, Position)
│   │   ├── repository/                 # Data access layer
│   │   └── service/                    # Business logic layer
│   ├── leave/                          # Leave management module
│   ├── payroll/                        # Payroll management module
│   ├── system/                         # User/role management module
│   ├── graphql/                        # GraphQL layer
│   │   ├── resolver/                   # GraphQL resolvers
│   │   ├── input/                      # Input types for mutations
│   │   ├── payload/                    # Response types
│   │   └── scalar/                     # Custom GraphQL scalars
│   ├── security/                       # Security configuration & JWT
│   ├── config/                         # Application configuration
│   └── common/                         # Shared utilities (BaseEntity, etc.)
├── src/main/resources/
│   ├── graphql/schema.graphqls         # GraphQL schema definition
│   └── application.yml                 # Application configuration
└── src/test/                           # Test classes mirroring main structure
```

## Database Schema Organization
PostgreSQL database with 6 schemas:
- `employee_mgmt`: Employee data and organizational structure
- `attendance_mgmt`: Time tracking and attendance records
- `leave_mgmt`: Leave requests, policies, and approvals
- `payroll_mgmt`: Salary, payroll processing, and tax data
- `system_mgmt`: Users, roles, and system configuration
- `audit_mgmt`: Audit trails and change tracking

## Key Design Patterns
- **Service Layer Pattern**: Interface + Implementation for business logic
- **Repository Pattern**: JPA repositories for data access
- **DTO Pattern**: Separate DTOs for data transfer
- **Base Entity Pattern**: Common audit fields via BaseEntity inheritance
- **GraphQL Schema-First**: Schema definitions drive resolver implementation
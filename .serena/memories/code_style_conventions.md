# NEXUS Backend - Code Style & Conventions

## Package Structure
```
com.systech.nexus/
├── {module}/                    # Functional modules (employee, leave, payroll, etc.)
│   ├── entity/                 # JPA entities
│   ├── repository/             # Data access layer
│   ├── service/                # Business logic (interface + impl)
│   └── dto/                    # Data transfer objects
├── graphql/                    # GraphQL layer
│   ├── resolver/               # GraphQL resolvers
│   ├── input/                  # GraphQL input types
│   ├── payload/                # GraphQL response types
│   └── scalar/                 # Custom GraphQL scalars
├── security/                   # Security configuration
├── config/                     # Application configuration
└── common/                     # Shared utilities
```

## Naming Conventions
- **Classes**: PascalCase (e.g., `EmployeeService`, `UserResolver`)
- **Methods**: camelCase (e.g., `getAllActiveEmployees()`, `createEmployee()`)
- **Variables**: camelCase (e.g., `employeeCode`, `departmentId`)
- **Constants**: UPPER_SNAKE_CASE (e.g., `JWT_SECRET`)
- **Database columns**: snake_case (e.g., `created_at`, `updated_at`)

## Entity Design Patterns
- All entities extend `BaseEntity` for audit fields (id, createdAt, updatedAt)
- Use UUID for primary keys with `@GeneratedValue(strategy = GenerationType.AUTO)`
- Implement soft deletes where appropriate
- Use `@EntityListeners(AuditingEntityListener.class)` for audit fields

## Service Layer Patterns
- Define service interfaces with implementation classes (e.g., `EmployeeService` + `EmployeeServiceImpl`)
- Use comprehensive JavaDoc comments for public methods
- Follow CRUD + business logic method naming (create, update, delete, get, search)

## GraphQL Patterns
- Schema-first approach with `.graphqls` files
- Use `@QueryMapping` and `@MutationMapping` annotations
- Implement input validation with Spring Validation
- Custom scalars for Date, DateTime, UUID, Decimal

## Security Patterns
- JWT-based authentication with custom UserPrincipal
- Method-level security with `@PreAuthorize`
- Role-based access control (RBAC)

## Testing Patterns
- Unit tests with Mockito for service layer
- Integration tests with TestContainers for database
- GraphQL tests using GraphQlTester
- Security tests with `@WithMockUser`
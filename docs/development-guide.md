# NEXUS Backend Development Guide

## 📚 Table of Contents

1. [Getting Started](#getting-started)
2. [Development Environment Setup](#development-environment-setup)
3. [Microservices Architecture](#microservices-architecture)
4. [Database Development](#database-development)
5. [GraphQL Development](#graphql-development)
6. [Security Implementation](#security-implementation)
7. [Testing Strategy](#testing-strategy)
8. [Performance Optimization](#performance-optimization)
9. [Deployment Guide](#deployment-guide)
10. [Best Practices](#best-practices)

## 🚀 Getting Started

### Prerequisites Setup

**Java Development Kit**:
```bash
# Install OpenJDK 17 (recommended LTS version)
# On macOS with Homebrew
brew install openjdk@17

# On Ubuntu/Debian
sudo apt install openjdk-17-jdk

# On Windows
# Download from https://adoptium.net/

# Verify installation
java -version
javac -version
```

**Maven Setup**:
```bash
# On macOS with Homebrew
brew install maven

# On Ubuntu/Debian
sudo apt install maven

# On Windows
# Download from https://maven.apache.org/

# Verify installation
mvn -version
```

**PostgreSQL Setup**:
```bash
# On macOS with Homebrew
brew install postgresql@15
brew services start postgresql@15

# On Ubuntu/Debian
sudo apt install postgresql-15 postgresql-contrib

# On Windows
# Download from https://www.postgresql.org/

# Create development database
createdb nexus_hrms_dev
createdb nexus_hrms_test

# Create user
psql -c "CREATE USER nexus_user WITH PASSWORD 'nexus_password';"
psql -c "GRANT ALL PRIVILEGES ON DATABASE nexus_hrms_dev TO nexus_user;"
```

**IDE Configuration (IntelliJ IDEA)**:
```bash
# Required Plugins
- Spring Boot
- Spring Data JPA
- GraphQL
- Database Navigator
- SonarLint
- CheckStyle-IDEA

# Recommended Settings
- Enable annotation processing
- Set Project SDK to Java 17
- Configure Maven integration
- Setup PostgreSQL database connection
```

### Initial Project Setup

```bash
# Clone repository
git clone <repository-url>
cd nexus-backend

# Setup environment variables
cp .env.example .env

# Edit environment variables
DB_HOST=localhost
DB_PORT=5432
DB_NAME=nexus_hrms_dev
DB_USERNAME=nexus_user
DB_PASSWORD=nexus_password

# Build all modules
mvn clean install

# Run database migrations
mvn flyway:migrate -pl nexus-employee-service

# Start services (in separate terminals)
mvn spring-boot:run -pl nexus-gateway
mvn spring-boot:run -pl nexus-employee-service
mvn spring-boot:run -pl nexus-attendance-service
```

## 🏗️ Development Environment Setup

### Development Workflow

**Daily Development Routine**:
```bash
# 1. Pull latest changes
git pull origin develop

# 2. Update dependencies
mvn clean install

# 3. Run database migrations (if any)
mvn flyway:migrate -pl nexus-employee-service

# 4. Start required services
./scripts/start-dev-services.sh

# 5. Run tests
mvn test

# 6. Start development
# Work on specific service
cd nexus-employee-service
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

**Hot Reload Setup**:
```xml
<!-- Add to service pom.xml for hot reload -->
<plugin>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-maven-plugin</artifactId>
    <configuration>
        <addResources>true</addResources>
    </configuration>
</plugin>
```

### Multi-Module Maven Structure

**Parent POM Configuration**:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    
    <groupId>com.systech.nexus</groupId>
    <artifactId>nexus-backend</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>pom</packaging>
    
    <name>NEXUS Backend</name>
    <description>Next-generation HRMS Backend Services</description>
    
    <properties>
        <java.version>17</java.version>
        <spring-boot.version>3.2.0</spring-boot.version>
        <spring-cloud.version>2023.0.0</spring-cloud.version>
        <graphql-java-spring-boot.version>2023.1.0</graphql-java-spring-boot.version>
        <postgresql.version>42.7.0</postgresql.version>
        <flyway.version>9.22.0</flyway.version>
        <testcontainers.version>1.19.0</testcontainers.version>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>
    
    <modules>
        <module>nexus-common</module>
        <module>nexus-gateway</module>
        <module>nexus-employee-service</module>
        <module>nexus-attendance-service</module>
        <module>nexus-leave-service</module>
        <module>nexus-payroll-service</module>
        <module>nexus-admin-service</module>
        <module>nexus-notification-service</module>
        <module>nexus-reporting-service</module>
    </modules>
    
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-dependencies</artifactId>
                <version>${spring-boot.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>${spring-cloud.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
</project>
```

### Service Development Template

**Service POM Structure**:
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>com.systech.nexus</groupId>
        <artifactId>nexus-backend</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>
    
    <artifactId>nexus-employee-service</artifactId>
    <name>Employee Service</name>
    <description>Employee Management Microservice</description>
    
    <dependencies>
        <!-- Common Module -->
        <dependency>
            <groupId>com.systech.nexus</groupId>
            <artifactId>nexus-common</artifactId>
            <version>${project.version}</version>
        </dependency>
        
        <!-- Spring Boot Starters -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-graphql</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        
        <!-- Database -->
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
        </dependency>
        <dependency>
            <groupId>org.flywaydb</groupId>
            <artifactId>flyway-core</artifactId>
        </dependency>
        
        <!-- Testing -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.testcontainers</groupId>
            <artifactId>postgresql</artifactId>
            <scope>test</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.graphql</groupId>
            <artifactId>spring-graphql-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
```

## 🏛️ Microservices Architecture

### Service Design Principles

**Domain-Driven Design (DDD)**:
```java
// Domain Entity Example
@Entity
@Table(name = "employees")
@EntityListeners(AuditingEntityListener.class)
public class Employee extends AuditableEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    @Column(name = "employee_code", unique = true, nullable = false)
    @NotBlank(message = "Employee code is required")
    private String employeeCode;
    
    @Column(name = "first_name", nullable = false)
    @NotBlank(message = "First name is required")
    private String firstName;
    
    @Column(name = "last_name", nullable = false)
    @NotBlank(message = "Last name is required")
    private String lastName;
    
    @Column(name = "email", unique = true, nullable = false)
    @Email(message = "Valid email is required")
    private String email;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private EmployeeStatus status = EmployeeStatus.ACTIVE;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "position_id")
    private Position position;
    
    // Constructors, getters, setters
    public Employee() {}
    
    @Builder
    public Employee(String employeeCode, String firstName, String lastName, 
                   String email, Department department, Position position) {
        this.employeeCode = employeeCode;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.department = department;
        this.position = position;
        this.status = EmployeeStatus.ACTIVE;
    }
    
    // Business methods
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public void activate() {
        this.status = EmployeeStatus.ACTIVE;
    }
    
    public void deactivate() {
        this.status = EmployeeStatus.INACTIVE;
    }
    
    public void terminate() {
        this.status = EmployeeStatus.TERMINATED;
    }
}
```

**Service Layer Implementation**:
```java
@Service
@Transactional
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {
    
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PositionRepository positionRepository;
    private final NotificationService notificationService;
    
    public EmployeeServiceImpl(EmployeeRepository employeeRepository,
                              DepartmentRepository departmentRepository,
                              PositionRepository positionRepository,
                              NotificationService notificationService) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.positionRepository = positionRepository;
        this.notificationService = notificationService;
    }
    
    @Override
    public Page<Employee> findEmployees(EmployeeFilter filter, Pageable pageable) {
        log.debug("Finding employees with filter: {}", filter);
        
        Specification<Employee> spec = EmployeeSpecifications.withFilter(filter);
        return employeeRepository.findAll(spec, pageable);
    }
    
    @Override
    public Employee findById(UUID id) {
        return employeeRepository.findById(id)
            .orElseThrow(() -> new EmployeeNotFoundException(id));
    }
    
    @Override
    public Employee createEmployee(CreateEmployeeInput input) {
        log.info("Creating employee with code: {}", input.getEmployeeCode());
        
        // Validate unique employee code
        if (employeeRepository.existsByEmployeeCode(input.getEmployeeCode())) {
            throw new DuplicateEmployeeCodeException(input.getEmployeeCode());
        }
        
        // Validate email uniqueness
        if (employeeRepository.existsByEmail(input.getEmail())) {
            throw new DuplicateEmailException(input.getEmail());
        }
        
        // Load related entities
        Department department = departmentRepository.findById(input.getDepartmentId())
            .orElseThrow(() -> new DepartmentNotFoundException(input.getDepartmentId()));
            
        Position position = positionRepository.findById(input.getPositionId())
            .orElseThrow(() -> new PositionNotFoundException(input.getPositionId()));
        
        // Create employee
        Employee employee = Employee.builder()
            .employeeCode(input.getEmployeeCode())
            .firstName(input.getFirstName())
            .lastName(input.getLastName())
            .email(input.getEmail())
            .department(department)
            .position(position)
            .build();
        
        Employee savedEmployee = employeeRepository.save(employee);
        
        // Send welcome notification (async)
        notificationService.sendWelcomeNotification(savedEmployee);
        
        log.info("Created employee with ID: {}", savedEmployee.getId());
        return savedEmployee;
    }
    
    @Override
    public Employee updateEmployee(UUID id, UpdateEmployeeInput input) {
        log.info("Updating employee with ID: {}", id);
        
        Employee employee = findById(id);
        
        // Update fields
        employee.setFirstName(input.getFirstName());
        employee.setLastName(input.getLastName());
        employee.setEmail(input.getEmail());
        
        // Update department if changed
        if (!Objects.equals(employee.getDepartment().getId(), input.getDepartmentId())) {
            Department department = departmentRepository.findById(input.getDepartmentId())
                .orElseThrow(() -> new DepartmentNotFoundException(input.getDepartmentId()));
            employee.setDepartment(department);
        }
        
        // Update position if changed
        if (!Objects.equals(employee.getPosition().getId(), input.getPositionId())) {
            Position position = positionRepository.findById(input.getPositionId())
                .orElseThrow(() -> new PositionNotFoundException(input.getPositionId()));
            employee.setPosition(position);
        }
        
        Employee updatedEmployee = employeeRepository.save(employee);
        
        log.info("Updated employee with ID: {}", updatedEmployee.getId());
        return updatedEmployee;
    }
    
    @Override
    public void deleteEmployee(UUID id) {
        log.info("Deleting employee with ID: {}", id);
        
        Employee employee = findById(id);
        
        // Soft delete
        employee.terminate();
        employeeRepository.save(employee);
        
        log.info("Deleted employee with ID: {}", id);
    }
}
```

### Repository Layer with Specifications

**JPA Repository**:
```java
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID>, 
                                           JpaSpecificationExecutor<Employee> {
    
    boolean existsByEmployeeCode(String employeeCode);
    
    boolean existsByEmail(String email);
    
    Optional<Employee> findByEmployeeCode(String employeeCode);
    
    Optional<Employee> findByEmail(String email);
    
    @Query("SELECT e FROM Employee e WHERE e.status = :status")
    List<Employee> findByStatus(@Param("status") EmployeeStatus status);
    
    @Query("SELECT e FROM Employee e JOIN e.department d WHERE d.id = :departmentId")
    List<Employee> findByDepartmentId(@Param("departmentId") UUID departmentId);
    
    @Modifying
    @Query("UPDATE Employee e SET e.status = :status WHERE e.id = :id")
    void updateStatus(@Param("id") UUID id, @Param("status") EmployeeStatus status);
}
```

**Specification for Dynamic Queries**:
```java
public class EmployeeSpecifications {
    
    public static Specification<Employee> withFilter(EmployeeFilter filter) {
        return Specification.where(hasStatus(filter.getStatus()))
                           .and(hasDepartment(filter.getDepartmentId()))
                           .and(hasSearchTerm(filter.getSearchTerm()))
                           .and(isActive());
    }
    
    private static Specification<Employee> hasStatus(EmployeeStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }
    
    private static Specification<Employee> hasDepartment(UUID departmentId) {
        return (root, query, criteriaBuilder) -> {
            if (departmentId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("department").get("id"), departmentId);
        };
    }
    
    private static Specification<Employee> hasSearchTerm(String searchTerm) {
        return (root, query, criteriaBuilder) -> {
            if (searchTerm == null || searchTerm.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            
            String likePattern = "%" + searchTerm.toLowerCase() + "%";
            return criteriaBuilder.or(
                criteriaBuilder.like(criteriaBuilder.lower(root.get("firstName")), likePattern),
                criteriaBuilder.like(criteriaBuilder.lower(root.get("lastName")), likePattern),
                criteriaBuilder.like(criteriaBuilder.lower(root.get("email")), likePattern),
                criteriaBuilder.like(criteriaBuilder.lower(root.get("employeeCode")), likePattern)
            );
        };
    }
    
    private static Specification<Employee> isActive() {
        return (root, query, criteriaBuilder) -> 
            criteriaBuilder.notEqual(root.get("status"), EmployeeStatus.DELETED);
    }
}
```

## 🗄️ Database Development

### Flyway Migration Scripts

**Create Initial Tables**:
```sql
-- V1__Create_employee_tables.sql
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Departments table
CREATE TABLE departments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL UNIQUE,
    code VARCHAR(20) NOT NULL UNIQUE,
    description TEXT,
    manager_id UUID,
    parent_department_id UUID,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100)
);

-- Positions table
CREATE TABLE positions (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    title VARCHAR(100) NOT NULL,
    code VARCHAR(20) NOT NULL UNIQUE,
    description TEXT,
    department_id UUID NOT NULL,
    level_id UUID,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    FOREIGN KEY (department_id) REFERENCES departments(id)
);

-- Employees table
CREATE TABLE employees (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    employee_code VARCHAR(20) NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone_number VARCHAR(20),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    hire_date DATE,
    termination_date DATE,
    department_id UUID,
    position_id UUID,
    manager_id UUID,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    FOREIGN KEY (department_id) REFERENCES departments(id),
    FOREIGN KEY (position_id) REFERENCES positions(id),
    FOREIGN KEY (manager_id) REFERENCES employees(id),
    CONSTRAINT chk_employee_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'TERMINATED', 'DELETED'))
);

-- Add foreign key for department manager
ALTER TABLE departments 
ADD CONSTRAINT fk_department_manager 
FOREIGN KEY (manager_id) REFERENCES employees(id);

-- Add foreign key for parent department
ALTER TABLE departments 
ADD CONSTRAINT fk_parent_department 
FOREIGN KEY (parent_department_id) REFERENCES departments(id);

-- Create indexes for performance
CREATE INDEX idx_employees_employee_code ON employees(employee_code);
CREATE INDEX idx_employees_email ON employees(email);
CREATE INDEX idx_employees_status ON employees(status);
CREATE INDEX idx_employees_department_id ON employees(department_id);
CREATE INDEX idx_employees_position_id ON employees(position_id);
CREATE INDEX idx_employees_manager_id ON employees(manager_id);
CREATE INDEX idx_employees_created_at ON employees(created_at);

CREATE INDEX idx_departments_code ON departments(code);
CREATE INDEX idx_positions_code ON positions(code);
CREATE INDEX idx_positions_department_id ON positions(department_id);
```

**Insert Sample Data**:
```sql
-- V2__Insert_sample_data.sql

-- Insert sample departments
INSERT INTO departments (id, name, code, description) VALUES
(uuid_generate_v4(), 'Engineering', 'ENG', 'Software development and technology'),
(uuid_generate_v4(), 'Human Resources', 'HR', 'People operations and talent management'),
(uuid_generate_v4(), 'Sales', 'SALES', 'Revenue generation and customer acquisition'),
(uuid_generate_v4(), 'Marketing', 'MKT', 'Brand promotion and market analysis'),
(uuid_generate_v4(), 'Finance', 'FIN', 'Financial planning and accounting');

-- Insert sample positions
INSERT INTO positions (id, title, code, description, department_id) 
SELECT 
    uuid_generate_v4(),
    'Software Engineer',
    'SWE',
    'Develops and maintains software applications',
    d.id
FROM departments d WHERE d.code = 'ENG';

INSERT INTO positions (id, title, code, description, department_id) 
SELECT 
    uuid_generate_v4(),
    'HR Manager',
    'HRM',
    'Manages human resources operations',
    d.id
FROM departments d WHERE d.code = 'HR';

INSERT INTO positions (id, title, code, description, department_id) 
SELECT 
    uuid_generate_v4(),
    'Sales Representative',
    'SREP',
    'Sells products and services to customers',
    d.id
FROM departments d WHERE d.code = 'SALES';

-- Insert sample employees
INSERT INTO employees (employee_code, first_name, last_name, email, hire_date, department_id, position_id)
SELECT 
    'EMP001',
    'John',
    'Doe',
    'john.doe@company.com',
    CURRENT_DATE - INTERVAL '2 years',
    d.id,
    p.id
FROM departments d, positions p 
WHERE d.code = 'ENG' AND p.code = 'SWE';

INSERT INTO employees (employee_code, first_name, last_name, email, hire_date, department_id, position_id)
SELECT 
    'EMP002',
    'Jane',
    'Smith',
    'jane.smith@company.com',
    CURRENT_DATE - INTERVAL '1 year',
    d.id,
    p.id
FROM departments d, positions p 
WHERE d.code = 'HR' AND p.code = 'HRM';
```

### Database Configuration

**Application Properties**:
```yaml
# application-dev.yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/nexus_hrms_dev
    username: ${DB_USERNAME:nexus_user}
    password: ${DB_PASSWORD:nexus_password}
    driver-class-name: org.postgresql.Driver
    hikari:
      pool-name: NexusHikariPool
      maximum-pool-size: 20
      minimum-idle: 5
      idle-timeout: 300000
      max-lifetime: 1200000
      connection-timeout: 20000
      leak-detection-threshold: 60000
      
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
        use_sql_comments: true
        jdbc:
          batch_size: 20
        order_inserts: true
        order_updates: true
        
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true
    validate-on-migrate: true
    clean-disabled: true
    
logging:
  level:
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```

## 🔌 GraphQL Development

### Schema Design

**Employee GraphQL Schema**:
```graphql
# schema.graphql

# Scalars
scalar DateTime
scalar UUID

# Employee Types
type Employee {
    id: ID!
    employeeCode: String!
    firstName: String!
    lastName: String!
    fullName: String!
    email: String!
    phoneNumber: String
    status: EmployeeStatus!
    hireDate: DateTime
    terminationDate: DateTime
    department: Department
    position: Position
    manager: Employee
    directReports: [Employee!]!
    createdAt: DateTime!
    updatedAt: DateTime!
}

enum EmployeeStatus {
    ACTIVE
    INACTIVE
    TERMINATED
    DELETED
}

type Department {
    id: ID!
    name: String!
    code: String!
    description: String
    manager: Employee
    parentDepartment: Department
    childDepartments: [Department!]!
    employees: [Employee!]!
    employeeCount: Int!
}

type Position {
    id: ID!
    title: String!
    code: String!
    description: String
    department: Department!
    employees: [Employee!]!
}

# Input Types
input CreateEmployeeInput {
    employeeCode: String!
    firstName: String!
    lastName: String!
    email: String!
    phoneNumber: String
    hireDate: DateTime
    departmentId: ID!
    positionId: ID!
    managerId: ID
}

input UpdateEmployeeInput {
    firstName: String
    lastName: String
    email: String
    phoneNumber: String
    departmentId: ID
    positionId: ID
    managerId: ID
}

input EmployeeFilter {
    status: EmployeeStatus
    departmentId: ID
    positionId: ID
    managerId: ID
    searchTerm: String
    hiredAfter: DateTime
    hiredBefore: DateTime
}

input PaginationInput {
    page: Int = 0
    size: Int = 10
    sort: String = "createdAt"
    direction: SortDirection = DESC
}

enum SortDirection {
    ASC
    DESC
}

# Connection Types for Pagination
type EmployeeConnection {
    edges: [EmployeeEdge!]!
    pageInfo: PageInfo!
    totalCount: Int!
}

type EmployeeEdge {
    node: Employee!
    cursor: String!
}

type PageInfo {
    hasNextPage: Boolean!
    hasPreviousPage: Boolean!
    startCursor: String
    endCursor: String
}

# Queries
type Query {
    employees(filter: EmployeeFilter, pagination: PaginationInput): EmployeeConnection!
    employee(id: ID!): Employee
    employeeByCode(code: String!): Employee
    employeeByEmail(email: String!): Employee
    
    departments: [Department!]!
    department(id: ID!): Department
    
    positions(departmentId: ID): [Position!]!
    position(id: ID!): Position
}

# Mutations
type Mutation {
    createEmployee(input: CreateEmployeeInput!): Employee!
    updateEmployee(id: ID!, input: UpdateEmployeeInput!): Employee!
    deleteEmployee(id: ID!): Boolean!
    
    activateEmployee(id: ID!): Employee!
    deactivateEmployee(id: ID!): Employee!
    terminateEmployee(id: ID!): Employee!
}

# Subscriptions
type Subscription {
    employeeCreated: Employee!
    employeeUpdated: Employee!
    employeeDeleted: ID!
}
```

### GraphQL Controller Implementation

**Employee GraphQL Controller**:
```java
@Controller
@Slf4j
public class EmployeeGraphQLController {
    
    private final EmployeeService employeeService;
    private final DepartmentService departmentService;
    private final PositionService positionService;
    
    public EmployeeGraphQLController(EmployeeService employeeService,
                                   DepartmentService departmentService,
                                   PositionService positionService) {
        this.employeeService = employeeService;
        this.departmentService = departmentService;
        this.positionService = positionService;
    }
    
    // Queries
    @QueryMapping
    public EmployeeConnection employees(@Argument EmployeeFilter filter,
                                      @Argument PaginationInput pagination) {
        log.debug("Fetching employees with filter: {} and pagination: {}", filter, pagination);
        
        Pageable pageable = createPageable(pagination);
        Page<Employee> employeePage = employeeService.findEmployees(filter, pageable);
        
        return EmployeeConnection.builder()
            .edges(createEdges(employeePage.getContent()))
            .pageInfo(createPageInfo(employeePage))
            .totalCount((int) employeePage.getTotalElements())
            .build();
    }
    
    @QueryMapping
    public Employee employee(@Argument UUID id) {
        log.debug("Fetching employee with ID: {}", id);
        return employeeService.findById(id);
    }
    
    @QueryMapping
    public Employee employeeByCode(@Argument String code) {
        log.debug("Fetching employee with code: {}", code);
        return employeeService.findByEmployeeCode(code);
    }
    
    @QueryMapping
    public Employee employeeByEmail(@Argument String email) {
        log.debug("Fetching employee with email: {}", email);
        return employeeService.findByEmail(email);
    }
    
    @QueryMapping
    public List<Department> departments() {
        log.debug("Fetching all departments");
        return departmentService.findAll();
    }
    
    @QueryMapping
    public Department department(@Argument UUID id) {
        log.debug("Fetching department with ID: {}", id);
        return departmentService.findById(id);
    }
    
    @QueryMapping
    public List<Position> positions(@Argument UUID departmentId) {
        log.debug("Fetching positions for department ID: {}", departmentId);
        return positionService.findByDepartmentId(departmentId);
    }
    
    // Mutations
    @MutationMapping
    @PreAuthorize("hasAuthority('EMPLOYEE_CREATE')")
    public Employee createEmployee(@Argument CreateEmployeeInput input,
                                 Authentication authentication) {
        log.info("Creating employee with code: {} by user: {}", 
                input.getEmployeeCode(), authentication.getName());
        return employeeService.createEmployee(input);
    }
    
    @MutationMapping
    @PreAuthorize("hasAuthority('EMPLOYEE_UPDATE')")
    public Employee updateEmployee(@Argument UUID id,
                                 @Argument UpdateEmployeeInput input,
                                 Authentication authentication) {
        log.info("Updating employee with ID: {} by user: {}", 
                id, authentication.getName());
        return employeeService.updateEmployee(id, input);
    }
    
    @MutationMapping
    @PreAuthorize("hasAuthority('EMPLOYEE_DELETE')")
    public Boolean deleteEmployee(@Argument UUID id,
                                Authentication authentication) {
        log.info("Deleting employee with ID: {} by user: {}", 
                id, authentication.getName());
        employeeService.deleteEmployee(id);
        return true;
    }
    
    @MutationMapping
    @PreAuthorize("hasAuthority('EMPLOYEE_UPDATE')")
    public Employee activateEmployee(@Argument UUID id,
                                   Authentication authentication) {
        log.info("Activating employee with ID: {} by user: {}", 
                id, authentication.getName());
        return employeeService.activateEmployee(id);
    }
    
    // Field Resolvers
    @SchemaMapping(typeName = "Employee", field = "fullName")
    public String fullName(Employee employee) {
        return employee.getFullName();
    }
    
    @SchemaMapping(typeName = "Employee", field = "directReports")
    public List<Employee> directReports(Employee employee) {
        return employeeService.findDirectReports(employee.getId());
    }
    
    @SchemaMapping(typeName = "Department", field = "employeeCount")
    public Integer employeeCount(Department department) {
        return employeeService.countByDepartmentId(department.getId());
    }
    
    // Data Loaders for N+1 Problem Prevention
    @SchemaMapping(typeName = "Employee", field = "department")
    public CompletableFuture<Department> department(Employee employee, 
                                                  DataLoader<UUID, Department> departmentLoader) {
        return departmentLoader.load(employee.getDepartment().getId());
    }
    
    @SchemaMapping(typeName = "Employee", field = "position")
    public CompletableFuture<Position> position(Employee employee,
                                              DataLoader<UUID, Position> positionLoader) {
        return positionLoader.load(employee.getPosition().getId());
    }
    
    // Utility methods
    private Pageable createPageable(PaginationInput pagination) {
        if (pagination == null) {
            return PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
        }
        
        Sort.Direction direction = pagination.getDirection() == SortDirection.ASC 
            ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = Sort.by(direction, pagination.getSort());
        
        return PageRequest.of(pagination.getPage(), pagination.getSize(), sort);
    }
    
    private List<EmployeeEdge> createEdges(List<Employee> employees) {
        return employees.stream()
            .map(employee -> EmployeeEdge.builder()
                .node(employee)
                .cursor(Base64.getEncoder().encodeToString(employee.getId().toString().getBytes()))
                .build())
            .collect(Collectors.toList());
    }
    
    private PageInfo createPageInfo(Page<Employee> page) {
        return PageInfo.builder()
            .hasNextPage(page.hasNext())
            .hasPreviousPage(page.hasPrevious())
            .startCursor(page.hasContent() ? 
                Base64.getEncoder().encodeToString(page.getContent().get(0).getId().toString().getBytes()) : null)
            .endCursor(page.hasContent() ? 
                Base64.getEncoder().encodeToString(page.getContent().get(page.getContent().size() - 1).getId().toString().getBytes()) : null)
            .build();
    }
}
```

### Data Loader Configuration

**Preventing N+1 Queries**:
```java
@Configuration
public class DataLoaderConfiguration {
    
    @Bean
    public DataLoaderRegistry dataLoaderRegistry(DepartmentService departmentService,
                                               PositionService positionService) {
        DataLoaderRegistry registry = new DataLoaderRegistry();
        
        // Department Data Loader
        DataLoader<UUID, Department> departmentLoader = DataLoader.newMappedDataLoader(
            (Set<UUID> ids) -> {
                List<Department> departments = departmentService.findByIds(ids);
                return departments.stream()
                    .collect(Collectors.toMap(Department::getId, Function.identity()));
            }
        );
        registry.register("departmentLoader", departmentLoader);
        
        // Position Data Loader
        DataLoader<UUID, Position> positionLoader = DataLoader.newMappedDataLoader(
            (Set<UUID> ids) -> {
                List<Position> positions = positionService.findByIds(ids);
                return positions.stream()
                    .collect(Collectors.toMap(Position::getId, Function.identity()));
            }
        );
        registry.register("positionLoader", positionLoader);
        
        return registry;
    }
}
```

## 🔒 Security Implementation

### Security Configuration

**JWT Security Setup**:
```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@Slf4j
public class SecurityConfig {
    
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAccessDeniedHandler jwtAccessDeniedHandler;
    
    public SecurityConfig(JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint,
                         JwtAccessDeniedHandler jwtAccessDeniedHandler) {
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
        this.jwtAccessDeniedHandler = jwtAccessDeniedHandler;
    }
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                
            .authorizeHttpRequests(authz -> authz
                // Public endpoints
                .requestMatchers("/graphql/public/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers("/actuator/info").permitAll()
                .requestMatchers("/swagger-ui/**").permitAll()
                .requestMatchers("/v3/api-docs/**").permitAll()
                
                // GraphQL endpoints
                .requestMatchers("/graphql").authenticated()
                .requestMatchers("/graphiql").hasAuthority("ADMIN")
                
                // All other requests
                .anyRequest().authenticated())
                
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt
                    .jwtDecoder(jwtDecoder())
                    .jwtAuthenticationConverter(jwtAuthenticationConverter())))
                    
            .exceptionHandling(exceptions -> exceptions
                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                .accessDeniedHandler(jwtAccessDeniedHandler));
        
        return http.build();
    }
    
    @Bean
    public JwtDecoder jwtDecoder() {
        String jwkSetUri = "http://localhost:8080/auth/realms/nexus/protocol/openid-connect/certs";
        return NimbusJwtDecoder.withJwkSetUri(jwkSetUri)
            .jwsAlgorithm(SignatureAlgorithm.RS256)
            .build();
    }
    
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
        authoritiesConverter.setAuthorityPrefix("ROLE_");
        authoritiesConverter.setAuthoritiesClaimName("roles");
        
        JwtAuthenticationConverter authenticationConverter = new JwtAuthenticationConverter();
        authenticationConverter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
        authenticationConverter.setPrincipalClaimName("preferred_username");
        
        return authenticationConverter;
    }
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }
}
```

### Method-Level Security

**Service Method Security**:
```java
@Service
@Transactional
@PreAuthorize("hasRole('ADMIN') or hasRole('HR_MANAGER')")
public class EmployeeServiceImpl implements EmployeeService {
    
    @Override
    @PreAuthorize("hasAuthority('EMPLOYEE_READ') or @securityService.canViewEmployee(#id)")
    public Employee findById(UUID id) {
        return employeeRepository.findById(id)
            .orElseThrow(() -> new EmployeeNotFoundException(id));
    }
    
    @Override
    @PreAuthorize("hasAuthority('EMPLOYEE_CREATE')")
    public Employee createEmployee(CreateEmployeeInput input) {
        // Implementation
    }
    
    @Override
    @PreAuthorize("hasAuthority('EMPLOYEE_UPDATE') or @securityService.canUpdateEmployee(#id)")
    public Employee updateEmployee(UUID id, UpdateEmployeeInput input) {
        // Implementation
    }
    
    @Override
    @PreAuthorize("hasAuthority('EMPLOYEE_DELETE')")
    public void deleteEmployee(UUID id) {
        // Implementation
    }
}

@Service
public class SecurityService {
    
    public boolean canViewEmployee(UUID employeeId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUser = auth.getName();
        
        // Logic to determine if current user can view the employee
        // e.g., managers can view their direct reports
        return true;
    }
    
    public boolean canUpdateEmployee(UUID employeeId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentUser = auth.getName();
        
        // Logic to determine if current user can update the employee
        return true;
    }
}
```

## 🧪 Testing Strategy

### Unit Testing

**Service Layer Tests**:
```java
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    
    @Mock
    private EmployeeRepository employeeRepository;
    
    @Mock
    private DepartmentRepository departmentRepository;
    
    @Mock
    private PositionRepository positionRepository;
    
    @Mock
    private NotificationService notificationService;
    
    @InjectMocks
    private EmployeeServiceImpl employeeService;
    
    @Test
    void shouldCreateEmployeeSuccessfully() {
        // Given
        CreateEmployeeInput input = CreateEmployeeInput.builder()
            .employeeCode("EMP001")
            .firstName("John")
            .lastName("Doe")
            .email("john.doe@company.com")
            .departmentId(UUID.randomUUID())
            .positionId(UUID.randomUUID())
            .build();
            
        Department department = new Department();
        department.setId(input.getDepartmentId());
        
        Position position = new Position();
        position.setId(input.getPositionId());
        
        Employee savedEmployee = Employee.builder()
            .id(UUID.randomUUID())
            .employeeCode("EMP001")
            .firstName("John")
            .lastName("Doe")
            .email("john.doe@company.com")
            .department(department)
            .position(position)
            .status(EmployeeStatus.ACTIVE)
            .build();
        
        when(employeeRepository.existsByEmployeeCode(input.getEmployeeCode())).thenReturn(false);
        when(employeeRepository.existsByEmail(input.getEmail())).thenReturn(false);
        when(departmentRepository.findById(input.getDepartmentId())).thenReturn(Optional.of(department));
        when(positionRepository.findById(input.getPositionId())).thenReturn(Optional.of(position));
        when(employeeRepository.save(any(Employee.class))).thenReturn(savedEmployee);
        
        // When
        Employee result = employeeService.createEmployee(input);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getEmployeeCode()).isEqualTo("EMP001");
        assertThat(result.getFirstName()).isEqualTo("John");
        assertThat(result.getLastName()).isEqualTo("Doe");
        assertThat(result.getStatus()).isEqualTo(EmployeeStatus.ACTIVE);
        
        verify(employeeRepository).existsByEmployeeCode("EMP001");
        verify(employeeRepository).existsByEmail("john.doe@company.com");
        verify(employeeRepository).save(any(Employee.class));
        verify(notificationService).sendWelcomeNotification(savedEmployee);
    }
    
    @Test
    void shouldThrowExceptionWhenEmployeeCodeExists() {
        // Given
        CreateEmployeeInput input = CreateEmployeeInput.builder()
            .employeeCode("EMP001")
            .firstName("John")
            .lastName("Doe")
            .email("john.doe@company.com")
            .departmentId(UUID.randomUUID())
            .positionId(UUID.randomUUID())
            .build();
            
        when(employeeRepository.existsByEmployeeCode(input.getEmployeeCode())).thenReturn(true);
        
        // When & Then
        assertThatThrownBy(() -> employeeService.createEmployee(input))
            .isInstanceOf(DuplicateEmployeeCodeException.class)
            .hasMessageContaining("EMP001");
        
        verify(employeeRepository).existsByEmployeeCode("EMP001");
        verifyNoMoreInteractions(employeeRepository);
    }
}
```

### Integration Testing with TestContainers

**Integration Test Configuration**:
```java
@SpringBootTest
@Testcontainers
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:tc:postgresql:15:///testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
class EmployeeServiceIntegrationTest {
    
    @Container
    static PostgreSQLContainer<?> postgresContainer = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test");
    
    @Autowired
    private EmployeeService employeeService;
    
    @Autowired
    private DepartmentRepository departmentRepository;
    
    @Autowired
    private PositionRepository positionRepository;
    
    @Autowired
    private TestEntityManager testEntityManager;
    
    @Test
    @Transactional
    @Rollback
    void shouldCreateAndRetrieveEmployee() {
        // Given
        Department department = new Department();
        department.setName("Engineering");
        department.setCode("ENG");
        department = departmentRepository.save(department);
        
        Position position = new Position();
        position.setTitle("Software Engineer");
        position.setCode("SWE");
        position.setDepartment(department);
        position = positionRepository.save(position);
        
        CreateEmployeeInput input = CreateEmployeeInput.builder()
            .employeeCode("EMP001")
            .firstName("John")
            .lastName("Doe")
            .email("john.doe@company.com")
            .departmentId(department.getId())
            .positionId(position.getId())
            .build();
        
        // When
        Employee createdEmployee = employeeService.createEmployee(input);
        testEntityManager.flush();
        testEntityManager.clear();
        
        Employee retrievedEmployee = employeeService.findById(createdEmployee.getId());
        
        // Then
        assertThat(retrievedEmployee).isNotNull();
        assertThat(retrievedEmployee.getEmployeeCode()).isEqualTo("EMP001");
        assertThat(retrievedEmployee.getFirstName()).isEqualTo("John");
        assertThat(retrievedEmployee.getDepartment().getName()).isEqualTo("Engineering");
        assertThat(retrievedEmployee.getPosition().getTitle()).isEqualTo("Software Engineer");
    }
}
```

### GraphQL Testing

**GraphQL Controller Tests**:
```java
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:tc:postgresql:15:///testdb"
})
@WithMockUser(authorities = {"EMPLOYEE_READ", "EMPLOYEE_CREATE"})
class EmployeeGraphQLControllerTest {
    
    @Autowired
    private GraphQlTester graphQlTester;
    
    @MockBean
    private EmployeeService employeeService;
    
    @Test
    void shouldFetchEmployeeById() {
        // Given
        UUID employeeId = UUID.randomUUID();
        Employee employee = Employee.builder()
            .id(employeeId)
            .employeeCode("EMP001")
            .firstName("John")
            .lastName("Doe")
            .email("john.doe@company.com")
            .status(EmployeeStatus.ACTIVE)
            .build();
            
        when(employeeService.findById(employeeId)).thenReturn(employee);
        
        // When & Then
        graphQlTester
            .document("""
                query GetEmployee($id: ID!) {
                    employee(id: $id) {
                        id
                        employeeCode
                        firstName
                        lastName
                        email
                        status
                        fullName
                    }
                }
                """)
            .variable("id", employeeId.toString())
            .execute()
            .path("employee")
            .entity(Employee.class)
            .satisfies(result -> {
                assertThat(result.getId()).isEqualTo(employeeId);
                assertThat(result.getEmployeeCode()).isEqualTo("EMP001");
                assertThat(result.getFirstName()).isEqualTo("John");
                assertThat(result.getLastName()).isEqualTo("Doe");
                assertThat(result.getFullName()).isEqualTo("John Doe");
            });
    }
    
    @Test
    void shouldCreateEmployee() {
        // Given
        CreateEmployeeInput input = CreateEmployeeInput.builder()
            .employeeCode("EMP002")
            .firstName("Jane")
            .lastName("Smith")
            .email("jane.smith@company.com")
            .departmentId(UUID.randomUUID())
            .positionId(UUID.randomUUID())
            .build();
            
        Employee createdEmployee = Employee.builder()
            .id(UUID.randomUUID())
            .employeeCode("EMP002")
            .firstName("Jane")
            .lastName("Smith")
            .email("jane.smith@company.com")
            .status(EmployeeStatus.ACTIVE)
            .build();
            
        when(employeeService.createEmployee(any(CreateEmployeeInput.class)))
            .thenReturn(createdEmployee);
        
        // When & Then
        graphQlTester
            .document("""
                mutation CreateEmployee($input: CreateEmployeeInput!) {
                    createEmployee(input: $input) {
                        id
                        employeeCode
                        firstName
                        lastName
                        email
                        status
                    }
                }
                """)
            .variable("input", Map.of(
                "employeeCode", "EMP002",
                "firstName", "Jane",
                "lastName", "Smith",
                "email", "jane.smith@company.com",
                "departmentId", input.getDepartmentId().toString(),
                "positionId", input.getPositionId().toString()
            ))
            .execute()
            .path("createEmployee")
            .entity(Employee.class)
            .satisfies(result -> {
                assertThat(result.getEmployeeCode()).isEqualTo("EMP002");
                assertThat(result.getFirstName()).isEqualTo("Jane");
                assertThat(result.getStatus()).isEqualTo(EmployeeStatus.ACTIVE);
            });
    }
}
```

---

This comprehensive development guide provides the foundation for building robust, scalable, and maintainable microservices in the NEXUS backend system. Continue with the remaining documentation files for complete coverage of all development aspects.
# NEXUS Backend - Spring Boot 3.x + PostgreSQL + GraphQL

## 🚀 Overview

This is the **NEXUS Backend** - a modern, enterprise-grade microservices architecture for the next-generation HRMS system. Built with Spring Boot 3.x, PostgreSQL, and GraphQL for scalable, maintainable, and high-performance backend services.

## 🏗️ Architecture

- **Framework**: Spring Boot 3.x with Java 17+
- **Database**: PostgreSQL 15+ with connection pooling
- **API Layer**: GraphQL with GraphQL Java Spring Boot Starter
- **Architecture**: Microservices with API Gateway
- **Security**: Spring Security with JWT tokens
- **Testing**: JUnit 5 + TestContainers + MockMvc
- **Build Tool**: Maven 3.9+ with multi-module structure
- **Containerization**: Podman for development and deployment

## 📋 Prerequisites

### Required Software
- **Java**: OpenJDK 17+ (LTS recommended)
- **Maven**: 3.9.0 or higher
- **PostgreSQL**: 15.0 or higher
- **Podman**: 4.0+ (preferred over Docker)
- **Git**: 2.34.0 or higher
- **IDE**: IntelliJ IDEA Ultimate (recommended)

### Development Tools Verification
```bash
# Check Java version
java -version  # Should be Java 17+

# Check Maven version
mvn -version   # Should be 3.9.0+

# Check PostgreSQL
psql --version # Should be PostgreSQL 15+

# Check Podman
podman --version # Should be 4.0+
```

## 🚀 Quick Start

### 1. Environment Setup
```bash
# Clone the repository
git clone <repository-url>
cd nexus-backend

# Setup PostgreSQL database
createdb nexus_hrms_dev
createdb nexus_hrms_test

# Copy environment configuration
cp .env.example .env

# Install dependencies and build
mvn clean install

# Start all services
mvn spring-boot:run -pl nexus-gateway
```

### 2. Development Scripts
```bash
# Build all modules
mvn clean compile

# Run tests
mvn test

# Run integration tests
mvn verify

# Start specific service
mvn spring-boot:run -pl nexus-employee-service

# Build Docker/Podman images
mvn spring-boot:build-image

# Run with Podman Compose
podman-compose up -d
```

## 📁 Project Structure

```
nexus-backend/
├── nexus-gateway/                    # API Gateway (Spring Cloud Gateway)
│   ├── src/main/java/
│   │   └── com/systech/nexus/gateway/
│   │       ├── NexusGatewayApplication.java
│   │       ├── config/
│   │       │   ├── GatewayConfig.java
│   │       │   ├── SecurityConfig.java
│   │       │   └── CorsConfig.java
│   │       ├── filter/
│   │       │   ├── AuthenticationFilter.java
│   │       │   └── LoggingFilter.java
│   │       └── routes/
│   │           └── RouteConfiguration.java
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── bootstrap.yml
│   └── pom.xml
├── nexus-employee-service/           # Employee Management Microservice
│   ├── src/main/java/
│   │   └── com/systech/nexus/employee/
│   │       ├── EmployeeServiceApplication.java
│   │       ├── controller/
│   │       │   └── EmployeeGraphQLController.java
│   │       ├── service/
│   │       │   ├── EmployeeService.java
│   │       │   └── EmployeeServiceImpl.java
│   │       ├── repository/
│   │       │   ├── EmployeeRepository.java
│   │       │   └── DepartmentRepository.java
│   │       ├── model/
│   │       │   ├── Employee.java
│   │       │   ├── Department.java
│   │       │   └── Position.java
│   │       ├── dto/
│   │       │   ├── EmployeeInput.java
│   │       │   ├── EmployeeResponse.java
│   │       │   └── EmployeeFilter.java
│   │       ├── config/
│   │       │   ├── DatabaseConfig.java
│   │       │   ├── GraphQLConfig.java
│   │       │   └── SecurityConfig.java
│   │       └── exception/
│   │           ├── EmployeeNotFoundException.java
│   │           └── GlobalExceptionHandler.java
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   ├── schema.graphql
│   │   └── db/migration/
│   │       ├── V1__Create_employee_tables.sql
│   │       └── V2__Insert_sample_data.sql
│   └── pom.xml
├── nexus-attendance-service/         # Attendance Management Microservice
│   ├── src/main/java/
│   │   └── com/systech/nexus/attendance/
│   │       ├── AttendanceServiceApplication.java
│   │       ├── controller/
│   │       │   └── AttendanceGraphQLController.java
│   │       ├── service/
│   │       │   ├── AttendanceService.java
│   │       │   ├── BiometricIntegrationService.java
│   │       │   └── ShiftManagementService.java
│   │       ├── repository/
│   │       │   ├── AttendanceRepository.java
│   │       │   ├── ShiftRepository.java
│   │       │   └── BiometricEventRepository.java
│   │       ├── model/
│   │       │   ├── Attendance.java
│   │       │   ├── Shift.java
│   │       │   ├── BiometricEvent.java
│   │       │   └── Holiday.java
│   │       └── integration/
│   │           ├── BiometricDeviceClient.java
│   │           └── RealTimeEventProcessor.java
│   └── pom.xml
├── nexus-leave-service/              # Leave Management Microservice
│   ├── src/main/java/
│   │   └── com/systech/nexus/leave/
│   │       ├── LeaveServiceApplication.java
│   │       ├── controller/
│   │       │   └── LeaveGraphQLController.java
│   │       ├── service/
│   │       │   ├── LeaveService.java
│   │       │   ├── ApprovalWorkflowService.java
│   │       │   └── LeaveBalanceService.java
│   │       ├── repository/
│   │       │   ├── LeaveApplicationRepository.java
│   │       │   ├── LeaveTypeRepository.java
│   │       │   └── ApprovalHistoryRepository.java
│   │       ├── model/
│   │       │   ├── LeaveApplication.java
│   │       │   ├── LeaveType.java
│   │       │   ├── LeaveBalance.java
│   │       │   └── ApprovalHistory.java
│   │       └── workflow/
│   │           ├── ApprovalWorkflowEngine.java
│   │           └── NotificationService.java
│   └── pom.xml
├── nexus-payroll-service/            # Payroll Management Microservice
│   ├── src/main/java/
│   │   └── com/systech/nexus/payroll/
│   │       ├── PayrollServiceApplication.java
│   │       ├── controller/
│   │       │   └── PayrollGraphQLController.java
│   │       ├── service/
│   │       │   ├── PayrollService.java
│   │       │   ├── SalaryCalculationService.java
│   │       │   ├── TaxCalculationService.java
│   │       │   └── PayslipGenerationService.java
│   │       ├── repository/
│   │       │   ├── PayrollRepository.java
│   │       │   ├── SalaryTemplateRepository.java
│   │       │   └── TaxConfigurationRepository.java
│   │       ├── model/
│   │       │   ├── Payroll.java
│   │       │   ├── SalaryTemplate.java
│   │       │   ├── PayrollComponent.java
│   │       │   └── TaxConfiguration.java
│   │       └── calculation/
│   │           ├── SalaryCalculator.java
│   │           ├── TaxCalculator.java
│   │           └── DeductionCalculator.java
│   └── pom.xml
├── nexus-admin-service/              # Admin & Configuration Microservice
│   ├── src/main/java/
│   │   └── com/systech/nexus/admin/
│   │       ├── AdminServiceApplication.java
│   │       ├── controller/
│   │       │   ├── UserGraphQLController.java
│   │       │   └── ConfigurationGraphQLController.java
│   │       ├── service/
│   │       │   ├── UserManagementService.java
│   │       │   ├── RolePermissionService.java
│   │       │   └── SystemConfigurationService.java
│   │       ├── repository/
│   │       │   ├── UserRepository.java
│   │       │   ├── RoleRepository.java
│   │       │   └── PermissionRepository.java
│   │       ├── model/
│   │       │   ├── User.java
│   │       │   ├── Role.java
│   │       │   ├── Permission.java
│   │       │   └── SystemConfiguration.java
│   │       └── security/
│   │           ├── JwtTokenProvider.java
│   │           ├── AuthenticationService.java
│   │           └── AuthorizationService.java
│   └── pom.xml
├── nexus-notification-service/       # Notification & Communication Microservice
│   ├── src/main/java/
│   │   └── com/systech/nexus/notification/
│   │       ├── NotificationServiceApplication.java
│   │       ├── controller/
│   │       │   └── NotificationGraphQLController.java
│   │       ├── service/
│   │       │   ├── NotificationService.java
│   │       │   ├── EmailService.java
│   │       │   ├── SmsService.java
│   │       │   └── PushNotificationService.java
│   │       ├── repository/
│   │       │   ├── NotificationRepository.java
│   │       │   └── NotificationTemplateRepository.java
│   │       ├── model/
│   │       │   ├── Notification.java
│   │       │   ├── NotificationTemplate.java
│   │       │   └── NotificationChannel.java
│   │       └── integration/
│   │           ├── EmailProviderClient.java
│   │           ├── SmsProviderClient.java
│   │           └── PushProviderClient.java
│   └── pom.xml
├── nexus-reporting-service/          # Reporting & Analytics Microservice
│   ├── src/main/java/
│   │   └── com/systech/nexus/reporting/
│   │       ├── ReportingServiceApplication.java
│   │       ├── controller/
│   │       │   └── ReportingGraphQLController.java
│   │       ├── service/
│   │       │   ├── ReportingService.java
│   │       │   ├── DataAggregationService.java
│   │       │   └── ReportGenerationService.java
│   │       ├── repository/
│   │       │   ├── ReportRepository.java
│   │       │   └── ReportTemplateRepository.java
│   │       ├── model/
│   │       │   ├── Report.java
│   │       │   ├── ReportTemplate.java
│   │       │   └── ReportData.java
│   │       └── generator/
│   │           ├── PdfReportGenerator.java
│   │           ├── ExcelReportGenerator.java
│   │           └── CsvReportGenerator.java
│   └── pom.xml
├── nexus-common/                     # Shared Common Libraries
│   ├── src/main/java/
│   │   └── com/systech/nexus/common/
│   │       ├── config/
│   │       │   ├── BaseConfiguration.java
│   │       │   ├── DatabaseConfiguration.java
│   │       │   └── GraphQLConfiguration.java
│   │       ├── model/
│   │       │   ├── BaseEntity.java
│   │       │   ├── AuditableEntity.java
│   │       │   └── SoftDeletableEntity.java
│   │       ├── dto/
│   │       │   ├── BaseResponse.java
│   │       │   ├── ErrorResponse.java
│   │       │   └── PaginationInput.java
│   │       ├── exception/
│   │       │   ├── NexusException.java
│   │       │   ├── ValidationException.java
│   │       │   └── BusinessLogicException.java
│   │       ├── util/
│   │       │   ├── DateTimeUtil.java
│   │       │   ├── ValidationUtil.java
│   │       │   └── SecurityUtil.java
│   │       └── constants/
│   │           ├── ApplicationConstants.java
│   │           └── ErrorConstants.java
│   └── pom.xml
├── docs/                             # Documentation
│   ├── development-guide.md
│   ├── api-documentation.md
│   ├── database-schema.md
│   ├── deployment-guide.md
│   ├── testing-guide.md
│   └── microservices-architecture.md
├── scripts/                          # Development and deployment scripts
│   ├── setup-dev-environment.sh
│   ├── run-tests.sh
│   ├── build-images.sh
│   └── deploy.sh
├── docker-compose/                   # Container orchestration
│   ├── docker-compose.dev.yml
│   ├── docker-compose.test.yml
│   └── docker-compose.prod.yml
├── .env.example                      # Environment variables template
├── pom.xml                          # Parent POM
└── README.md                        # This file
```

## 🛠️ Technology Stack

### Core Dependencies
```xml
<!-- Parent POM key dependencies -->
<properties>
    <java.version>17</java.version>
    <spring-boot.version>3.2.0</spring-boot.version>
    <spring-cloud.version>2023.0.0</spring-cloud.version>
    <graphql-java-spring-boot.version>2023.1.0</graphql-java-spring-boot.version>
    <postgresql.version>42.7.0</postgresql.version>
    <testcontainers.version>1.19.0</testcontainers.version>
    <maven.compiler.source>17</maven.compiler.source>
    <maven.compiler.target>17</maven.compiler.target>
</properties>

<!-- Key Dependencies -->
<dependencies>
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
        <groupId>org.springframework.graphql</groupId>
        <artifactId>spring-graphql-starter</artifactId>
    </dependency>
    <dependency>
        <groupId>org.postgresql</groupId>
        <artifactId>postgresql</artifactId>
    </dependency>
</dependencies>
```

### Development Dependencies
```xml
<dependencies>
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
```

## 🎯 Development Guidelines

### 1. Microservice Development
- Follow Domain-Driven Design (DDD) principles
- Each service owns its data and business logic
- Use GraphQL for API contracts
- Implement proper error handling and validation
- Apply SOLID principles consistently

### 2. Database Design
- Use PostgreSQL with proper indexing strategies
- Implement database migrations with Flyway
- Follow normalized database design
- Use UUIDs for primary keys
- Implement soft deletes where appropriate

### 3. GraphQL Schema Design
- Design schemas that match frontend requirements
- Use proper input/output types
- Implement pagination for list queries
- Handle errors gracefully with proper error types
- Document all schema fields

### 4. Security Implementation
- JWT token-based authentication
- Role-based access control (RBAC)
- API rate limiting
- Input validation and sanitization
- SQL injection prevention

### 5. Testing Requirements
- Unit tests for all business logic
- Integration tests with TestContainers
- GraphQL schema testing
- Security testing
- Performance testing for critical paths

## 📡 API Integration

### GraphQL Schema Example
```graphql
# Employee Service Schema
type Employee {
    id: ID!
    employeeCode: String!
    firstName: String!
    lastName: String!
    email: String!
    status: EmployeeStatus!
    department: Department
    position: Position
    createdAt: DateTime!
    updatedAt: DateTime!
}

enum EmployeeStatus {
    ACTIVE
    INACTIVE
    TERMINATED
}

input EmployeeInput {
    employeeCode: String!
    firstName: String!
    lastName: String!
    email: String!
    departmentId: ID!
    positionId: ID!
}

input EmployeeFilter {
    status: EmployeeStatus
    departmentId: ID
    searchTerm: String
}

type Query {
    employees(filter: EmployeeFilter, pagination: PaginationInput): EmployeeConnection!
    employee(id: ID!): Employee
}

type Mutation {
    createEmployee(input: EmployeeInput!): Employee!
    updateEmployee(id: ID!, input: EmployeeInput!): Employee!
    deleteEmployee(id: ID!): Boolean!
}
```

### Service Communication
```java
// Inter-service communication example
@Service
public class EmployeeServiceImpl implements EmployeeService {
    
    @Autowired
    private AttendanceServiceClient attendanceServiceClient;
    
    @Autowired
    private NotificationServiceClient notificationServiceClient;
    
    @Transactional
    public Employee createEmployee(EmployeeInput input) {
        // Create employee
        Employee employee = employeeRepository.save(
            Employee.builder()
                .employeeCode(input.getEmployeeCode())
                .firstName(input.getFirstName())
                .lastName(input.getLastName())
                .email(input.getEmail())
                .status(EmployeeStatus.ACTIVE)
                .build()
        );
        
        // Initialize attendance profile
        attendanceServiceClient.createAttendanceProfile(employee.getId());
        
        // Send welcome notification
        notificationServiceClient.sendWelcomeNotification(employee.getEmail());
        
        return employee;
    }
}
```

## 🗄️ Database Configuration

### PostgreSQL Setup
```yaml
# application.yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/nexus_hrms_dev
    username: ${DB_USERNAME:nexus_user}
    password: ${DB_PASSWORD:nexus_password}
    driver-class-name: org.postgresql.Driver
    
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
        use_sql_comments: true
        
  flyway:
    enabled: true
    locations: classpath:db/migration
    baseline-on-migrate: true
```

### Connection Pooling
```yaml
spring:
  datasource:
    hikari:
      pool-name: NexusHikariPool
      maximum-pool-size: 20
      minimum-idle: 5
      idle-timeout: 300000
      max-lifetime: 1200000
      connection-timeout: 20000
      leak-detection-threshold: 60000
```

## 🔒 Security Configuration

### JWT Security Setup
```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> 
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authz -> authz
                .requestMatchers("/graphql/public/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                .anyRequest().authenticated())
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtDecoder(jwtDecoder())));
        
        return http.build();
    }
    
    @Bean
    public JwtDecoder jwtDecoder() {
        return NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
    }
}
```

## 🌙 Environment Configuration

### Environment Variables
```bash
# .env.example
# Database Configuration
DB_HOST=localhost
DB_PORT=5432
DB_NAME=nexus_hrms_dev
DB_USERNAME=nexus_user
DB_PASSWORD=nexus_password

# Security Configuration
JWT_SECRET=your-secret-key-here
JWT_EXPIRATION=86400000

# Service Discovery
EUREKA_SERVER_URL=http://localhost:8761/eureka

# External Service Integration
EMAIL_SERVICE_URL=https://api.emailservice.com
SMS_SERVICE_URL=https://api.smsservice.com

# Monitoring and Observability
JAEGER_ENDPOINT=http://localhost:14268/api/traces
PROMETHEUS_ENDPOINT=http://localhost:9090
```

### Profile-based Configuration
```yaml
# application-dev.yml
spring:
  profiles:
    active: dev
    
logging:
  level:
    com.systech.nexus: DEBUG
    org.springframework.graphql: DEBUG
    
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
```

## 🧪 Testing Strategy

### Test Structure
```
src/test/java/
├── unit/                    # Unit tests
│   ├── service/
│   ├── repository/
│   └── controller/
├── integration/             # Integration tests
│   ├── api/
│   ├── database/
│   └── security/
└── e2e/                    # End-to-end tests
    ├── employee/
    ├── attendance/
    └── payroll/
```

### Testing Examples
```java
// Unit Test Example
@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    
    @Mock
    private EmployeeRepository employeeRepository;
    
    @InjectMocks
    private EmployeeServiceImpl employeeService;
    
    @Test
    void shouldCreateEmployeeSuccessfully() {
        // Given
        EmployeeInput input = EmployeeInput.builder()
            .employeeCode("EMP001")
            .firstName("John")
            .lastName("Doe")
            .email("john.doe@company.com")
            .build();
            
        Employee savedEmployee = Employee.builder()
            .id(UUID.randomUUID())
            .employeeCode("EMP001")
            .firstName("John")
            .lastName("Doe")
            .status(EmployeeStatus.ACTIVE)
            .build();
            
        when(employeeRepository.save(any(Employee.class)))
            .thenReturn(savedEmployee);
        
        // When
        Employee result = employeeService.createEmployee(input);
        
        // Then
        assertThat(result.getEmployeeCode()).isEqualTo("EMP001");
        assertThat(result.getStatus()).isEqualTo(EmployeeStatus.ACTIVE);
        verify(employeeRepository).save(any(Employee.class));
    }
}
```

## 📦 Build & Deployment

### Maven Build Commands
```bash
# Clean and compile all modules
mvn clean compile

# Run all tests
mvn test

# Run integration tests
mvn verify

# Build all artifacts
mvn clean package

# Build container images
mvn spring-boot:build-image

# Deploy to local repository
mvn install
```

### Container Deployment
```bash
# Build images with Podman
podman build -t nexus-gateway ./nexus-gateway
podman build -t nexus-employee-service ./nexus-employee-service

# Run with Podman Compose
podman-compose -f docker-compose/docker-compose.dev.yml up -d

# Scale services
podman-compose -f docker-compose/docker-compose.dev.yml up -d --scale nexus-employee-service=3
```

### Production Deployment
```bash
# Build production images
mvn clean package -Pprod
mvn spring-boot:build-image -Pprod

# Deploy to Kubernetes/OpenShift
kubectl apply -f k8s/

# Deploy with Helm
helm install nexus-hrms ./helm-chart
```

## 📈 Monitoring & Observability

### Health Checks
```java
@Component
public class DatabaseHealthIndicator implements HealthIndicator {
    
    @Autowired
    private DataSource dataSource;
    
    @Override
    public Health health() {
        try (Connection connection = dataSource.getConnection()) {
            if (connection.isValid(1000)) {
                return Health.up()
                    .withDetail("database", "PostgreSQL")
                    .withDetail("status", "Connected")
                    .build();
            }
        } catch (Exception e) {
            return Health.down(e)
                .withDetail("database", "PostgreSQL")
                .withDetail("status", "Connection Failed")
                .build();
        }
        return Health.down().build();
    }
}
```

### Metrics and Tracing
```yaml
# application.yml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  metrics:
    export:
      prometheus:
        enabled: true
  tracing:
    sampling:
      probability: 1.0
```

## 📚 Documentation

### Available Documentation
- [Development Guide](./docs/development-guide.md) - Comprehensive development instructions
- [API Documentation](./docs/api-documentation.md) - GraphQL schema and API reference
- [Database Schema](./docs/database-schema.md) - Complete database documentation
- [Deployment Guide](./docs/deployment-guide.md) - Production deployment instructions
- [Testing Guide](./docs/testing-guide.md) - Testing strategies and examples
- [Microservices Architecture](./docs/microservices-architecture.md) - Architecture decisions and patterns

### Code Examples
Check the `/docs/examples/` directory for:
- Service implementation patterns
- GraphQL controller examples
- Database integration patterns
- Security configuration examples

## 🤝 Team Workflow

### Backend Team Process
1. **Requirements Analysis**: Review GraphQL schema requirements from frontend team
2. **Service Design**: Design microservice architecture and database schema
3. **Implementation**: Develop services following TDD methodology
4. **API Documentation**: Document GraphQL schemas and endpoints
5. **Testing**: Comprehensive unit, integration, and performance testing
6. **Code Review**: Peer review and approval process
7. **Deployment**: Containerized deployment with monitoring

### Frontend Integration Process
1. Backend team provides GraphQL schema specifications
2. Share API documentation and endpoint details
3. Provide mock GraphQL responses for frontend development
4. Coordinate API changes through versioning strategy
5. Support frontend integration testing

## 🔒 Security Best Practices

### Security Measures
- JWT token-based authentication with refresh tokens
- Role-based access control (RBAC) with fine-grained permissions
- API rate limiting and throttling
- Input validation and sanitization
- SQL injection prevention with parameterized queries
- HTTPS enforcement in production
- Secrets management with external vault integration

### Compliance
- GDPR compliance for personal data handling
- SOX compliance for financial data
- Audit logging for all sensitive operations
- Data encryption at rest and in transit

## 📈 Performance Optimization

### Performance Targets
- API Response Time: < 200ms (95th percentile)
- Database Query Time: < 100ms (95th percentile)
- Memory Usage: < 512MB per service instance
- CPU Usage: < 70% under normal load
- Throughput: 1000+ requests per second per service

### Optimization Strategies
- Database query optimization with proper indexing
- Connection pooling for database access
- Caching strategies with Redis integration
- Asynchronous processing for heavy operations
- Load balancing across multiple service instances

## 🐛 Troubleshooting

### Common Issues
1. **Database Connection Issues**: Check PostgreSQL service and connection parameters
2. **Port Conflicts**: Verify service ports in application.yml
3. **Memory Issues**: Adjust JVM heap settings in deployment configuration
4. **GraphQL Schema Errors**: Validate schema syntax and resolver implementations

### Getting Help
- Check [Documentation](./docs/) directory
- Review [API Documentation](./docs/api-documentation.md)
- Follow [Development Guide](./docs/development-guide.md)
- Contact backend team lead for architecture decisions

---

## 📞 Support

For technical support or questions:
- **Documentation**: Check `/docs/` directory for comprehensive guides
- **API Reference**: GraphQL schema documentation available
- **Architecture**: Follow microservices design patterns
- **Team Lead**: Contact for technical architecture decisions

---

**NEXUS Backend - Powering the Future of HRMS** 🌟
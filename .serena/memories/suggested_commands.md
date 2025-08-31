# NEXUS Backend - Essential Development Commands

## Build & Run Commands
```bash
# Build the entire project
mvn clean install

# Run the application
mvn spring-boot:run

# Run with development profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Hot reload development (recommended for active development)
mvn spring-boot:run -Dspring-boot.run.addResources=true
```

## Testing Commands
```bash
# Run all tests
mvn test

# Run integration tests
mvn verify

# Run specific test class
mvn test -Dtest=EmployeeServiceTest

# Run tests with coverage
mvn test jacoco:report
```

## Database Commands
```bash
# Run database migrations (when enabled)
mvn flyway:migrate

# Clean database (development only)
mvn flyway:clean

# Validate migrations
mvn flyway:validate
```

## Development Tools
```bash
# Build container image
mvn spring-boot:build-image

# Package application
mvn package

# Clean build artifacts
mvn clean
```

## System Commands (macOS/Darwin)
```bash
# List files
ls -la

# Find files
find . -name "*.java"

# Search in files (use ripgrep if available)
rg "pattern" --type java

# Git operations
git status
git add .
git commit -m "message"
```

## Application Endpoints
- **Main Application**: http://localhost:8080
- **GraphQL API**: http://localhost:8080/graphql
- **GraphiQL Interface**: http://localhost:8080/graphiql
- **Health Check**: http://localhost:8080/actuator/health
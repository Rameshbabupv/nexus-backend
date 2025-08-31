# NEXUS Backend - Task Completion Checklist

## When a Development Task is Completed

### 1. Code Quality Checks
```bash
# Run all tests to ensure nothing is broken
mvn test

# Run integration tests
mvn verify

# Build the project to check for compilation issues
mvn clean install
```

### 2. Code Validation
- Ensure all new code follows the established conventions
- Verify proper JavaDoc comments for public methods
- Check that entities extend BaseEntity when appropriate
- Validate GraphQL schema changes are properly defined

### 3. Database Considerations
- If database schema changes were made, ensure Flyway migrations are created
- Validate database constraints and relationships
- Test with fresh database if schema changes were made

### 4. Security Review
- Ensure proper authentication/authorization is applied
- Check that sensitive data is not logged or exposed
- Validate JWT token handling if security-related changes

### 5. GraphQL API Validation
- Test GraphQL queries/mutations in GraphiQL interface
- Ensure proper input validation and error handling
- Verify response types match schema definitions

### 6. Documentation Updates
- Update relevant documentation if APIs changed
- Update GraphQL schema documentation if needed
- No need to create new documentation unless explicitly requested

### 7. Git Operations (if requested)
```bash
# Stage changes
git add .

# Commit with descriptive message
git commit -m "descriptive message"

# Only push if explicitly requested by user
```

## Quick Verification Commands
```bash
# Full build and test
mvn clean install

# Quick test run
mvn test

# Start application to verify it runs
mvn spring-boot:run
```
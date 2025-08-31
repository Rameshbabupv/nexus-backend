# NEXUS Database Schemas

## 📋 Overview

This directory contains separate database schema definitions for each NEXUS microservice. Each service owns its data and database schema, following Domain-Driven Design (DDD) principles.

## 🏗️ Service-Based Schema Organization

Each microservice has its own database schema file containing:
- Table definitions with proper constraints
- Indexes for performance optimization
- Sample data insertion scripts
- Migration scripts (Flyway format)

## 📁 Schema Files Structure

```
database-schemas/
├── README.md                           # This file
├── 01-employee-service-schema.sql      # Employee Management Schema
├── 02-attendance-service-schema.sql    # Attendance Management Schema
├── 03-leave-service-schema.sql         # Leave Management Schema
├── 04-payroll-service-schema.sql       # Payroll Management Schema
├── 05-admin-service-schema.sql         # Admin & User Management Schema
├── 06-notification-service-schema.sql  # Notification System Schema
├── 07-reporting-service-schema.sql     # Reporting & Analytics Schema
├── common/
│   ├── extensions.sql                  # PostgreSQL extensions
│   ├── functions.sql                   # Common database functions
│   └── triggers.sql                    # Common triggers
└── sample-data/
    ├── master-data.sql                 # Master/reference data
    └── test-data.sql                   # Test data for development
```

## 🔧 Implementation Strategy

### Service-by-Service Development
1. **Start with Employee Service** - Core foundation
2. **Add Attendance Service** - Depends on Employee data
3. **Implement Leave Service** - Requires Employee and Attendance
4. **Build Payroll Service** - Needs Employee, Attendance, Leave data
5. **Add Admin Service** - User management and security
6. **Implement Notification Service** - Cross-cutting notifications
7. **Complete with Reporting Service** - Analytics across all services

### Database Migration Strategy
Each service uses Flyway for database migrations:
```
src/main/resources/db/migration/
├── V1__Create_initial_tables.sql
├── V2__Add_indexes.sql
├── V3__Insert_master_data.sql
└── V4__Add_sample_data.sql
```

## 🗄️ Database Design Principles

### 1. Service Data Ownership
- Each service owns its data exclusively
- No direct database access between services
- Data sharing through GraphQL APIs only

### 2. Common Patterns
- **UUID Primary Keys**: All tables use UUID for global uniqueness
- **Audit Fields**: created_at, updated_at, created_by, updated_by
- **Soft Deletes**: is_deleted flag instead of hard deletes
- **Versioning**: version field for optimistic locking

### 3. Naming Conventions
- **Tables**: Plural nouns (employees, departments)
- **Columns**: Snake_case (first_name, employee_code)
- **Indexes**: idx_tablename_columnname
- **Foreign Keys**: fk_tablename_referencedtable
- **Constraints**: chk_tablename_constraint_name

### 4. Performance Considerations
- Proper indexing on frequently queried columns
- Composite indexes for multi-column queries
- Partial indexes for filtered queries
- Foreign key indexes for join performance

## 🔗 Inter-Service Data References

### Reference Strategy
Services reference data from other services using:
- **Employee ID**: UUID reference to employee in Employee Service
- **Department ID**: UUID reference to department in Employee Service
- **User ID**: UUID reference to user in Admin Service

### Example Cross-Service References
```sql
-- In Attendance Service
CREATE TABLE attendances (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL, -- References Employee Service
    -- ... other fields
);

-- In Leave Service  
CREATE TABLE leave_applications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL, -- References Employee Service
    approver_id UUID NOT NULL, -- References Employee Service
    -- ... other fields
);
```

## 📊 Database Schema Dependencies

```mermaid
graph TD
    A[Employee Service] --> B[Attendance Service]
    A --> C[Leave Service]
    A --> D[Payroll Service]
    E[Admin Service] --> A
    E --> B
    E --> C
    E --> D
    F[Notification Service] --> A
    F --> B
    F --> C
    F --> D
    G[Reporting Service] --> A
    G --> B
    G --> C
    G --> D
```

## 🚀 Getting Started

### 1. Setup PostgreSQL
```bash
# Create main database
createdb nexus_hrms

# Or create separate databases per service (optional)
createdb nexus_employee
createdb nexus_attendance
createdb nexus_leave
createdb nexus_payroll
```

### 2. Run Common Setup
```sql
-- Install extensions
\i common/extensions.sql

-- Create common functions
\i common/functions.sql

-- Create common triggers
\i common/triggers.sql
```

### 3. Implement Service Schemas (In Order)
```bash
# 1. Employee Service (Foundation)
psql -d nexus_hrms -f 01-employee-service-schema.sql

# 2. Attendance Service  
psql -d nexus_hrms -f 02-attendance-service-schema.sql

# 3. Leave Service
psql -d nexus_hrms -f 03-leave-service-schema.sql

# 4. Payroll Service
psql -d nexus_hrms -f 04-payroll-service-schema.sql

# 5. Admin Service
psql -d nexus_hrms -f 05-admin-service-schema.sql

# 6. Notification Service
psql -d nexus_hrms -f 06-notification-service-schema.sql

# 7. Reporting Service
psql -d nexus_hrms -f 07-reporting-service-schema.sql
```

### 4. Load Sample Data
```bash
# Master/reference data
psql -d nexus_hrms -f sample-data/master-data.sql

# Test data for development
psql -d nexus_hrms -f sample-data/test-data.sql
```

## 🧪 Testing Database Schemas

### Schema Validation
Each schema file includes validation queries to ensure:
- All tables created successfully
- Indexes are properly applied
- Constraints are working
- Sample data loads correctly

### Example Validation
```sql
-- Validate Employee Service Schema
SELECT 
    table_name,
    table_type
FROM information_schema.tables 
WHERE table_schema = 'public' 
    AND table_name LIKE '%employee%'
    OR table_name LIKE '%department%'
    OR table_name LIKE '%position%';

-- Check indexes
SELECT 
    indexname,
    tablename,
    indexdef
FROM pg_indexes 
WHERE tablename IN ('employees', 'departments', 'positions');
```

## 📈 Performance Monitoring

### Query Performance
Monitor these key metrics for each service:
- Query execution time
- Index usage statistics
- Table scan frequency
- Lock contention

### Useful Monitoring Queries
```sql
-- Slow queries
SELECT query, mean_time, calls 
FROM pg_stat_statements 
WHERE mean_time > 1000 
ORDER BY mean_time DESC;

-- Index usage
SELECT 
    schemaname,
    tablename,
    attname,
    n_distinct,
    correlation
FROM pg_stats 
WHERE tablename = 'employees';
```

## 🔒 Security Considerations

### Database Security
- Use separate database users for each service
- Grant minimum required permissions
- Enable row-level security where appropriate
- Encrypt sensitive data columns

### Example Security Setup
```sql
-- Create service-specific users
CREATE USER nexus_employee_user WITH PASSWORD 'secure_password';
CREATE USER nexus_attendance_user WITH PASSWORD 'secure_password';

-- Grant specific permissions
GRANT SELECT, INSERT, UPDATE, DELETE ON employees TO nexus_employee_user;
GRANT SELECT ON departments TO nexus_attendance_user;
```

## 🔄 Migration Best Practices

### Migration Guidelines
1. **Always Backward Compatible**: New migrations shouldn't break existing code
2. **Incremental Changes**: Small, focused migrations
3. **Rollback Plans**: Consider how to rollback if needed
4. **Data Migration**: Separate schema and data migrations
5. **Testing**: Test migrations in staging environment first

### Migration Example
```sql
-- V5__Add_employee_status_tracking.sql
ALTER TABLE employees 
ADD COLUMN status_changed_at TIMESTAMP WITH TIME ZONE;

ALTER TABLE employees 
ADD COLUMN status_changed_by UUID;

CREATE INDEX idx_employees_status_changed_at 
ON employees(status_changed_at);
```

---

## 📞 Support

For database schema questions:
- Check individual schema files for detailed table definitions
- Review common/ directory for shared functions and triggers
- Refer to sample-data/ for example data structures
- Follow migration patterns for consistent implementation

Each schema file is self-contained and can be implemented independently, allowing for true service-by-service development.
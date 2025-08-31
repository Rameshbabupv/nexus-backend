# NEXUS Database Schema Recommendations

## 📋 Overview

This document contains comprehensive recommendations for improving the NEXUS HRMS database schema design, performance, security, and microservices architecture. These recommendations are based on analysis of the current schema files and industry best practices for enterprise-grade HRMS systems.

**Document Version:** 1.0  
**Date:** 2024  
**Status:** For Review and Implementation  
**Priority:** High - Critical improvements needed before production deployment

---

## 🔥 Critical Priority Recommendations

### 1. Database Per Service Architecture
**Current Issue:** Single database for all services  
**Impact:** High - Violates microservices principles  
**Effort:** High (2-3 weeks)  

**Implementation:**
```sql
-- Create separate databases for each service
CREATE DATABASE nexus_employee_db;
CREATE DATABASE nexus_attendance_db;
CREATE DATABASE nexus_leave_db;
CREATE DATABASE nexus_payroll_db;
CREATE DATABASE nexus_admin_db;
CREATE DATABASE nexus_notification_db;
CREATE DATABASE nexus_reporting_db;
```

**Benefits:**
- True microservices isolation
- Independent scaling and deployment
- Better fault tolerance
- Service-specific optimization
- Compliance with data sovereignty requirements

**Migration Strategy:**
1. Create new databases
2. Export service-specific data
3. Update service configurations
4. Deploy with rolling updates
5. Remove cross-database foreign keys

---

### 2. Connection Pool Optimization
**Current Issue:** Over-configured connection pools  
**Impact:** Medium - Resource waste and potential deadlocks  
**Effort:** Low (1 day)  

**Current Configuration:**
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20  # Too high
      minimum-idle: 5        # Too high
      connection-timeout: 20000  # Too high
```

**Recommended Configuration:**
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 10      # Reduced
      minimum-idle: 2            # Reduced
      connection-timeout: 10000  # Reduced
      idle-timeout: 300000       # 5 minutes
      max-lifetime: 1200000      # 20 minutes
      leak-detection-threshold: 30000  # 30 seconds
```

---

### 3. Table Partitioning for Large Tables
**Current Issue:** No partitioning strategy for large tables  
**Impact:** High - Performance degradation over time  
**Effort:** Medium (1-2 weeks)  

**Critical Tables to Partition:**

**Attendance Table (Monthly Partitioning):**
```sql
-- Convert attendance table to partitioned table
CREATE TABLE attendances_new (
    id UUID DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL,
    attendance_date DATE NOT NULL,
    check_in_time TIMESTAMP WITH TIME ZONE,
    check_out_time TIMESTAMP WITH TIME ZONE,
    -- other fields...
    CONSTRAINT pk_attendances PRIMARY KEY (id, attendance_date)
) PARTITION BY RANGE (attendance_date);

-- Create partitions for each month
CREATE TABLE attendances_2024_01 PARTITION OF attendances_new
    FOR VALUES FROM ('2024-01-01') TO ('2024-02-01');
    
CREATE TABLE attendances_2024_02 PARTITION OF attendances_new
    FOR VALUES FROM ('2024-02-01') TO ('2024-03-01');

-- Add automated partition creation
CREATE OR REPLACE FUNCTION create_monthly_partitions()
RETURNS void AS $$
DECLARE
    start_date DATE;
    end_date DATE;
    partition_name TEXT;
BEGIN
    start_date := date_trunc('month', CURRENT_DATE);
    end_date := start_date + INTERVAL '1 month';
    partition_name := 'attendances_' || to_char(start_date, 'YYYY_MM');
    
    EXECUTE format('CREATE TABLE IF NOT EXISTS %I PARTITION OF attendances_new
                    FOR VALUES FROM (%L) TO (%L)',
                   partition_name, start_date, end_date);
END;
$$ LANGUAGE plpgsql;
```

**Payroll Runs (Monthly Partitioning):**
```sql
CREATE TABLE payroll_runs_new (
    id UUID DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL,
    pay_period_start DATE NOT NULL,
    pay_period_end DATE NOT NULL,
    -- other fields...
    CONSTRAINT pk_payroll_runs PRIMARY KEY (id, pay_period_start)
) PARTITION BY RANGE (pay_period_start);
```

**Audit Logs (Yearly Partitioning):**
```sql
CREATE TABLE audit_logs (
    id UUID DEFAULT gen_random_uuid(),
    table_name VARCHAR(100) NOT NULL,
    action VARCHAR(20) NOT NULL,
    timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    -- other fields...
    CONSTRAINT pk_audit_logs PRIMARY KEY (id, timestamp)
) PARTITION BY RANGE (timestamp);
```

---

## 🛡️ Security and Compliance Improvements

### 4. Data Encryption for Sensitive Fields
**Current Issue:** Sensitive data stored in plain text  
**Impact:** High - Compliance and security risk  
**Effort:** Medium (1-2 weeks)  

**Implementation:**
```sql
-- Install pgcrypto extension
CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Encrypt sensitive fields
ALTER TABLE employee_statutory_details 
    ADD COLUMN aadhar_number_encrypted BYTEA;

-- Update with encrypted data
UPDATE employee_statutory_details 
SET aadhar_number_encrypted = pgp_sym_encrypt(aadhar_number, current_setting('app.encryption_key'));

-- Drop plain text column
ALTER TABLE employee_statutory_details 
    DROP COLUMN aadhar_number;

-- Rename encrypted column
ALTER TABLE employee_statutory_details 
    RENAME COLUMN aadhar_number_encrypted TO aadhar_number;

-- Create decryption function
CREATE OR REPLACE FUNCTION decrypt_aadhar(encrypted_data BYTEA)
RETURNS TEXT AS $$
BEGIN
    RETURN pgp_sym_decrypt(encrypted_data, current_setting('app.encryption_key'));
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;
```

**Fields to Encrypt:**
- `employee_statutory_details.aadhar_number`
- `employee_statutory_details.pan_number`
- `employee_statutory_details.passport_number`
- `employee_bank_details.account_number`
- `employee_salary_history.basic_salary`
- `employee_salary_history.gross_salary`

### 5. Row-Level Security for Multi-tenancy
**Current Issue:** No data isolation between companies  
**Impact:** Critical - Data security breach risk  
**Effort:** Medium (1 week)  

**Implementation:**
```sql
-- Enable RLS on all multi-tenant tables
ALTER TABLE companies ENABLE ROW LEVEL SECURITY;
ALTER TABLE departments ENABLE ROW LEVEL SECURITY;
ALTER TABLE employees ENABLE ROW LEVEL SECURITY;
-- ... for all company-specific tables

-- Create policies
CREATE POLICY company_isolation ON employees
    USING (company_id = current_setting('app.current_company_id')::uuid);

CREATE POLICY department_isolation ON departments
    USING (company_id = current_setting('app.current_company_id')::uuid);

-- Create function to set company context
CREATE OR REPLACE FUNCTION set_company_context(company_uuid UUID)
RETURNS void AS $$
BEGIN
    PERFORM set_config('app.current_company_id', company_uuid::text, false);
END;
$$ LANGUAGE plpgsql SECURITY DEFINER;

-- Application code must call this before any operations
-- SELECT set_company_context('123e4567-e89b-12d3-a456-426614174000');
```

### 6. Data Masking Views for Non-Production
**Current Issue:** Production data exposed in dev/test environments  
**Impact:** Medium - Compliance risk  
**Effort:** Low (2-3 days)  

**Implementation:**
```sql
-- Create masked views for development environments
CREATE VIEW employees_masked AS 
SELECT 
    id,
    employee_code,
    'Employee' || right(id::text, 4) as first_name,
    'User' || right(id::text, 4) as last_name,
    'employee' || right(id::text, 4) || '@company.com' as email,
    '***-***-' || right(phone_number, 4) as phone_number,
    date_of_birth + (random() * interval '365 days') as date_of_birth,
    -- mask other sensitive fields
    department_id,
    position_id,
    status,
    hire_date,
    created_at,
    updated_at
FROM employees;

-- Grant access to masked views in non-production
GRANT SELECT ON employees_masked TO dev_users;
REVOKE SELECT ON employees FROM dev_users;
```

---

## ⚡ Performance Optimization Recommendations

### 7. Index Optimization Strategy
**Current Issue:** Too many indexes, some redundant  
**Impact:** Medium - Slower writes, maintenance overhead  
**Effort:** Medium (3-5 days)  

**Remove Redundant Indexes:**
```sql
-- Remove indexes that are covered by composite indexes
DROP INDEX IF EXISTS idx_employees_created_at; -- Rarely queried alone
DROP INDEX IF EXISTS idx_employees_updated_at; -- Rarely queried alone
DROP INDEX IF EXISTS idx_employees_first_name;  -- Use full-text search instead
DROP INDEX IF EXISTS idx_employees_last_name;   -- Use full-text search instead
```

**Add Performance-Critical Composite Indexes:**
```sql
-- Optimize common query patterns
CREATE INDEX idx_employees_active_lookup ON employees(company_id, status, department_id, position_id) 
    WHERE status = 'ACTIVE' AND is_deleted = false;

-- Optimize attendance queries
CREATE INDEX idx_attendances_employee_date ON attendances(employee_id, attendance_date DESC);

-- Optimize payroll queries
CREATE INDEX idx_payroll_company_period ON payroll_runs(company_id, pay_period_start DESC, pay_period_end DESC);

-- Optimize leave balance queries
CREATE INDEX idx_leave_balances_employee_type ON leave_balances(employee_id, leave_type_id, balance_year);
```

**Add Partial Indexes for Common Filters:**
```sql
-- Active employees only (most common query)
CREATE INDEX idx_employees_active_only ON employees(employee_code, email, first_name, last_name) 
    WHERE status = 'ACTIVE' AND is_deleted = false;

-- Current shift assignments only
CREATE INDEX idx_shift_assignments_current ON employee_shift_assignments(employee_id, shift_id) 
    WHERE is_active = true AND (effective_to IS NULL OR effective_to >= CURRENT_DATE);

-- Pending leave applications
CREATE INDEX idx_leave_applications_pending ON leave_applications(employee_id, applied_date DESC) 
    WHERE status = 'PENDING';
```

### 8. Database Functions for Complex Operations
**Current Issue:** Complex queries executed in application code  
**Impact:** Medium - Network overhead, repeated logic  
**Effort:** Medium (1-2 weeks)  

**Employee Hierarchy Function:**
```sql
CREATE OR REPLACE FUNCTION get_employee_hierarchy(emp_id UUID)
RETURNS TABLE(
    employee_id UUID, 
    full_name TEXT, 
    level_depth INTEGER, 
    manager_path TEXT
) AS $$
WITH RECURSIVE hierarchy AS (
    SELECT 
        id,
        first_name || ' ' || last_name as full_name,
        1 as level_depth,
        first_name || ' ' || last_name as manager_path
    FROM employees 
    WHERE id = emp_id
    
    UNION ALL
    
    SELECT 
        e.id,
        e.first_name || ' ' || e.last_name,
        h.level_depth + 1,
        h.manager_path || ' -> ' || e.first_name || ' ' || e.last_name
    FROM employees e
    JOIN hierarchy h ON e.manager_id = h.employee_id
    WHERE e.status = 'ACTIVE'
)
SELECT employee_id, full_name, level_depth, manager_path FROM hierarchy;
$$ LANGUAGE SQL STABLE;
```

**Leave Balance Calculation Function:**
```sql
CREATE OR REPLACE FUNCTION calculate_leave_balance(
    emp_id UUID, 
    leave_type_id UUID, 
    as_of_date DATE DEFAULT CURRENT_DATE
)
RETURNS DECIMAL(5,2) AS $$
DECLARE
    allocated_days DECIMAL(5,2);
    used_days DECIMAL(5,2);
    balance DECIMAL(5,2);
BEGIN
    -- Get allocated leave days
    SELECT COALESCE(SUM(allocated_days), 0) 
    INTO allocated_days
    FROM leave_allocations 
    WHERE employee_id = emp_id 
      AND leave_type_id = leave_type_id 
      AND allocation_year = EXTRACT(YEAR FROM as_of_date);
    
    -- Get used leave days
    SELECT COALESCE(SUM(days_requested), 0)
    INTO used_days
    FROM leave_applications 
    WHERE employee_id = emp_id 
      AND leave_type_id = leave_type_id 
      AND status = 'APPROVED'
      AND EXTRACT(YEAR FROM start_date) = EXTRACT(YEAR FROM as_of_date);
    
    balance := allocated_days - used_days;
    RETURN balance;
END;
$$ LANGUAGE plpgsql STABLE;
```

**Attendance Summary Function:**
```sql
CREATE OR REPLACE FUNCTION get_attendance_summary(
    emp_id UUID, 
    month_year DATE
)
RETURNS TABLE(
    total_working_days INTEGER,
    present_days INTEGER,
    absent_days INTEGER,
    late_days INTEGER,
    overtime_hours DECIMAL(5,2)
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        COUNT(*)::INTEGER as total_working_days,
        COUNT(check_in_time)::INTEGER as present_days,
        (COUNT(*) - COUNT(check_in_time))::INTEGER as absent_days,
        COUNT(CASE WHEN is_late THEN 1 END)::INTEGER as late_days,
        COALESCE(SUM(overtime_minutes), 0)::DECIMAL(5,2) / 60 as overtime_hours
    FROM attendances 
    WHERE employee_id = emp_id
      AND DATE_TRUNC('month', attendance_date) = DATE_TRUNC('month', month_year);
END;
$$ LANGUAGE plpgsql STABLE;
```

### 9. Read Replica Configuration
**Current Issue:** Read queries impacting write performance  
**Impact:** Medium - Scalability bottleneck  
**Effort:** Medium (1 week setup, ongoing maintenance)  

**Configuration:**
```yaml
# Primary database configuration (application-prod.yml)
spring:
  datasource:
    primary:
      url: jdbc:postgresql://primary-db:5432/nexus_hrms
      username: ${DB_PRIMARY_USERNAME}
      password: ${DB_PRIMARY_PASSWORD}
      hikari:
        maximum-pool-size: 10
        minimum-idle: 2
    
    # Read replica for reports and analytics
    read-only:
      url: jdbc:postgresql://read-replica:5432/nexus_hrms
      username: ${DB_READONLY_USERNAME}
      password: ${DB_READONLY_PASSWORD}
      hikari:
        maximum-pool-size: 5
        minimum-idle: 1
```

**Service Implementation:**
```java
@Configuration
public class DatabaseConfig {
    
    @Primary
    @Bean(name = "primaryDataSource")
    public DataSource primaryDataSource() {
        return DataSourceBuilder.create()
            .url(env.getProperty("spring.datasource.primary.url"))
            .username(env.getProperty("spring.datasource.primary.username"))
            .password(env.getProperty("spring.datasource.primary.password"))
            .build();
    }
    
    @Bean(name = "readOnlyDataSource")
    public DataSource readOnlyDataSource() {
        return DataSourceBuilder.create()
            .url(env.getProperty("spring.datasource.read-only.url"))
            .username(env.getProperty("spring.datasource.read-only.username"))
            .password(env.getProperty("spring.datasource.read-only.password"))
            .build();
    }
}

// Use read-only for reporting queries
@Service
public class ReportingService {
    
    @Autowired
    @Qualifier("readOnlyDataSource")
    private DataSource readOnlyDataSource;
    
    @Transactional(readOnly = true)
    public List<EmployeeReport> generateEmployeeReport() {
        // Execute on read replica
    }
}
```

---

## 🏗️ Schema Design Improvements

### 10. Materialized Views for Complex Queries
**Current Issue:** Complex hierarchical queries executed repeatedly  
**Impact:** Medium - Performance impact on dashboards  
**Effort:** Low (2-3 days)  

**Department Hierarchy View:**
```sql
CREATE MATERIALIZED VIEW department_hierarchy AS
WITH RECURSIVE dept_tree AS (
    -- Root departments
    SELECT 
        id,
        name,
        code,
        parent_department_id,
        0 as depth,
        name as path,
        ARRAY[id] as id_path
    FROM departments 
    WHERE parent_department_id IS NULL AND is_active = true
    
    UNION ALL
    
    -- Child departments
    SELECT 
        d.id,
        d.name,
        d.code,
        d.parent_department_id,
        dt.depth + 1,
        dt.path || ' -> ' || d.name,
        dt.id_path || d.id
    FROM departments d
    JOIN dept_tree dt ON d.parent_department_id = dt.id
    WHERE d.is_active = true
)
SELECT * FROM dept_tree;

-- Create index for fast lookups
CREATE UNIQUE INDEX idx_dept_hierarchy_id ON department_hierarchy(id);
CREATE INDEX idx_dept_hierarchy_depth ON department_hierarchy(depth);

-- Refresh strategy
CREATE OR REPLACE FUNCTION refresh_department_hierarchy()
RETURNS void AS $$
BEGIN
    REFRESH MATERIALIZED VIEW CONCURRENTLY department_hierarchy;
END;
$$ LANGUAGE plpgsql;

-- Schedule refresh (every hour during business hours)
-- Use pg_cron or application scheduler
```

**Employee Summary View:**
```sql
CREATE MATERIALIZED VIEW employee_summary AS
SELECT 
    e.id,
    e.employee_code,
    e.first_name || ' ' || e.last_name as full_name,
    e.email,
    e.status,
    e.hire_date,
    d.name as department_name,
    p.title as position_title,
    mgr.first_name || ' ' || mgr.last_name as manager_name,
    EXTRACT(YEAR FROM age(CURRENT_DATE, e.hire_date)) as tenure_years,
    e.updated_at
FROM employees e
LEFT JOIN departments d ON e.department_id = d.id
LEFT JOIN positions p ON e.position_id = p.id
LEFT JOIN employees mgr ON e.manager_id = mgr.id
WHERE e.is_deleted = false;

CREATE UNIQUE INDEX idx_employee_summary_id ON employee_summary(id);
CREATE INDEX idx_employee_summary_search ON employee_summary 
    USING gin(to_tsvector('english', full_name || ' ' || employee_code));
```

### 11. Enhanced Business Rule Constraints
**Current Issue:** Missing business logic constraints  
**Impact:** Medium - Data integrity issues  
**Effort:** Low (1-2 days)  

**Employee Constraints:**
```sql
-- Ensure hire date is not in future
ALTER TABLE employees
ADD CONSTRAINT chk_hire_date_not_future 
CHECK (hire_date <= CURRENT_DATE);

-- Ensure termination date is after hire date
ALTER TABLE employees
ADD CONSTRAINT chk_termination_after_hire 
CHECK (termination_date IS NULL OR termination_date >= hire_date);

-- Ensure terminated employees have termination date
ALTER TABLE employees
ADD CONSTRAINT chk_terminated_employees_have_date
CHECK (
    (status NOT IN ('TERMINATED', 'RESIGNED') AND termination_date IS NULL) OR
    (status IN ('TERMINATED', 'RESIGNED') AND termination_date IS NOT NULL)
);
```

**Shift Assignment Constraints:**
```sql
-- Prevent overlapping active shift assignments for same employee
ALTER TABLE employee_shift_assignments
ADD CONSTRAINT chk_no_overlapping_shifts
EXCLUDE USING gist (
    employee_id WITH =,
    daterange(effective_from, COALESCE(effective_to, 'infinity'::date), '[]') WITH &&
) WHERE (is_active = true);
```

**Leave Application Constraints:**
```sql
-- Ensure leave end date is after start date
ALTER TABLE leave_applications
ADD CONSTRAINT chk_leave_dates_valid
CHECK (end_date >= start_date);

-- Ensure future leaves only
ALTER TABLE leave_applications
ADD CONSTRAINT chk_future_leaves_only
CHECK (start_date >= CURRENT_DATE - INTERVAL '7 days'); -- Allow 7 days grace for data correction
```

**Salary History Constraints:**
```sql
-- Ensure no future-dated salary changes
ALTER TABLE employee_salary_history
ADD CONSTRAINT chk_no_future_salary 
CHECK (effective_date <= CURRENT_DATE);

-- Ensure positive salaries
ALTER TABLE employee_salary_history
ADD CONSTRAINT chk_salary_positive 
CHECK (basic_salary > 0 AND gross_salary > 0);

-- Ensure gross >= basic
ALTER TABLE employee_salary_history
ADD CONSTRAINT chk_gross_greater_basic 
CHECK (gross_salary >= basic_salary);
```

---

## 📊 Data Management and Archiving

### 12. Data Archiving Strategy
**Current Issue:** No data retention policy  
**Impact:** High - Database growth, compliance risk  
**Effort:** Medium (1-2 weeks)  

**Archive Tables:**
```sql
-- Create archive schema
CREATE SCHEMA IF NOT EXISTS archive;

-- Create archive tables (same structure as main tables)
CREATE TABLE archive.employees (LIKE public.employees INCLUDING ALL);
CREATE TABLE archive.attendances (LIKE public.attendances INCLUDING ALL);
CREATE TABLE archive.leave_applications (LIKE public.leave_applications INCLUDING ALL);
CREATE TABLE archive.payroll_runs (LIKE public.payroll_runs INCLUDING ALL);

-- Add archival metadata
ALTER TABLE archive.employees ADD COLUMN archived_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE archive.attendances ADD COLUMN archived_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;
-- ... for all archive tables
```

**Archiving Functions:**
```sql
-- Archive terminated employees and related data
CREATE OR REPLACE FUNCTION archive_terminated_employees(
    months_since_termination INTEGER DEFAULT 36
)
RETURNS TABLE(archived_employees INTEGER, archived_records INTEGER) AS $$
DECLARE
    emp_count INTEGER := 0;
    total_records INTEGER := 0;
    rec RECORD;
BEGIN
    -- Archive employees terminated more than specified months ago
    FOR rec IN 
        SELECT id FROM employees 
        WHERE status IN ('TERMINATED', 'RESIGNED') 
        AND termination_date < CURRENT_DATE - (months_since_termination || ' months')::INTERVAL
    LOOP
        -- Archive employee record
        INSERT INTO archive.employees 
        SELECT *, CURRENT_TIMESTAMP FROM employees WHERE id = rec.id;
        
        -- Archive related attendance data
        INSERT INTO archive.attendances 
        SELECT *, CURRENT_TIMESTAMP FROM attendances WHERE employee_id = rec.id;
        
        -- Archive related leave data
        INSERT INTO archive.leave_applications 
        SELECT *, CURRENT_TIMESTAMP FROM leave_applications WHERE employee_id = rec.id;
        
        -- Count records
        GET DIAGNOSTICS total_records = ROW_COUNT;
        
        emp_count := emp_count + 1;
    END LOOP;
    
    -- Delete from main tables after successful archival
    DELETE FROM attendances WHERE employee_id IN (
        SELECT id FROM archive.employees WHERE archived_at = CURRENT_TIMESTAMP
    );
    
    DELETE FROM leave_applications WHERE employee_id IN (
        SELECT id FROM archive.employees WHERE archived_at = CURRENT_TIMESTAMP
    );
    
    DELETE FROM employees WHERE id IN (
        SELECT id FROM archive.employees WHERE archived_at = CURRENT_TIMESTAMP
    );
    
    RETURN QUERY SELECT emp_count, total_records;
END;
$$ LANGUAGE plpgsql;

-- Archive old attendance data (keep 2 years)
CREATE OR REPLACE FUNCTION archive_old_attendance_data()
RETURNS INTEGER AS $$
DECLARE
    archived_count INTEGER;
BEGIN
    INSERT INTO archive.attendances 
    SELECT *, CURRENT_TIMESTAMP 
    FROM attendances 
    WHERE attendance_date < CURRENT_DATE - INTERVAL '2 years';
    
    GET DIAGNOSTICS archived_count = ROW_COUNT;
    
    DELETE FROM attendances 
    WHERE attendance_date < CURRENT_DATE - INTERVAL '2 years';
    
    RETURN archived_count;
END;
$$ LANGUAGE plpgsql;
```

### 13. Comprehensive Audit Trail
**Current Issue:** Basic audit fields only  
**Impact:** Medium - Limited audit capabilities  
**Effort:** Medium (1 week)  

**Enhanced Audit Table:**
```sql
CREATE TABLE audit_trail (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    table_name VARCHAR(100) NOT NULL,
    record_id UUID NOT NULL,
    action VARCHAR(20) NOT NULL, -- INSERT, UPDATE, DELETE
    old_values JSONB,
    new_values JSONB,
    changed_fields TEXT[],
    user_id UUID,
    user_email VARCHAR(255),
    user_ip INET,
    user_agent TEXT,
    session_id VARCHAR(255),
    timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    -- Indexes for performance
    CONSTRAINT idx_audit_table_record ON audit_trail(table_name, record_id),
    CONSTRAINT idx_audit_timestamp ON audit_trail(timestamp DESC),
    CONSTRAINT idx_audit_user ON audit_trail(user_id, timestamp DESC)
);

-- Partition audit table by month
CREATE TABLE audit_trail_new (LIKE audit_trail INCLUDING ALL)
    PARTITION BY RANGE (timestamp);
```

**Audit Trigger Function:**
```sql
CREATE OR REPLACE FUNCTION comprehensive_audit_trigger()
RETURNS TRIGGER AS $$
DECLARE
    old_values JSONB := NULL;
    new_values JSONB := NULL;
    changed_fields TEXT[] := ARRAY[]::TEXT[];
    field_name TEXT;
BEGIN
    -- Capture old and new values
    IF TG_OP = 'INSERT' THEN
        new_values := to_jsonb(NEW);
    ELSIF TG_OP = 'UPDATE' THEN
        old_values := to_jsonb(OLD);
        new_values := to_jsonb(NEW);
        
        -- Identify changed fields
        FOR field_name IN SELECT jsonb_object_keys(new_values) LOOP
            IF old_values->>field_name IS DISTINCT FROM new_values->>field_name THEN
                changed_fields := array_append(changed_fields, field_name);
            END IF;
        END LOOP;
        
    ELSIF TG_OP = 'DELETE' THEN
        old_values := to_jsonb(OLD);
    END IF;
    
    -- Insert audit record
    INSERT INTO audit_trail (
        table_name,
        record_id,
        action,
        old_values,
        new_values,
        changed_fields,
        user_id,
        user_email,
        user_ip,
        session_id
    ) VALUES (
        TG_TABLE_NAME,
        COALESCE(NEW.id, OLD.id),
        TG_OP,
        old_values,
        new_values,
        changed_fields,
        NULLIF(current_setting('app.current_user_id', true), '')::UUID,
        NULLIF(current_setting('app.current_user_email', true), ''),
        NULLIF(current_setting('app.current_user_ip', true), '')::INET,
        NULLIF(current_setting('app.current_session_id', true), '')
    );
    
    RETURN COALESCE(NEW, OLD);
END;
$$ LANGUAGE plpgsql;

-- Apply to sensitive tables
CREATE TRIGGER audit_employees AFTER INSERT OR UPDATE OR DELETE ON employees
    FOR EACH ROW EXECUTE FUNCTION comprehensive_audit_trigger();

CREATE TRIGGER audit_salary_history AFTER INSERT OR UPDATE OR DELETE ON employee_salary_history
    FOR EACH ROW EXECUTE FUNCTION comprehensive_audit_trigger();

-- ... apply to other sensitive tables
```

---

## 🔄 Microservices Architecture Improvements

### 14. Event-Driven Communication
**Current Issue:** Direct database dependencies between services  
**Impact:** High - Tight coupling, scalability issues  
**Effort:** High (3-4 weeks)  

**Event Store Table:**
```sql
CREATE TABLE event_store (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    aggregate_id UUID NOT NULL,
    aggregate_type VARCHAR(100) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    event_version INTEGER NOT NULL,
    event_data JSONB NOT NULL,
    metadata JSONB,
    occurred_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    published_at TIMESTAMP WITH TIME ZONE,
    is_published BOOLEAN DEFAULT false,
    
    CONSTRAINT unique_event_version UNIQUE(aggregate_id, event_version)
);

-- Indexes for event store
CREATE INDEX idx_event_store_aggregate ON event_store(aggregate_id, event_version);
CREATE INDEX idx_event_store_type ON event_store(aggregate_type, event_type);
CREATE INDEX idx_event_store_unpublished ON event_store(occurred_at) WHERE NOT is_published;
```

**Employee Events:**
```sql
-- Employee created event
INSERT INTO event_store (aggregate_id, aggregate_type, event_type, event_version, event_data)
VALUES (
    NEW.id,
    'Employee',
    'EmployeeCreated',
    1,
    jsonb_build_object(
        'employeeId', NEW.id,
        'employeeCode', NEW.employee_code,
        'fullName', NEW.first_name || ' ' || NEW.last_name,
        'email', NEW.email,
        'departmentId', NEW.department_id,
        'positionId', NEW.position_id,
        'hireDate', NEW.hire_date,
        'status', NEW.status
    )
);

-- Employee updated event
INSERT INTO event_store (aggregate_id, aggregate_type, event_type, event_version, event_data)
VALUES (
    NEW.id,
    'Employee',
    'EmployeeUpdated',
    get_next_version(NEW.id),
    jsonb_build_object(
        'employeeId', NEW.id,
        'changes', jsonb_build_object(
            'oldValues', to_jsonb(OLD),
            'newValues', to_jsonb(NEW)
        )
    )
);
```

**Event Publishing Function:**
```sql
CREATE OR REPLACE FUNCTION publish_events()
RETURNS INTEGER AS $$
DECLARE
    event_count INTEGER := 0;
    event_record RECORD;
BEGIN
    FOR event_record IN 
        SELECT * FROM event_store 
        WHERE NOT is_published 
        ORDER BY occurred_at 
        LIMIT 100
    LOOP
        -- Publish to message broker (implement in application)
        -- Mark as published
        UPDATE event_store 
        SET is_published = true, published_at = CURRENT_TIMESTAMP
        WHERE id = event_record.id;
        
        event_count := event_count + 1;
    END LOOP;
    
    RETURN event_count;
END;
$$ LANGUAGE plpgsql;
```

### 15. Service-Specific Caching Tables
**Current Issue:** Cross-service queries for basic data  
**Impact:** Medium - Performance and coupling issues  
**Effort:** Medium (1-2 weeks)  

**Employee Cache (for other services):**
```sql
-- In Attendance Service database
CREATE TABLE employee_cache (
    employee_id UUID PRIMARY KEY,
    employee_code VARCHAR(50) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL,
    department_id UUID,
    department_name VARCHAR(255),
    position_id UUID,
    position_title VARCHAR(255),
    manager_id UUID,
    manager_name VARCHAR(255),
    status VARCHAR(20) NOT NULL,
    hire_date DATE,
    is_active BOOLEAN NOT NULL DEFAULT true,
    last_updated TIMESTAMP WITH TIME ZONE NOT NULL,
    
    -- Cache freshness constraint
    CONSTRAINT chk_cache_fresh CHECK (last_updated > CURRENT_TIMESTAMP - INTERVAL '1 hour')
);

-- Indexes for cache table
CREATE INDEX idx_employee_cache_code ON employee_cache(employee_code);
CREATE INDEX idx_employee_cache_status ON employee_cache(status) WHERE is_active = true;
CREATE INDEX idx_employee_cache_department ON employee_cache(department_id);
```

**Cache Update Functions:**
```sql
-- Function to update employee cache
CREATE OR REPLACE FUNCTION update_employee_cache(
    emp_id UUID,
    emp_code VARCHAR(50),
    full_name VARCHAR(255),
    email VARCHAR(255),
    dept_id UUID,
    dept_name VARCHAR(255),
    pos_id UUID,
    pos_title VARCHAR(255),
    mgr_id UUID,
    mgr_name VARCHAR(255),
    emp_status VARCHAR(20),
    hire_date DATE
)
RETURNS void AS $$
BEGIN
    INSERT INTO employee_cache (
        employee_id, employee_code, full_name, email,
        department_id, department_name, position_id, position_title,
        manager_id, manager_name, status, hire_date, last_updated
    ) VALUES (
        emp_id, emp_code, full_name, email,
        dept_id, dept_name, pos_id, pos_title,
        mgr_id, mgr_name, emp_status, hire_date, CURRENT_TIMESTAMP
    )
    ON CONFLICT (employee_id) DO UPDATE SET
        employee_code = EXCLUDED.employee_code,
        full_name = EXCLUDED.full_name,
        email = EXCLUDED.email,
        department_id = EXCLUDED.department_id,
        department_name = EXCLUDED.department_name,
        position_id = EXCLUDED.position_id,
        position_title = EXCLUDED.position_title,
        manager_id = EXCLUDED.manager_id,
        manager_name = EXCLUDED.manager_name,
        status = EXCLUDED.status,
        hire_date = EXCLUDED.hire_date,
        last_updated = CURRENT_TIMESTAMP;
END;
$$ LANGUAGE plpgsql;

-- Cache invalidation
CREATE OR REPLACE FUNCTION invalidate_employee_cache(emp_id UUID)
RETURNS void AS $$
BEGIN
    UPDATE employee_cache 
    SET is_active = false 
    WHERE employee_id = emp_id;
END;
$$ LANGUAGE plpgsql;
```

---

## 📋 Implementation Roadmap

### Phase 1: Critical Foundation (Weeks 1-4)
**Priority: Critical - Must complete before development begins**

1. **Database Separation** (Week 1-2)
   - Create separate databases per service
   - Update service configurations
   - Remove cross-database foreign keys

2. **Row-Level Security** (Week 2)
   - Implement RLS policies
   - Update application context setting
   - Test multi-tenant isolation

3. **Table Partitioning** (Week 3-4)
   - Partition attendance and payroll tables
   - Set up automated partition creation
   - Migrate existing data

4. **Connection Pool Optimization** (Week 1)
   - Update connection pool settings
   - Monitor performance improvements

### Phase 2: Security and Compliance (Weeks 5-8)
**Priority: High - Required for production**

1. **Data Encryption** (Week 5-6)
   - Implement field-level encryption
   - Create encryption/decryption functions
   - Migrate sensitive data

2. **Enhanced Auditing** (Week 6-7)
   - Implement comprehensive audit trail
   - Set up audit triggers
   - Create audit reporting

3. **Data Masking** (Week 7)
   - Create masked views for non-production
   - Update development access policies

4. **Archiving Strategy** (Week 8)
   - Implement data archiving functions
   - Set up automated archival jobs
   - Test archive and restore procedures

### Phase 3: Performance Optimization (Weeks 9-12)
**Priority: Medium - Performance improvements**

1. **Index Optimization** (Week 9)
   - Remove redundant indexes
   - Add performance-critical indexes
   - Monitor query performance

2. **Database Functions** (Week 10)
   - Create business logic functions
   - Replace application-level complex queries
   - Test function performance

3. **Materialized Views** (Week 11)
   - Create hierarchy and summary views
   - Set up refresh strategies
   - Update application queries

4. **Read Replicas** (Week 12)
   - Set up read replica infrastructure
   - Configure application routing
   - Monitor read/write separation

### Phase 4: Architecture Improvements (Weeks 13-16)
**Priority: Medium - Long-term scalability**

1. **Event-Driven Architecture** (Week 13-14)
   - Implement event store
   - Create event publishing mechanism
   - Update service communication

2. **Service Caching** (Week 15)
   - Implement cross-service caching tables
   - Create cache update mechanisms
   - Test cache consistency

3. **Business Rules Enhancement** (Week 16)
   - Add missing constraints
   - Implement validation functions
   - Test data integrity

---

## 🎯 Quick Wins (Implement First)

### Week 1 Quick Implementations
1. **Connection Pool Optimization** - 1 day
2. **Remove Redundant Indexes** - 1 day  
3. **Add Critical Missing Indexes** - 2 days
4. **Basic Business Constraints** - 1 day

```sql
-- Quick index optimizations (execute immediately)
DROP INDEX IF EXISTS idx_employees_created_at;
DROP INDEX IF EXISTS idx_employees_updated_at;

CREATE INDEX CONCURRENTLY idx_employees_active_lookup 
ON employees(company_id, status, department_id, position_id) 
WHERE status = 'ACTIVE' AND is_deleted = false;

CREATE INDEX CONCURRENTLY idx_employees_search_optimized 
ON employees USING gin(to_tsvector('english', first_name || ' ' || last_name || ' ' || employee_code));

-- Quick constraints
ALTER TABLE employees ADD CONSTRAINT chk_hire_date_not_future 
CHECK (hire_date <= CURRENT_DATE);

ALTER TABLE employee_salary_history ADD CONSTRAINT chk_no_future_salary 
CHECK (effective_date <= CURRENT_DATE);
```

---

## 📊 Success Metrics

### Performance Metrics
- Query response time < 200ms (95th percentile)
- Database connection utilization < 70%
- Index hit ratio > 99%
- Cache hit ratio > 90%

### Security Metrics
- 100% sensitive data encrypted
- Row-level security enabled for all multi-tenant tables
- Comprehensive audit trail for all sensitive operations
- Zero cross-tenant data leakage

### Scalability Metrics
- Support for 10,000+ active employees
- Handle 1M+ attendance records per month
- Process payroll for 10,000 employees in < 1 hour
- Support 1000+ concurrent users

### Compliance Metrics
- Data retention policies implemented
- Audit trail covers 100% of sensitive operations
- Data masking in place for non-production environments
- Automated archival processes functioning

---

## 🔍 Monitoring and Maintenance

### Database Monitoring Setup
```sql
-- Create monitoring views
CREATE VIEW db_performance_metrics AS
SELECT 
    schemaname,
    tablename,
    seq_scan,
    seq_tup_read,
    idx_scan,
    idx_tup_fetch,
    n_tup_ins,
    n_tup_upd,
    n_tup_del
FROM pg_stat_user_tables;

-- Monitor slow queries
CREATE VIEW slow_queries AS
SELECT 
    query,
    calls,
    total_time,
    mean_time,
    min_time,
    max_time
FROM pg_stat_statements 
WHERE mean_time > 100 -- queries taking more than 100ms
ORDER BY mean_time DESC;

-- Monitor index usage
CREATE VIEW unused_indexes AS
SELECT 
    schemaname,
    tablename,
    indexname,
    idx_scan
FROM pg_stat_user_indexes
WHERE idx_scan < 100 -- indexes used less than 100 times
ORDER BY idx_scan ASC;
```

### Maintenance Schedule
- **Daily**: Monitor query performance, check slow queries
- **Weekly**: Analyze index usage, review audit logs
- **Monthly**: Archive old data, refresh materialized views
- **Quarterly**: Review and optimize database statistics
- **Annually**: Review and update security policies

---

## 📞 Support and Next Steps

### Documentation Updates Required
1. Update API documentation with new database functions
2. Create deployment guides for new infrastructure
3. Document new security procedures
4. Update development environment setup guides

### Training Requirements
1. Database administrators - Advanced PostgreSQL features
2. Developers - Event-driven architecture patterns
3. DevOps - Read replica and caching setup
4. Security team - New audit and monitoring procedures

### Review and Approval Process
1. **Technical Review** - Database and backend team leads
2. **Security Review** - Security team approval for encryption and audit changes
3. **Performance Review** - Load testing with new configurations
4. **Business Review** - Stakeholder approval for archival and compliance changes

---

**This document should be reviewed and updated quarterly as the system evolves and new requirements emerge.**

---
*Document created: 2024*  
*Last updated: 2024*  
*Next review: Q2 2025*
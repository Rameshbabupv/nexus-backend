-- =============================================================================
-- NEXUS HRMS - Employee Service Database Schema
-- =============================================================================
-- Service: Employee Management Service
-- Description: Core employee data, departments, positions, and organizational structure
-- Author: NEXUS Development Team
-- Created: 2024
-- Dependencies: PostgreSQL 15+, common/extensions.sql, common/functions.sql
-- =============================================================================

-- =============================================================================
-- EMPLOYEE SERVICE TABLES
-- =============================================================================

-- Companies Table (Multi-tenant support)
CREATE TABLE companies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(255) NOT NULL,
    code VARCHAR(50) NOT NULL UNIQUE,
    description TEXT,
    address_line1 VARCHAR(255),
    address_line2 VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    country VARCHAR(100),
    zip_code VARCHAR(20),
    phone_number VARCHAR(20),
    email VARCHAR(255),
    website VARCHAR(255),
    tax_id VARCHAR(50),
    registration_number VARCHAR(100),
    logo_url VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    version INTEGER DEFAULT 1
);

-- Departments Table
CREATE TABLE departments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    code VARCHAR(50) NOT NULL,
    description TEXT,
    manager_id UUID, -- Will reference employees(id)
    parent_department_id UUID REFERENCES departments(id) ON DELETE SET NULL,
    cost_center_code VARCHAR(50),
    budget_allocated DECIMAL(15,2),
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    version INTEGER DEFAULT 1,
    UNIQUE(company_id, code)
);

-- Position Levels Table
CREATE TABLE position_levels (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    name VARCHAR(100) NOT NULL,
    code VARCHAR(20) NOT NULL,
    rank INTEGER NOT NULL,
    description TEXT,
    min_salary DECIMAL(15,2),
    max_salary DECIMAL(15,2),
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    version INTEGER DEFAULT 1,
    UNIQUE(company_id, code),
    UNIQUE(company_id, rank)
);

-- Positions Table
CREATE TABLE positions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    department_id UUID NOT NULL REFERENCES departments(id) ON DELETE CASCADE,
    title VARCHAR(255) NOT NULL,
    code VARCHAR(50) NOT NULL,
    description TEXT,
    level_id UUID REFERENCES position_levels(id) ON DELETE SET NULL,
    job_summary TEXT,
    key_responsibilities TEXT[],
    required_skills TEXT[],
    preferred_qualifications TEXT[],
    min_experience_years INTEGER DEFAULT 0,
    max_experience_years INTEGER,
    reports_to_position_id UUID REFERENCES positions(id) ON DELETE SET NULL,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    version INTEGER DEFAULT 1,
    UNIQUE(company_id, code)
);

-- Employee Status Types
CREATE TYPE employee_status AS ENUM (
    'ACTIVE',
    'INACTIVE', 
    'TERMINATED',
    'RESIGNED',
    'RETIRED',
    'DECEASED',
    'ON_LEAVE',
    'SUSPENDED'
);

-- Employment Types
CREATE TYPE employment_type AS ENUM (
    'FULL_TIME',
    'PART_TIME',
    'CONTRACT',
    'TEMPORARY',
    'INTERN',
    'CONSULTANT',
    'FREELANCER'
);

-- Gender Types
CREATE TYPE gender_type AS ENUM (
    'MALE',
    'FEMALE',
    'OTHER',
    'PREFER_NOT_TO_SAY'
);

-- Marital Status Types
CREATE TYPE marital_status AS ENUM (
    'SINGLE',
    'MARRIED',
    'DIVORCED',
    'WIDOWED',
    'SEPARATED',
    'OTHER'
);

-- Employees Table (Core table)
CREATE TABLE employees (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    employee_code VARCHAR(50) NOT NULL UNIQUE,
    
    -- Personal Information
    first_name VARCHAR(100) NOT NULL,
    middle_name VARCHAR(100),
    last_name VARCHAR(100) NOT NULL,
    preferred_name VARCHAR(100),
    email VARCHAR(255) NOT NULL UNIQUE,
    personal_email VARCHAR(255),
    phone_number VARCHAR(20),
    mobile_number VARCHAR(20),
    date_of_birth DATE,
    gender gender_type,
    marital_status marital_status,
    nationality VARCHAR(100),
    
    -- Employment Information
    status employee_status NOT NULL DEFAULT 'ACTIVE',
    employment_type employment_type NOT NULL DEFAULT 'FULL_TIME',
    hire_date DATE NOT NULL,
    probation_end_date DATE,
    confirmation_date DATE,
    termination_date DATE,
    termination_reason TEXT,
    last_working_date DATE,
    
    -- Organizational Information
    department_id UUID REFERENCES departments(id) ON DELETE SET NULL,
    position_id UUID REFERENCES positions(id) ON DELETE SET NULL,
    manager_id UUID REFERENCES employees(id) ON DELETE SET NULL,
    work_location VARCHAR(255),
    
    -- Contact Information
    current_address_line1 VARCHAR(255),
    current_address_line2 VARCHAR(255),
    current_city VARCHAR(100),
    current_state VARCHAR(100),
    current_country VARCHAR(100),
    current_zip_code VARCHAR(20),
    
    permanent_address_line1 VARCHAR(255),
    permanent_address_line2 VARCHAR(255),
    permanent_city VARCHAR(100),
    permanent_state VARCHAR(100),
    permanent_country VARCHAR(100),
    permanent_zip_code VARCHAR(20),
    
    -- Additional Information
    profile_picture_url VARCHAR(500),
    bio TEXT,
    skills TEXT[],
    languages TEXT[],
    certifications TEXT[],
    
    -- System Fields
    is_deleted BOOLEAN NOT NULL DEFAULT false,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    version INTEGER DEFAULT 1,
    
    -- Constraints
    CONSTRAINT chk_hire_date_not_future CHECK (hire_date <= CURRENT_DATE),
    CONSTRAINT chk_termination_after_hire CHECK (termination_date IS NULL OR termination_date >= hire_date),
    CONSTRAINT chk_email_format CHECK (is_valid_email(email)),
    CONSTRAINT chk_personal_email_format CHECK (personal_email IS NULL OR is_valid_email(personal_email)),
    CONSTRAINT chk_phone_format CHECK (phone_number IS NULL OR is_valid_phone(phone_number)),
    CONSTRAINT chk_mobile_format CHECK (mobile_number IS NULL OR is_valid_phone(mobile_number))
);

-- Emergency Contacts Table
CREATE TABLE employee_emergency_contacts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    relationship VARCHAR(100) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    email VARCHAR(255),
    address_line1 VARCHAR(255),
    address_line2 VARCHAR(255),
    city VARCHAR(100),
    state VARCHAR(100),
    country VARCHAR(100),
    zip_code VARCHAR(20),
    is_primary BOOLEAN NOT NULL DEFAULT false,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    
    CONSTRAINT chk_emergency_email_format CHECK (email IS NULL OR is_valid_email(email)),
    CONSTRAINT chk_emergency_phone_format CHECK (is_valid_phone(phone_number))
);

-- Employee Documents Table
CREATE TABLE employee_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    document_type VARCHAR(100) NOT NULL, -- 'RESUME', 'ID_PROOF', 'ADDRESS_PROOF', 'EDUCATION', 'EXPERIENCE', etc.
    document_name VARCHAR(255) NOT NULL,
    document_number VARCHAR(100), -- For official documents
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size INTEGER,
    mime_type VARCHAR(100),
    expiry_date DATE,
    is_verified BOOLEAN NOT NULL DEFAULT false,
    verified_by UUID,
    verified_at TIMESTAMP WITH TIME ZONE,
    notes TEXT,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID
);

-- Employee Education Table
CREATE TABLE employee_education (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    degree_type VARCHAR(100) NOT NULL, -- 'HIGH_SCHOOL', 'BACHELOR', 'MASTER', 'DOCTORATE', 'DIPLOMA', 'CERTIFICATE'
    field_of_study VARCHAR(255),
    institution_name VARCHAR(255) NOT NULL,
    university_name VARCHAR(255),
    location VARCHAR(255),
    start_date DATE,
    end_date DATE,
    graduation_date DATE,
    grade_percentage DECIMAL(5,2),
    grade_gpa DECIMAL(4,2),
    is_completed BOOLEAN NOT NULL DEFAULT true,
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    
    CONSTRAINT chk_education_dates CHECK (end_date IS NULL OR start_date IS NULL OR end_date >= start_date),
    CONSTRAINT chk_grade_percentage CHECK (grade_percentage IS NULL OR (grade_percentage >= 0 AND grade_percentage <= 100)),
    CONSTRAINT chk_grade_gpa CHECK (grade_gpa IS NULL OR (grade_gpa >= 0 AND grade_gpa <= 10))
);

-- Employee Work Experience Table
CREATE TABLE employee_work_experience (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    company_name VARCHAR(255) NOT NULL,
    position_title VARCHAR(255) NOT NULL,
    department VARCHAR(100),
    location VARCHAR(255),
    start_date DATE NOT NULL,
    end_date DATE,
    is_current BOOLEAN NOT NULL DEFAULT false,
    job_description TEXT,
    key_achievements TEXT[],
    technologies_used TEXT[],
    reporting_manager VARCHAR(255),
    annual_salary DECIMAL(15,2),
    reason_for_leaving TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    
    CONSTRAINT chk_experience_dates CHECK (end_date IS NULL OR end_date >= start_date),
    CONSTRAINT chk_current_no_end_date CHECK (NOT is_current OR end_date IS NULL)
);

-- Employee Bank Details Table
CREATE TABLE employee_bank_details (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    bank_name VARCHAR(255) NOT NULL,
    branch_name VARCHAR(255),
    account_holder_name VARCHAR(255) NOT NULL,
    account_number VARCHAR(50) NOT NULL,
    account_type VARCHAR(50), -- 'SAVINGS', 'CURRENT', 'SALARY'
    ifsc_code VARCHAR(20),
    swift_code VARCHAR(20),
    routing_number VARCHAR(50),
    is_primary BOOLEAN NOT NULL DEFAULT true,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID
);

-- Employee Statutory Details Table (for compliance)
CREATE TABLE employee_statutory_details (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    
    -- Tax Related
    pan_number VARCHAR(20),
    aadhar_number VARCHAR(20), -- Encrypted
    tax_regime VARCHAR(20), -- 'OLD', 'NEW'
    
    -- Provident Fund
    pf_number VARCHAR(50),
    pf_uan VARCHAR(20),
    pf_nominee VARCHAR(255),
    pf_nominee_relationship VARCHAR(100),
    
    -- Employee State Insurance
    esi_number VARCHAR(50),
    esi_nominee VARCHAR(255),
    esi_nominee_relationship VARCHAR(100),
    
    -- Gratuity
    gratuity_nominee VARCHAR(255),
    gratuity_nominee_relationship VARCHAR(100),
    
    -- Other
    passport_number VARCHAR(50),
    passport_expiry_date DATE,
    visa_status VARCHAR(100),
    visa_expiry_date DATE,
    
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID
);

-- Employee Salary History Table
CREATE TABLE employee_salary_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    effective_date DATE NOT NULL,
    basic_salary DECIMAL(15,2) NOT NULL,
    gross_salary DECIMAL(15,2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'USD',
    salary_grade VARCHAR(50),
    increment_percentage DECIMAL(5,2),
    increment_amount DECIMAL(15,2),
    reason VARCHAR(255), -- 'PROMOTION', 'ANNUAL_INCREMENT', 'PERFORMANCE', 'MARKET_CORRECTION'
    approved_by UUID,
    approved_at TIMESTAMP WITH TIME ZONE,
    notes TEXT,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    
    CONSTRAINT chk_salary_positive CHECK (basic_salary > 0 AND gross_salary > 0),
    CONSTRAINT chk_gross_greater_basic CHECK (gross_salary >= basic_salary)
);

-- Employee Performance Reviews Table
CREATE TABLE employee_performance_reviews (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL REFERENCES employees(id) ON DELETE CASCADE,
    reviewer_id UUID NOT NULL REFERENCES employees(id),
    review_period_start DATE NOT NULL,
    review_period_end DATE NOT NULL,
    review_type VARCHAR(50) NOT NULL, -- 'ANNUAL', 'QUARTERLY', 'PROBATION', 'SPECIAL'
    overall_rating DECIMAL(3,2), -- 1.00 to 5.00
    goals_achievement_rating DECIMAL(3,2),
    technical_skills_rating DECIMAL(3,2),
    soft_skills_rating DECIMAL(3,2),
    leadership_rating DECIMAL(3,2),
    attendance_rating DECIMAL(3,2),
    strengths TEXT,
    areas_for_improvement TEXT,
    goals_for_next_period TEXT,
    reviewer_comments TEXT,
    employee_comments TEXT,
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT', -- 'DRAFT', 'SUBMITTED', 'APPROVED', 'ACKNOWLEDGED'
    submitted_at TIMESTAMP WITH TIME ZONE,
    approved_at TIMESTAMP WITH TIME ZONE,
    acknowledged_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    
    CONSTRAINT chk_review_period CHECK (review_period_end >= review_period_start),
    CONSTRAINT chk_ratings_range CHECK (
        (overall_rating IS NULL OR (overall_rating >= 1.0 AND overall_rating <= 5.0)) AND
        (goals_achievement_rating IS NULL OR (goals_achievement_rating >= 1.0 AND goals_achievement_rating <= 5.0)) AND
        (technical_skills_rating IS NULL OR (technical_skills_rating >= 1.0 AND technical_skills_rating <= 5.0)) AND
        (soft_skills_rating IS NULL OR (soft_skills_rating >= 1.0 AND soft_skills_rating <= 5.0)) AND
        (leadership_rating IS NULL OR (leadership_rating >= 1.0 AND leadership_rating <= 5.0)) AND
        (attendance_rating IS NULL OR (attendance_rating >= 1.0 AND attendance_rating <= 5.0))
    )
);

-- =============================================================================
-- INDEXES FOR PERFORMANCE OPTIMIZATION
-- =============================================================================

-- Companies Indexes
CREATE INDEX idx_companies_code ON companies(code);
CREATE INDEX idx_companies_is_active ON companies(is_active);

-- Departments Indexes
CREATE INDEX idx_departments_company_id ON departments(company_id);
CREATE INDEX idx_departments_code ON departments(company_id, code);
CREATE INDEX idx_departments_manager_id ON departments(manager_id);
CREATE INDEX idx_departments_parent_id ON departments(parent_department_id);
CREATE INDEX idx_departments_is_active ON departments(is_active);

-- Position Levels Indexes
CREATE INDEX idx_position_levels_company_id ON position_levels(company_id);
CREATE INDEX idx_position_levels_rank ON position_levels(company_id, rank);
CREATE INDEX idx_position_levels_is_active ON position_levels(is_active);

-- Positions Indexes
CREATE INDEX idx_positions_company_id ON positions(company_id);
CREATE INDEX idx_positions_department_id ON positions(department_id);
CREATE INDEX idx_positions_level_id ON positions(level_id);
CREATE INDEX idx_positions_code ON positions(company_id, code);
CREATE INDEX idx_positions_is_active ON positions(is_active);

-- Employees Indexes (Critical for performance)
CREATE INDEX idx_employees_company_id ON employees(company_id);
CREATE INDEX idx_employees_employee_code ON employees(employee_code);
CREATE INDEX idx_employees_email ON employees(email);
CREATE INDEX idx_employees_status ON employees(status);
CREATE INDEX idx_employees_department_id ON employees(department_id);
CREATE INDEX idx_employees_position_id ON employees(position_id);
CREATE INDEX idx_employees_manager_id ON employees(manager_id);
CREATE INDEX idx_employees_hire_date ON employees(hire_date);
CREATE INDEX idx_employees_full_name ON employees(first_name, last_name);
CREATE INDEX idx_employees_is_deleted ON employees(is_deleted);
CREATE INDEX idx_employees_created_at ON employees(created_at);

-- Search indexes for employees
CREATE INDEX idx_employees_search_name ON employees USING gin(to_tsvector('english', first_name || ' ' || last_name));
CREATE INDEX idx_employees_search_code ON employees USING gin(to_tsvector('english', employee_code));

-- Emergency Contacts Indexes
CREATE INDEX idx_emergency_contacts_employee_id ON employee_emergency_contacts(employee_id);
CREATE INDEX idx_emergency_contacts_is_primary ON employee_emergency_contacts(employee_id, is_primary);

-- Documents Indexes
CREATE INDEX idx_employee_documents_employee_id ON employee_documents(employee_id);
CREATE INDEX idx_employee_documents_type ON employee_documents(employee_id, document_type);
CREATE INDEX idx_employee_documents_is_active ON employee_documents(is_active);

-- Education Indexes
CREATE INDEX idx_employee_education_employee_id ON employee_education(employee_id);
CREATE INDEX idx_employee_education_degree ON employee_education(degree_type);

-- Work Experience Indexes
CREATE INDEX idx_employee_experience_employee_id ON employee_work_experience(employee_id);
CREATE INDEX idx_employee_experience_current ON employee_work_experience(employee_id, is_current);

-- Bank Details Indexes
CREATE INDEX idx_employee_bank_employee_id ON employee_bank_details(employee_id);
CREATE INDEX idx_employee_bank_is_primary ON employee_bank_details(employee_id, is_primary);

-- Statutory Details Indexes
CREATE INDEX idx_employee_statutory_employee_id ON employee_statutory_details(employee_id);

-- Salary History Indexes
CREATE INDEX idx_salary_history_employee_id ON employee_salary_history(employee_id);
CREATE INDEX idx_salary_history_effective_date ON employee_salary_history(employee_id, effective_date DESC);

-- Performance Reviews Indexes
CREATE INDEX idx_performance_reviews_employee_id ON employee_performance_reviews(employee_id);
CREATE INDEX idx_performance_reviews_reviewer_id ON employee_performance_reviews(reviewer_id);
CREATE INDEX idx_performance_reviews_period ON employee_performance_reviews(review_period_start, review_period_end);
CREATE INDEX idx_performance_reviews_status ON employee_performance_reviews(status);

-- =============================================================================
-- ADD FOREIGN KEY CONSTRAINTS (After employees table is created)
-- =============================================================================

-- Add manager foreign key to departments (delayed constraint)
ALTER TABLE departments 
ADD CONSTRAINT fk_departments_manager 
FOREIGN KEY (manager_id) REFERENCES employees(id) ON DELETE SET NULL;

-- =============================================================================
-- CREATE TRIGGERS
-- =============================================================================

-- Create audit triggers for all tables
SELECT create_standard_triggers('companies', true, true, false);
SELECT create_standard_triggers('departments', true, true, true);
SELECT create_standard_triggers('position_levels', true, true, false);
SELECT create_standard_triggers('positions', true, true, false);
SELECT create_standard_triggers('employees', true, true, true);
SELECT create_standard_triggers('employee_emergency_contacts', true, true, false);
SELECT create_standard_triggers('employee_documents', true, true, false);
SELECT create_standard_triggers('employee_education', true, true, false);
SELECT create_standard_triggers('employee_work_experience', true, true, false);
SELECT create_standard_triggers('employee_bank_details', true, true, false);
SELECT create_standard_triggers('employee_statutory_details', true, true, false);
SELECT create_standard_triggers('employee_salary_history', true, true, true);
SELECT create_standard_triggers('employee_performance_reviews', true, true, true);

-- Create specific validation triggers for employees
CREATE TRIGGER trigger_employees_validate_email
    BEFORE INSERT OR UPDATE ON employees
    FOR EACH ROW
    EXECUTE FUNCTION validate_email_trigger();

CREATE TRIGGER trigger_employees_validate_phone
    BEFORE INSERT OR UPDATE ON employees
    FOR EACH ROW
    EXECUTE FUNCTION validate_phone_trigger();

CREATE TRIGGER trigger_employees_auto_code
    BEFORE INSERT ON employees
    FOR EACH ROW
    EXECUTE FUNCTION auto_generate_employee_code();

-- =============================================================================
-- SCHEMA VALIDATION QUERIES
-- =============================================================================

-- Verify all tables are created
SELECT 
    table_name,
    table_type
FROM information_schema.tables 
WHERE table_schema = 'public' 
    AND table_name IN (
        'companies', 'departments', 'position_levels', 'positions', 'employees',
        'employee_emergency_contacts', 'employee_documents', 'employee_education',
        'employee_work_experience', 'employee_bank_details', 'employee_statutory_details',
        'employee_salary_history', 'employee_performance_reviews'
    )
ORDER BY table_name;

-- Verify indexes are created
SELECT 
    schemaname,
    tablename,
    indexname,
    indexdef
FROM pg_indexes 
WHERE tablename LIKE 'employee%' OR tablename IN ('companies', 'departments', 'positions', 'position_levels')
ORDER BY tablename, indexname;

-- Verify foreign keys
SELECT
    tc.table_name,
    kcu.column_name,
    ccu.table_name AS foreign_table_name,
    ccu.column_name AS foreign_column_name
FROM information_schema.table_constraints tc
JOIN information_schema.key_column_usage kcu ON tc.constraint_name = kcu.constraint_name
JOIN information_schema.constraint_column_usage ccu ON ccu.constraint_name = tc.constraint_name
WHERE tc.constraint_type = 'FOREIGN KEY'
    AND tc.table_schema = 'public'
    AND (tc.table_name LIKE 'employee%' OR tc.table_name IN ('companies', 'departments', 'positions', 'position_levels'))
ORDER BY tc.table_name, kcu.column_name;

-- =============================================================================
-- SUMMARY
-- =============================================================================

/*
Employee Service Schema includes:

CORE TABLES:
✅ companies - Multi-tenant company information
✅ departments - Organizational departments with hierarchy
✅ position_levels - Job levels/grades
✅ positions - Job positions/roles
✅ employees - Core employee information

EMPLOYEE RELATED TABLES:
✅ employee_emergency_contacts - Emergency contact information
✅ employee_documents - Document management
✅ employee_education - Educational background
✅ employee_work_experience - Previous work experience
✅ employee_bank_details - Banking information for payroll
✅ employee_statutory_details - Compliance-related information
✅ employee_salary_history - Salary change tracking
✅ employee_performance_reviews - Performance management

FEATURES IMPLEMENTED:
✅ UUID primary keys for all tables
✅ Comprehensive audit trails (created_at, updated_at, created_by, updated_by)
✅ Soft delete support with is_deleted flag
✅ Version control with version field
✅ Data validation with check constraints
✅ Performance optimized with proper indexes
✅ Full-text search capabilities
✅ Referential integrity with foreign keys
✅ Audit triggers for change tracking
✅ Validation triggers for data quality

This schema provides the foundation for all other services and supports:
- Multi-tenant operations
- Complete employee lifecycle management  
- Organizational hierarchy
- Document management
- Performance tracking
- Salary history
- Compliance requirements
*/
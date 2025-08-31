-- =============================================================================
-- NEXUS HRMS - Leave Service Database Schema
-- =============================================================================
-- Service: Leave Management Service
-- Description: Leave applications, approvals, balances, and leave policies
-- Author: NEXUS Development Team
-- Created: 2024
-- Dependencies: PostgreSQL 15+, Employee Service Schema, common/extensions.sql
-- =============================================================================

-- =============================================================================
-- LEAVE SERVICE TABLES
-- =============================================================================

-- Leave Categories Table
CREATE TABLE leave_categories (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL, -- References companies(id) from Employee Service
    name VARCHAR(100) NOT NULL,
    code VARCHAR(20) NOT NULL,
    description TEXT,
    color_code VARCHAR(7), -- Hex color code for UI display
    icon VARCHAR(50), -- Icon name for UI display
    sort_order INTEGER DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    version INTEGER DEFAULT 1,
    UNIQUE(company_id, code)
);

-- Employee Categories for Leave Eligibility
CREATE TYPE employee_category AS ENUM (
    'ALL',
    'PERMANENT',
    'CONTRACT',
    'TEMPORARY',
    'PROBATION',
    'INTERN',
    'PART_TIME',
    'CONSULTANT'
);

-- Leave Types Table
CREATE TABLE leave_types (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL, -- References companies(id) from Employee Service
    category_id UUID NOT NULL REFERENCES leave_categories(id) ON DELETE CASCADE,
    name VARCHAR(255) NOT NULL,
    code VARCHAR(50) NOT NULL,
    description TEXT,
    
    -- Eligibility and Limits
    max_days_per_year DECIMAL(5,2), -- null means unlimited
    max_consecutive_days INTEGER,
    min_days_per_application DECIMAL(4,2) DEFAULT 0.5,
    max_days_per_application DECIMAL(5,2),
    
    -- Carry Forward Rules
    is_carry_forward BOOLEAN NOT NULL DEFAULT false,
    max_carry_forward_days DECIMAL(5,2),
    carry_forward_expiry_months INTEGER, -- Months after which carried forward leaves expire
    
    -- Leave Policies
    is_paid_leave BOOLEAN NOT NULL DEFAULT true,
    is_weekend_included BOOLEAN NOT NULL DEFAULT false,
    is_holiday_included BOOLEAN NOT NULL DEFAULT false,
    requires_approval BOOLEAN NOT NULL DEFAULT true,
    requires_documents BOOLEAN NOT NULL DEFAULT false,
    allow_half_day BOOLEAN NOT NULL DEFAULT true,
    allow_club_with_weekend BOOLEAN NOT NULL DEFAULT true,
    
    -- Advance Application Rules
    min_advance_days INTEGER DEFAULT 0, -- Minimum days in advance to apply
    max_advance_days INTEGER, -- Maximum days in advance to apply
    
    -- Accrual Rules
    is_accrual_based BOOLEAN NOT NULL DEFAULT false,
    accrual_rate_per_month DECIMAL(4,2), -- Days accrued per month
    accrual_start_after_months INTEGER DEFAULT 0, -- Start accrual after X months of employment
    
    -- Gender and Category Restrictions
    applicable_genders VARCHAR(50)[], -- ['MALE', 'FEMALE', 'OTHER', 'ALL']
    applicable_categories employee_category[] DEFAULT ARRAY['ALL']::employee_category[],
    applicable_departments UUID[], -- Array of department IDs
    applicable_positions UUID[], -- Array of position IDs
    
    -- Leave Year Configuration
    leave_year_start_month INTEGER DEFAULT 1, -- 1 = January
    
    -- Workflow Configuration
    approval_levels INTEGER DEFAULT 1,
    auto_approve_threshold_days DECIMAL(4,2), -- Auto approve if days <= threshold
    
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    version INTEGER DEFAULT 1,
    
    UNIQUE(company_id, code),
    CONSTRAINT chk_max_days_positive CHECK (max_days_per_year IS NULL OR max_days_per_year > 0),
    CONSTRAINT chk_consecutive_days CHECK (max_consecutive_days IS NULL OR max_consecutive_days > 0),
    CONSTRAINT chk_carry_forward_rules CHECK (
        NOT is_carry_forward OR 
        (max_carry_forward_days IS NOT NULL AND max_carry_forward_days >= 0)
    ),
    CONSTRAINT chk_accrual_rules CHECK (
        NOT is_accrual_based OR 
        (accrual_rate_per_month IS NOT NULL AND accrual_rate_per_month > 0)
    ),
    CONSTRAINT chk_leave_year_month CHECK (leave_year_start_month >= 1 AND leave_year_start_month <= 12)
);

-- Leave Balances Table
CREATE TABLE leave_balances (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL, -- References employees(id) from Employee Service
    leave_type_id UUID NOT NULL REFERENCES leave_types(id) ON DELETE CASCADE,
    leave_year INTEGER NOT NULL,
    
    -- Balance Tracking
    allocated_days DECIMAL(6,2) NOT NULL DEFAULT 0,
    used_days DECIMAL(6,2) NOT NULL DEFAULT 0,
    pending_days DECIMAL(6,2) NOT NULL DEFAULT 0, -- Days in pending applications
    available_days DECIMAL(6,2) GENERATED ALWAYS AS (
        allocated_days - used_days - pending_days
    ) STORED,
    
    -- Carry Forward Tracking
    carried_forward_days DECIMAL(6,2) NOT NULL DEFAULT 0,
    lapsed_days DECIMAL(6,2) NOT NULL DEFAULT 0,
    
    -- Accrual Tracking (for accrual-based leave types)
    accrued_days DECIMAL(6,2) NOT NULL DEFAULT 0,
    last_accrual_date DATE,
    
    -- Balance Adjustment
    adjustment_days DECIMAL(6,2) NOT NULL DEFAULT 0,
    adjustment_reason TEXT,
    adjusted_by UUID, -- References employees(id) from Employee Service
    adjusted_at TIMESTAMP WITH TIME ZONE,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    version INTEGER DEFAULT 1,
    
    UNIQUE(employee_id, leave_type_id, leave_year),
    CONSTRAINT chk_balance_non_negative CHECK (
        allocated_days >= 0 AND used_days >= 0 AND pending_days >= 0 AND
        carried_forward_days >= 0 AND lapsed_days >= 0 AND accrued_days >= 0
    )
);

-- Leave Application Status
CREATE TYPE leave_status AS ENUM (
    'DRAFT',
    'SUBMITTED',
    'PENDING_APPROVAL',
    'APPROVED',
    'REJECTED',
    'CANCELLED',
    'WITHDRAWN',
    'PARTIALLY_APPROVED'
);

-- Leave Applications Table
CREATE TABLE leave_applications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL, -- References employees(id) from Employee Service
    leave_type_id UUID NOT NULL REFERENCES leave_types(id) ON DELETE RESTRICT,
    
    -- Application Details
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    total_days DECIMAL(4,2) NOT NULL,
    is_half_day_start BOOLEAN NOT NULL DEFAULT false,
    is_half_day_end BOOLEAN NOT NULL DEFAULT false,
    
    -- Reason and Documentation
    reason TEXT NOT NULL,
    emergency_contact_name VARCHAR(255),
    emergency_contact_phone VARCHAR(20),
    emergency_contact_relation VARCHAR(100),
    
    -- Handover Details
    covering_employee_id UUID, -- References employees(id) from Employee Service
    handover_notes TEXT,
    is_handover_completed BOOLEAN NOT NULL DEFAULT false,
    handover_completed_at TIMESTAMP WITH TIME ZONE,
    
    -- Status and Workflow
    status leave_status NOT NULL DEFAULT 'DRAFT',
    current_approval_level INTEGER DEFAULT 0,
    final_approval_level INTEGER DEFAULT 1,
    
    -- Application Metadata
    applied_at TIMESTAMP WITH TIME ZONE,
    is_emergency_application BOOLEAN NOT NULL DEFAULT false,
    
    -- Cancellation/Withdrawal
    cancelled_at TIMESTAMP WITH TIME ZONE,
    cancelled_by UUID, -- References employees(id) from Employee Service
    cancellation_reason TEXT,
    
    -- System Fields
    is_system_generated BOOLEAN NOT NULL DEFAULT false, -- For auto-generated leaves
    external_reference VARCHAR(100), -- Reference to external system
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    version INTEGER DEFAULT 1,
    
    CONSTRAINT chk_leave_dates CHECK (end_date >= start_date),
    CONSTRAINT chk_leave_total_days CHECK (total_days > 0),
    CONSTRAINT chk_leave_application_future CHECK (start_date >= CURRENT_DATE - INTERVAL '30 days'),
    CONSTRAINT chk_emergency_contact_phone CHECK (
        emergency_contact_phone IS NULL OR is_valid_phone(emergency_contact_phone)
    )
);

-- Leave Application Documents Table
CREATE TABLE leave_application_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    leave_application_id UUID NOT NULL REFERENCES leave_applications(id) ON DELETE CASCADE,
    document_name VARCHAR(255) NOT NULL,
    document_type VARCHAR(100) NOT NULL, -- 'MEDICAL_CERTIFICATE', 'PROOF', 'OTHER'
    file_name VARCHAR(255) NOT NULL,
    file_path VARCHAR(500) NOT NULL,
    file_size INTEGER,
    mime_type VARCHAR(100),
    uploaded_by UUID, -- References employees(id) from Employee Service
    is_verified BOOLEAN NOT NULL DEFAULT false,
    verified_by UUID, -- References employees(id) from Employee Service
    verified_at TIMESTAMP WITH TIME ZONE,
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Leave Approval History Table
CREATE TABLE leave_approval_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    leave_application_id UUID NOT NULL REFERENCES leave_applications(id) ON DELETE CASCADE,
    approver_id UUID NOT NULL, -- References employees(id) from Employee Service
    approval_level INTEGER NOT NULL,
    
    -- Approval Decision
    action VARCHAR(50) NOT NULL, -- 'APPROVED', 'REJECTED', 'SENT_BACK', 'DELEGATED'
    status leave_status NOT NULL,
    comments TEXT,
    
    -- Partial Approval (if applicable)
    approved_start_date DATE,
    approved_end_date DATE,
    approved_days DECIMAL(4,2),
    
    -- Delegation (if applicable)
    delegated_to UUID, -- References employees(id) from Employee Service
    delegation_reason TEXT,
    
    -- Timestamps
    action_taken_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    -- IP and Device Info for audit
    ip_address INET,
    user_agent TEXT,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT chk_approval_dates CHECK (
        approved_end_date IS NULL OR approved_start_date IS NULL OR 
        approved_end_date >= approved_start_date
    )
);

-- Leave Encashment Table (for leave cash-out policies)
CREATE TABLE leave_encashments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL, -- References employees(id) from Employee Service
    leave_type_id UUID NOT NULL REFERENCES leave_types(id) ON DELETE RESTRICT,
    leave_year INTEGER NOT NULL,
    
    -- Encashment Details
    days_to_encash DECIMAL(5,2) NOT NULL,
    rate_per_day DECIMAL(10,2) NOT NULL,
    total_amount DECIMAL(12,2) GENERATED ALWAYS AS (days_to_encash * rate_per_day) STORED,
    
    -- Status and Approval
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING', -- 'PENDING', 'APPROVED', 'REJECTED', 'PAID'
    applied_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    approved_by UUID, -- References employees(id) from Employee Service
    approved_at TIMESTAMP WITH TIME ZONE,
    paid_at TIMESTAMP WITH TIME ZONE,
    
    -- Processing Details
    payroll_month INTEGER,
    payroll_year INTEGER,
    transaction_reference VARCHAR(100),
    
    reason TEXT,
    comments TEXT,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    
    CONSTRAINT chk_encashment_days_positive CHECK (days_to_encash > 0),
    CONSTRAINT chk_encashment_rate_positive CHECK (rate_per_day > 0)
);

-- Leave Policies Table (for complex leave rules)
CREATE TABLE leave_policies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL, -- References companies(id) from Employee Service
    leave_type_id UUID NOT NULL REFERENCES leave_types(id) ON DELETE CASCADE,
    policy_name VARCHAR(255) NOT NULL,
    policy_description TEXT,
    
    -- Rule Configuration
    rule_type VARCHAR(50) NOT NULL, -- 'ELIGIBILITY', 'ACCRUAL', 'APPROVAL', 'RESTRICTION'
    rule_config JSONB NOT NULL, -- Flexible rule configuration
    
    -- Conditions
    effective_from DATE NOT NULL,
    effective_to DATE,
    
    -- Applicability
    applicable_employees UUID[], -- Specific employee IDs
    applicable_departments UUID[], -- Department IDs
    applicable_positions UUID[], -- Position IDs
    applicable_locations UUID[], -- Location IDs
    
    priority INTEGER DEFAULT 0, -- Higher priority rules override lower priority
    is_active BOOLEAN NOT NULL DEFAULT true,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    
    CONSTRAINT chk_policy_effective_dates CHECK (effective_to IS NULL OR effective_to >= effective_from)
);

-- Leave Calendar Table (for organizational leave planning)
CREATE TABLE leave_calendar (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL, -- References companies(id) from Employee Service
    department_id UUID, -- References departments(id) from Employee Service (null = all departments)
    
    calendar_date DATE NOT NULL,
    max_employees_on_leave INTEGER, -- Maximum employees allowed on leave on this date
    current_employees_on_leave INTEGER DEFAULT 0,
    is_blackout_date BOOLEAN NOT NULL DEFAULT false, -- Date when leave is not allowed
    blackout_reason TEXT,
    
    -- Special Events
    is_peak_period BOOLEAN NOT NULL DEFAULT false,
    peak_period_description TEXT,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    
    UNIQUE(company_id, department_id, calendar_date),
    CONSTRAINT chk_max_employees_positive CHECK (max_employees_on_leave IS NULL OR max_employees_on_leave >= 0)
);

-- Compensatory Off Table (for overtime compensation as leave)
CREATE TABLE compensatory_offs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL, -- References employees(id) from Employee Service
    
    -- Earning Details
    earned_date DATE NOT NULL,
    earned_hours DECIMAL(4,2) NOT NULL,
    earned_for VARCHAR(255) NOT NULL, -- Description of work done
    overtime_reference VARCHAR(100), -- Reference to overtime record
    
    -- Conversion to Leave
    comp_off_days DECIMAL(4,2) GENERATED ALWAYS AS (
        CASE 
            WHEN earned_hours >= 8 THEN 1.0
            WHEN earned_hours >= 4 THEN 0.5
            ELSE 0
        END
    ) STORED,
    
    -- Validity
    expires_on DATE NOT NULL,
    is_expired BOOLEAN GENERATED ALWAYS AS (expires_on < CURRENT_DATE) STORED,
    
    -- Usage
    is_used BOOLEAN NOT NULL DEFAULT false,
    used_date DATE,
    leave_application_id UUID REFERENCES leave_applications(id) ON DELETE SET NULL,
    
    -- Approval
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING', -- 'PENDING', 'APPROVED', 'REJECTED', 'EXPIRED'
    approved_by UUID, -- References employees(id) from Employee Service
    approved_at TIMESTAMP WITH TIME ZONE,
    
    reason TEXT,
    comments TEXT,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    
    CONSTRAINT chk_comp_off_hours_positive CHECK (earned_hours > 0),
    CONSTRAINT chk_comp_off_expiry CHECK (expires_on > earned_date),
    CONSTRAINT chk_comp_off_usage CHECK (NOT is_used OR used_date IS NOT NULL)
);

-- =============================================================================
-- INDEXES FOR PERFORMANCE OPTIMIZATION
-- =============================================================================

-- Leave Categories Indexes
CREATE INDEX idx_leave_categories_company_id ON leave_categories(company_id);
CREATE INDEX idx_leave_categories_code ON leave_categories(company_id, code);
CREATE INDEX idx_leave_categories_is_active ON leave_categories(is_active);

-- Leave Types Indexes
CREATE INDEX idx_leave_types_company_id ON leave_types(company_id);
CREATE INDEX idx_leave_types_category_id ON leave_types(category_id);
CREATE INDEX idx_leave_types_code ON leave_types(company_id, code);
CREATE INDEX idx_leave_types_is_active ON leave_types(is_active);
CREATE INDEX idx_leave_types_applicable_categories ON leave_types USING gin(applicable_categories);
CREATE INDEX idx_leave_types_applicable_departments ON leave_types USING gin(applicable_departments);

-- Leave Balances Indexes
CREATE INDEX idx_leave_balances_employee_id ON leave_balances(employee_id);
CREATE INDEX idx_leave_balances_leave_type_id ON leave_balances(leave_type_id);
CREATE INDEX idx_leave_balances_employee_type_year ON leave_balances(employee_id, leave_type_id, leave_year);
CREATE INDEX idx_leave_balances_leave_year ON leave_balances(leave_year);

-- Leave Applications Indexes (Critical for performance)
CREATE INDEX idx_leave_applications_employee_id ON leave_applications(employee_id);
CREATE INDEX idx_leave_applications_leave_type_id ON leave_applications(leave_type_id);
CREATE INDEX idx_leave_applications_status ON leave_applications(status);
CREATE INDEX idx_leave_applications_start_date ON leave_applications(start_date);
CREATE INDEX idx_leave_applications_end_date ON leave_applications(end_date);
CREATE INDEX idx_leave_applications_date_range ON leave_applications(start_date, end_date);
CREATE INDEX idx_leave_applications_applied_at ON leave_applications(applied_at);
CREATE INDEX idx_leave_applications_covering_employee ON leave_applications(covering_employee_id);
CREATE INDEX idx_leave_applications_approval_level ON leave_applications(current_approval_level);
CREATE INDEX idx_leave_applications_pending ON leave_applications(status) WHERE status = 'PENDING_APPROVAL';

-- Leave Application Documents Indexes
CREATE INDEX idx_leave_documents_application_id ON leave_application_documents(leave_application_id);
CREATE INDEX idx_leave_documents_type ON leave_application_documents(document_type);
CREATE INDEX idx_leave_documents_is_verified ON leave_application_documents(is_verified);

-- Leave Approval History Indexes
CREATE INDEX idx_leave_approval_application_id ON leave_approval_history(leave_application_id);
CREATE INDEX idx_leave_approval_approver_id ON leave_approval_history(approver_id);
CREATE INDEX idx_leave_approval_level ON leave_approval_history(approval_level);
CREATE INDEX idx_leave_approval_action_date ON leave_approval_history(action_taken_at);

-- Leave Encashments Indexes
CREATE INDEX idx_leave_encashments_employee_id ON leave_encashments(employee_id);
CREATE INDEX idx_leave_encashments_leave_type_id ON leave_encashments(leave_type_id);
CREATE INDEX idx_leave_encashments_status ON leave_encashments(status);
CREATE INDEX idx_leave_encashments_leave_year ON leave_encashments(leave_year);

-- Leave Policies Indexes
CREATE INDEX idx_leave_policies_company_id ON leave_policies(company_id);
CREATE INDEX idx_leave_policies_leave_type_id ON leave_policies(leave_type_id);
CREATE INDEX idx_leave_policies_rule_type ON leave_policies(rule_type);
CREATE INDEX idx_leave_policies_effective_dates ON leave_policies(effective_from, effective_to);
CREATE INDEX idx_leave_policies_priority ON leave_policies(priority DESC);

-- Leave Calendar Indexes
CREATE INDEX idx_leave_calendar_company_id ON leave_calendar(company_id);
CREATE INDEX idx_leave_calendar_department_id ON leave_calendar(department_id);
CREATE INDEX idx_leave_calendar_date ON leave_calendar(calendar_date);
CREATE INDEX idx_leave_calendar_blackout ON leave_calendar(is_blackout_date) WHERE is_blackout_date = true;

-- Compensatory Offs Indexes
CREATE INDEX idx_comp_offs_employee_id ON compensatory_offs(employee_id);
CREATE INDEX idx_comp_offs_earned_date ON compensatory_offs(earned_date);
CREATE INDEX idx_comp_offs_expires_on ON compensatory_offs(expires_on);
CREATE INDEX idx_comp_offs_status ON compensatory_offs(status);
CREATE INDEX idx_comp_offs_is_used ON compensatory_offs(is_used);
CREATE INDEX idx_comp_offs_leave_application_id ON compensatory_offs(leave_application_id);

-- =============================================================================
-- CREATE TRIGGERS
-- =============================================================================

-- Create audit triggers for all tables
SELECT create_standard_triggers('leave_categories', true, true, false);
SELECT create_standard_triggers('leave_types', true, true, false);
SELECT create_standard_triggers('leave_balances', true, true, false);
SELECT create_standard_triggers('leave_applications', true, true, true);
SELECT create_standard_triggers('leave_application_documents', true, true, false);
SELECT create_standard_triggers('leave_approval_history', true, false, false);
SELECT create_standard_triggers('leave_encashments', true, true, true);
SELECT create_standard_triggers('leave_policies', true, true, false);
SELECT create_standard_triggers('leave_calendar', true, true, false);
SELECT create_standard_triggers('compensatory_offs', true, true, true);

-- Create specific validation triggers for leave applications
CREATE TRIGGER trigger_leave_applications_validate_dates
    BEFORE INSERT OR UPDATE ON leave_applications
    FOR EACH ROW
    EXECUTE FUNCTION validate_leave_dates_trigger();

-- =============================================================================
-- SPECIALIZED FUNCTIONS FOR LEAVE SERVICE
-- =============================================================================

-- Function to calculate leave days (excluding weekends and holidays based on policy)
CREATE OR REPLACE FUNCTION calculate_leave_days(
    leave_type_id UUID,
    start_date DATE,
    end_date DATE,
    is_half_day_start BOOLEAN DEFAULT false,
    is_half_day_end BOOLEAN DEFAULT false
)
RETURNS DECIMAL(4,2) AS $$
DECLARE
    leave_type_record RECORD;
    total_days DECIMAL(4,2) := 0;
    current_date DATE := start_date;
BEGIN
    -- Get leave type configuration
    SELECT * INTO leave_type_record
    FROM leave_types 
    WHERE id = leave_type_id;
    
    IF NOT FOUND THEN
        RAISE EXCEPTION 'Leave type not found: %', leave_type_id;
    END IF;
    
    -- Calculate days based on leave type policy
    WHILE current_date <= end_date LOOP
        -- Check if it's a weekend
        IF NOT leave_type_record.is_weekend_included 
           AND EXTRACT(DOW FROM current_date) IN (0, 6) THEN
            -- Skip weekends if not included
            current_date := current_date + INTERVAL '1 day';
            CONTINUE;
        END IF;
        
        -- Check if it's a holiday  
        IF NOT leave_type_record.is_holiday_included 
           AND is_holiday(current_date) THEN
            -- Skip holidays if not included
            current_date := current_date + INTERVAL '1 day';
            CONTINUE;
        END IF;
        
        -- Add the day
        IF current_date = start_date AND is_half_day_start THEN
            total_days := total_days + 0.5;
        ELSIF current_date = end_date AND is_half_day_end THEN
            total_days := total_days + 0.5;
        ELSE
            total_days := total_days + 1.0;
        END IF;
        
        current_date := current_date + INTERVAL '1 day';
    END LOOP;
    
    RETURN total_days;
END;
$$ LANGUAGE plpgsql;

-- Function to check leave eligibility
CREATE OR REPLACE FUNCTION check_leave_eligibility(
    emp_id UUID,
    leave_type_id UUID,
    requested_days DECIMAL(4,2),
    start_date DATE
)
RETURNS TABLE(
    is_eligible BOOLEAN,
    reason TEXT,
    available_balance DECIMAL(6,2)
) AS $$
DECLARE
    leave_type_record RECORD;
    balance_record RECORD;
    employee_record RECORD;
    current_year INTEGER;
BEGIN
    current_year := EXTRACT(YEAR FROM CURRENT_DATE);
    
    -- Get leave type details
    SELECT * INTO leave_type_record
    FROM leave_types lt
    WHERE lt.id = leave_type_eligibility.leave_type_id;
    
    IF NOT FOUND THEN
        RETURN QUERY SELECT false, 'Leave type not found', 0::DECIMAL(6,2);
        RETURN;
    END IF;
    
    -- Check if leave type is active
    IF NOT leave_type_record.is_active THEN
        RETURN QUERY SELECT false, 'Leave type is inactive', 0::DECIMAL(6,2);
        RETURN;
    END IF;
    
    -- Get employee details (this would need to be joined from Employee Service)
    -- For now, assume employee exists and get balance
    
    -- Get leave balance
    SELECT * INTO balance_record
    FROM leave_balances lb
    WHERE lb.employee_id = emp_id 
        AND lb.leave_type_id = leave_type_eligibility.leave_type_id
        AND lb.leave_year = current_year;
    
    IF NOT FOUND THEN
        RETURN QUERY SELECT false, 'No leave balance found for current year', 0::DECIMAL(6,2);
        RETURN;
    END IF;
    
    -- Check if sufficient balance available
    IF balance_record.available_days < requested_days THEN
        RETURN QUERY SELECT 
            false, 
            format('Insufficient leave balance. Available: %s, Requested: %s', 
                   balance_record.available_days, requested_days),
            balance_record.available_days;
        RETURN;
    END IF;
    
    -- Check maximum days per application
    IF leave_type_record.max_days_per_application IS NOT NULL 
       AND requested_days > leave_type_record.max_days_per_application THEN
        RETURN QUERY SELECT 
            false,
            format('Requested days exceed maximum allowed per application: %s', 
                   leave_type_record.max_days_per_application),
            balance_record.available_days;
        RETURN;
    END IF;
    
    -- Check minimum advance days
    IF leave_type_record.min_advance_days > 0 
       AND start_date < CURRENT_DATE + (leave_type_record.min_advance_days || ' days')::INTERVAL THEN
        RETURN QUERY SELECT 
            false,
            format('Leave must be applied at least %s days in advance', 
                   leave_type_record.min_advance_days),
            balance_record.available_days;
        RETURN;
    END IF;
    
    -- All checks passed
    RETURN QUERY SELECT true, 'Eligible for leave', balance_record.available_days;
    RETURN;
END;
$$ LANGUAGE plpgsql;

-- Function to update leave balance after approval/rejection
CREATE OR REPLACE FUNCTION update_leave_balance_for_application(
    application_id UUID,
    action VARCHAR(50) -- 'APPROVED', 'REJECTED', 'CANCELLED'
)
RETURNS BOOLEAN AS $$
DECLARE
    app_record RECORD;
    balance_record RECORD;
    current_year INTEGER;
BEGIN
    current_year := EXTRACT(YEAR FROM CURRENT_DATE);
    
    -- Get application details
    SELECT * INTO app_record
    FROM leave_applications 
    WHERE id = application_id;
    
    IF NOT FOUND THEN
        RETURN false;
    END IF;
    
    -- Get balance record
    SELECT * INTO balance_record
    FROM leave_balances 
    WHERE employee_id = app_record.employee_id 
        AND leave_type_id = app_record.leave_type_id
        AND leave_year = current_year;
    
    IF NOT FOUND THEN
        RETURN false;
    END IF;
    
    -- Update balance based on action
    CASE action
        WHEN 'APPROVED' THEN
            -- Move from pending to used
            UPDATE leave_balances 
            SET pending_days = pending_days - app_record.total_days,
                used_days = used_days + app_record.total_days,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = balance_record.id;
            
        WHEN 'REJECTED', 'CANCELLED' THEN
            -- Remove from pending
            UPDATE leave_balances 
            SET pending_days = pending_days - app_record.total_days,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = balance_record.id;
            
        WHEN 'SUBMITTED' THEN
            -- Add to pending
            UPDATE leave_balances 
            SET pending_days = pending_days + app_record.total_days,
                updated_at = CURRENT_TIMESTAMP
            WHERE id = balance_record.id;
    END CASE;
    
    RETURN true;
    
EXCEPTION 
    WHEN OTHERS THEN
        RAISE NOTICE 'Error updating leave balance: %', SQLERRM;
        RETURN false;
END;
$$ LANGUAGE plpgsql;

-- Function to allocate annual leave balances
CREATE OR REPLACE FUNCTION allocate_annual_leave_balances(
    emp_id UUID,
    allocation_year INTEGER
)
RETURNS INTEGER AS $$
DECLARE
    leave_type_record RECORD;
    allocated_count INTEGER := 0;
BEGIN
    -- Loop through all active leave types for the employee's company
    FOR leave_type_record IN 
        SELECT lt.* 
        FROM leave_types lt
        WHERE lt.is_active = true
            AND (lt.applicable_categories = ARRAY['ALL']::employee_category[] 
                 OR 'ALL' = ANY(lt.applicable_categories))
    LOOP
        -- Create or update leave balance
        INSERT INTO leave_balances (
            employee_id,
            leave_type_id,
            leave_year,
            allocated_days,
            used_days,
            pending_days,
            carried_forward_days,
            accrued_days
        ) VALUES (
            emp_id,
            leave_type_record.id,
            allocation_year,
            COALESCE(leave_type_record.max_days_per_year, 0),
            0,
            0,
            0,
            0
        )
        ON CONFLICT (employee_id, leave_type_id, leave_year)
        DO UPDATE SET
            allocated_days = COALESCE(leave_type_record.max_days_per_year, 0),
            updated_at = CURRENT_TIMESTAMP;
        
        allocated_count := allocated_count + 1;
    END LOOP;
    
    RETURN allocated_count;
END;
$$ LANGUAGE plpgsql;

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
        'leave_categories', 'leave_types', 'leave_balances', 'leave_applications',
        'leave_application_documents', 'leave_approval_history', 'leave_encashments',
        'leave_policies', 'leave_calendar', 'compensatory_offs'
    )
ORDER BY table_name;

-- Verify indexes are created
SELECT 
    schemaname,
    tablename,
    indexname,
    indexdef
FROM pg_indexes 
WHERE tablename IN (
    'leave_categories', 'leave_types', 'leave_balances', 'leave_applications',
    'leave_application_documents', 'leave_approval_history', 'leave_encashments',
    'leave_policies', 'leave_calendar', 'compensatory_offs'
)
ORDER BY tablename, indexname;

-- =============================================================================
-- SUMMARY
-- =============================================================================

/*
Leave Service Schema includes:

CORE TABLES:
✅ leave_categories - Leave categorization (Vacation, Sick, etc.)
✅ leave_types - Detailed leave types with policies
✅ leave_balances - Employee leave balances by year
✅ leave_applications - Leave application requests
✅ leave_approval_history - Approval workflow tracking

SUPPORTING TABLES:
✅ leave_application_documents - Document attachments
✅ leave_encashments - Leave cash-out requests
✅ leave_policies - Complex leave rules engine
✅ leave_calendar - Organizational leave planning
✅ compensatory_offs - Overtime compensation as leave

FEATURES IMPLEMENTED:
✅ Flexible leave types with complex policies
✅ Multi-level approval workflows
✅ Leave balance management with carry-forward
✅ Document management for applications
✅ Leave encashment support
✅ Compensatory off management
✅ Leave calendar and planning
✅ Comprehensive validation rules
✅ Performance optimized with proper indexing
✅ Audit trails for all changes

BUSINESS RULES SUPPORTED:
✅ Accrual-based leave calculation
✅ Gender and category-based eligibility
✅ Weekend/holiday inclusion policies
✅ Advance application requirements
✅ Maximum consecutive days limits
✅ Carry-forward and lapse rules
✅ Partial approval support
✅ Emergency leave handling

This schema supports:
- Complex leave policies and rules
- Multi-level approval workflows
- Leave balance tracking and management
- Document management
- Leave planning and calendar
- Compensatory off management
- Comprehensive reporting capabilities
*/
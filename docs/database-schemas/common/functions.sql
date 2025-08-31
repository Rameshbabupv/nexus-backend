-- =============================================================================
-- NEXUS HRMS - Common Database Functions
-- =============================================================================
-- Description: Shared utility functions used across all NEXUS services
-- Author: NEXUS Development Team
-- Created: 2024
-- Dependencies: PostgreSQL 15+, uuid-ossp extension
-- =============================================================================

-- =============================================================================
-- AUDIT TRAIL FUNCTIONS
-- =============================================================================

-- Function to update the 'updated_at' timestamp automatically
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Function to set created_at and updated_at on insert
CREATE OR REPLACE FUNCTION set_audit_timestamps()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        NEW.created_at = COALESCE(NEW.created_at, CURRENT_TIMESTAMP);
        NEW.updated_at = COALESCE(NEW.updated_at, CURRENT_TIMESTAMP);
        RETURN NEW;
    ELSIF TG_OP = 'UPDATE' THEN
        NEW.created_at = OLD.created_at; -- Preserve original created_at
        NEW.updated_at = CURRENT_TIMESTAMP;
        RETURN NEW;
    END IF;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

-- =============================================================================
-- UTILITY FUNCTIONS
-- =============================================================================

-- Generate unique employee code with prefix
CREATE OR REPLACE FUNCTION generate_employee_code(prefix TEXT DEFAULT 'EMP')
RETURNS TEXT AS $$
DECLARE
    new_code TEXT;
    counter INTEGER := 1;
    max_attempts INTEGER := 1000;
BEGIN
    LOOP
        new_code := prefix || LPAD(counter::TEXT, 6, '0');
        
        -- Check if code already exists in employees table
        IF NOT EXISTS (SELECT 1 FROM employees WHERE employee_code = new_code) THEN
            RETURN new_code;
        END IF;
        
        counter := counter + 1;
        
        -- Prevent infinite loop
        IF counter > max_attempts THEN
            RAISE EXCEPTION 'Unable to generate unique employee code after % attempts', max_attempts;
        END IF;
    END LOOP;
END;
$$ LANGUAGE plpgsql;

-- Calculate business days between two dates (excludes weekends)
CREATE OR REPLACE FUNCTION calculate_business_days(start_date DATE, end_date DATE)
RETURNS INTEGER AS $$
DECLARE
    business_days INTEGER := 0;
    current_date DATE := start_date;
BEGIN
    WHILE current_date <= end_date LOOP
        -- Count if it's not Saturday (6) or Sunday (0)
        IF EXTRACT(DOW FROM current_date) NOT IN (0, 6) THEN
            business_days := business_days + 1;
        END IF;
        current_date := current_date + INTERVAL '1 day';
    END LOOP;
    
    RETURN business_days;
END;
$$ LANGUAGE plpgsql;

-- Calculate working hours between two timestamps
CREATE OR REPLACE FUNCTION calculate_working_hours(
    clock_in TIMESTAMP WITH TIME ZONE,
    clock_out TIMESTAMP WITH TIME ZONE,
    break_minutes INTEGER DEFAULT 0
)
RETURNS NUMERIC AS $$
DECLARE
    total_minutes NUMERIC;
    working_hours NUMERIC;
BEGIN
    IF clock_in IS NULL OR clock_out IS NULL THEN
        RETURN 0;
    END IF;
    
    IF clock_out <= clock_in THEN
        RETURN 0;
    END IF;
    
    -- Calculate total minutes
    total_minutes := EXTRACT(EPOCH FROM (clock_out - clock_in)) / 60;
    
    -- Subtract break time
    total_minutes := total_minutes - COALESCE(break_minutes, 0);
    
    -- Convert to hours (rounded to 2 decimal places)
    working_hours := ROUND(total_minutes / 60.0, 2);
    
    RETURN GREATEST(working_hours, 0);
END;
$$ LANGUAGE plpgsql;

-- Check if a date is a holiday
CREATE OR REPLACE FUNCTION is_holiday(check_date DATE)
RETURNS BOOLEAN AS $$
BEGIN
    RETURN EXISTS (
        SELECT 1 
        FROM holidays 
        WHERE holiday_date = check_date 
            AND is_active = true
    );
END;
$$ LANGUAGE plpgsql;

-- Get employee's current leave balance for a specific leave type
CREATE OR REPLACE FUNCTION get_leave_balance(
    emp_id UUID,
    leave_type_id UUID,
    balance_year INTEGER DEFAULT EXTRACT(YEAR FROM CURRENT_DATE)
)
RETURNS NUMERIC AS $$
DECLARE
    balance NUMERIC := 0;
BEGIN
    SELECT 
        COALESCE(allocated_days, 0) - COALESCE(used_days, 0) - COALESCE(pending_days, 0)
    INTO balance
    FROM leave_balances
    WHERE employee_id = emp_id
        AND leave_type_id = leave_type_id
        AND year = balance_year;
    
    RETURN COALESCE(balance, 0);
END;
$$ LANGUAGE plpgsql;

-- =============================================================================
-- VALIDATION FUNCTIONS
-- =============================================================================

-- Validate email format
CREATE OR REPLACE FUNCTION is_valid_email(email_address TEXT)
RETURNS BOOLEAN AS $$
BEGIN
    RETURN email_address ~* '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$';
END;
$$ LANGUAGE plpgsql;

-- Validate phone number format (basic validation)
CREATE OR REPLACE FUNCTION is_valid_phone(phone_number TEXT)
RETURNS BOOLEAN AS $$
BEGIN
    -- Remove all non-digit characters and check length
    RETURN regexp_replace(phone_number, '[^0-9]', '', 'g') ~ '^[0-9]{10,15}$';
END;
$$ LANGUAGE plpgsql;

-- Validate employee code format
CREATE OR REPLACE FUNCTION is_valid_employee_code(emp_code TEXT)
RETURNS BOOLEAN AS $$
BEGIN
    -- Format: 3-4 letter prefix followed by 3-6 digits
    RETURN emp_code ~ '^[A-Z]{3,4}[0-9]{3,6}$';
END;
$$ LANGUAGE plpgsql;

-- =============================================================================
-- SEARCH FUNCTIONS
-- =============================================================================

-- Full-text search for employees
CREATE OR REPLACE FUNCTION search_employees(search_term TEXT)
RETURNS TABLE(
    employee_id UUID,
    employee_code TEXT,
    full_name TEXT,
    email TEXT,
    similarity_score REAL
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        e.id,
        e.employee_code,
        e.first_name || ' ' || e.last_name,
        e.email,
        GREATEST(
            similarity(search_term, e.first_name || ' ' || e.last_name),
            similarity(search_term, e.employee_code),
            similarity(search_term, e.email)
        ) as similarity_score
    FROM employees e
    WHERE 
        similarity(search_term, e.first_name || ' ' || e.last_name) > 0.3
        OR similarity(search_term, e.employee_code) > 0.3
        OR similarity(search_term, e.email) > 0.3
        OR e.first_name ILIKE '%' || search_term || '%'
        OR e.last_name ILIKE '%' || search_term || '%'
        OR e.employee_code ILIKE '%' || search_term || '%'
        OR e.email ILIKE '%' || search_term || '%'
    ORDER BY similarity_score DESC
    LIMIT 50;
END;
$$ LANGUAGE plpgsql;

-- =============================================================================
-- STATISTICAL FUNCTIONS
-- =============================================================================

-- Calculate attendance percentage for an employee
CREATE OR REPLACE FUNCTION calculate_attendance_percentage(
    emp_id UUID,
    from_date DATE,
    to_date DATE
)
RETURNS NUMERIC AS $$
DECLARE
    total_working_days INTEGER;
    present_days INTEGER;
    attendance_percentage NUMERIC;
BEGIN
    -- Calculate total working days (excluding weekends and holidays)
    SELECT COUNT(*)
    INTO total_working_days
    FROM generate_series(from_date, to_date, interval '1 day') as d
    WHERE EXTRACT(DOW FROM d) NOT IN (0, 6)  -- Exclude weekends
        AND NOT is_holiday(d::DATE);          -- Exclude holidays
    
    -- Count present days
    SELECT COUNT(*)
    INTO present_days
    FROM attendances
    WHERE employee_id = emp_id
        AND date BETWEEN from_date AND to_date
        AND status IN ('PRESENT', 'HALF_DAY');
    
    -- Calculate percentage
    IF total_working_days > 0 THEN
        attendance_percentage := ROUND((present_days::NUMERIC / total_working_days) * 100, 2);
    ELSE
        attendance_percentage := 0;
    END IF;
    
    RETURN attendance_percentage;
END;
$$ LANGUAGE plpgsql;

-- =============================================================================
-- CLEANUP FUNCTIONS
-- =============================================================================

-- Clean up old audit logs (keep last N months)
CREATE OR REPLACE FUNCTION cleanup_audit_logs(months_to_keep INTEGER DEFAULT 12)
RETURNS INTEGER AS $$
DECLARE
    deleted_count INTEGER;
    cutoff_date TIMESTAMP WITH TIME ZONE;
BEGIN
    cutoff_date := CURRENT_TIMESTAMP - (months_to_keep || ' months')::INTERVAL;
    
    DELETE FROM audit_logs 
    WHERE created_at < cutoff_date;
    
    GET DIAGNOSTICS deleted_count = ROW_COUNT;
    
    RETURN deleted_count;
END;
$$ LANGUAGE plpgsql;

-- Clean up expired sessions
CREATE OR REPLACE FUNCTION cleanup_expired_sessions()
RETURNS INTEGER AS $$
DECLARE
    deleted_count INTEGER;
BEGIN
    DELETE FROM user_sessions 
    WHERE expires_at < CURRENT_TIMESTAMP;
    
    GET DIAGNOSTICS deleted_count = ROW_COUNT;
    
    RETURN deleted_count;
END;
$$ LANGUAGE plpgsql;

-- =============================================================================
-- EXAMPLE USAGE
-- =============================================================================

/*
-- Generate employee code
SELECT generate_employee_code('DEV');

-- Calculate business days
SELECT calculate_business_days('2024-01-01', '2024-01-31');

-- Calculate working hours
SELECT calculate_working_hours(
    '2024-01-15 09:00:00+00',
    '2024-01-15 17:30:00+00',
    60  -- 1 hour break
);

-- Search employees
SELECT * FROM search_employees('John');

-- Get leave balance
SELECT get_leave_balance(
    'employee-uuid-here',
    'leave-type-uuid-here',
    2024
);

-- Calculate attendance percentage
SELECT calculate_attendance_percentage(
    'employee-uuid-here',
    '2024-01-01',
    '2024-01-31'
);

-- Validation examples
SELECT is_valid_email('user@example.com');
SELECT is_valid_phone('+1-555-123-4567');
SELECT is_valid_employee_code('DEV001');
*/
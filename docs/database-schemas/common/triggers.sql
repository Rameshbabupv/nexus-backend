-- =============================================================================
-- NEXUS HRMS - Common Database Triggers
-- =============================================================================
-- Description: Shared triggers used across all NEXUS services
-- Author: NEXUS Development Team
-- Created: 2024
-- Dependencies: PostgreSQL 15+, common/functions.sql
-- =============================================================================

-- =============================================================================
-- AUDIT TRIGGERS SETUP FUNCTION
-- =============================================================================

-- Function to create audit triggers for any table
CREATE OR REPLACE FUNCTION create_audit_triggers(table_name TEXT)
RETURNS VOID AS $$
BEGIN
    -- Create trigger for updated_at timestamp
    EXECUTE format('
        CREATE TRIGGER trigger_%I_updated_at
        BEFORE UPDATE ON %I
        FOR EACH ROW
        EXECUTE FUNCTION update_updated_at_column();
    ', table_name, table_name);
    
    -- Create trigger for audit timestamps (created_at, updated_at)
    EXECUTE format('
        CREATE TRIGGER trigger_%I_audit_timestamps
        BEFORE INSERT OR UPDATE ON %I
        FOR EACH ROW
        EXECUTE FUNCTION set_audit_timestamps();
    ', table_name, table_name);
    
    RAISE NOTICE 'Audit triggers created for table: %', table_name;
END;
$$ LANGUAGE plpgsql;

-- =============================================================================
-- VALIDATION TRIGGERS
-- =============================================================================

-- Trigger function to validate email addresses
CREATE OR REPLACE FUNCTION validate_email_trigger()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.email IS NOT NULL AND NOT is_valid_email(NEW.email) THEN
        RAISE EXCEPTION 'Invalid email format: %', NEW.email;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger function to validate phone numbers
CREATE OR REPLACE FUNCTION validate_phone_trigger()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.phone_number IS NOT NULL AND NOT is_valid_phone(NEW.phone_number) THEN
        RAISE EXCEPTION 'Invalid phone number format: %', NEW.phone_number;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger function to validate employee codes
CREATE OR REPLACE FUNCTION validate_employee_code_trigger()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.employee_code IS NOT NULL AND NOT is_valid_employee_code(NEW.employee_code) THEN
        RAISE EXCEPTION 'Invalid employee code format: %. Expected format: 3-4 letters followed by 3-6 digits', NEW.employee_code;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- =============================================================================
-- BUSINESS LOGIC TRIGGERS
-- =============================================================================

-- Trigger function to auto-generate employee code
CREATE OR REPLACE FUNCTION auto_generate_employee_code()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.employee_code IS NULL OR NEW.employee_code = '' THEN
        NEW.employee_code := generate_employee_code('EMP');
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger function to ensure leave application dates are valid
CREATE OR REPLACE FUNCTION validate_leave_dates_trigger()
RETURNS TRIGGER AS $$
BEGIN
    -- Check if start date is not in the past (allow same day)
    IF NEW.start_date < CURRENT_DATE THEN
        RAISE EXCEPTION 'Leave start date cannot be in the past';
    END IF;
    
    -- Check if end date is not before start date
    IF NEW.end_date < NEW.start_date THEN
        RAISE EXCEPTION 'Leave end date cannot be before start date';
    END IF;
    
    -- Check if leave duration is reasonable (not more than 365 days)
    IF NEW.end_date - NEW.start_date > 365 THEN
        RAISE EXCEPTION 'Leave duration cannot exceed 365 days';
    END IF;
    
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger function to validate attendance times
CREATE OR REPLACE FUNCTION validate_attendance_times_trigger()
RETURNS TRIGGER AS $$
BEGIN
    -- Check if clock_out is after clock_in
    IF NEW.clock_out IS NOT NULL AND NEW.clock_in IS NOT NULL THEN
        IF NEW.clock_out <= NEW.clock_in THEN
            RAISE EXCEPTION 'Clock out time must be after clock in time';
        END IF;
    END IF;
    
    -- Check if attendance date is not in the future
    IF NEW.date > CURRENT_DATE THEN
        RAISE EXCEPTION 'Attendance date cannot be in the future';
    END IF;
    
    -- Check if attendance is not too old (more than 30 days)
    IF NEW.date < CURRENT_DATE - INTERVAL '30 days' THEN
        RAISE EXCEPTION 'Cannot create attendance record older than 30 days';
    END IF;
    
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger function to prevent salary changes without proper authorization
CREATE OR REPLACE FUNCTION validate_salary_changes_trigger()
RETURNS TRIGGER AS $$
BEGIN
    -- Only allow salary changes if explicitly authorized
    IF TG_OP = 'UPDATE' AND OLD.basic_salary != NEW.basic_salary THEN
        -- Check if there's a valid salary change authorization
        IF NOT EXISTS (
            SELECT 1 FROM salary_change_authorizations 
            WHERE employee_id = NEW.employee_id 
                AND new_salary = NEW.basic_salary 
                AND is_approved = true 
                AND effective_date <= CURRENT_DATE
        ) THEN
            RAISE EXCEPTION 'Salary change requires proper authorization';
        END IF;
    END IF;
    
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- =============================================================================
-- LOGGING TRIGGERS
-- =============================================================================

-- Trigger function to log important data changes
CREATE OR REPLACE FUNCTION audit_log_trigger()
RETURNS TRIGGER AS $$
DECLARE
    audit_action TEXT;
    old_values JSONB;
    new_values JSONB;
    changed_columns TEXT[];
    col RECORD;
BEGIN
    -- Determine action
    IF TG_OP = 'INSERT' THEN
        audit_action := 'INSERT';
        new_values := to_jsonb(NEW);
        old_values := NULL;
    ELSIF TG_OP = 'UPDATE' THEN
        audit_action := 'UPDATE';
        new_values := to_jsonb(NEW);
        old_values := to_jsonb(OLD);
        
        -- Find changed columns
        FOR col IN 
            SELECT column_name 
            FROM information_schema.columns 
            WHERE table_name = TG_TABLE_NAME 
                AND table_schema = TG_TABLE_SCHEMA
        LOOP
            IF (old_values ->> col.column_name) IS DISTINCT FROM (new_values ->> col.column_name) THEN
                changed_columns := array_append(changed_columns, col.column_name);
            END IF;
        END LOOP;
        
        -- Skip logging if no meaningful changes
        IF array_length(changed_columns, 1) IS NULL OR 
           (array_length(changed_columns, 1) = 1 AND changed_columns[1] = 'updated_at') THEN
            RETURN NEW;
        END IF;
    ELSIF TG_OP = 'DELETE' THEN
        audit_action := 'DELETE';
        old_values := to_jsonb(OLD);
        new_values := NULL;
    END IF;
    
    -- Insert audit log (if audit_logs table exists)
    BEGIN
        INSERT INTO audit_logs (
            table_name,
            record_id,
            action,
            old_values,
            new_values,
            changed_columns,
            changed_by,
            changed_at
        ) VALUES (
            TG_TABLE_NAME,
            COALESCE((new_values ->> 'id'), (old_values ->> 'id')),
            audit_action,
            old_values,
            new_values,
            changed_columns,
            current_setting('app.current_user_id', true),
            CURRENT_TIMESTAMP
        );
    EXCEPTION
        WHEN undefined_table THEN
            -- Ignore if audit_logs table doesn't exist
            NULL;
    END;
    
    -- Return appropriate record
    IF TG_OP = 'DELETE' THEN
        RETURN OLD;
    ELSE
        RETURN NEW;
    END IF;
END;
$$ LANGUAGE plpgsql;

-- =============================================================================
-- NOTIFICATION TRIGGERS
-- =============================================================================

-- Trigger function to send notifications for important events
CREATE OR REPLACE FUNCTION notification_trigger()
RETURNS TRIGGER AS $$
DECLARE
    notification_type TEXT;
    notification_message TEXT;
    recipient_ids UUID[];
BEGIN
    -- Determine notification type based on table and operation
    IF TG_TABLE_NAME = 'leave_applications' THEN
        IF TG_OP = 'INSERT' THEN
            notification_type := 'LEAVE_APPLICATION_SUBMITTED';
            notification_message := 'New leave application submitted';
            -- Get manager ID for notification
            SELECT ARRAY[manager_id] INTO recipient_ids
            FROM employees WHERE id = NEW.employee_id;
        ELSIF TG_OP = 'UPDATE' AND OLD.status != NEW.status THEN
            notification_type := 'LEAVE_APPLICATION_STATUS_CHANGED';
            notification_message := 'Leave application status changed to ' || NEW.status;
            recipient_ids := ARRAY[NEW.employee_id];
        END IF;
    ELSIF TG_TABLE_NAME = 'employees' THEN
        IF TG_OP = 'INSERT' THEN
            notification_type := 'NEW_EMPLOYEE_CREATED';
            notification_message := 'New employee created: ' || NEW.first_name || ' ' || NEW.last_name;
            -- Get HR team for notification
            SELECT ARRAY(SELECT id FROM employees WHERE department_id IN (
                SELECT id FROM departments WHERE code = 'HR'
            )) INTO recipient_ids;
        END IF;
    END IF;
    
    -- Insert notification (if notifications table exists and we have recipients)
    IF notification_type IS NOT NULL AND array_length(recipient_ids, 1) > 0 THEN
        BEGIN
            INSERT INTO notifications (
                type,
                message,
                recipient_ids,
                entity_type,
                entity_id,
                created_at
            ) VALUES (
                notification_type,
                notification_message,
                recipient_ids,
                TG_TABLE_NAME,
                COALESCE((to_jsonb(NEW) ->> 'id'), (to_jsonb(OLD) ->> 'id')),
                CURRENT_TIMESTAMP
            );
        EXCEPTION
            WHEN undefined_table THEN
                -- Ignore if notifications table doesn't exist
                NULL;
        END;
    END IF;
    
    -- Return appropriate record
    IF TG_OP = 'DELETE' THEN
        RETURN OLD;
    ELSE
        RETURN NEW;
    END IF;
END;
$$ LANGUAGE plpgsql;

-- =============================================================================
-- HELPER FUNCTIONS FOR TRIGGER MANAGEMENT
-- =============================================================================

-- Function to create all standard triggers for a table
CREATE OR REPLACE FUNCTION create_standard_triggers(
    table_name TEXT,
    enable_audit BOOLEAN DEFAULT true,
    enable_validation BOOLEAN DEFAULT true,
    enable_notifications BOOLEAN DEFAULT false
)
RETURNS VOID AS $$
BEGIN
    -- Always create audit timestamp triggers
    PERFORM create_audit_triggers(table_name);
    
    -- Create audit logging trigger if requested
    IF enable_audit THEN
        EXECUTE format('
            CREATE TRIGGER trigger_%I_audit_log
            AFTER INSERT OR UPDATE OR DELETE ON %I
            FOR EACH ROW
            EXECUTE FUNCTION audit_log_trigger();
        ', table_name, table_name);
    END IF;
    
    -- Create notification trigger if requested
    IF enable_notifications THEN
        EXECUTE format('
            CREATE TRIGGER trigger_%I_notifications
            AFTER INSERT OR UPDATE OR DELETE ON %I
            FOR EACH ROW
            EXECUTE FUNCTION notification_trigger();
        ', table_name, table_name);
    END IF;
    
    RAISE NOTICE 'Standard triggers created for table: %', table_name;
END;
$$ LANGUAGE plpgsql;

-- Function to drop all triggers for a table
CREATE OR REPLACE FUNCTION drop_all_triggers(table_name TEXT)
RETURNS VOID AS $$
DECLARE
    trigger_record RECORD;
BEGIN
    FOR trigger_record IN
        SELECT trigger_name
        FROM information_schema.triggers
        WHERE event_object_table = table_name
    LOOP
        EXECUTE format('DROP TRIGGER IF EXISTS %I ON %I', trigger_record.trigger_name, table_name);
    END LOOP;
    
    RAISE NOTICE 'All triggers dropped for table: %', table_name;
END;
$$ LANGUAGE plpgsql;

-- =============================================================================
-- EXAMPLE USAGE
-- =============================================================================

/*
-- Create standard triggers for a table
SELECT create_standard_triggers('employees', true, true, true);

-- Create only audit triggers
SELECT create_audit_triggers('departments');

-- Drop all triggers for a table
SELECT drop_all_triggers('employees');

-- Create specific validation triggers for employees table
CREATE TRIGGER trigger_employees_validate_email
    BEFORE INSERT OR UPDATE ON employees
    FOR EACH ROW
    EXECUTE FUNCTION validate_email_trigger();

CREATE TRIGGER trigger_employees_validate_phone
    BEFORE INSERT OR UPDATE ON employees
    FOR EACH ROW
    EXECUTE FUNCTION validate_phone_trigger();

CREATE TRIGGER trigger_employees_validate_code
    BEFORE INSERT OR UPDATE ON employees
    FOR EACH ROW
    EXECUTE FUNCTION validate_employee_code_trigger();

CREATE TRIGGER trigger_employees_auto_code
    BEFORE INSERT ON employees
    FOR EACH ROW
    EXECUTE FUNCTION auto_generate_employee_code();
*/
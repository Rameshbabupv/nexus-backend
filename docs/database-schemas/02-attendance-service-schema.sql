-- =============================================================================
-- NEXUS HRMS - Attendance Service Database Schema
-- =============================================================================
-- Service: Attendance Management Service
-- Description: Employee attendance tracking, shifts, biometric integration
-- Author: NEXUS Development Team
-- Created: 2024
-- Dependencies: PostgreSQL 15+, Employee Service Schema, common/extensions.sql
-- =============================================================================

-- =============================================================================
-- ATTENDANCE SERVICE TABLES
-- =============================================================================

-- Locations Table (Work locations for attendance tracking)
CREATE TABLE locations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL, -- References companies(id) from Employee Service
    name VARCHAR(255) NOT NULL,
    code VARCHAR(50) NOT NULL,
    address_line1 VARCHAR(255) NOT NULL,
    address_line2 VARCHAR(255),
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    country VARCHAR(100) NOT NULL,
    zip_code VARCHAR(20),
    latitude DECIMAL(10, 8),
    longitude DECIMAL(11, 8),
    geo_fence_radius INTEGER DEFAULT 100, -- Radius in meters for geo-fencing
    timezone VARCHAR(50) NOT NULL DEFAULT 'UTC',
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    version INTEGER DEFAULT 1,
    UNIQUE(company_id, code)
);

-- Shifts Table
CREATE TABLE shifts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL, -- References companies(id) from Employee Service
    name VARCHAR(255) NOT NULL,
    code VARCHAR(50) NOT NULL,
    description TEXT,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    break_duration_minutes INTEGER DEFAULT 0,
    lunch_duration_minutes INTEGER DEFAULT 0,
    total_working_hours DECIMAL(4,2) GENERATED ALWAYS AS (
        CASE 
            WHEN end_time >= start_time THEN
                EXTRACT(EPOCH FROM (end_time - start_time)) / 3600.0 - 
                (COALESCE(break_duration_minutes, 0) + COALESCE(lunch_duration_minutes, 0)) / 60.0
            ELSE
                -- Handle shifts that cross midnight
                EXTRACT(EPOCH FROM ((end_time + INTERVAL '24 hours') - start_time)) / 3600.0 - 
                (COALESCE(break_duration_minutes, 0) + COALESCE(lunch_duration_minutes, 0)) / 60.0
        END
    ) STORED,
    is_flexible BOOLEAN NOT NULL DEFAULT false,
    grace_time_before_minutes INTEGER DEFAULT 15,
    grace_time_after_minutes INTEGER DEFAULT 15,
    is_night_shift BOOLEAN NOT NULL DEFAULT false,
    overtime_threshold_minutes INTEGER DEFAULT 0, -- Minutes after which overtime starts
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    version INTEGER DEFAULT 1,
    UNIQUE(company_id, code),
    CONSTRAINT chk_shift_working_hours CHECK (total_working_hours > 0 AND total_working_hours <= 24)
);

-- Employee Shift Assignments Table
CREATE TABLE employee_shift_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL, -- References employees(id) from Employee Service
    shift_id UUID NOT NULL REFERENCES shifts(id) ON DELETE CASCADE,
    location_id UUID REFERENCES locations(id) ON DELETE SET NULL,
    effective_from DATE NOT NULL,
    effective_to DATE,
    is_active BOOLEAN NOT NULL DEFAULT true,
    assigned_by UUID,
    notes TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    CONSTRAINT chk_shift_assignment_dates CHECK (effective_to IS NULL OR effective_to >= effective_from)
);

-- Holidays Table
CREATE TABLE holidays (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL, -- References companies(id) from Employee Service
    name VARCHAR(255) NOT NULL,
    description TEXT,
    holiday_date DATE NOT NULL,
    is_optional BOOLEAN NOT NULL DEFAULT false,
    is_recurring BOOLEAN NOT NULL DEFAULT false,
    recurrence_pattern VARCHAR(50), -- 'YEARLY', 'MONTHLY', etc.
    applicable_locations UUID[], -- Array of location IDs
    applicable_departments UUID[], -- Array of department IDs
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    UNIQUE(company_id, holiday_date, name)
);

-- Biometric Device Types
CREATE TYPE device_type AS ENUM (
    'FINGERPRINT',
    'FACE_RECOGNITION',
    'CARD_READER',
    'IRIS_SCANNER',
    'MOBILE_APP',
    'WEB_PORTAL'
);

-- Biometric Devices Table
CREATE TABLE biometric_devices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL, -- References companies(id) from Employee Service
    device_id VARCHAR(100) NOT NULL,
    device_name VARCHAR(255) NOT NULL,
    device_type device_type NOT NULL,
    location_id UUID NOT NULL REFERENCES locations(id) ON DELETE CASCADE,
    ip_address INET,
    port INTEGER,
    serial_number VARCHAR(100),
    model VARCHAR(100),
    manufacturer VARCHAR(100),
    firmware_version VARCHAR(50),
    api_endpoint VARCHAR(500),
    api_key VARCHAR(255),
    is_online BOOLEAN NOT NULL DEFAULT false,
    last_sync_at TIMESTAMP WITH TIME ZONE,
    sync_frequency_minutes INTEGER DEFAULT 5,
    is_active BOOLEAN NOT NULL DEFAULT true,
    configuration JSONB, -- Device-specific configuration
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    version INTEGER DEFAULT 1,
    UNIQUE(company_id, device_id)
);

-- Employee Biometric Data Table (for storing biometric templates)
CREATE TABLE employee_biometric_data (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL, -- References employees(id) from Employee Service
    device_id UUID NOT NULL REFERENCES biometric_devices(id) ON DELETE CASCADE,
    biometric_type device_type NOT NULL,
    template_data BYTEA, -- Encrypted biometric template
    template_hash VARCHAR(255), -- Hash for quick matching
    enrollment_date TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_used_at TIMESTAMP WITH TIME ZONE,
    usage_count INTEGER DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    UNIQUE(employee_id, device_id, biometric_type)
);

-- Attendance Status Types
CREATE TYPE attendance_status AS ENUM (
    'PRESENT',
    'ABSENT',
    'LATE',
    'EARLY_OUT',
    'HALF_DAY',
    'HOLIDAY',
    'WEEKEND',
    'LEAVE',
    'WORK_FROM_HOME',
    'ON_DUTY',
    'PENDING_APPROVAL'
);

-- Attendances Table (Core attendance data)
CREATE TABLE attendances (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL, -- References employees(id) from Employee Service
    date DATE NOT NULL,
    shift_id UUID REFERENCES shifts(id) ON DELETE SET NULL,
    location_id UUID REFERENCES locations(id) ON DELETE SET NULL,
    
    -- Clock times
    clock_in TIMESTAMP WITH TIME ZONE,
    clock_out TIMESTAMP WITH TIME ZONE,
    
    -- Break times
    break1_start TIMESTAMP WITH TIME ZONE,
    break1_end TIMESTAMP WITH TIME ZONE,
    break2_start TIMESTAMP WITH TIME ZONE,
    break2_end TIMESTAMP WITH TIME ZONE,
    
    -- Lunch times
    lunch_start TIMESTAMP WITH TIME ZONE,
    lunch_end TIMESTAMP WITH TIME ZONE,
    
    -- Calculated fields
    total_hours DECIMAL(4,2) GENERATED ALWAYS AS (
        CASE 
            WHEN clock_in IS NOT NULL AND clock_out IS NOT NULL THEN
                calculate_working_hours(
                    clock_in, 
                    clock_out, 
                    COALESCE(
                        EXTRACT(EPOCH FROM (break1_end - break1_start))::INTEGER / 60, 0
                    ) + COALESCE(
                        EXTRACT(EPOCH FROM (break2_end - break2_start))::INTEGER / 60, 0
                    ) + COALESCE(
                        EXTRACT(EPOCH FROM (lunch_end - lunch_start))::INTEGER / 60, 0
                    )
                )
            ELSE 0
        END
    ) STORED,
    
    regular_hours DECIMAL(4,2) DEFAULT 0,
    overtime_hours DECIMAL(4,2) DEFAULT 0,
    late_minutes INTEGER DEFAULT 0,
    early_out_minutes INTEGER DEFAULT 0,
    
    -- Status and approval
    status attendance_status NOT NULL DEFAULT 'PRESENT',
    is_manual_entry BOOLEAN NOT NULL DEFAULT false,
    requires_approval BOOLEAN NOT NULL DEFAULT false,
    approved_by UUID, -- References employees(id) from Employee Service
    approved_at TIMESTAMP WITH TIME ZONE,
    approval_notes TEXT,
    
    -- Additional information
    work_from_home BOOLEAN NOT NULL DEFAULT false,
    notes TEXT,
    employee_notes TEXT,
    
    -- System fields
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    version INTEGER DEFAULT 1,
    
    UNIQUE(employee_id, date),
    CONSTRAINT chk_clock_times CHECK (clock_out IS NULL OR clock_in IS NULL OR clock_out > clock_in),
    CONSTRAINT chk_break1_times CHECK (break1_end IS NULL OR break1_start IS NULL OR break1_end > break1_start),
    CONSTRAINT chk_break2_times CHECK (break2_end IS NULL OR break2_start IS NULL OR break2_end > break2_start),
    CONSTRAINT chk_lunch_times CHECK (lunch_end IS NULL OR lunch_start IS NULL OR lunch_end > lunch_start),
    CONSTRAINT chk_attendance_date CHECK (date <= CURRENT_DATE + INTERVAL '1 day')
);

-- Raw Biometric Events Table (for storing all biometric device events)
CREATE TABLE biometric_events (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    device_id UUID NOT NULL REFERENCES biometric_devices(id) ON DELETE CASCADE,
    employee_id UUID, -- References employees(id) from Employee Service (null if unrecognized)
    event_timestamp TIMESTAMP WITH TIME ZONE NOT NULL,
    event_type VARCHAR(50) NOT NULL, -- 'CLOCK_IN', 'CLOCK_OUT', 'BREAK_START', 'BREAK_END', 'LUNCH_START', 'LUNCH_END'
    biometric_data_hash VARCHAR(255),
    device_user_id VARCHAR(100), -- Device-specific user ID
    verification_method device_type NOT NULL,
    confidence_score DECIMAL(5,2), -- 0.00 to 100.00
    is_processed BOOLEAN NOT NULL DEFAULT false,
    processed_at TIMESTAMP WITH TIME ZONE,
    attendance_id UUID REFERENCES attendances(id) ON DELETE SET NULL,
    error_message TEXT,
    raw_data JSONB, -- Raw event data from device
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT chk_confidence_score CHECK (confidence_score IS NULL OR (confidence_score >= 0 AND confidence_score <= 100))
);

-- Attendance Regularization Requests Table
CREATE TABLE attendance_regularization_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL, -- References employees(id) from Employee Service
    attendance_id UUID NOT NULL REFERENCES attendances(id) ON DELETE CASCADE,
    request_type VARCHAR(50) NOT NULL, -- 'MISSING_PUNCH', 'WRONG_PUNCH', 'OVERTIME_CLAIM', 'BREAK_ADJUSTMENT'
    requested_clock_in TIMESTAMP WITH TIME ZONE,
    requested_clock_out TIMESTAMP WITH TIME ZONE,
    current_clock_in TIMESTAMP WITH TIME ZONE,
    current_clock_out TIMESTAMP WITH TIME ZONE,
    reason TEXT NOT NULL,
    supporting_documents TEXT[], -- Array of document URLs
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING', -- 'PENDING', 'APPROVED', 'REJECTED', 'CANCELLED'
    reviewed_by UUID, -- References employees(id) from Employee Service
    reviewed_at TIMESTAMP WITH TIME ZONE,
    review_comments TEXT,
    applied_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID
);

-- Attendance Summary Table (for reporting and performance)
CREATE TABLE attendance_monthly_summary (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID NOT NULL, -- References employees(id) from Employee Service
    year INTEGER NOT NULL,
    month INTEGER NOT NULL,
    
    -- Working days calculation
    total_working_days INTEGER NOT NULL,
    present_days INTEGER NOT NULL DEFAULT 0,
    absent_days INTEGER NOT NULL DEFAULT 0,
    half_days INTEGER NOT NULL DEFAULT 0,
    late_days INTEGER NOT NULL DEFAULT 0,
    early_out_days INTEGER NOT NULL DEFAULT 0,
    
    -- Hours calculation
    total_hours DECIMAL(8,2) NOT NULL DEFAULT 0,
    regular_hours DECIMAL(8,2) NOT NULL DEFAULT 0,
    overtime_hours DECIMAL(8,2) NOT NULL DEFAULT 0,
    
    -- Percentages
    attendance_percentage DECIMAL(5,2) GENERATED ALWAYS AS (
        CASE 
            WHEN total_working_days > 0 THEN
                ROUND(((present_days + (half_days * 0.5)) / total_working_days) * 100, 2)
            ELSE 0
        END
    ) STORED,
    
    punctuality_percentage DECIMAL(5,2) GENERATED ALWAYS AS (
        CASE 
            WHEN present_days > 0 THEN
                ROUND(((present_days - late_days) / present_days::DECIMAL) * 100, 2)
            ELSE 100
        END
    ) STORED,
    
    -- Leave days
    leave_days INTEGER NOT NULL DEFAULT 0,
    holiday_days INTEGER NOT NULL DEFAULT 0,
    weekend_days INTEGER NOT NULL DEFAULT 0,
    
    -- Summary generated timestamp
    generated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(employee_id, year, month),
    CONSTRAINT chk_month_range CHECK (month >= 1 AND month <= 12),
    CONSTRAINT chk_year_range CHECK (year >= 2000 AND year <= 2100),
    CONSTRAINT chk_working_days_positive CHECK (total_working_days >= 0),
    CONSTRAINT chk_attendance_components CHECK (
        present_days + absent_days + half_days <= total_working_days
    )
);

-- =============================================================================
-- INDEXES FOR PERFORMANCE OPTIMIZATION
-- =============================================================================

-- Locations Indexes
CREATE INDEX idx_locations_company_id ON locations(company_id);
CREATE INDEX idx_locations_code ON locations(company_id, code);
CREATE INDEX idx_locations_is_active ON locations(is_active);
CREATE INDEX idx_locations_coordinates ON locations(latitude, longitude);

-- Shifts Indexes
CREATE INDEX idx_shifts_company_id ON shifts(company_id);
CREATE INDEX idx_shifts_code ON shifts(company_id, code);
CREATE INDEX idx_shifts_is_active ON shifts(is_active);
CREATE INDEX idx_shifts_times ON shifts(start_time, end_time);

-- Employee Shift Assignments Indexes
CREATE INDEX idx_shift_assignments_employee_id ON employee_shift_assignments(employee_id);
CREATE INDEX idx_shift_assignments_shift_id ON employee_shift_assignments(shift_id);
CREATE INDEX idx_shift_assignments_effective_dates ON employee_shift_assignments(effective_from, effective_to);
CREATE INDEX idx_shift_assignments_is_active ON employee_shift_assignments(is_active);

-- Holidays Indexes
CREATE INDEX idx_holidays_company_id ON holidays(company_id);
CREATE INDEX idx_holidays_date ON holidays(holiday_date);
CREATE INDEX idx_holidays_is_active ON holidays(is_active);
CREATE INDEX idx_holidays_locations ON holidays USING gin(applicable_locations);
CREATE INDEX idx_holidays_departments ON holidays USING gin(applicable_departments);

-- Biometric Devices Indexes
CREATE INDEX idx_biometric_devices_company_id ON biometric_devices(company_id);
CREATE INDEX idx_biometric_devices_device_id ON biometric_devices(company_id, device_id);
CREATE INDEX idx_biometric_devices_location_id ON biometric_devices(location_id);
CREATE INDEX idx_biometric_devices_is_online ON biometric_devices(is_online);
CREATE INDEX idx_biometric_devices_is_active ON biometric_devices(is_active);

-- Employee Biometric Data Indexes
CREATE INDEX idx_biometric_data_employee_id ON employee_biometric_data(employee_id);
CREATE INDEX idx_biometric_data_device_id ON employee_biometric_data(device_id);
CREATE INDEX idx_biometric_data_is_active ON employee_biometric_data(is_active);

-- Attendances Indexes (Critical for performance)
CREATE INDEX idx_attendances_employee_id ON attendances(employee_id);
CREATE INDEX idx_attendances_date ON attendances(date);
CREATE INDEX idx_attendances_employee_date ON attendances(employee_id, date);
CREATE INDEX idx_attendances_shift_id ON attendances(shift_id);
CREATE INDEX idx_attendances_location_id ON attendances(location_id);
CREATE INDEX idx_attendances_status ON attendances(status);
CREATE INDEX idx_attendances_clock_in ON attendances(clock_in);
CREATE INDEX idx_attendances_clock_out ON attendances(clock_out);
CREATE INDEX idx_attendances_requires_approval ON attendances(requires_approval) WHERE requires_approval = true;
CREATE INDEX idx_attendances_month_year ON attendances(EXTRACT(YEAR FROM date), EXTRACT(MONTH FROM date));

-- Biometric Events Indexes
CREATE INDEX idx_biometric_events_device_id ON biometric_events(device_id);
CREATE INDEX idx_biometric_events_employee_id ON biometric_events(employee_id);
CREATE INDEX idx_biometric_events_timestamp ON biometric_events(event_timestamp);
CREATE INDEX idx_biometric_events_is_processed ON biometric_events(is_processed);
CREATE INDEX idx_biometric_events_attendance_id ON biometric_events(attendance_id);

-- Attendance Regularization Requests Indexes
CREATE INDEX idx_regularization_employee_id ON attendance_regularization_requests(employee_id);
CREATE INDEX idx_regularization_attendance_id ON attendance_regularization_requests(attendance_id);
CREATE INDEX idx_regularization_status ON attendance_regularization_requests(status);
CREATE INDEX idx_regularization_reviewed_by ON attendance_regularization_requests(reviewed_by);

-- Attendance Monthly Summary Indexes
CREATE INDEX idx_attendance_summary_employee_id ON attendance_monthly_summary(employee_id);
CREATE INDEX idx_attendance_summary_year_month ON attendance_monthly_summary(year, month);
CREATE INDEX idx_attendance_summary_employee_year_month ON attendance_monthly_summary(employee_id, year, month);

-- =============================================================================
-- CREATE TRIGGERS
-- =============================================================================

-- Create audit triggers for all tables
SELECT create_standard_triggers('locations', true, true, false);
SELECT create_standard_triggers('shifts', true, true, false);
SELECT create_standard_triggers('employee_shift_assignments', true, true, true);
SELECT create_standard_triggers('holidays', true, true, false);
SELECT create_standard_triggers('biometric_devices', true, true, false);
SELECT create_standard_triggers('employee_biometric_data', true, true, false);
SELECT create_standard_triggers('attendances', true, true, true);
SELECT create_standard_triggers('biometric_events', true, false, false); -- No audit for raw events
SELECT create_standard_triggers('attendance_regularization_requests', true, true, true);
SELECT create_standard_triggers('attendance_monthly_summary', true, false, false);

-- Create specific validation triggers for attendance
CREATE TRIGGER trigger_attendances_validate_times
    BEFORE INSERT OR UPDATE ON attendances
    FOR EACH ROW
    EXECUTE FUNCTION validate_attendance_times_trigger();

-- =============================================================================
-- SPECIALIZED FUNCTIONS FOR ATTENDANCE SERVICE
-- =============================================================================

-- Function to process biometric events into attendance records
CREATE OR REPLACE FUNCTION process_biometric_event(event_id UUID)
RETURNS BOOLEAN AS $$
DECLARE
    event_record RECORD;
    attendance_record RECORD;
    shift_record RECORD;
BEGIN
    -- Get the event details
    SELECT * INTO event_record
    FROM biometric_events 
    WHERE id = event_id AND is_processed = false;
    
    IF NOT FOUND THEN
        RETURN false;
    END IF;
    
    -- Get employee's shift for the date
    SELECT s.* INTO shift_record
    FROM shifts s
    JOIN employee_shift_assignments esa ON s.id = esa.shift_id
    WHERE esa.employee_id = event_record.employee_id
        AND event_record.event_timestamp::date BETWEEN esa.effective_from AND COALESCE(esa.effective_to, CURRENT_DATE)
        AND esa.is_active = true
    ORDER BY esa.effective_from DESC
    LIMIT 1;
    
    -- Get or create attendance record for the date
    SELECT * INTO attendance_record
    FROM attendances
    WHERE employee_id = event_record.employee_id 
        AND date = event_record.event_timestamp::date;
    
    IF NOT FOUND THEN
        -- Create new attendance record
        INSERT INTO attendances (
            employee_id, 
            date, 
            shift_id, 
            location_id,
            status
        ) VALUES (
            event_record.employee_id,
            event_record.event_timestamp::date,
            shift_record.id,
            (SELECT location_id FROM biometric_devices WHERE id = event_record.device_id),
            'PRESENT'
        );
        
        SELECT * INTO attendance_record
        FROM attendances
        WHERE employee_id = event_record.employee_id 
            AND date = event_record.event_timestamp::date;
    END IF;
    
    -- Update attendance based on event type
    CASE event_record.event_type
        WHEN 'CLOCK_IN' THEN
            UPDATE attendances 
            SET clock_in = event_record.event_timestamp
            WHERE id = attendance_record.id;
            
        WHEN 'CLOCK_OUT' THEN
            UPDATE attendances 
            SET clock_out = event_record.event_timestamp
            WHERE id = attendance_record.id;
            
        WHEN 'BREAK_START' THEN
            UPDATE attendances 
            SET break1_start = COALESCE(break1_start, event_record.event_timestamp)
            WHERE id = attendance_record.id;
            
        WHEN 'BREAK_END' THEN
            UPDATE attendances 
            SET break1_end = COALESCE(break1_end, event_record.event_timestamp)
            WHERE id = attendance_record.id;
            
        WHEN 'LUNCH_START' THEN
            UPDATE attendances 
            SET lunch_start = event_record.event_timestamp
            WHERE id = attendance_record.id;
            
        WHEN 'LUNCH_END' THEN
            UPDATE attendances 
            SET lunch_end = event_record.event_timestamp
            WHERE id = attendance_record.id;
    END CASE;
    
    -- Mark event as processed
    UPDATE biometric_events 
    SET is_processed = true, 
        processed_at = CURRENT_TIMESTAMP,
        attendance_id = attendance_record.id
    WHERE id = event_id;
    
    RETURN true;
    
EXCEPTION 
    WHEN OTHERS THEN
        -- Log error in the event record
        UPDATE biometric_events 
        SET error_message = SQLERRM
        WHERE id = event_id;
        RETURN false;
END;
$$ LANGUAGE plpgsql;

-- Function to generate monthly attendance summary
CREATE OR REPLACE FUNCTION generate_monthly_attendance_summary(
    emp_id UUID,
    summary_year INTEGER,
    summary_month INTEGER
)
RETURNS BOOLEAN AS $$
DECLARE
    working_days INTEGER;
    summary_data RECORD;
BEGIN
    -- Calculate working days for the month (excluding weekends and holidays)
    SELECT COUNT(*) INTO working_days
    FROM generate_series(
        DATE(summary_year || '-' || summary_month || '-01'),
        (DATE(summary_year || '-' || summary_month || '-01') + INTERVAL '1 month - 1 day')::DATE,
        INTERVAL '1 day'
    ) AS d
    WHERE EXTRACT(DOW FROM d) NOT IN (0, 6)  -- Exclude weekends
        AND NOT is_holiday(d::DATE);          -- Exclude holidays
    
    -- Aggregate attendance data for the month
    SELECT 
        COUNT(*) FILTER (WHERE status = 'PRESENT') as present_count,
        COUNT(*) FILTER (WHERE status = 'ABSENT') as absent_count,
        COUNT(*) FILTER (WHERE status = 'HALF_DAY') as half_day_count,
        COUNT(*) FILTER (WHERE late_minutes > 0) as late_count,
        COUNT(*) FILTER (WHERE early_out_minutes > 0) as early_out_count,
        COUNT(*) FILTER (WHERE status IN ('HOLIDAY', 'LEAVE')) as leave_holiday_count,
        COALESCE(SUM(total_hours), 0) as total_hrs,
        COALESCE(SUM(regular_hours), 0) as regular_hrs,
        COALESCE(SUM(overtime_hours), 0) as overtime_hrs
    INTO summary_data
    FROM attendances
    WHERE employee_id = emp_id
        AND EXTRACT(YEAR FROM date) = summary_year
        AND EXTRACT(MONTH FROM date) = summary_month;
    
    -- Insert or update summary
    INSERT INTO attendance_monthly_summary (
        employee_id,
        year,
        month,
        total_working_days,
        present_days,
        absent_days,
        half_days,
        late_days,
        early_out_days,
        total_hours,
        regular_hours,
        overtime_hours,
        leave_days,
        generated_at
    ) VALUES (
        emp_id,
        summary_year,
        summary_month,
        working_days,
        COALESCE(summary_data.present_count, 0),
        COALESCE(summary_data.absent_count, 0),
        COALESCE(summary_data.half_day_count, 0),
        COALESCE(summary_data.late_count, 0),
        COALESCE(summary_data.early_out_count, 0),
        summary_data.total_hrs,
        summary_data.regular_hrs,
        summary_data.overtime_hrs,
        COALESCE(summary_data.leave_holiday_count, 0),
        CURRENT_TIMESTAMP
    )
    ON CONFLICT (employee_id, year, month)
    DO UPDATE SET
        total_working_days = EXCLUDED.total_working_days,
        present_days = EXCLUDED.present_days,
        absent_days = EXCLUDED.absent_days,
        half_days = EXCLUDED.half_days,
        late_days = EXCLUDED.late_days,
        early_out_days = EXCLUDED.early_out_days,
        total_hours = EXCLUDED.total_hours,
        regular_hours = EXCLUDED.regular_hours,
        overtime_hours = EXCLUDED.overtime_hours,
        leave_days = EXCLUDED.leave_days,
        generated_at = EXCLUDED.generated_at;
    
    RETURN true;
    
EXCEPTION 
    WHEN OTHERS THEN
        RAISE NOTICE 'Error generating attendance summary: %', SQLERRM;
        RETURN false;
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
        'locations', 'shifts', 'employee_shift_assignments', 'holidays',
        'biometric_devices', 'employee_biometric_data', 'attendances',
        'biometric_events', 'attendance_regularization_requests',
        'attendance_monthly_summary'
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
    'locations', 'shifts', 'employee_shift_assignments', 'holidays',
    'biometric_devices', 'employee_biometric_data', 'attendances',
    'biometric_events', 'attendance_regularization_requests',
    'attendance_monthly_summary'
)
ORDER BY tablename, indexname;

-- =============================================================================
-- SUMMARY
-- =============================================================================

/*
Attendance Service Schema includes:

CORE TABLES:
✅ locations - Work locations with geo-fencing
✅ shifts - Shift definitions and timings
✅ employee_shift_assignments - Employee-shift mappings
✅ holidays - Company holidays calendar
✅ attendances - Core attendance records

BIOMETRIC INTEGRATION:
✅ biometric_devices - Device management
✅ employee_biometric_data - Biometric templates
✅ biometric_events - Raw device events

WORKFLOW TABLES:
✅ attendance_regularization_requests - Attendance corrections
✅ attendance_monthly_summary - Pre-calculated summaries

FEATURES IMPLEMENTED:
✅ Comprehensive time tracking (clock in/out, breaks, lunch)
✅ Biometric device integration
✅ Shift management with flexibility
✅ Holiday and weekend handling
✅ Geo-location based attendance
✅ Automated attendance processing
✅ Performance optimized with proper indexing
✅ Monthly summary generation
✅ Attendance regularization workflow
✅ Real-time biometric event processing

This schema supports:
- Multi-device biometric integration
- Flexible shift management
- Location-based attendance
- Automated attendance calculation
- Approval workflows
- Comprehensive reporting
- Performance monitoring
*/
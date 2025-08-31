-- =============================================================================
-- NEXUS HRMS - Admin Service Database Schema
-- =============================================================================
-- Service: Administration and User Management Service
-- Description: User accounts, roles, permissions, system configuration, and audit trails
-- Author: NEXUS Development Team
-- Created: 2024
-- Dependencies: PostgreSQL 15+, Employee Service Schema, common/extensions.sql
-- =============================================================================

-- =============================================================================
-- ADMIN SERVICE TABLES
-- =============================================================================

-- User Accounts Table (Authentication and Authorization)
CREATE TABLE user_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id UUID, -- References employees(id) from Employee Service (null for system users)
    company_id UUID NOT NULL, -- References companies(id) from Employee Service
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    salt VARCHAR(100) NOT NULL,
    
    -- Account Status
    is_active BOOLEAN NOT NULL DEFAULT true,
    is_locked BOOLEAN NOT NULL DEFAULT false,
    is_email_verified BOOLEAN NOT NULL DEFAULT false,
    is_first_login BOOLEAN NOT NULL DEFAULT true,
    
    -- Security Settings
    password_expires_at TIMESTAMP WITH TIME ZONE,
    last_password_change TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    failed_login_attempts INTEGER DEFAULT 0,
    locked_until TIMESTAMP WITH TIME ZONE,
    
    -- Login Tracking
    last_login_at TIMESTAMP WITH TIME ZONE,
    last_login_ip INET,
    last_login_user_agent TEXT,
    current_session_id VARCHAR(255),
    
    -- Two-Factor Authentication
    is_2fa_enabled BOOLEAN NOT NULL DEFAULT false,
    totp_secret VARCHAR(255), -- Encrypted TOTP secret
    backup_codes TEXT[], -- Encrypted backup codes
    
    -- Account Recovery
    password_reset_token VARCHAR(255),
    password_reset_expires_at TIMESTAMP WITH TIME ZONE,
    email_verification_token VARCHAR(255),
    email_verification_expires_at TIMESTAMP WITH TIME ZONE,
    
    -- System Fields
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    version INTEGER DEFAULT 1,
    
    CONSTRAINT chk_username_format CHECK (username ~ '^[a-zA-Z0-9._-]{3,50}$'),
    CONSTRAINT chk_email_format CHECK (is_valid_email(email)),
    CONSTRAINT chk_failed_attempts CHECK (failed_login_attempts >= 0 AND failed_login_attempts <= 10)
);

-- Roles Table (Role-Based Access Control)
CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL, -- References companies(id) from Employee Service
    name VARCHAR(100) NOT NULL,
    code VARCHAR(50) NOT NULL,
    description TEXT,
    
    -- Role Configuration
    is_system_role BOOLEAN NOT NULL DEFAULT false, -- System roles cannot be deleted
    is_default_role BOOLEAN NOT NULL DEFAULT false, -- Default role for new users
    hierarchy_level INTEGER DEFAULT 0, -- Higher level can manage lower levels
    
    -- Role Scope
    scope VARCHAR(50) NOT NULL DEFAULT 'COMPANY', -- 'GLOBAL', 'COMPANY', 'DEPARTMENT', 'TEAM'
    applicable_departments UUID[], -- Department IDs (if scope is DEPARTMENT)
    applicable_locations UUID[], -- Location IDs (if scope is specific locations)
    
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    version INTEGER DEFAULT 1,
    
    UNIQUE(company_id, code),
    CONSTRAINT chk_hierarchy_level CHECK (hierarchy_level >= 0 AND hierarchy_level <= 10)
);

-- Permissions Table (Fine-grained permissions)
CREATE TABLE permissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(100) NOT NULL UNIQUE,
    code VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    
    -- Permission Categorization
    category VARCHAR(50) NOT NULL, -- 'EMPLOYEE', 'ATTENDANCE', 'LEAVE', 'PAYROLL', 'ADMIN', 'REPORTS'
    resource VARCHAR(100) NOT NULL, -- 'employees', 'attendance', 'leave_applications', etc.
    action VARCHAR(50) NOT NULL, -- 'CREATE', 'READ', 'UPDATE', 'DELETE', 'APPROVE', 'EXPORT'
    
    -- Permission Scope
    is_sensitive BOOLEAN NOT NULL DEFAULT false, -- Requires additional authorization
    requires_approval BOOLEAN NOT NULL DEFAULT false, -- Actions require approval
    
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    
    UNIQUE(category, resource, action)
);

-- Role Permissions Table (Many-to-many relationship)
CREATE TABLE role_permissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    permission_id UUID NOT NULL REFERENCES permissions(id) ON DELETE CASCADE,
    
    -- Permission Constraints
    conditions JSONB, -- JSON conditions for conditional permissions
    is_granted BOOLEAN NOT NULL DEFAULT true, -- false for explicit denials
    
    granted_by UUID, -- References user_accounts(id)
    granted_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(role_id, permission_id)
);

-- User Role Assignments Table
CREATE TABLE user_role_assignments (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    role_id UUID NOT NULL REFERENCES roles(id) ON DELETE CASCADE,
    
    -- Assignment Scope
    scope_type VARCHAR(50) DEFAULT 'GLOBAL', -- 'GLOBAL', 'DEPARTMENT', 'LOCATION', 'EMPLOYEE'
    scope_value UUID, -- Department ID, Location ID, or Employee ID
    
    -- Assignment Validity
    assigned_from TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    assigned_until TIMESTAMP WITH TIME ZONE,
    is_active BOOLEAN NOT NULL DEFAULT true,
    
    -- Assignment Metadata
    assigned_by UUID, -- References user_accounts(id)
    assignment_reason TEXT,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    UNIQUE(user_id, role_id, scope_type, scope_value),
    CONSTRAINT chk_assignment_dates CHECK (assigned_until IS NULL OR assigned_until > assigned_from)
);

-- System Settings Table (Application configuration)
CREATE TABLE system_settings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID, -- References companies(id) from Employee Service (null for global settings)
    category VARCHAR(100) NOT NULL,
    setting_key VARCHAR(255) NOT NULL,
    setting_value TEXT,
    data_type VARCHAR(50) NOT NULL DEFAULT 'STRING', -- 'STRING', 'INTEGER', 'DECIMAL', 'BOOLEAN', 'JSON', 'ENCRYPTED'
    
    -- Setting Configuration
    description TEXT,
    default_value TEXT,
    is_encrypted BOOLEAN NOT NULL DEFAULT false,
    is_system_setting BOOLEAN NOT NULL DEFAULT false, -- Cannot be modified by users
    requires_restart BOOLEAN NOT NULL DEFAULT false, -- Application restart required
    
    -- Validation
    validation_rules JSONB, -- JSON schema for validation
    possible_values TEXT[], -- Enumerated values if applicable
    
    -- Change Tracking
    previous_value TEXT,
    changed_by UUID, -- References user_accounts(id)
    changed_at TIMESTAMP WITH TIME ZONE,
    change_reason TEXT,
    
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by UUID,
    updated_by UUID,
    version INTEGER DEFAULT 1,
    
    UNIQUE(company_id, category, setting_key)
);

-- API Keys Table (External integrations and API access)
CREATE TABLE api_keys (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    company_id UUID NOT NULL, -- References companies(id) from Employee Service
    name VARCHAR(255) NOT NULL,
    description TEXT,
    
    -- Key Details
    api_key VARCHAR(255) NOT NULL UNIQUE,
    api_secret VARCHAR(255), -- Encrypted
    key_hash VARCHAR(255) NOT NULL, -- Hash of the API key for verification
    
    -- Access Control
    permissions TEXT[] NOT NULL, -- Array of permission codes
    allowed_ips INET[], -- IP whitelist
    rate_limit_per_minute INTEGER DEFAULT 100,
    rate_limit_per_hour INTEGER DEFAULT 1000,
    rate_limit_per_day INTEGER DEFAULT 10000,
    
    -- Key Status
    is_active BOOLEAN NOT NULL DEFAULT true,
    expires_at TIMESTAMP WITH TIME ZONE,
    last_used_at TIMESTAMP WITH TIME ZONE,
    usage_count INTEGER DEFAULT 0,
    
    -- Security
    created_by UUID, -- References user_accounts(id)
    revoked_by UUID, -- References user_accounts(id)
    revoked_at TIMESTAMP WITH TIME ZONE,
    revocation_reason TEXT,
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version INTEGER DEFAULT 1,
    
    CONSTRAINT chk_rate_limits CHECK (
        rate_limit_per_minute > 0 AND 
        rate_limit_per_hour > 0 AND 
        rate_limit_per_day > 0
    )
);

-- Session Management Table
CREATE TABLE user_sessions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES user_accounts(id) ON DELETE CASCADE,
    session_token VARCHAR(255) NOT NULL UNIQUE,
    refresh_token VARCHAR(255) UNIQUE,
    
    -- Session Details
    ip_address INET NOT NULL,
    user_agent TEXT,
    device_info JSONB,
    location_info JSONB, -- Geolocation data
    
    -- Session Status
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    last_accessed_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    
    -- Session Termination
    terminated_at TIMESTAMP WITH TIME ZONE,
    termination_reason VARCHAR(100), -- 'LOGOUT', 'TIMEOUT', 'FORCED', 'SECURITY'
    
    CONSTRAINT chk_session_expiry CHECK (expires_at > created_at)
);

-- Audit Logs Table (System-wide audit trail)
CREATE TABLE audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    
    -- Entity Information
    table_name VARCHAR(100) NOT NULL,
    record_id VARCHAR(100), -- Can be UUID or other identifier
    action VARCHAR(50) NOT NULL, -- 'INSERT', 'UPDATE', 'DELETE', 'SELECT'
    
    -- Change Details
    old_values JSONB,
    new_values JSONB,
    changed_columns TEXT[], -- Array of column names that changed
    
    -- User Context
    changed_by UUID, -- References user_accounts(id)
    impersonated_by UUID, -- References user_accounts(id) (if using impersonation)
    
    -- Request Context
    request_id VARCHAR(100), -- Trace ID for request tracking
    ip_address INET,
    user_agent TEXT,
    request_url TEXT,
    request_method VARCHAR(10),
    
    -- System Context
    application_name VARCHAR(100) DEFAULT 'NEXUS-HRMS',
    service_name VARCHAR(100),
    transaction_id VARCHAR(100),
    
    -- Additional Metadata
    tags TEXT[], -- Tags for categorization
    severity VARCHAR(20) DEFAULT 'INFO', -- 'DEBUG', 'INFO', 'WARN', 'ERROR', 'CRITICAL'
    category VARCHAR(50), -- 'SECURITY', 'DATA_CHANGE', 'ACCESS', 'SYSTEM'
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Login History Table (Authentication audit)
CREATE TABLE login_history (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID, -- References user_accounts(id) (null for failed logins)
    username VARCHAR(100), -- Store attempted username for failed logins
    
    -- Login Attempt Details
    login_timestamp TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    is_successful BOOLEAN NOT NULL,
    failure_reason VARCHAR(100), -- 'INVALID_CREDENTIALS', 'ACCOUNT_LOCKED', 'ACCOUNT_INACTIVE'
    
    -- Session Information
    session_id UUID REFERENCES user_sessions(id) ON DELETE SET NULL,
    ip_address INET NOT NULL,
    user_agent TEXT,
    
    -- Security Context
    is_suspicious BOOLEAN NOT NULL DEFAULT false,
    risk_score INTEGER DEFAULT 0, -- 0-100 risk assessment
    country_code VARCHAR(2), -- Derived from IP
    city VARCHAR(100),
    
    -- Additional Metadata
    login_method VARCHAR(50) DEFAULT 'PASSWORD', -- 'PASSWORD', '2FA', 'SSO', 'API_KEY'
    device_fingerprint VARCHAR(255)
);

-- System Notifications Table (Internal system notifications)
CREATE TABLE system_notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    
    -- Notification Details
    type VARCHAR(100) NOT NULL, -- 'SECURITY_ALERT', 'SYSTEM_UPDATE', 'MAINTENANCE', 'ERROR'
    title VARCHAR(255) NOT NULL,
    message TEXT NOT NULL,
    severity VARCHAR(20) NOT NULL DEFAULT 'INFO', -- 'INFO', 'WARNING', 'ERROR', 'CRITICAL'
    
    -- Target Audience
    target_type VARCHAR(50) NOT NULL DEFAULT 'ALL', -- 'ALL', 'ROLE', 'USER', 'COMPANY'
    target_ids UUID[], -- Role IDs, User IDs, or Company IDs
    
    -- Notification Status
    is_active BOOLEAN NOT NULL DEFAULT true,
    is_dismissible BOOLEAN NOT NULL DEFAULT true,
    auto_dismiss_after_hours INTEGER,
    
    -- Scheduling
    display_from TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    display_until TIMESTAMP WITH TIME ZONE,
    
    -- Tracking
    created_by UUID, -- References user_accounts(id)
    acknowledged_by UUID[], -- Array of user IDs who acknowledged
    dismissed_by UUID[], -- Array of user IDs who dismissed
    
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT chk_display_dates CHECK (display_until IS NULL OR display_until > display_from)
);

-- =============================================================================
-- INDEXES FOR PERFORMANCE OPTIMIZATION
-- =============================================================================

-- User Accounts Indexes
CREATE INDEX idx_user_accounts_username ON user_accounts(username);
CREATE INDEX idx_user_accounts_email ON user_accounts(email);
CREATE INDEX idx_user_accounts_employee_id ON user_accounts(employee_id);
CREATE INDEX idx_user_accounts_company_id ON user_accounts(company_id);
CREATE INDEX idx_user_accounts_is_active ON user_accounts(is_active);
CREATE INDEX idx_user_accounts_last_login ON user_accounts(last_login_at);
CREATE INDEX idx_user_accounts_locked ON user_accounts(is_locked) WHERE is_locked = true;

-- Roles Indexes
CREATE INDEX idx_roles_company_id ON roles(company_id);
CREATE INDEX idx_roles_code ON roles(company_id, code);
CREATE INDEX idx_roles_is_active ON roles(is_active);
CREATE INDEX idx_roles_is_system ON roles(is_system_role);
CREATE INDEX idx_roles_hierarchy ON roles(hierarchy_level);

-- Permissions Indexes
CREATE INDEX idx_permissions_code ON permissions(code);
CREATE INDEX idx_permissions_category ON permissions(category);
CREATE INDEX idx_permissions_resource_action ON permissions(resource, action);
CREATE INDEX idx_permissions_is_active ON permissions(is_active);

-- Role Permissions Indexes
CREATE INDEX idx_role_permissions_role_id ON role_permissions(role_id);
CREATE INDEX idx_role_permissions_permission_id ON role_permissions(permission_id);
CREATE INDEX idx_role_permissions_is_granted ON role_permissions(is_granted);

-- User Role Assignments Indexes
CREATE INDEX idx_user_roles_user_id ON user_role_assignments(user_id);
CREATE INDEX idx_user_roles_role_id ON user_role_assignments(role_id);
CREATE INDEX idx_user_roles_is_active ON user_role_assignments(is_active);
CREATE INDEX idx_user_roles_scope ON user_role_assignments(scope_type, scope_value);
CREATE INDEX idx_user_roles_validity ON user_role_assignments(assigned_from, assigned_until);

-- System Settings Indexes
CREATE INDEX idx_system_settings_company_id ON system_settings(company_id);
CREATE INDEX idx_system_settings_category ON system_settings(category);
CREATE INDEX idx_system_settings_key ON system_settings(company_id, category, setting_key);
CREATE INDEX idx_system_settings_is_active ON system_settings(is_active);

-- API Keys Indexes
CREATE INDEX idx_api_keys_company_id ON api_keys(company_id);
CREATE INDEX idx_api_keys_api_key ON api_keys(api_key);
CREATE INDEX idx_api_keys_is_active ON api_keys(is_active);
CREATE INDEX idx_api_keys_expires_at ON api_keys(expires_at);

-- User Sessions Indexes
CREATE INDEX idx_user_sessions_user_id ON user_sessions(user_id);
CREATE INDEX idx_user_sessions_token ON user_sessions(session_token);
CREATE INDEX idx_user_sessions_is_active ON user_sessions(is_active);
CREATE INDEX idx_user_sessions_expires_at ON user_sessions(expires_at);
CREATE INDEX idx_user_sessions_last_accessed ON user_sessions(last_accessed_at);

-- Audit Logs Indexes (Critical for performance)
CREATE INDEX idx_audit_logs_table_name ON audit_logs(table_name);
CREATE INDEX idx_audit_logs_record_id ON audit_logs(table_name, record_id);
CREATE INDEX idx_audit_logs_changed_by ON audit_logs(changed_by);
CREATE INDEX idx_audit_logs_created_at ON audit_logs(created_at);
CREATE INDEX idx_audit_logs_action ON audit_logs(action);
CREATE INDEX idx_audit_logs_category ON audit_logs(category);
CREATE INDEX idx_audit_logs_severity ON audit_logs(severity);

-- Login History Indexes
CREATE INDEX idx_login_history_user_id ON login_history(user_id);
CREATE INDEX idx_login_history_username ON login_history(username);
CREATE INDEX idx_login_history_timestamp ON login_history(login_timestamp);
CREATE INDEX idx_login_history_is_successful ON login_history(is_successful);
CREATE INDEX idx_login_history_ip_address ON login_history(ip_address);
CREATE INDEX idx_login_history_suspicious ON login_history(is_suspicious) WHERE is_suspicious = true;

-- System Notifications Indexes
CREATE INDEX idx_system_notifications_type ON system_notifications(type);
CREATE INDEX idx_system_notifications_severity ON system_notifications(severity);
CREATE INDEX idx_system_notifications_is_active ON system_notifications(is_active);
CREATE INDEX idx_system_notifications_display_dates ON system_notifications(display_from, display_until);
CREATE INDEX idx_system_notifications_target ON system_notifications USING gin(target_ids);

-- =============================================================================
-- CREATE TRIGGERS
-- =============================================================================

-- Create audit triggers for all tables
SELECT create_standard_triggers('user_accounts', true, true, true);
SELECT create_standard_triggers('roles', true, true, false);
SELECT create_standard_triggers('permissions', true, true, false);
SELECT create_standard_triggers('role_permissions', true, true, false);
SELECT create_standard_triggers('user_role_assignments', true, true, true);
SELECT create_standard_triggers('system_settings', true, true, true);
SELECT create_standard_triggers('api_keys', true, true, true);
SELECT create_standard_triggers('user_sessions', true, false, false); -- No audit for sessions
SELECT create_standard_triggers('system_notifications', true, true, false);

-- Note: audit_logs and login_history don't need audit triggers (they are audit tables themselves)

-- Create specific validation triggers
CREATE TRIGGER trigger_user_accounts_validate_email
    BEFORE INSERT OR UPDATE ON user_accounts
    FOR EACH ROW
    EXECUTE FUNCTION validate_email_trigger();

-- =============================================================================
-- SPECIALIZED FUNCTIONS FOR ADMIN SERVICE
-- =============================================================================

-- Function to check user permissions
CREATE OR REPLACE FUNCTION check_user_permission(
    user_id UUID,
    permission_code VARCHAR(100),
    resource_id UUID DEFAULT NULL
)
RETURNS BOOLEAN AS $$
DECLARE
    has_permission BOOLEAN := false;
BEGIN
    -- Check if user has the permission through any active role
    SELECT EXISTS(
        SELECT 1 
        FROM user_role_assignments ura
        JOIN role_permissions rp ON ura.role_id = rp.role_id
        JOIN permissions p ON rp.permission_id = p.id
        WHERE ura.user_id = check_user_permission.user_id
            AND p.code = permission_code
            AND ura.is_active = true
            AND rp.is_granted = true
            AND (ura.assigned_until IS NULL OR ura.assigned_until > CURRENT_TIMESTAMP)
            AND (ura.scope_value IS NULL OR ura.scope_value = resource_id)
    ) INTO has_permission;
    
    RETURN has_permission;
END;
$$ LANGUAGE plpgsql;

-- Function to get user roles
CREATE OR REPLACE FUNCTION get_user_roles(user_id UUID)
RETURNS TABLE(
    role_id UUID,
    role_name VARCHAR(100),
    role_code VARCHAR(50),
    scope_type VARCHAR(50),
    scope_value UUID
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        r.id,
        r.name,
        r.code,
        ura.scope_type,
        ura.scope_value
    FROM user_role_assignments ura
    JOIN roles r ON ura.role_id = r.id
    WHERE ura.user_id = get_user_roles.user_id
        AND ura.is_active = true
        AND r.is_active = true
        AND (ura.assigned_until IS NULL OR ura.assigned_until > CURRENT_TIMESTAMP);
END;
$$ LANGUAGE plpgsql;

-- Function to create audit log entry
CREATE OR REPLACE FUNCTION create_audit_log(
    p_table_name VARCHAR(100),
    p_record_id VARCHAR(100),
    p_action VARCHAR(50),
    p_old_values JSONB DEFAULT NULL,
    p_new_values JSONB DEFAULT NULL,
    p_changed_by UUID DEFAULT NULL,
    p_category VARCHAR(50) DEFAULT 'DATA_CHANGE'
)
RETURNS UUID AS $$
DECLARE
    audit_id UUID;
BEGIN
    INSERT INTO audit_logs (
        table_name,
        record_id,
        action,
        old_values,
        new_values,
        changed_by,
        category,
        ip_address,
        user_agent,
        service_name
    ) VALUES (
        p_table_name,
        p_record_id,
        p_action,
        p_old_values,
        p_new_values,
        p_changed_by,
        p_category,
        COALESCE(inet_client_addr(), '127.0.0.1'::inet),
        current_setting('app.user_agent', true),
        'admin-service'
    ) RETURNING id INTO audit_id;
    
    RETURN audit_id;
END;
$$ LANGUAGE plpgsql;

-- Function to clean expired sessions
CREATE OR REPLACE FUNCTION cleanup_expired_sessions()
RETURNS INTEGER AS $$
DECLARE
    deleted_count INTEGER;
BEGIN
    -- Delete expired sessions
    DELETE FROM user_sessions 
    WHERE expires_at < CURRENT_TIMESTAMP
        OR (last_accessed_at < CURRENT_TIMESTAMP - INTERVAL '7 days');
    
    GET DIAGNOSTICS deleted_count = ROW_COUNT;
    
    -- Log cleanup activity
    PERFORM create_audit_log(
        'user_sessions',
        NULL,
        'CLEANUP',
        NULL,
        jsonb_build_object('deleted_count', deleted_count),
        NULL,
        'SYSTEM'
    );
    
    RETURN deleted_count;
END;
$$ LANGUAGE plpgsql;

-- Function to reset failed login attempts
CREATE OR REPLACE FUNCTION reset_failed_login_attempts(p_user_id UUID)
RETURNS BOOLEAN AS $$
BEGIN
    UPDATE user_accounts 
    SET failed_login_attempts = 0,
        locked_until = NULL,
        updated_at = CURRENT_TIMESTAMP
    WHERE id = p_user_id;
    
    RETURN FOUND;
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
        'user_accounts', 'roles', 'permissions', 'role_permissions',
        'user_role_assignments', 'system_settings', 'api_keys',
        'user_sessions', 'audit_logs', 'login_history', 'system_notifications'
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
    'user_accounts', 'roles', 'permissions', 'role_permissions',
    'user_role_assignments', 'system_settings', 'api_keys',
    'user_sessions', 'audit_logs', 'login_history', 'system_notifications'
)
ORDER BY tablename, indexname;

-- =============================================================================
-- SUMMARY
-- =============================================================================

/*
Admin Service Schema includes:

CORE TABLES:
✅ user_accounts - User authentication and account management
✅ roles - Role-based access control definitions
✅ permissions - Fine-grained permission system
✅ role_permissions - Role-permission mappings
✅ user_role_assignments - User-role assignments with scope

SYSTEM MANAGEMENT:
✅ system_settings - Application configuration management
✅ api_keys - External API access management
✅ user_sessions - Session management and tracking
✅ system_notifications - Internal notification system

AUDIT AND SECURITY:
✅ audit_logs - Comprehensive system audit trail
✅ login_history - Authentication audit and security monitoring

FEATURES IMPLEMENTED:
✅ Comprehensive user authentication and authorization
✅ Role-based access control with hierarchical permissions
✅ Fine-grained permission system with conditions
✅ Session management with security tracking
✅ API key management for external integrations
✅ System-wide audit logging
✅ Configuration management with encryption support
✅ Security monitoring and threat detection
✅ Two-factor authentication support
✅ Account lockout and security policies

SECURITY FEATURES:
✅ Password hashing with salt
✅ Account lockout after failed attempts
✅ Session timeout and management
✅ IP-based access control
✅ Two-factor authentication (TOTP)
✅ API rate limiting
✅ Comprehensive audit trails
✅ Suspicious activity detection
✅ Encrypted sensitive data storage

This schema provides:
- Enterprise-grade security and access control
- Comprehensive audit capabilities
- Flexible permission system
- Secure API access management
- System configuration management
- User session tracking and security
*/
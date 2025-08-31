-- =============================================================================
-- NEXUS HRMS - PostgreSQL Extensions Setup
-- =============================================================================
-- Description: Common PostgreSQL extensions required by all NEXUS services
-- Author: NEXUS Development Team
-- Created: 2024
-- Dependencies: PostgreSQL 15+
-- =============================================================================

-- Enable UUID generation extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Enable advanced cryptographic functions
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- Enable full-text search capabilities
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- Enable additional text search functions
CREATE EXTENSION IF NOT EXISTS "unaccent";

-- Enable temporal data types and functions
CREATE EXTENSION IF NOT EXISTS "btree_gist";

-- Enable statistical functions (if available)
-- CREATE EXTENSION IF NOT EXISTS "pg_stat_statements";

-- Verify extensions are installed
SELECT 
    extname AS extension_name,
    extversion AS version,
    extrelocatable AS relocatable
FROM pg_extension 
WHERE extname IN (
    'uuid-ossp', 
    'pgcrypto', 
    'pg_trgm', 
    'unaccent', 
    'btree_gist'
);

-- =============================================================================
-- Extension Usage Examples
-- =============================================================================

/*
UUID Generation:
- gen_random_uuid() - Generate random UUID (preferred)
- uuid_generate_v4() - Generate UUID v4

Encryption:
- crypt('password', gen_salt('bf')) - Hash passwords with bcrypt
- gen_salt('bf', 12) - Generate bcrypt salt with cost 12

Full-text Search:
- similarity('text1', 'text2') - Calculate text similarity (0-1)
- word_similarity('word', 'text') - Word similarity in text
- unaccent('Café') - Remove accents from text

Example Usage:
SELECT gen_random_uuid();
SELECT similarity('John Doe', 'Jon Doe');
SELECT unaccent('José García');
*/
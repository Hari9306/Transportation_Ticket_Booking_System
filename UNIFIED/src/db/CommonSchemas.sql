-- ============================================
-- UNIFIED BOOKING SYSTEM - COMMON SCHEMAS
-- ============================================
-- Database: Oracle 21c XE (FREEPDB1)
-- Run this FIRST before any module schemas
-- ============================================

-- Drop existing table if exists
DROP TABLE users CASCADE CONSTRAINTS;

-- Create users table (shared across all modules)
CREATE TABLE users ( 
    user_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR2(50) UNIQUE NOT NULL,
    password VARCHAR2(50) NOT NULL,
    role VARCHAR2(20) DEFAULT 'USER' 
        CHECK (role IN ('USER', 'AIRLINE_ADMIN', 'TRAIN_ADMIN', 'BUS_ADMIN')),
    security_q1_answer VARCHAR2(100),  -- "What is the name of your first school?"
    security_q2_answer VARCHAR2(100),  -- "What is your best friend's name?"
    security_q3_answer VARCHAR2(100),  -- "What is your dream job?"
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
SELECT * FROM USERS;
-- Insert default users
INSERT INTO users (username, password, role, security_q1_answer, security_q2_answer, security_q3_answer)
VALUES ('user1', 'user123', 'USER', 'Sunshine School', 'Rahul', 'Software Engineer');

INSERT INTO users (username, password, role, security_q1_answer, security_q2_answer, security_q3_answer)
VALUES ('testuser', 'test123', 'USER', 'Green Valley School', 'Priya', 'Doctor');

INSERT INTO users (username, password, role, security_q1_answer, security_q2_answer, security_q3_answer)
VALUES ('airline_admin', 'admin123', 'AIRLINE_ADMIN', 'Admin School', 'Admin', 'Administrator');

INSERT INTO users (username, password, role, security_q1_answer, security_q2_answer, security_q3_answer)
VALUES ('train_admin', 'admin123', 'TRAIN_ADMIN', 'Admin School', 'Admin', 'Administrator');

INSERT INTO users (username, password, role, security_q1_answer, security_q2_answer, security_q3_answer)
VALUES ('bus_admin', 'admin123', 'BUS_ADMIN', 'Admin School', 'Admin', 'Administrator');

COMMIT;

-- Verify creation
SELECT * FROM users;

-- End of CommonSchemas.sql

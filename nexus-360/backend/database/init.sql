-- NEXUS-360 Database Initialization Script
-- Creates database and tables for MySQL

CREATE DATABASE IF NOT EXISTS nexus360;
USE nexus360;

-- MSME User Table
CREATE TABLE IF NOT EXISTS msme_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(255) NOT NULL,
    owner_name VARCHAR(255) NOT NULL,
    aadhaar_encrypted TEXT NOT NULL,
    pan VARCHAR(10) NOT NULL UNIQUE,
    gstin VARCHAR(15) UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    phone VARCHAR(10) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'MSME',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    password VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_pan (pan),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Trust Score Table
CREATE TABLE IF NOT EXISTS trust_score (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    msme_id BIGINT NOT NULL UNIQUE,
    financial_health DECIMAL(5,2) NOT NULL,
    online_reputation DECIMAL(5,2) NOT NULL,
    compliance_score DECIMAL(5,2) NOT NULL,
    relationship_risk DECIMAL(5,2) NOT NULL,
    geo_activity DECIMAL(5,2) NOT NULL,
    stability_index DECIMAL(5,2) NOT NULL,
    final_score DECIMAL(5,2) NOT NULL,
    calculated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    INDEX idx_msme_id (msme_id),
    INDEX idx_final_score (final_score),
    FOREIGN KEY (msme_id) REFERENCES msme_user(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Sample data (optional, for testing)
INSERT INTO msme_user (company_name, owner_name, aadhaar_encrypted, pan, gstin, email, phone, password, role, status)
VALUES 
    ('GreenLeaf Textiles Pvt Ltd', 'Ravi Sharma', 'encrypted_aadhaar_1', 'ABCDE1234F', '29ABCDE1234F1Z5', 'ravi@greenleaf.in', '9876543210', '$2a$10$encrypted', 'MSME', 'VERIFIED'),
    ('TechSolutions India', 'Priya Patel', 'encrypted_aadhaar_2', 'FGHIJ5678K', '27FGHIJ5678K2Z6', 'priya@techsol.in', '9876543211', '$2a$10$encrypted', 'MSME', 'VERIFIED')
ON DUPLICATE KEY UPDATE company_name=company_name;

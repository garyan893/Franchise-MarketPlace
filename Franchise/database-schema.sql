-- Database schema for Franchise Marketplace Platform

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    role ENUM('ROLE_VENDOR', 'ROLE_USER', 'ROLE_ADMIN') NOT NULL,
    phone VARCHAR(20),
    city VARCHAR(100),
    state VARCHAR(100),
    country VARCHAR(100),
    bio TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    email_verified BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create franchises table
CREATE TABLE IF NOT EXISTS franchises (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    category VARCHAR(100) NOT NULL,
    investment_min DECIMAL(15, 2) NOT NULL,
    investment_max DECIMAL(15, 2) NOT NULL,
    expected_roi DECIMAL(5, 2),
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    country VARCHAR(100) NOT NULL,
    support_provided TEXT,
    requirements TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    rating DECIMAL(3, 2),
    total_applications INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    vendor_id BIGINT NOT NULL,
    FOREIGN KEY (vendor_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_vendor_id (vendor_id),
    INDEX idx_category (category),
    INDEX idx_city (city),
    INDEX idx_state (state),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create franchise_images table
CREATE TABLE IF NOT EXISTS franchise_images (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    image_url VARCHAR(500) NOT NULL,
    is_primary BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    franchise_id BIGINT NOT NULL,
    FOREIGN KEY (franchise_id) REFERENCES franchises(id) ON DELETE CASCADE,
    INDEX idx_franchise_id (franchise_id),
    INDEX idx_is_primary (is_primary)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create applications table
CREATE TABLE IF NOT EXISTS applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    status ENUM('PENDING', 'APPROVED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    message TEXT,
    vendor_comment TEXT,
    proposed_investment DECIMAL(15, 2),
    applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    approved_at TIMESTAMP NULL,
    rejected_at TIMESTAMP NULL,
    franchise_id BIGINT NOT NULL,
    applicant_id BIGINT NOT NULL,
    FOREIGN KEY (franchise_id) REFERENCES franchises(id) ON DELETE CASCADE,
    FOREIGN KEY (applicant_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_applicant_franchise (applicant_id, franchise_id),
    INDEX idx_franchise_id (franchise_id),
    INDEX idx_applicant_id (applicant_id),
    INDEX idx_status (status),
    INDEX idx_applied_at (applied_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Create field_options table for managing dropdown values
CREATE TABLE IF NOT EXISTS field_options (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    field_type VARCHAR(50) NOT NULL,
    value VARCHAR(255) NOT NULL,
    display_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_field_type (field_type),
    INDEX idx_field_type_order (field_type, display_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Add sample data (optional)
-- INSERT INTO users (email, password, name, role, city, state, country)
-- VALUES 
--     ('vendor@example.com', 'hashed_password_here', 'John Vendor', 'ROLE_VENDOR', 'New York', 'NY', 'USA'),
--     ('user@example.com', 'hashed_password_here', 'Jane User', 'ROLE_USER', 'Los Angeles', 'CA', 'USA'),
--     ('admin@example.com', 'hashed_password_here', 'Admin User', 'ROLE_ADMIN', 'San Francisco', 'CA', 'USA');

-- Sample field options (optional)
-- INSERT INTO field_options (field_type, value, display_order) VALUES
-- ('city', 'New York', 1),
-- ('city', 'Los Angeles', 2),
-- ('city', 'Chicago', 3),
-- ('state', 'NY', 1),
-- ('state', 'CA', 2),
-- ('state', 'IL', 3),
-- ('category', 'Food & Beverage', 1),
-- ('category', 'Retail', 2),
-- ('category', 'Technology', 3);


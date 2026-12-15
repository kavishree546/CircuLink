-- ============================================================
-- CircuLink: Smart Reverse Logistics & Material Recovery Platform
-- MySQL 8+ Normalized Database Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS circulink
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE circulink;

-- 1. USERS TABLE (Single-Table Inheritance for Household & Collector)
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL,
    email VARCHAR(120) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL, -- HOUSEHOLD | COLLECTOR
    phone VARCHAR(15) NOT NULL,
    zone VARCHAR(80) NOT NULL DEFAULT 'Central',
    address VARCHAR(255),
    vehicle_number VARCHAR(40),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email),
    INDEX idx_users_role (role),
    INDEX idx_users_zone (zone)
) ENGINE=InnoDB;

-- 2. MATERIALS TABLE (Master catalog with valuation & CO2 factors)
CREATE TABLE IF NOT EXISTS materials (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(60) NOT NULL,
    category VARCHAR(30) NOT NULL, -- PLASTIC | PAPER | METAL | GLASS | E_WASTE
    price_per_kg DECIMAL(10, 2) NOT NULL,
    co2_factor_per_kg DECIMAL(10, 3) NOT NULL,
    description VARCHAR(500),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_materials_category UNIQUE (category),
    INDEX idx_materials_active (active)
) ENGINE=InnoDB;

-- 3. PICKUP_REQUESTS TABLE (Core logistics entity with lifecycle & concurrency version)
CREATE TABLE IF NOT EXISTS pickup_requests (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    household_id BIGINT NOT NULL,
    collector_id BIGINT NULL,
    material_id BIGINT NOT NULL,
    estimated_weight_kg DECIMAL(10, 2) NOT NULL,
    actual_weight_kg DECIMAL(10, 2) NULL,
    estimated_value DECIMAL(12, 2) NOT NULL,
    final_payout DECIMAL(12, 2) NULL,
    co2_saved_kg DECIMAL(10, 3) NULL,
    location VARCHAR(255) NOT NULL,
    zone VARCHAR(80) NOT NULL DEFAULT 'Central',
    notes VARCHAR(500),
    urgency_level INT NOT NULL DEFAULT 1, -- 1 (Normal) to 5 (Critical)
    priority_score DECIMAL(5, 2) NOT NULL DEFAULT 0.00,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING | ACCEPTED | PICKED_UP | COMPLETED | CANCELLED | EXPIRED
    wallet_credited BOOLEAN NOT NULL DEFAULT FALSE,
    version BIGINT NOT NULL DEFAULT 0, -- JPA Optimistic Locking
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    accepted_at TIMESTAMP NULL,
    completed_at TIMESTAMP NULL,
    CONSTRAINT fk_pickup_household FOREIGN KEY (household_id) REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT fk_pickup_collector FOREIGN KEY (collector_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_pickup_material FOREIGN KEY (material_id) REFERENCES materials(id) ON DELETE RESTRICT,
    INDEX idx_pickup_status (status),
    INDEX idx_pickup_household (household_id),
    INDEX idx_pickup_collector (collector_id),
    INDEX idx_pickup_priority (status, priority_score DESC),
    INDEX idx_pickup_zone (zone),
    INDEX idx_pickup_created (created_at)
) ENGINE=InnoDB;

-- 4. SCHEDULES TABLE
CREATE TABLE IF NOT EXISTS schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    pickup_request_id BIGINT NULL,
    material_category VARCHAR(30) NOT NULL,
    location VARCHAR(255) NOT NULL,
    scheduled_at DATETIME NOT NULL,
    end_at DATETIME NOT NULL,
    notes VARCHAR(400),
    status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED', -- SCHEDULED | COMPLETED | CANCELLED
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_schedule_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_schedule_pickup FOREIGN KEY (pickup_request_id) REFERENCES pickup_requests(id) ON DELETE SET NULL,
    INDEX idx_schedule_user_time (user_id, scheduled_at),
    INDEX idx_schedule_status (status)
) ENGINE=InnoDB;

-- 5. WALLETS TABLE (1-to-1 with Users)
CREATE TABLE IF NOT EXISTS wallets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    balance DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    reward_points INT NOT NULL DEFAULT 0,
    total_co2_saved_kg DECIMAL(12, 3) NOT NULL DEFAULT 0.000,
    total_recycled_kg DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    version BIGINT NOT NULL DEFAULT 0,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_wallet_user UNIQUE (user_id),
    CONSTRAINT fk_wallet_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 6. WALLET_TRANSACTIONS TABLE (Immutable financial ledger)
CREATE TABLE IF NOT EXISTS wallet_transactions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    wallet_id BIGINT NOT NULL,
    pickup_request_id BIGINT NULL,
    transaction_type VARCHAR(30) NOT NULL, -- PAYOUT_CREDIT | COLLECTOR_EARNING | REWARD_BONUS | WITHDRAWAL
    amount DECIMAL(12, 2) NOT NULL,
    points_delta INT NOT NULL DEFAULT 0,
    description VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_tx_wallet FOREIGN KEY (wallet_id) REFERENCES wallets(id) ON DELETE CASCADE,
    CONSTRAINT fk_tx_pickup FOREIGN KEY (pickup_request_id) REFERENCES pickup_requests(id) ON DELETE SET NULL,
    INDEX idx_tx_wallet_created (wallet_id, created_at DESC)
) ENGINE=InnoDB;

-- 7. NOTIFICATIONS TABLE
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    pickup_request_id BIGINT NULL,
    notification_type VARCHAR(40) NOT NULL,
    message VARCHAR(500) NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_notif_user_read (user_id, is_read, created_at DESC)
) ENGINE=InnoDB;

-- 8. AUDIT_LOGS TABLE
CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NULL,
    action VARCHAR(60) NOT NULL,
    entity_type VARCHAR(50) NOT NULL,
    entity_id BIGINT NULL,
    description VARCHAR(500) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_user (user_id),
    INDEX idx_audit_entity (entity_type, entity_id),
    INDEX idx_audit_created (created_at DESC)
) ENGINE=InnoDB;

-- ============================================================
-- CircuLink Sample Seed Data
-- Note: Demo password for seeded accounts is "Demo@123"
-- (BCrypt hash generated with cost factor 10)
-- ============================================================

USE circulink;

-- Seed Materials
INSERT INTO materials (name, category, price_per_kg, co2_factor_per_kg, description, active)
VALUES
    ('Recyclable Plastics', 'PLASTIC', 15.00, 1.500, 'Clean PET bottles, HDPE containers, and packaging plastics.', TRUE),
    ('Waste Paper & Cardboard', 'PAPER', 12.00, 1.200, 'Newspapers, office paper, books, and corrugated cardboard.', TRUE),
    ('Scrap Metal & Aluminum', 'METAL', 45.00, 4.000, 'Aluminum cans, iron scrap, copper wires, and steel utensils.', TRUE),
    ('Glass Bottles & Jars', 'GLASS', 8.00, 0.500, 'Intact glass bottles and jars sorted by color.', TRUE),
    ('Electronic Waste (E-Waste)', 'E_WASTE', 80.00, 6.500, 'Old phones, chargers, circuit boards, keyboards, and small appliances.', TRUE)
ON DUPLICATE KEY UPDATE
    price_per_kg = VALUES(price_per_kg),
    co2_factor_per_kg = VALUES(co2_factor_per_kg),
    description = VALUES(description);

-- Seed Demo Users (Password: Demo@123)
INSERT INTO users (username, email, password_hash, role, phone, zone, address, vehicle_number, active)
VALUES
    ('ananya_home', 'ananya@circulink.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'HOUSEHOLD', '9876543210', 'South Zone', '42 Green Park Avenue', NULL, TRUE),
    ('rohan_home', 'rohan@circulink.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'HOUSEHOLD', '9876543211', 'Central', '18 Lake View Road', NULL, TRUE),
    ('karthik_collector', 'karthik@circulink.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'COLLECTOR', '9123456780', 'South Zone', 'Hub 3, Industrial Estate', 'TN-09-CL-4421', TRUE),
    ('meera_collector', 'meera@circulink.local', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'COLLECTOR', '9123456781', 'Central', 'Hub 1, City Center', 'TN-01-CL-7788', TRUE)
ON DUPLICATE KEY UPDATE email = VALUES(email);

-- Seed Wallets for Demo Users
INSERT INTO wallets (user_id, balance, reward_points, total_co2_saved_kg, total_recycled_kg)
SELECT id, 120.00, 120, 18.500, 8.50 FROM users WHERE username = 'ananya_home'
ON DUPLICATE KEY UPDATE user_id = user_id;

INSERT INTO wallets (user_id, balance, reward_points, total_co2_saved_kg, total_recycled_kg)
SELECT id, 0.00, 0, 0.000, 0.00 FROM users WHERE username = 'rohan_home'
ON DUPLICATE KEY UPDATE user_id = user_id;

INSERT INTO wallets (user_id, balance, reward_points, total_co2_saved_kg, total_recycled_kg)
SELECT id, 35.00, 50, 18.500, 8.50 FROM users WHERE username = 'karthik_collector'
ON DUPLICATE KEY UPDATE user_id = user_id;

INSERT INTO wallets (user_id, balance, reward_points, total_co2_saved_kg, total_recycled_kg)
SELECT id, 0.00, 0, 0.000, 0.00 FROM users WHERE username = 'meera_collector'
ON DUPLICATE KEY UPDATE user_id = user_id;

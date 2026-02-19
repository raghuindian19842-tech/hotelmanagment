-- ============================================================
-- V2__seed_data.sql  —  Initial Seed Data
-- ============================================================

-- Default admin user (password: Admin@123)
INSERT INTO users (username, email, password_hash, first_name, last_name, phone, role)
VALUES ('admin', 'admin@hotel.com',
        '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
        'System', 'Admin', '9999999999', 'ADMIN');

-- Default receptionist (password: Staff@123)
INSERT INTO users (username, email, password_hash, first_name, last_name, phone, role)
VALUES ('reception1', 'reception@hotel.com',
        '$2a$10$TGMEbcGnYtN0dWRlPMZ1pOefW1UMcpwHrU9.l7y0uDGFLwBhiFQ6i',
        'Front', 'Desk', '8888888888', 'RECEPTIONIST');

-- Room types
INSERT INTO room_types (type_name, description, base_price, capacity) VALUES
('Standard Single', 'Cozy single room with all basic amenities', 1500.00, 1),
('Standard Double', 'Comfortable double room for couples or friends', 2200.00, 2),
('Deluxe',          'Spacious deluxe room with premium amenities',   4500.00, 2),
('Suite',           'Luxurious suite with living area',              8000.00, 4),
('Penthouse',       'Exclusive penthouse with panoramic view',       15000.00, 6);

-- Rooms
INSERT INTO rooms (room_number, floor, type_id, capacity, price_per_night, status, amenities) VALUES
('101', 1, 1, 1, 1500.00, 'AVAILABLE', 'WiFi,AC,TV'),
('102', 1, 1, 1, 1500.00, 'AVAILABLE', 'WiFi,AC,TV'),
('103', 1, 2, 2, 2200.00, 'AVAILABLE', 'WiFi,AC,TV,Mini Fridge'),
('201', 2, 2, 2, 2200.00, 'AVAILABLE', 'WiFi,AC,TV,Mini Fridge'),
('202', 2, 3, 2, 4500.00, 'AVAILABLE', 'WiFi,AC,TV,Mini Bar,Bathtub'),
('203', 2, 3, 2, 4500.00, 'AVAILABLE', 'WiFi,AC,TV,Mini Bar,Bathtub'),
('301', 3, 4, 4, 8000.00, 'AVAILABLE', 'WiFi,AC,TV,Mini Bar,Jacuzzi,Living Area'),
('401', 4, 5, 6, 15000.00,'AVAILABLE', 'WiFi,AC,TV,Mini Bar,Jacuzzi,Living Area,Kitchen,Private Terrace');

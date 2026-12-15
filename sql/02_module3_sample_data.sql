-- Module 3: ATM Search & Locator — Schema & Sample Data Script
-- Run after sql/01_create_database.sql (MySQL 8.0)

USE smart_atm_db;

CREATE TABLE IF NOT EXISTS atm_services (
    service_id BIGINT NOT NULL AUTO_INCREMENT,
    service_name VARCHAR(100) NOT NULL,
    PRIMARY KEY (service_id),
    UNIQUE KEY uk_atm_services_name (service_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS atms (
    atm_id BIGINT NOT NULL AUTO_INCREMENT,
    atm_code VARCHAR(50) NOT NULL,
    branch_name VARCHAR(150) NOT NULL,
    address_line VARCHAR(255) NOT NULL,
    area VARCHAR(100) NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    pin_code VARCHAR(10) NOT NULL,
    contact_details VARCHAR(150) NULL,
    operational_status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    active TINYINT(1) NOT NULL DEFAULT 1,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (atm_id),
    UNIQUE KEY idx_atms_code (atm_code),
    KEY idx_atms_city (city),
    KEY idx_atms_area (area),
    KEY idx_atms_pin_code (pin_code),
    KEY idx_atms_status (operational_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS atm_service_mapping (
    atm_id BIGINT NOT NULL,
    service_id BIGINT NOT NULL,
    PRIMARY KEY (atm_id, service_id),
    CONSTRAINT fk_asm_atm FOREIGN KEY (atm_id) REFERENCES atms (atm_id),
    CONSTRAINT fk_asm_service FOREIGN KEY (service_id) REFERENCES atm_services (service_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cash_denominations (
    denomination_id BIGINT NOT NULL AUTO_INCREMENT,
    denomination_value INT NOT NULL,
    is_active TINYINT(1) NOT NULL DEFAULT 1,
    PRIMARY KEY (denomination_id),
    UNIQUE KEY uk_cash_denom_val (denomination_value)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cash_updates (
    cash_update_id BIGINT NOT NULL AUTO_INCREMENT,
    atm_id BIGINT NOT NULL,
    updated_by BIGINT NULL,
    total_estimated_cash DECIMAL(12,2) NOT NULL,
    remarks VARCHAR(255) NULL,
    update_time DATETIME(6) NOT NULL,
    PRIMARY KEY (cash_update_id),
    KEY idx_cash_updates_atm_time (atm_id, update_time),
    CONSTRAINT fk_cu_atm FOREIGN KEY (atm_id) REFERENCES atms (atm_id),
    CONSTRAINT fk_cu_user FOREIGN KEY (updated_by) REFERENCES users (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS cash_update_details (
    detail_id BIGINT NOT NULL AUTO_INCREMENT,
    cash_update_id BIGINT NOT NULL,
    denomination_id BIGINT NOT NULL,
    note_count INT NOT NULL,
    estimated_amount DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (detail_id),
    CONSTRAINT fk_cud_update FOREIGN KEY (cash_update_id) REFERENCES cash_updates (cash_update_id),
    CONSTRAINT fk_cud_denom FOREIGN KEY (denomination_id) REFERENCES cash_denominations (denomination_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 1. Seed ATM Services
INSERT IGNORE INTO atm_services (service_name) VALUES
    ('Cash Withdrawal'),
    ('Balance Enquiry'),
    ('Cash Deposit'),
    ('Mini Statement'),
    ('PIN Change');

-- 2. Seed Cash Denominations
INSERT IGNORE INTO cash_denominations (denomination_value, is_active) VALUES
    (100, 1),
    (200, 1),
    (500, 1);

-- 3. Seed Sample ATMs (8 active, 1 inactive to verify customer search hides inactive records)
INSERT IGNORE INTO atms (atm_code, branch_name, address_line, area, city, state, pin_code, contact_details, operational_status, active, created_at) VALUES
    ('ATM-PUN-001', 'Kothrud Main Branch ATM', 'Plot 14, Paud Road, Near Karve Statue', 'Kothrud', 'Pune', 'Maharashtra', '411038', '020-25431100', 'ACTIVE', 1, NOW(6)),
    ('ATM-PUN-002', 'Shivajinagar FC Road ATM', '118 Fergusson College Road, Ground Floor', 'Shivajinagar', 'Pune', 'Maharashtra', '411004', '020-25532200', 'ACTIVE', 1, NOW(6)),
    ('ATM-PUN-003', 'Hinjewadi Phase 1 IT Park ATM', 'Quadron Square Lobby, Phase 1', 'Hinjewadi', 'Pune', 'Maharashtra', '411057', '020-22933300', 'ACTIVE', 1, NOW(6)),
    ('ATM-PUN-004', 'Viman Nagar Phoenix ATM', 'East Court Entrance, Nagar Road', 'Viman Nagar', 'Pune', 'Maharashtra', '411014', '020-26634400', 'ACTIVE', 1, NOW(6)),
    ('ATM-PUN-005', 'Aundh ITI Road ATM', 'Shop 4, Harmony Arcade, ITI Road', 'Aundh', 'Pune', 'Maharashtra', '411007', '020-25885500', 'ACTIVE', 1, NOW(6)),
    ('ATM-PUN-006', 'Baner High Street ATM', 'Near Pancard Club Road Junction', 'Baner', 'Pune', 'Maharashtra', '411045', '020-27296600', 'ACTIVE', 1, NOW(6)),
    ('ATM-PUN-007', 'Deccan Gymkhana ATM', 'Jangli Maharaj Road Corner', 'Deccan', 'Pune', 'Maharashtra', '411004', '020-25517700', 'ACTIVE', 1, NOW(6)),
    ('ATM-MUM-001', 'Andheri West Link Road ATM', '12 Crystal Plaza, New Link Road', 'Andheri West', 'Mumbai', 'Maharashtra', '400053', '022-26731100', 'OUT_OF_SERVICE', 1, NOW(6)),
    ('ATM-MUM-002', 'Bandra Kurla Complex ATM', 'G Block, Avenue 3', 'BKC', 'Mumbai', 'Maharashtra', '400051', '022-26542200', 'TEMPORARILY_CLOSED', 1, NOW(6)),
    ('ATM-PUN-999', 'Legacy Decommissioned ATM', 'Old Station Road', 'Camp', 'Pune', 'Maharashtra', '411001', '020-26120000', 'OUT_OF_SERVICE', 0, NOW(6));

-- 4. Map Services to ATMs
INSERT IGNORE INTO atm_service_mapping (atm_id, service_id)
SELECT a.atm_id, s.service_id FROM atms a JOIN atm_services s
WHERE a.atm_code = 'ATM-PUN-001' AND s.service_name IN ('Cash Withdrawal', 'Balance Enquiry', 'Cash Deposit', 'Mini Statement');

INSERT IGNORE INTO atm_service_mapping (atm_id, service_id)
SELECT a.atm_id, s.service_id FROM atms a JOIN atm_services s
WHERE a.atm_code = 'ATM-PUN-002' AND s.service_name IN ('Cash Withdrawal', 'Balance Enquiry', 'PIN Change');

INSERT IGNORE INTO atm_service_mapping (atm_id, service_id)
SELECT a.atm_id, s.service_id FROM atms a JOIN atm_services s
WHERE a.atm_code = 'ATM-PUN-003' AND s.service_name IN ('Cash Withdrawal', 'Balance Enquiry', 'Cash Deposit');

INSERT IGNORE INTO atm_service_mapping (atm_id, service_id)
SELECT a.atm_id, s.service_id FROM atms a JOIN atm_services s
WHERE a.atm_code IN ('ATM-PUN-004', 'ATM-PUN-005', 'ATM-PUN-006', 'ATM-PUN-007')
  AND s.service_name IN ('Cash Withdrawal', 'Balance Enquiry', 'Mini Statement');

INSERT IGNORE INTO atm_service_mapping (atm_id, service_id)
SELECT a.atm_id, s.service_id FROM atms a JOIN atm_services s
WHERE a.atm_code IN ('ATM-MUM-001', 'ATM-MUM-002')
  AND s.service_name IN ('Cash Withdrawal', 'Balance Enquiry');

-- 5. Seed Cash Updates (only if cash_updates is currently empty to stay idempotent)
INSERT INTO cash_updates (atm_id, updated_by, total_estimated_cash, remarks, update_time)
SELECT a.atm_id, NULL, 425000.00, 'Morning cash replenishment completed', DATE_SUB(NOW(), INTERVAL 2 HOUR)
FROM atms a
WHERE a.atm_code = 'ATM-PUN-001'
  AND NOT EXISTS (SELECT 1 FROM cash_updates cu WHERE cu.atm_id = a.atm_id);

INSERT INTO cash_updates (atm_id, updated_by, total_estimated_cash, remarks, update_time)
SELECT a.atm_id, NULL, 185000.00, 'Afternoon audit count', DATE_SUB(NOW(), INTERVAL 5 HOUR)
FROM atms a
WHERE a.atm_code = 'ATM-PUN-002'
  AND NOT EXISTS (SELECT 1 FROM cash_updates cu WHERE cu.atm_id = a.atm_id);

INSERT INTO cash_updates (atm_id, updated_by, total_estimated_cash, remarks, update_time)
SELECT a.atm_id, NULL, 95000.00, 'Older cash verification entry', DATE_SUB(NOW(), INTERVAL 48 HOUR)
FROM atms a
WHERE a.atm_code = 'ATM-PUN-003'
  AND NOT EXISTS (SELECT 1 FROM cash_updates cu WHERE cu.atm_id = a.atm_id);

INSERT INTO cash_updates (atm_id, updated_by, total_estimated_cash, remarks, update_time)
SELECT a.atm_id, NULL, 310000.00, 'Evening reload', DATE_SUB(NOW(), INTERVAL 4 HOUR)
FROM atms a
WHERE a.atm_code = 'ATM-PUN-004'
  AND NOT EXISTS (SELECT 1 FROM cash_updates cu WHERE cu.atm_id = a.atm_id);

INSERT INTO cash_updates (atm_id, updated_by, total_estimated_cash, remarks, update_time)
SELECT a.atm_id, NULL, 260000.00, 'Standard cassette load', DATE_SUB(NOW(), INTERVAL 8 HOUR)
FROM atms a
WHERE a.atm_code = 'ATM-PUN-005'
  AND NOT EXISTS (SELECT 1 FROM cash_updates cu WHERE cu.atm_id = a.atm_id);

-- Note: ATM-PUN-006 & ATM-PUN-007 intentionally have NO cash_updates rows to test NOT_AVAILABLE state.

-- 6. Seed Denomination Breakdown Details for ATM-PUN-001 (425000 = 600*500 + 400*200 + 450*100)
INSERT INTO cash_update_details (cash_update_id, denomination_id, note_count, estimated_amount)
SELECT cu.cash_update_id, d.denomination_id, 600, 300000.00
FROM cash_updates cu
JOIN atms a ON cu.atm_id = a.atm_id
JOIN cash_denominations d ON d.denomination_value = 500
WHERE a.atm_code = 'ATM-PUN-001'
  AND NOT EXISTS (SELECT 1 FROM cash_update_details cud WHERE cud.cash_update_id = cu.cash_update_id AND cud.denomination_id = d.denomination_id);

INSERT INTO cash_update_details (cash_update_id, denomination_id, note_count, estimated_amount)
SELECT cu.cash_update_id, d.denomination_id, 400, 80000.00
FROM cash_updates cu
JOIN atms a ON cu.atm_id = a.atm_id
JOIN cash_denominations d ON d.denomination_value = 200
WHERE a.atm_code = 'ATM-PUN-001'
  AND NOT EXISTS (SELECT 1 FROM cash_update_details cud WHERE cud.cash_update_id = cu.cash_update_id AND cud.denomination_id = d.denomination_id);

INSERT INTO cash_update_details (cash_update_id, denomination_id, note_count, estimated_amount)
SELECT cu.cash_update_id, d.denomination_id, 450, 45000.00
FROM cash_updates cu
JOIN atms a ON cu.atm_id = a.atm_id
JOIN cash_denominations d ON d.denomination_value = 100
WHERE a.atm_code = 'ATM-PUN-001'
  AND NOT EXISTS (SELECT 1 FROM cash_update_details cud WHERE cud.cash_update_id = cu.cash_update_id AND cud.denomination_id = d.denomination_id);

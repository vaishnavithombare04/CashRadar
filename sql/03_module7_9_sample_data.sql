-- Modules 7 & 9: ATM Issue Reporting & Reports — Schema & Sample Data Script
-- Run after sql/01_create_database.sql and sql/02_module3_sample_data.sql (MySQL 8.0)

USE smart_atm_db;

CREATE TABLE IF NOT EXISTS issue_reports (
    issue_id BIGINT NOT NULL AUTO_INCREMENT,
    reference_number VARCHAR(30) NOT NULL,
    atm_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    issue_type VARCHAR(40) NOT NULL,
    description VARCHAR(1000) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    resolution_notes VARCHAR(1000) NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    resolved_at DATETIME(6) NULL,
    PRIMARY KEY (issue_id),
    UNIQUE KEY idx_issue_ref (reference_number),
    KEY idx_issue_customer (customer_id),
    KEY idx_issue_atm (atm_id),
    KEY idx_issue_status (status),
    KEY idx_issue_type (issue_type),
    CONSTRAINT fk_ir_atm FOREIGN KEY (atm_id) REFERENCES atms (atm_id),
    CONSTRAINT fk_ir_customer FOREIGN KEY (customer_id) REFERENCES users (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS issue_history (
    history_id BIGINT NOT NULL AUTO_INCREMENT,
    issue_id BIGINT NOT NULL,
    old_status VARCHAR(20) NULL,
    new_status VARCHAR(20) NOT NULL,
    changed_by BIGINT NULL,
    notes VARCHAR(1000) NULL,
    changed_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (history_id),
    KEY idx_issue_history_issue (issue_id, changed_at),
    CONSTRAINT fk_ih_issue FOREIGN KEY (issue_id) REFERENCES issue_reports (issue_id),
    CONSTRAINT fk_ih_user FOREIGN KEY (changed_by) REFERENCES users (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Seed sample users if missing (BCrypt hash for 'password123')
INSERT IGNORE INTO users (full_name, email, password_hash, role, active, created_at) VALUES
    ('Sample Customer', 'customer@cashradar.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOHi7H7/6V5m4j8K2Q3l9yP0N1R5S6T7u', 'ROLE_CUSTOMER', 1, NOW()),
    ('Sample Ops Admin', 'opsadmin@cashradar.com', '$2a$10$7EqJtq98hPqEX7fNZaFWoOHi7H7/6V5m4j8K2Q3l9yP0N1R5S6T7u', 'ROLE_OPS_ADMIN', 1, NOW());

-- Seed sample complaints across OPEN, IN_PROGRESS, and RESOLVED statuses
INSERT IGNORE INTO issue_reports (
    reference_number, atm_id, customer_id, issue_type, description, status, resolution_notes, created_at, updated_at, resolved_at
)
SELECT
    'ISS-20261215-0001',
    a.atm_id,
    u.user_id,
    'CASH_UNAVAILABLE',
    'ATM display showed cash unavailable for Rs 500 withdrawal at 10:30 AM.',
    'OPEN',
    NULL,
    DATE_SUB(NOW(), INTERVAL 6 HOUR),
    DATE_SUB(NOW(), INTERVAL 6 HOUR),
    NULL
FROM atms a
JOIN users u ON u.email = 'customer@cashradar.com'
WHERE a.atm_code = 'ATM-PUN-001';

INSERT IGNORE INTO issue_reports (
    reference_number, atm_id, customer_id, issue_type, description, status, resolution_notes, created_at, updated_at, resolved_at
)
SELECT
    'ISS-20261215-0002',
    a.atm_id,
    u.user_id,
    'ATM_OUT_OF_SERVICE',
    'Touchscreen is unresponsive and lobby kiosk is showing an out-of-service screen.',
    'IN_PROGRESS',
    'Assigned field technician to inspect dispenser and kiosk display.',
    DATE_SUB(NOW(), INTERVAL 18 HOUR),
    DATE_SUB(NOW(), INTERVAL 3 HOUR),
    NULL
FROM atms a
JOIN users u ON u.email = 'customer@cashradar.com'
WHERE a.atm_code = 'ATM-MUM-001';

INSERT IGNORE INTO issue_reports (
    reference_number, atm_id, customer_id, issue_type, description, status, resolution_notes, created_at, updated_at, resolved_at
)
SELECT
    'ISS-20261214-0001',
    a.atm_id,
    u.user_id,
    'CASH_NOT_DISPENSED',
    'Account was debited for Rs 2000 but dispenser shutter did not open.',
    'RESOLVED',
    'Reconciliation confirmed auto-reversal completed and dispenser sensor recalibrated.',
    DATE_SUB(NOW(), INTERVAL 36 HOUR),
    DATE_SUB(NOW(), INTERVAL 10 HOUR),
    DATE_SUB(NOW(), INTERVAL 10 HOUR)
FROM atms a
JOIN users u ON u.email = 'customer@cashradar.com'
WHERE a.atm_code = 'ATM-PUN-002';

-- Seed status history entries for the sample complaints
INSERT INTO issue_history (issue_id, old_status, new_status, changed_by, notes, changed_at)
SELECT ir.issue_id, NULL, 'OPEN', ir.customer_id, 'Complaint submitted by customer.', ir.created_at
FROM issue_reports ir
WHERE ir.reference_number IN ('ISS-20261215-0001', 'ISS-20261215-0002', 'ISS-20261214-0001')
  AND NOT EXISTS (SELECT 1 FROM issue_history ih WHERE ih.issue_id = ir.issue_id);

INSERT INTO issue_history (issue_id, old_status, new_status, changed_by, notes, changed_at)
SELECT ir.issue_id, 'OPEN', 'IN_PROGRESS', adm.user_id, 'Assigned field technician to inspect dispenser and kiosk display.', DATE_SUB(NOW(), INTERVAL 3 HOUR)
FROM issue_reports ir
JOIN users adm ON adm.email = 'opsadmin@cashradar.com'
WHERE ir.reference_number = 'ISS-20261215-0002'
  AND NOT EXISTS (SELECT 1 FROM issue_history ih WHERE ih.issue_id = ir.issue_id AND ih.new_status = 'IN_PROGRESS');

INSERT INTO issue_history (issue_id, old_status, new_status, changed_by, notes, changed_at)
SELECT ir.issue_id, 'OPEN', 'RESOLVED', adm.user_id, 'Reconciliation confirmed auto-reversal completed and dispenser sensor recalibrated.', DATE_SUB(NOW(), INTERVAL 10 HOUR)
FROM issue_reports ir
JOIN users adm ON adm.email = 'opsadmin@cashradar.com'
WHERE ir.reference_number = 'ISS-20261214-0001'
  AND NOT EXISTS (SELECT 1 FROM issue_history ih WHERE ih.issue_id = ir.issue_id AND ih.new_status = 'RESOLVED');

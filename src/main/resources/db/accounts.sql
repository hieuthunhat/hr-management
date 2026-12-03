-- =============================================================
-- Table: accounts (PostgreSQL)
-- Khớp với entity com.hieuthunhat.hrm.models.Account
-- =============================================================

DROP TABLE IF EXISTS accounts;

CREATE TABLE accounts (
    id          BIGSERIAL     PRIMARY KEY,
    username    VARCHAR(255)  NOT NULL UNIQUE,
    password    VARCHAR(255)  NOT NULL,
    role        VARCHAR(255)  NOT NULL,
    is_active   BOOLEAN       NOT NULL,
    is_locked   BOOLEAN       NOT NULL DEFAULT FALSE,
    email       VARCHAR(255)  NOT NULL UNIQUE,
    created_at  TIMESTAMP     NOT NULL,
    updated_at  TIMESTAMP     NULL
);

-- =============================================================
-- Sample data (email khớp với bảng staffs)
-- Mật khẩu của tất cả tài khoản: 123456 (BCrypt, cost 10)
-- =============================================================

INSERT INTO accounts (username, password, role, is_active, is_locked, email, created_at, updated_at) VALUES
('admin',      '$2a$10$6woPcGF8QW0g8CueVDGlYuRUsuDDmtWV.6kW3y.xQhF13kb6pmf0m', 'ADMIN',    TRUE,  FALSE, 'admin@company.com',      '2026-11-23 21:30:00', NULL),
('an.nguyen',  '$2a$10$6woPcGF8QW0g8CueVDGlYuRUsuDDmtWV.6kW3y.xQhF13kb6pmf0m', 'EMPLOYEE', TRUE,  FALSE, 'an.nguyen@company.com',  '2026-11-23 21:35:00', NULL),
('mai.tran',   '$2a$10$6woPcGF8QW0g8CueVDGlYuRUsuDDmtWV.6kW3y.xQhF13kb6pmf0m', 'HR',       TRUE,  FALSE, 'mai.tran@company.com',   '2026-11-23 21:35:00', NULL),
('huy.le',     '$2a$10$6woPcGF8QW0g8CueVDGlYuRUsuDDmtWV.6kW3y.xQhF13kb6pmf0m', 'MANAGER',  TRUE,  FALSE, 'huy.le@company.com',     '2026-11-23 21:35:00', NULL),
('ha.pham',    '$2a$10$6woPcGF8QW0g8CueVDGlYuRUsuDDmtWV.6kW3y.xQhF13kb6pmf0m', 'EMPLOYEE', TRUE,  FALSE, 'ha.pham@company.com',    '2026-11-23 21:35:00', NULL),
('minh.hoang', '$2a$10$6woPcGF8QW0g8CueVDGlYuRUsuDDmtWV.6kW3y.xQhF13kb6pmf0m', 'EMPLOYEE', TRUE,  FALSE, 'minh.hoang@company.com', '2026-11-23 21:35:00', NULL),
('lan.do',     '$2a$10$6woPcGF8QW0g8CueVDGlYuRUsuDDmtWV.6kW3y.xQhF13kb6pmf0m', 'EMPLOYEE', TRUE,  FALSE, 'lan.do@company.com',     '2026-11-23 21:35:00', NULL),
('kiet.vu',    '$2a$10$6woPcGF8QW0g8CueVDGlYuRUsuDDmtWV.6kW3y.xQhF13kb6pmf0m', 'MANAGER',  TRUE,  FALSE, 'kiet.vu@company.com',    '2026-11-23 21:35:00', NULL),
('anh.bui',    '$2a$10$6woPcGF8QW0g8CueVDGlYuRUsuDDmtWV.6kW3y.xQhF13kb6pmf0m', 'HR',       TRUE,  FALSE, 'anh.bui@company.com',    '2026-11-23 21:35:00', NULL),
('quan.dang',  '$2a$10$6woPcGF8QW0g8CueVDGlYuRUsuDDmtWV.6kW3y.xQhF13kb6pmf0m', 'MANAGER',  TRUE,  FALSE, 'quan.dang@company.com',  '2026-11-23 21:35:00', NULL),
('thao.ngo',   '$2a$10$6woPcGF8QW0g8CueVDGlYuRUsuDDmtWV.6kW3y.xQhF13kb6pmf0m', 'EMPLOYEE', FALSE, FALSE, 'thao.ngo@company.com',   '2026-11-23 21:35:00', NULL),
('bao.truong', '$2a$10$6woPcGF8QW0g8CueVDGlYuRUsuDDmtWV.6kW3y.xQhF13kb6pmf0m', 'EMPLOYEE', TRUE,  FALSE, 'bao.truong@company.com', '2026-11-23 21:35:00', NULL),
('tung.mai',   '$2a$10$6woPcGF8QW0g8CueVDGlYuRUsuDDmtWV.6kW3y.xQhF13kb6pmf0m', 'MANAGER',  TRUE,  FALSE, 'tung.mai@company.com',   '2026-11-23 21:35:00', NULL),
('nam.ly',     '$2a$10$6woPcGF8QW0g8CueVDGlYuRUsuDDmtWV.6kW3y.xQhF13kb6pmf0m', 'EMPLOYEE', TRUE,  TRUE,  'nam.ly@company.com',     '2026-11-23 21:35:00', '2026-12-01 09:00:00'),
('huong.cao',  '$2a$10$6woPcGF8QW0g8CueVDGlYuRUsuDDmtWV.6kW3y.xQhF13kb6pmf0m', 'EMPLOYEE', TRUE,  FALSE, 'huong.cao@company.com',  '2026-11-23 21:35:00', NULL),
('viet.dinh',  '$2a$10$6woPcGF8QW0g8CueVDGlYuRUsuDDmtWV.6kW3y.xQhF13kb6pmf0m', 'HR',       TRUE,  FALSE, 'viet.dinh@company.com',  '2026-11-23 21:35:00', NULL);

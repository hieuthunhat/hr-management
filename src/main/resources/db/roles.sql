-- =============================================================
-- Table: roles (PostgreSQL)
-- Khớp với entity com.hieuthunhat.hrm.models.Role (id, role_name)
-- Giá trị role_name khớp với cột accounts.role hiện có
-- =============================================================

CREATE TABLE IF NOT EXISTS roles (
    id         BIGSERIAL     PRIMARY KEY,
    role_name  VARCHAR(50)   NOT NULL UNIQUE
);

INSERT INTO roles (role_name) VALUES
('ADMIN'),     -- Quản trị hệ thống: quản lý tài khoản, phân quyền, toàn bộ dữ liệu
('HR'),        -- Nhân sự: quản lý hồ sơ nhân viên, phòng ban, chức danh
('MANAGER'),   -- Trưởng phòng: xem/quản lý nhân viên trong phòng ban của mình
('EMPLOYEE')   -- Nhân viên: xem và cập nhật thông tin cá nhân
ON CONFLICT (role_name) DO NOTHING;

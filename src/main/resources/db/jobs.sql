-- =============================================================
-- Table: jobs (PostgreSQL)
-- Khớp với entity com.hieuthunhat.hrm.models.Job (id, name)
-- =============================================================

CREATE TABLE IF NOT EXISTS jobs (
    id    BIGSERIAL     PRIMARY KEY,
    name  VARCHAR(255)  NOT NULL UNIQUE
);

-- =============================================================
-- Sample data: chức danh suy ra từ phòng ban của bảng staffs
-- và role MANAGER/HR/EMPLOYEE trong bảng accounts.
--
--  id | job                  | staff (department)
-- ----+----------------------+-------------------------------------------------
--   1 | IT Manager           | Dang Minh Quan (IT)
--   2 | Software Engineer    | Nguyen Van An, Hoang Duc Minh, Ly Hoang Nam (IT)
--   3 | HR Specialist        | Tran Thi Mai, Bui Ngoc Anh, Dinh Quoc Viet (HR)
--   4 | Finance Manager      | Le Quang Huy (FINANCE)
--   5 | Accountant           | Truong Gia Bao (FINANCE)
--   6 | Marketing Executive  | Pham Thu Ha, Ngo Phuong Thao (MARKETING)
--   7 | Sales Manager        | Mai Thanh Tung (SALES)
--   8 | Sales Executive      | Do Thi Lan (SALES)
--   9 | Operations Manager   | Vu Tuan Kiet (OPERATIONS)
--  10 | Operations Staff     | Cao Thi Huong (OPERATIONS)
-- =============================================================

INSERT INTO jobs (name) VALUES
('IT Manager'),
('Software Engineer'),
('HR Specialist'),
('Finance Manager'),
('Accountant'),
('Marketing Executive'),
('Sales Manager'),
('Sales Executive'),
('Operations Manager'),
('Operations Staff')
ON CONFLICT (name) DO NOTHING;

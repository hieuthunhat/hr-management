-- =============================================================
-- Table: jobs (PostgreSQL)
-- Khớp với entity com.hieuthunhat.hrm.models.Job
-- (id, name, created_at, updated_at)
-- =============================================================

CREATE TABLE IF NOT EXISTS jobs (
    id          BIGSERIAL     PRIMARY KEY,
    name        VARCHAR(255)  NOT NULL UNIQUE,
    created_at  TIMESTAMP     DEFAULT NOW(),
    updated_at  TIMESTAMP     DEFAULT NOW()
);

-- =============================================================
-- Sample data: chức danh suy ra từ phòng ban của bảng staffs
-- và role MANAGER/HR/EMPLOYEE trong bảng accounts.
--
--  job                  | staff (department)
-- ----------------------+-------------------------------------------------
--  IT Manager           | Dang Minh Quan (IT)
--  Software Engineer    | Nguyen Van An, Hoang Duc Minh, Ly Hoang Nam (IT)
--  HR Specialist        | Tran Thi Mai, Bui Ngoc Anh, Dinh Quoc Viet (HR)
--  Finance Manager      | Le Quang Huy (FINANCE)
--  Accountant           | Truong Gia Bao (FINANCE)
--  Marketing Executive  | Pham Thu Ha, Ngo Phuong Thao (MARKETING)
--  Sales Manager        | Mai Thanh Tung (SALES)
--  Sales Executive      | Do Thi Lan (SALES)
--  Operations Manager   | Vu Tuan Kiet (OPERATIONS)
--  Operations Staff     | Cao Thi Huong (OPERATIONS)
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

-- =============================================================
-- Gán job_id cho staffs (ghép theo email + tên job)
-- =============================================================

ALTER TABLE staffs ADD COLUMN IF NOT EXISTS job_id BIGINT;

UPDATE staffs s
SET job_id = j.id
FROM (VALUES
  ('quan.dang@company.com',  'IT Manager'),
  ('an.nguyen@company.com',  'Software Engineer'),
  ('minh.hoang@company.com', 'Software Engineer'),
  ('nam.ly@company.com',     'Software Engineer'),
  ('mai.tran@company.com',   'HR Specialist'),
  ('anh.bui@company.com',    'HR Specialist'),
  ('viet.dinh@company.com',  'HR Specialist'),
  ('huy.le@company.com',     'Finance Manager'),
  ('bao.truong@company.com', 'Accountant'),
  ('ha.pham@company.com',    'Marketing Executive'),
  ('thao.ngo@company.com',   'Marketing Executive'),
  ('tung.mai@company.com',   'Sales Manager'),
  ('lan.do@company.com',     'Sales Executive'),
  ('kiet.vu@company.com',    'Operations Manager'),
  ('huong.cao@company.com',  'Operations Staff')
) AS m(email, job_name)
JOIN jobs j ON j.name = m.job_name
WHERE s.email = m.email;

ALTER TABLE staffs DROP CONSTRAINT IF EXISTS fk_staffs_job;
ALTER TABLE staffs
  ADD CONSTRAINT fk_staffs_job
  FOREIGN KEY (job_id) REFERENCES jobs(id);

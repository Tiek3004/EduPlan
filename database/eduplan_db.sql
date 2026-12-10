DROP DATABASE IF EXISTS eduplan_db;

CREATE DATABASE eduplan_db
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE eduplan_db;
-- 1. ACCOUNTS - TÀI KHOẢN

CREATE TABLE accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. SUBJECTS - MÔN HỌC

CREATE TABLE subjects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    subject_name VARCHAR(150) NOT NULL,
    subject_code VARCHAR(30) NOT NULL UNIQUE,
    subject_type VARCHAR(50) DEFAULT 'Bắt buộc',
    credits INT DEFAULT 3,
    description TEXT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 3. PLANS - KẾ HOẠCH HỌC TẬP

CREATE TABLE plans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    start_date DATE,
    end_date DATE,
    progress INT DEFAULT 0,
    status VARCHAR(50) DEFAULT 'Chưa bắt đầu',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 4. TASKS - NHIỆM VỤ

CREATE TABLE tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_name VARCHAR(200) NOT NULL,
    deadline DATETIME,
    status VARCHAR(50) DEFAULT 'Chưa hoàn thành',
    subject_name VARCHAR(150),
    priority VARCHAR(50) DEFAULT 'Trung bình',
    plan_id BIGINT NULL,

    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_tasks_deadline (deadline),
    INDEX idx_tasks_status (status),
    INDEX idx_tasks_plan (plan_id),

    CONSTRAINT fk_tasks_plan
        FOREIGN KEY (plan_id)
        REFERENCES plans(id)
        ON DELETE SET NULL
) ENGINE=InnoDB;


-- 5. SCHEDULES - LỊCH HỌC

CREATE TABLE schedules (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    schedule_group_id VARCHAR(36),
    subject_name VARCHAR(150) NOT NULL,
    day_of_week TINYINT,
    study_date DATE,
    start_date DATE,
    end_date DATE,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    room VARCHAR(50),
    notes VARCHAR(255),

    INDEX idx_schedules_date (study_date),
    INDEX idx_schedules_day (day_of_week)
) ENGINE=InnoDB;

-- 6. DỮ LIỆU MẪU

INSERT INTO accounts (full_name, email, password)
VALUES (
    'Sinh Viên Demo',
    'demo@eduplan.vn',
    '$2a$10$C97jZ7J03z//5EA6.mEsGO1ygEx/iy6QStI6JrBlS4y7g57s.OEku'
);


INSERT INTO subjects (
    subject_name, subject_code, subject_type, credits, description
)
VALUES
('Công nghệ phần mềm', 'SE101', 'Bắt buộc', 3, 'Học phần công nghệ phần mềm'),
('Cơ sở dữ liệu', 'DB201', 'Bắt buộc', 3, 'Học phần cơ sở dữ liệu'),
('Lập trình Java', 'JV301', 'Tự chọn', 4, 'Học phần lập trình Java');


INSERT INTO plans (
    title, description, start_date, end_date, progress, status
)
VALUES
(
    'Kế hoạch học tập học kỳ 1',
    'Hoàn thành các môn học trong học kỳ',
    '2026-12-01',
    '2027-01-31',
    30,
    'Đang thực hiện'
),
(
    'Kế hoạch ôn thi cuối kỳ',
    'Ôn tập và chuẩn bị thi cuối kỳ',
    '2026-12-10',
    '2027-01-15',
    0,
    'Chưa bắt đầu'
);


INSERT INTO tasks (
    task_name, deadline, status, subject_name, priority, plan_id
)
VALUES
(
    'Nộp bài thực hành Git',
    '2026-12-10 23:59:00',
    'Đang thực hiện',
    'Công nghệ phần mềm',
    'Cao',
    1
),
(
    'Bài tập thiết kế ERD',
    '2026-12-15 23:59:00',
    'Chưa hoàn thành',
    'Cơ sở dữ liệu',
    'Trung bình',
    1
),
(
    'Ôn tập lập trình Java',
    '2026-12-20 23:59:00',
    'Chưa hoàn thành',
    'Lập trình Java',
    'Cao',
    2
);


INSERT INTO schedules (
    schedule_group_id,
    subject_name,
    day_of_week,
    study_date,
    start_time,
    end_time,
    room,
    notes
)
VALUES
(
    'GROUP-01',
    'Cơ sở dữ liệu',
    2,
    '2026-12-14',
    '07:00:00',
    '09:00:00',
    'A8.21',
    'Học buổi sáng'
),
(
    'GROUP-01',
    'Công nghệ phần mềm',
    4,
    '2026-12-16',
    '09:00:00',
    '11:00:00',
    'A8.21',
    'Học buổi sáng'
);

-- 7. KIỂM TRA

SHOW TABLES;

SELECT * FROM accounts;
SELECT * FROM subjects;
SELECT * FROM plans;
SELECT * FROM tasks;
SELECT * FROM schedules;
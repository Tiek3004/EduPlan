-- =====================================================
-- EduPlan - Dữ liệu mẫu (chạy SAU eduplan_db.sql)
-- Tài khoản mẫu: demo@eduplan.vn / mật khẩu: 123456
-- =====================================================
USE eduplan_db;

INSERT INTO users (id, full_name, email, password_hash, role) VALUES
(1, 'Sinh Viên Demo', 'demo@eduplan.vn', '$2a$10$C97jZ7J03z//5EA6.mEsGO1ygEx/iy6QStI6JrBlS4y7g57s.OEku', 'USER');

INSERT INTO subjects (id, user_id, name, code, teacher, credits, semester, color) VALUES
(1, 1, 'Công nghệ phần mềm', 'SE101', 'Nguyễn Văn A', 3, 'HK1 2026-2027', '#4F46E5'),
(2, 1, 'Cơ sở dữ liệu',      'DB201', 'Trần Thị B',   3, 'HK1 2026-2027', '#059669'),
(3, 1, 'Lập trình Java',     'JV301', 'Lê Văn C',     4, 'HK1 2026-2027', '#D97706');

INSERT INTO schedules (user_id, subject_id, day_of_week, start_time, end_time, room, note) VALUES
(1, 1, 2, '07:00:00', '09:30:00', 'A101', NULL),
(1, 2, 4, '09:45:00', '12:15:00', 'B203', NULL),
(1, 3, 6, '13:00:00', '16:30:00', 'Lab 2', 'Thực hành');

INSERT INTO tasks (user_id, subject_id, title, description, due_date, priority, status, progress, completed_at) VALUES
(1, 1, 'Nộp bài thực hành Git',   'Branch, Commit, Pull Request',  '2026-12-10 23:59:00', 'HIGH',   'IN_PROGRESS', 50,  NULL),
(1, 2, 'Bài tập thiết kế ERD',    'Vẽ ERD cho hệ thống bán hàng',  '2026-12-15 23:59:00', 'MEDIUM', 'TODO',         0,  NULL),
(1, 3, 'Bài kiểm tra giữa kỳ',    'Ôn chương 1-5',                 '2026-12-20 08:00:00', 'HIGH',   'TODO',         0,  NULL),
(1, 1, 'Đọc tài liệu UML',        NULL,                            '2026-12-01 23:59:00', 'LOW',    'DONE',       100, '2026-11-30 20:00:00');

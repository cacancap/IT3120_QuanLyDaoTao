-- IT3120 Online Credit Registration System - Demo & Test Seed Data (PostgreSQL 16)
-- Real HUST IT1 (Computer Science - Standard Program K68+) prerequisite DAG (11 courses, 12 edges)
-- Real 20261 class sections & schedule slots extracted from TKB20261-FULL (1).xlsx
-- Demo password for all seeded accounts: 123456
-- BCrypt hash generated with Spring Security BCryptPasswordEncoder(strength=10)

-- 1. Users, Academic Staff & Students
INSERT INTO users (user_id, full_name, email, password_hash, role) VALUES
    ('staff01', 'Nguyễn Minh Tuấn (PĐT)', 'staff01@it3120.edu.vn', '$2a$10$H/roQaoRnipZX7E5/wrUquLP2GpJiuZVBdLW607NteRRtoDZwMzZ6', 'ACADEMIC_STAFF'),
    ('20235001', 'Nguyễn Văn An', '20235001@it3120.edu.vn', '$2a$10$H/roQaoRnipZX7E5/wrUquLP2GpJiuZVBdLW607NteRRtoDZwMzZ6', 'STUDENT'),
    ('20235002', 'Trần Thị Bình', '20235002@it3120.edu.vn', '$2a$10$H/roQaoRnipZX7E5/wrUquLP2GpJiuZVBdLW607NteRRtoDZwMzZ6', 'STUDENT');

INSERT INTO academic_staff (staff_id, department) VALUES
    ('staff01', 'Phòng Đào tạo');

INSERT INTO students (student_id, major, cohort) VALUES
    ('20235001', 'Khoa học máy tính (IT1)', 'K68'),
    ('20235002', 'Khoa học máy tính (IT1)', 'K68');

-- Bulk seeded students 20235003..20235060 (58 students for concurrency / stress tests)
INSERT INTO users (user_id, full_name, email, password_hash, role)
SELECT
    '20235' || LPAD(gs::TEXT, 3, '0'),
    'Sinh viên Demo ' || gs,
    '20235' || LPAD(gs::TEXT, 3, '0') || '@it3120.edu.vn',
    '$2a$10$H/roQaoRnipZX7E5/wrUquLP2GpJiuZVBdLW607NteRRtoDZwMzZ6',
    'STUDENT'
FROM generate_series(3, 60) AS gs;

INSERT INTO students (student_id, major, cohort)
SELECT
    '20235' || LPAD(gs::TEXT, 3, '0'),
    'Khoa học máy tính (IT1)',
    'K68'
FROM generate_series(3, 60) AS gs;

-- 2. HUST IT1 Courses (11 courses) & Clean Minimal Prerequisite DAG (12 edges, 4 layers, 0 cycles)
INSERT INTO courses (course_id, course_name, credits) VALUES
    ('IT1108', 'Nhập môn lập trình', 4),
    ('IT3011', 'Cấu trúc dữ liệu và thuật toán', 2),
    ('IT3100', 'Lập trình hướng đối tượng', 2),
    ('IT3080', 'Mạng máy tính', 3),
    ('IT3090', 'Cơ sở dữ liệu', 3),
    ('IT3160', 'Nhập môn Trí tuệ nhân tạo', 3),
    ('IT3170', 'Thuật toán ứng dụng', 2),
    ('IT3180', 'Nhập môn công nghệ phần mềm', 3),
    ('IT3120', 'Phân tích và thiết kế hệ thống', 2),
    ('IT4409', 'Công nghệ Web và dịch vụ trực tuyến', 3),
    ('IT3190', 'Nhập môn Học máy và khai phá dữ liệu', 3);

-- Transitive reduction applied (IT3190 -> IT3011 omitted since IT3190 -> IT3160 -> IT3011)
INSERT INTO course_prerequisites (course_id, prerequisite_course_id) VALUES
    ('IT3011', 'IT1108'),
    ('IT3100', 'IT1108'),
    ('IT3080', 'IT1108'),
    ('IT3090', 'IT3011'),
    ('IT3160', 'IT3011'),
    ('IT3170', 'IT3011'),
    ('IT3180', 'IT3011'),
    ('IT3120', 'IT3090'),
    ('IT3120', 'IT3100'),
    ('IT4409', 'IT3090'),
    ('IT4409', 'IT3100'),
    ('IT3190', 'IT3160');

-- 3. Academic Records
-- 20235001 passed IT1108, IT3011, IT3090; failed IT3100 and missing IT3160 to demo QT02 on IT3120, IT4409, IT3190
INSERT INTO academic_records (record_id, student_id, course_id, semester_id, grade, passed) VALUES
    ('REC_5001_IT1108', '20235001', 'IT1108', '20241', 8.50, TRUE),
    ('REC_5001_IT3011', '20235001', 'IT3011', '20242', 8.00, TRUE),
    ('REC_5001_IT3090', '20235001', 'IT3090', '20251', 8.20, TRUE),
    ('REC_5001_IT3100', '20235001', 'IT3100', '20251', 3.50, FALSE);

-- 20235002..20235060 passed all foundation & core prerequisite courses (eligible for all 11 IT1 courses)
INSERT INTO academic_records (record_id, student_id, course_id, semester_id, grade, passed)
SELECT
    'REC_' || gs || '_' || c.course_id,
    '20235' || LPAD(gs::TEXT, 3, '0'),
    c.course_id,
    '20251',
    8.00,
    TRUE
FROM generate_series(2, 60) AS gs
CROSS JOIN (VALUES ('IT1108'), ('IT3011'), ('IT3100'), ('IT3090'), ('IT3160')) AS c(course_id);

-- 4. Registration Periods
INSERT INTO registration_periods (period_id, staff_id, semester_id, open_at, close_at, min_credits, max_credits, status) VALUES
    ('20261_D1', 'staff01', '20261', CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_TIMESTAMP + INTERVAL '30 days', 12, 24, 'OPEN'),
    ('20252_D1', 'staff01', '20252', '2026-01-10 08:00:00', '2026-01-20 17:00:00', 12, 24, 'FINALIZED');

-- 5. Class Sections (23) & Schedule Slots (25) for Active Period 20261_D1 (from TKB20261-FULL (1).xlsx)
INSERT INTO class_sections (section_id, period_id, course_id, approved_by, instructor_name, min_slots, max_slots, enrolled_count, status) VALUES
    ('171980', '20261_D1', 'IT1108', NULL, 'TS. Nguyễn Văn Sơn', 15, 200, 160, 'OPEN'),
    ('171988', '20261_D1', 'IT1108', NULL, 'TS. Lê Thị Thu', 15, 200, 120, 'OPEN'),
    ('173010', '20261_D1', 'IT3011', NULL, 'PGS. Đỗ Phan Thuận', 15, 240, 180, 'OPEN'),
    ('172863', '20261_D1', 'IT3100', NULL, 'TS. Trịnh Tuấn Đạt', 15, 135, 135, 'OPEN'),
    ('172864', '20261_D1', 'IT3100', NULL, 'TS. Vũ Thị Hương Giang', 15, 135, 110, 'OPEN'),
    ('172866', '20261_D1', 'IT3100', NULL, 'ThS. Phạm Văn Hải', 15, 135, 95, 'OPEN'),
    ('172874', '20261_D1', 'IT3080', NULL, 'TS. Nguyễn Hữu Đức', 15, 90, 72, 'OPEN'),
    ('171206', '20261_D1', 'IT3080', NULL, 'ThS. Vũ Minh Hiếu', 15, 120, 85, 'OPEN'),
    ('172878', '20261_D1', 'IT3090', NULL, 'PGS. Trần Đình Khang', 15, 150, 130, 'OPEN'),
    ('172890', '20261_D1', 'IT3090', NULL, 'TS. Nguyễn Kiêm Hiếu', 15, 150, 150, 'OPEN'),
    ('172886', '20261_D1', 'IT3160', NULL, 'PGS. Thân Quang Khoát', 15, 130, 85, 'OPEN'),
    ('172887', '20261_D1', 'IT3160', NULL, 'TS. Nguyễn Phi Lê', 15, 130, 130, 'OPEN'),
    ('172882', '20261_D1', 'IT3170', NULL, 'PGS. Nguyễn Thanh Hải', 15, 140, 139, 'OPEN'),
    ('172884', '20261_D1', 'IT3170', NULL, 'TS. Phạm Quang Dũng', 15, 140, 8, 'OPEN'),
    ('172879', '20261_D1', 'IT3180', NULL, 'TS. Đỗ Thị Lan', 15, 160, 120, 'OPEN'),
    ('172880', '20261_D1', 'IT3180', NULL, 'TS. Trương Thị Diệu Linh', 15, 160, 115, 'OPEN'),
    ('172881', '20261_D1', 'IT3180', NULL, 'ThS. Trần Thu Hà', 15, 160, 160, 'OPEN'),
    ('172888', '20261_D1', 'IT3120', NULL, 'PGS. Trần Anh Tú', 15, 100, 100, 'OPEN'),
    ('172889', '20261_D1', 'IT3120', NULL, 'TS. Lê Hoàng Sơn', 15, 100, 99, 'OPEN'),
    ('172920', '20261_D1', 'IT4409', NULL, 'TS. Bùi Xuân Tùng', 15, 140, 110, 'OPEN'),
    ('172921', '20261_D1', 'IT4409', NULL, 'TS. Phạm Huy Hoàng', 15, 140, 57, 'OPEN'),
    ('172876', '20261_D1', 'IT3190', NULL, 'PGS. Lê Minh Quân', 15, 140, 95, 'OPEN'),
    ('172877', '20261_D1', 'IT3190', NULL, 'TS. Ngô Văn Linh', 15, 140, 6, 'OPEN');

INSERT INTO schedule_slots (section_id, day_of_week, start_period, end_period, week_pattern, room) VALUES
    ('171980', 6, 1, 3, '2-10,14-19', 'D3-401'),
    ('171988', 5, 1, 3, '2-10,14-19', 'D3-401'),
    ('173010', 4, 7, 9, '2,4,6,7,9,12,13,15,16,17,18,19', 'GĐ-B1'),
    ('172863', 4, 7, 9, '2-9,11-18', 'D9-205'),
    ('172864', 4, 10, 12, '2-9,11-18', 'D9-205'),
    ('172866', 3, 1, 3, '2-9,11-18', 'D9-106'),
    ('172874', 4, 10, 12, '2-9,11-18', 'D7-201'),
    ('171206', 2, 1, 3, '2-9,11-18', 'D9-306'),
    ('172878', 4, 4, 6, '2-9,11-18', 'D9-101'),
    ('172890', 4, 7, 9, '2-9,11-18', 'D9-101'),
    ('172886', 6, 3, 4, '2-9,11-18', 'D9-105'),
    ('172887', 6, 5, 6, '2-9,11-18', 'D9-105'),
    ('172882', 6, 7, 8, '2-9,11-18', 'D5-101'),
    ('172884', 6, 3, 4, '2-9,11-18', 'D9-101'),
    ('172879', 3, 1, 4, '2,4,6,8,11,13,15,17', 'D9-201'),
    ('172880', 3, 1, 4, '3,5,7,9,12,14,16,18', 'D9-201'),
    ('172881', 7, 7, 10, '2,4,6,8,11,13,15,17', 'D5-301'),
    ('172888', 2, 7, 9, '2-9,11-18', 'D7-201'),
    ('172889', 2, 10, 12, '2-9,11-18', 'D7-201'),
    ('172920', 4, 1, 4, '2-9,11-18', 'TC-301'),
    ('172921', 4, 5, 6, '2-9,11-18', 'TC-301'),
    ('172921', 6, 5, 6, '2-9,11-18', 'TC-401'),
    ('172876', 5, 1, 4, '2-9,11-18', 'D9-101'),
    ('172877', 3, 5, 6, '2-9,11-18', 'D9-101'),
    ('172877', 5, 5, 6, '2-9,11-18', 'D9-101');

-- 6. Finalized Period 20252_D1 Data for Student 20235001 (Demo QT08 Read-Only Timetable)
INSERT INTO class_sections (section_id, period_id, course_id, approved_by, instructor_name, min_slots, max_slots, enrolled_count, status) VALUES
    ('141001', '20252_D1', 'IT3090', 'staff01', 'PGS. Trần Đình Khang', 15, 60, 45, 'CONFIRMED'),
    ('141002', '20252_D1', 'IT3011', 'staff01', 'PGS. Đỗ Phan Thuận', 15, 60, 50, 'CONFIRMED');

INSERT INTO schedule_slots (section_id, day_of_week, start_period, end_period, week_pattern, room) VALUES
    ('141001', 2, 1, 3, '1-16', 'D9-201'),
    ('141002', 4, 4, 6, '1-16', 'C7-302');

INSERT INTO registrations (registration_id, student_id, section_id, period_id, registered_at, updated_at, status) VALUES
    ('REG_20252_01', '20235001', '141001', '20252_D1', '2026-01-11 09:15:00', '2026-01-11 09:15:00', 'REGISTERED'),
    ('REG_20252_02', '20235001', '141002', '20252_D1', '2026-01-11 09:17:00', '2026-01-11 09:17:00', 'REGISTERED');

-- IT3120 Online Credit Registration System - Demo & Test Seed Data (PostgreSQL 16)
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
    ('20235001', 'Công nghệ thông tin', 'K68'),
    ('20235002', 'Khoa học máy tính', 'K68');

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
    'Công nghệ thông tin',
    'K68'
FROM generate_series(3, 60) AS gs;

-- 2. Courses (17 courses) & Prerequisites
INSERT INTO courses (course_id, course_name, credits) VALUES
    ('IT1110', 'Tin học đại cương', 4),
    ('IT2000', 'Nhập môn Công nghệ thông tin', 3),
    ('MI1111', 'Giải tích I', 4),
    ('IT3011', 'Cấu trúc dữ liệu và giải thuật', 3),
    ('IT3090', 'Cơ sở dữ liệu', 3),
    ('IT3120', 'Phân tích và thiết kế hệ thống', 3),
    ('IT3080', 'Mạng máy tính', 4),
    ('IT3170', 'Thuật toán ứng dụng', 3),
    ('IT3180', 'Nhập môn công nghệ phần mềm', 3),
    ('IT4409', 'Công nghệ Web và dịch vụ trực tuyến', 3),
    ('IT4501', 'Đảm bảo chất lượng phần mềm', 3),
    ('IT4062', 'Thực hành hệ điều hành', 3),
    ('IT4015', 'Nhập môn an toàn thông tin', 3),
    ('IT4651', 'Thị giác máy tính', 3),
    ('MI2020', 'Xác suất thống kê', 3),
    ('SS1110', 'Triết học Mác - Lênin', 2),
    ('EM1170', 'Pháp luật đại cương', 2);

INSERT INTO course_prerequisites (course_id, prerequisite_course_id) VALUES
    ('IT3011', 'IT1110'),
    ('IT3090', 'IT1110'),
    ('IT3120', 'IT3090'),
    ('IT3080', 'IT1110'),
    ('IT3170', 'IT3011'),
    ('IT4409', 'IT3011'),
    ('IT4409', 'IT3090');

-- 3. Academic Records
-- 20235001 passed IT1110, IT2000, IT3090, MI1111 (deliberately missing IT3011 to demo QT02 on IT4409 & IT3170)
INSERT INTO academic_records (record_id, student_id, course_id, semester_id, grade, passed) VALUES
    ('REC_5001_IT1110', '20235001', 'IT1110', '20241', 8.50, TRUE),
    ('REC_5001_IT2000', '20235001', 'IT2000', '20241', 8.00, TRUE),
    ('REC_5001_IT3090', '20235001', 'IT3090', '20251', 8.20, TRUE),
    ('REC_5001_MI1111', '20235001', 'MI1111', '20241', 7.50, TRUE),
    ('REC_5001_IT3011', '20235001', 'IT3011', '20251', 3.50, FALSE);

-- 20235002..20235060 passed all core foundation courses including IT3011
INSERT INTO academic_records (record_id, student_id, course_id, semester_id, grade, passed)
SELECT
    'REC_' || gs || '_' || c.course_id,
    '20235' || LPAD(gs::TEXT, 3, '0'),
    c.course_id,
    '20251',
    8.00,
    TRUE
FROM generate_series(2, 60) AS gs
CROSS JOIN (VALUES ('IT1110'), ('IT2000'), ('IT3011'), ('IT3090'), ('MI1111')) AS c(course_id);

-- 4. Registration Periods
INSERT INTO registration_periods (period_id, staff_id, semester_id, open_at, close_at, min_credits, max_credits, status) VALUES
    ('20261_D1', 'staff01', '20261', CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_TIMESTAMP + INTERVAL '30 days', 12, 24, 'OPEN'),
    ('20252_D1', 'staff01', '20252', '2026-01-10 08:00:00', '2026-01-20 17:00:00', 12, 24, 'FINALIZED');

-- 5. Class Sections & Schedule Slots for Active Period 20261_D1
INSERT INTO class_sections (section_id, period_id, course_id, approved_by, instructor_name, min_slots, max_slots, enrolled_count, status) VALUES
    ('152304', '20261_D1', 'IT3120', NULL, 'TS. Phạm Quang Dũng', 15, 60, 59, 'OPEN'),
    ('152305', '20261_D1', 'IT3120', NULL, 'TS. Lê Hoàng Sơn', 15, 60, 32, 'OPEN'),
    ('152306', '20261_D1', 'IT3120', NULL, 'PGS. Trần Anh Tú', 15, 60, 60, 'OPEN'),
    ('152102', '20261_D1', 'IT3080', NULL, 'TS. Nguyễn Hữu Đức', 15, 60, 40, 'OPEN'),
    ('152103', '20261_D1', 'IT3080', NULL, 'ThS. Vũ Minh Hiếu', 15, 60, 25, 'OPEN'),
    ('152201', '20261_D1', 'IT3180', NULL, 'TS. Đỗ Thị Lan', 15, 60, 20, 'OPEN'),
    ('152401', '20261_D1', 'IT4409', NULL, 'TS. Bùi Xuân Tùng', 15, 60, 30, 'OPEN'),
    ('152402', '20261_D1', 'IT3170', NULL, 'PGS. Nguyễn Thanh Hải', 15, 60, 18, 'OPEN'),
    ('152501', '20261_D1', 'IT4501', NULL, 'ThS. Trần Thu Hà', 15, 60, 20, 'OPEN'),
    ('152502', '20261_D1', 'IT4501', NULL, 'ThS. Trần Thu Hà', 15, 60, 20, 'OPEN'),
    ('152601', '20261_D1', 'IT4062', NULL, 'TS. Ngô Mạnh Cường', 15, 60, 28, 'OPEN'),
    ('152701', '20261_D1', 'IT4015', NULL, 'TS. Hoàng Đức Thắng', 15, 60, 35, 'OPEN'),
    ('152801', '20261_D1', 'IT4651', NULL, 'PGS. Lê Minh Quân', 15, 50, 22, 'OPEN'),
    ('152901', '20261_D1', 'MI2020', NULL, 'TS. Phạm Thị Mai', 15, 70, 40, 'OPEN'),
    ('152902', '20261_D1', 'SS1110', NULL, 'ThS. Đặng Văn Long', 15, 80, 45, 'OPEN'),
    ('152903', '20261_D1', 'EM1170', NULL, 'ThS. Nguyễn Thị Ngọc', 15, 80, 38, 'OPEN'),
    ('152991', '20261_D1', 'IT4062', NULL, 'TS. Ngô Mạnh Cường', 15, 50, 5, 'OPEN'),
    ('152992', '20261_D1', 'IT4015', NULL, 'TS. Hoàng Đức Thắng', 15, 50, 4, 'OPEN');

INSERT INTO schedule_slots (section_id, day_of_week, start_period, end_period, week_pattern, room) VALUES
    ('152304', 4, 1, 3, '25-32', 'D9-301'),
    ('152305', 5, 7, 9, '25-32', 'D9-302'),
    ('152306', 6, 1, 3, '25-32', 'D9-303'),
    ('152102', 4, 1, 3, '25-32', 'TC-201'),
    ('152103', 2, 1, 3, '25-32', 'TC-202'),
    ('152201', 4, 1, 3, '35-42', 'D3-101'),
    ('152401', 3, 4, 6, '25-32', 'B1-304'),
    ('152402', 5, 1, 3, '25-32', 'B1-305'),
    ('152501', 3, 1, 3, '25-32', 'D5-201'),
    ('152502', 2, 1, 3, '25-32', 'D5-202'),
    ('152601', 2, 7, 9, '25-32', 'D6-104'),
    ('152701', 6, 7, 9, '25-32', 'D6-205'),
    ('152801', 7, 1, 3, '25-32', 'B1-402'),
    ('152901', 3, 7, 9, '25-32', 'C7-105'),
    ('152902', 5, 4, 5, '25-32', 'D3-204'),
    ('152903', 6, 4, 5, '25-32', 'D3-205'),
    ('152991', 7, 4, 6, '25-32', 'D6-108'),
    ('152992', 7, 7, 9, '25-32', 'D6-109');

-- 6. Finalized Period 20252_D1 Data for Student 20235001 (Demo QT08 Read-Only Timetable)
INSERT INTO class_sections (section_id, period_id, course_id, approved_by, instructor_name, min_slots, max_slots, enrolled_count, status) VALUES
    ('141001', '20252_D1', 'IT3090', 'staff01', 'PGS. Trần Đình Khang', 15, 60, 45, 'CONFIRMED'),
    ('141002', '20252_D1', 'MI1111', 'staff01', 'TS. Nguyễn Thị Lan', 15, 60, 50, 'CONFIRMED');

INSERT INTO schedule_slots (section_id, day_of_week, start_period, end_period, week_pattern, room) VALUES
    ('141001', 2, 1, 3, '1-16', 'D9-201'),
    ('141002', 4, 4, 6, '1-16', 'C7-302');

INSERT INTO registrations (registration_id, student_id, section_id, period_id, registered_at, updated_at, status) VALUES
    ('REG_20252_01', '20235001', '141001', '20252_D1', '2026-01-11 09:15:00', '2026-01-11 09:15:00', 'REGISTERED'),
    ('REG_20252_02', '20235001', '141002', '20252_D1', '2026-01-11 09:17:00', '2026-01-11 09:17:00', 'REGISTERED');

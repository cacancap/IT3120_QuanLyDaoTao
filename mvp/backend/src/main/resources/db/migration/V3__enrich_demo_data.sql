-- IT3120 Online Credit Registration System - Enriched Demo & Admin Test Data (V3)
-- 1. Adds 7 IT1/CS elective/specialization courses (+20 credits) & 8 non-conflicting sections in 20261_D1
-- 2. Adds quick-demo student 20235099 pre-enrolled with 22 TC (1 click away from >24 TC QT03)
-- 3. Links real student registrations to under-enrolled sections (172884, 172877) in 20261_D1
-- 4. Adds CLOSED period 20261_D2 with real rosters for Admin UC08-UC09 / FINALIZED / CSV export demo

-- 1. New Courses & Prerequisites
INSERT INTO courses (course_id, course_name, credits) VALUES
    ('IT4015', 'Nhập môn An toàn thông tin', 3),
    ('IT4062', 'Thực hành Hệ điều hành', 3),
    ('IT4501', 'Đảm bảo chất lượng phần mềm', 3),
    ('IT4651', 'Thị giác máy tính', 3),
    ('IT4785', 'Phát triển ứng dụng cho thiết bị di động', 3),
    ('IT4043', 'Nhập môn Điện toán đám mây', 3),
    ('IT4172', 'Xử lý ngôn ngữ tự nhiên', 2);

INSERT INTO course_prerequisites (course_id, prerequisite_course_id) VALUES
    ('IT4015', 'IT1108'),
    ('IT4062', 'IT1108'),
    ('IT4501', 'IT3011'),
    ('IT4651', 'IT3011'),
    ('IT4785', 'IT3100'),
    ('IT4043', 'IT3090'),
    ('IT4172', 'IT3160');

-- 2. Additional 8 Non-Conflicting Sections in 20261_D1
INSERT INTO class_sections (section_id, period_id, course_id, approved_by, instructor_name, min_slots, max_slots, enrolled_count, status) VALUES
    ('173101', '20261_D1', 'IT4015', NULL, 'TS. Hoàng Đức Thắng', 15, 80, 35, 'OPEN'),
    ('173102', '20261_D1', 'IT4062', NULL, 'TS. Ngô Mạnh Cường', 15, 80, 40, 'OPEN'),
    ('173103', '20261_D1', 'IT4501', NULL, 'ThS. Trần Thu Hà', 15, 80, 28, 'OPEN'),
    ('173104', '20261_D1', 'IT4651', NULL, 'PGS. Lê Minh Quân', 15, 70, 22, 'OPEN'),
    ('173105', '20261_D1', 'IT4785', NULL, 'TS. Nguyễn Mạnh Tuấn', 15, 75, 41, 'OPEN'),
    ('173106', '20261_D1', 'IT4043', NULL, 'TS. Đặng Xuân Trường', 15, 75, 33, 'OPEN'),
    ('173107', '20261_D1', 'IT4172', NULL, 'TS. Vũ Thị Ngọc', 15, 70, 18, 'OPEN'),
    ('173108', '20261_D1', 'IT4015', NULL, 'ThS. Bùi Quang Minh', 15, 70, 25, 'OPEN');

INSERT INTO schedule_slots (section_id, day_of_week, start_period, end_period, week_pattern, room) VALUES
    ('173101', 2, 4, 6, '2-9,11-18', 'D6-205'),
    ('173102', 3, 7, 9, '2-9,11-18', 'D6-104'),
    ('173103', 5, 7, 9, '2-9,11-18', 'D5-201'),
    ('173104', 5, 10, 12, '2-9,11-18', 'B1-402'),
    ('173105', 6, 10, 12, '2-9,11-18', 'B1-304'),
    ('173106', 7, 1, 3, '2-9,11-18', 'TC-205'),
    ('173107', 7, 4, 6, '2-9,11-18', 'D9-401'),
    ('173108', 3, 10, 12, '2-9,11-18', 'D6-206');

-- 3. Quick-Demo Student 20235099 (22 TC registered in 20261_D1; next 3-TC click triggers QT03 > 24 TC)
INSERT INTO users (user_id, full_name, email, password_hash, role) VALUES
    ('20235099', 'Lê Hoàng Cường', '20235099@it3120.edu.vn', '$2a$10$H/roQaoRnipZX7E5/wrUquLP2GpJiuZVBdLW607NteRRtoDZwMzZ6', 'STUDENT');

INSERT INTO students (student_id, major, cohort) VALUES
    ('20235099', 'Khoa học máy tính (IT1)', 'K68');

INSERT INTO academic_records (record_id, student_id, course_id, semester_id, grade, passed) VALUES
    ('REC_5099_IT1108', '20235099', 'IT1108', '20241', 8.80, TRUE),
    ('REC_5099_IT3011', '20235099', 'IT3011', '20242', 8.40, TRUE),
    ('REC_5099_IT3100', '20235099', 'IT3100', '20251', 8.60, TRUE),
    ('REC_5099_IT3090', '20235099', 'IT3090', '20251', 8.10, TRUE),
    ('REC_5099_IT3160', '20235099', 'IT3160', '20252', 7.90, TRUE);

-- 8 non-conflicting registrations = 3+3+2+3+3+3+3+2 = 22 credits
INSERT INTO registrations (registration_id, student_id, section_id, period_id, registered_at, updated_at, status) VALUES
    ('REG_5099_01', '20235099', '171206', '20261_D1', CURRENT_TIMESTAMP - INTERVAL '5 hours', CURRENT_TIMESTAMP - INTERVAL '5 hours', 'REGISTERED'),
    ('REG_5099_02', '20235099', '173101', '20261_D1', CURRENT_TIMESTAMP - INTERVAL '4 hours', CURRENT_TIMESTAMP - INTERVAL '4 hours', 'REGISTERED'),
    ('REG_5099_03', '20235099', '172866', '20261_D1', CURRENT_TIMESTAMP - INTERVAL '4 hours', CURRENT_TIMESTAMP - INTERVAL '4 hours', 'REGISTERED'),
    ('REG_5099_04', '20235099', '173102', '20261_D1', CURRENT_TIMESTAMP - INTERVAL '3 hours', CURRENT_TIMESTAMP - INTERVAL '3 hours', 'REGISTERED'),
    ('REG_5099_05', '20235099', '172876', '20261_D1', CURRENT_TIMESTAMP - INTERVAL '3 hours', CURRENT_TIMESTAMP - INTERVAL '3 hours', 'REGISTERED'),
    ('REG_5099_06', '20235099', '173103', '20261_D1', CURRENT_TIMESTAMP - INTERVAL '2 hours', CURRENT_TIMESTAMP - INTERVAL '2 hours', 'REGISTERED'),
    ('REG_5099_07', '20235099', '173104', '20261_D1', CURRENT_TIMESTAMP - INTERVAL '2 hours', CURRENT_TIMESTAMP - INTERVAL '2 hours', 'REGISTERED'),
    ('REG_5099_08', '20235099', '173107', '20261_D1', CURRENT_TIMESTAMP - INTERVAL '1 hour', CURRENT_TIMESTAMP - INTERVAL '1 hour', 'REGISTERED');

UPDATE class_sections
SET enrolled_count = enrolled_count + 1
WHERE section_id IN ('171206', '172866', '172876');

-- 4. Real Student Registrations for Under-Enrolled Sections in 20261_D1 (172884: 8 SV, 172877: 6 SV)
INSERT INTO registrations (registration_id, student_id, section_id, period_id, registered_at, updated_at, status)
SELECT
    'REG_LOW_172884_' || LPAD(gs::TEXT, 2, '0'),
    '20235' || LPAD(gs::TEXT, 3, '0'),
    '172884',
    '20261_D1',
    CURRENT_TIMESTAMP - INTERVAL '6 hours',
    CURRENT_TIMESTAMP - INTERVAL '6 hours',
    'REGISTERED'
FROM generate_series(11, 18) AS gs;

INSERT INTO registrations (registration_id, student_id, section_id, period_id, registered_at, updated_at, status)
SELECT
    'REG_LOW_172877_' || LPAD(gs::TEXT, 2, '0'),
    '20235' || LPAD(gs::TEXT, 3, '0'),
    '172877',
    '20261_D1',
    CURRENT_TIMESTAMP - INTERVAL '6 hours',
    CURRENT_TIMESTAMP - INTERVAL '6 hours',
    'REGISTERED'
FROM generate_series(19, 24) AS gs;

-- 5. CLOSED Period 20261_D2 for Admin Portal Demo (UC08-UC09: Review Under-Enrolled -> Finalize -> CSV Export)
INSERT INTO registration_periods (period_id, staff_id, semester_id, open_at, close_at, min_credits, max_credits, status) VALUES
    ('20261_D2', 'staff01', '20261', CURRENT_TIMESTAMP - INTERVAL '14 days', CURRENT_TIMESTAMP - INTERVAL '1 day', 12, 24, 'CLOSED');

INSERT INTO class_sections (section_id, period_id, course_id, approved_by, instructor_name, min_slots, max_slots, enrolled_count, status) VALUES
    ('179001', '20261_D2', 'IT3120', NULL, 'PGS. Trần Anh Tú', 15, 100, 35, 'OPEN'),
    ('179002', '20261_D2', 'IT4409', NULL, 'TS. Bùi Xuân Tùng', 15, 100, 42, 'OPEN'),
    ('179003', '20261_D2', 'IT4501', NULL, 'ThS. Trần Thu Hà', 15, 60, 7, 'OPEN'),
    ('179004', '20261_D2', 'IT4651', NULL, 'PGS. Lê Minh Quân', 15, 60, 5, 'OPEN');

INSERT INTO schedule_slots (section_id, day_of_week, start_period, end_period, week_pattern, room) VALUES
    ('179001', 2, 1, 3, '2-9,11-18', 'D9-301'),
    ('179002', 4, 4, 6, '2-9,11-18', 'TC-301'),
    ('179003', 6, 7, 9, '2-9,11-18', 'D5-202'),
    ('179004', 7, 4, 6, '2-9,11-18', 'B1-401');

INSERT INTO registrations (registration_id, student_id, section_id, period_id, registered_at, updated_at, status)
SELECT
    'REG_D2_01_' || LPAD(gs::TEXT, 2, '0'),
    '20235' || LPAD(gs::TEXT, 3, '0'),
    '179001',
    '20261_D2',
    CURRENT_TIMESTAMP - INTERVAL '5 days',
    CURRENT_TIMESTAMP - INTERVAL '5 days',
    'REGISTERED'
FROM generate_series(25, 29) AS gs;

INSERT INTO registrations (registration_id, student_id, section_id, period_id, registered_at, updated_at, status)
SELECT
    'REG_D2_02_' || LPAD(gs::TEXT, 2, '0'),
    '20235' || LPAD(gs::TEXT, 3, '0'),
    '179002',
    '20261_D2',
    CURRENT_TIMESTAMP - INTERVAL '5 days',
    CURRENT_TIMESTAMP - INTERVAL '5 days',
    'REGISTERED'
FROM generate_series(30, 33) AS gs;

INSERT INTO registrations (registration_id, student_id, section_id, period_id, registered_at, updated_at, status)
SELECT
    'REG_D2_03_' || LPAD(gs::TEXT, 2, '0'),
    '20235' || LPAD(gs::TEXT, 3, '0'),
    '179003',
    '20261_D2',
    CURRENT_TIMESTAMP - INTERVAL '4 days',
    CURRENT_TIMESTAMP - INTERVAL '4 days',
    'REGISTERED'
FROM generate_series(34, 40) AS gs;

INSERT INTO registrations (registration_id, student_id, section_id, period_id, registered_at, updated_at, status)
SELECT
    'REG_D2_04_' || LPAD(gs::TEXT, 2, '0'),
    '20235' || LPAD(gs::TEXT, 3, '0'),
    '179004',
    '20261_D2',
    CURRENT_TIMESTAMP - INTERVAL '4 days',
    CURRENT_TIMESTAMP - INTERVAL '4 days',
    'REGISTERED'
FROM generate_series(41, 45) AS gs;

-- IT3120 Online Credit Registration System - Physical Schema (PostgreSQL 16, 3NF)
-- Aligned with Lab 03 (Domain Model), Lab 04 (State Machines & Atomic SQL), and Lab 05 (ADR-02)

CREATE TABLE users (
    user_id       VARCHAR(30) PRIMARY KEY,
    full_name     VARCHAR(120) NOT NULL,
    email         VARCHAR(150) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('STUDENT', 'ACADEMIC_STAFF'))
);

CREATE TABLE students (
    student_id VARCHAR(30) PRIMARY KEY,
    major      VARCHAR(120) NOT NULL,
    cohort     VARCHAR(30)  NOT NULL,
    CONSTRAINT fk_students_user FOREIGN KEY (student_id) REFERENCES users (user_id) ON DELETE CASCADE
);

CREATE TABLE academic_staff (
    staff_id   VARCHAR(30) PRIMARY KEY,
    department VARCHAR(120) NOT NULL,
    CONSTRAINT fk_academic_staff_user FOREIGN KEY (staff_id) REFERENCES users (user_id) ON DELETE CASCADE
);

CREATE TABLE courses (
    course_id   VARCHAR(20) PRIMARY KEY,
    course_name VARCHAR(150) NOT NULL,
    credits     SMALLINT     NOT NULL,
    CONSTRAINT chk_courses_credits CHECK (credits > 0)
);

CREATE TABLE course_prerequisites (
    course_id              VARCHAR(20) NOT NULL,
    prerequisite_course_id VARCHAR(20) NOT NULL,
    PRIMARY KEY (course_id, prerequisite_course_id),
    CONSTRAINT fk_prereq_course FOREIGN KEY (course_id) REFERENCES courses (course_id) ON DELETE CASCADE,
    CONSTRAINT fk_prereq_required FOREIGN KEY (prerequisite_course_id) REFERENCES courses (course_id) ON DELETE CASCADE,
    CONSTRAINT chk_prereq_not_self CHECK (course_id <> prerequisite_course_id)
);

CREATE TABLE academic_records (
    record_id   VARCHAR(40) PRIMARY KEY,
    student_id  VARCHAR(30) NOT NULL,
    course_id   VARCHAR(20) NOT NULL,
    semester_id VARCHAR(20) NOT NULL,
    grade       NUMERIC(4,2) NOT NULL,
    passed      BOOLEAN     NOT NULL,
    CONSTRAINT fk_records_student FOREIGN KEY (student_id) REFERENCES students (student_id) ON DELETE CASCADE,
    CONSTRAINT fk_records_course FOREIGN KEY (course_id) REFERENCES courses (course_id) ON DELETE CASCADE
);

CREATE INDEX idx_academic_records_student_passed
    ON academic_records (student_id, passed);

CREATE TABLE registration_periods (
    period_id   VARCHAR(30) PRIMARY KEY,
    staff_id    VARCHAR(30) NOT NULL,
    semester_id VARCHAR(20) NOT NULL,
    open_at     TIMESTAMP   NOT NULL,
    close_at    TIMESTAMP   NOT NULL,
    min_credits SMALLINT    NOT NULL,
    max_credits SMALLINT    NOT NULL,
    status      VARCHAR(20) NOT NULL,
    CONSTRAINT fk_periods_staff FOREIGN KEY (staff_id) REFERENCES academic_staff (staff_id),
    CONSTRAINT chk_periods_dates CHECK (open_at < close_at),
    CONSTRAINT chk_periods_credits CHECK (min_credits >= 0 AND max_credits >= min_credits),
    CONSTRAINT chk_periods_status CHECK (status IN ('DRAFT', 'OPEN', 'CLOSED', 'FINALIZED'))
);

CREATE TABLE class_sections (
    section_id      VARCHAR(30) PRIMARY KEY,
    period_id       VARCHAR(30)  NOT NULL,
    course_id       VARCHAR(20)  NOT NULL,
    approved_by     VARCHAR(30)  NULL,
    instructor_name VARCHAR(120) NOT NULL,
    min_slots       SMALLINT     NOT NULL,
    max_slots       SMALLINT     NOT NULL,
    enrolled_count  SMALLINT     NOT NULL DEFAULT 0,
    status          VARCHAR(20)  NOT NULL,
    CONSTRAINT fk_sections_period FOREIGN KEY (period_id) REFERENCES registration_periods (period_id),
    CONSTRAINT fk_sections_course FOREIGN KEY (course_id) REFERENCES courses (course_id),
    CONSTRAINT fk_sections_approver FOREIGN KEY (approved_by) REFERENCES academic_staff (staff_id),
    CONSTRAINT chk_sections_slots CHECK (
        min_slots >= 0
        AND max_slots > 0
        AND enrolled_count >= 0
        AND enrolled_count <= max_slots
    ),
    CONSTRAINT chk_sections_status CHECK (status IN ('OPEN', 'CONFIRMED', 'CANCELLED'))
);

CREATE INDEX idx_class_sections_period_course_status
    ON class_sections (period_id, course_id, status);

CREATE TABLE schedule_slots (
    slot_id      BIGSERIAL PRIMARY KEY,
    section_id   VARCHAR(30) NOT NULL,
    day_of_week  SMALLINT    NOT NULL,
    start_period SMALLINT    NOT NULL,
    end_period   SMALLINT    NOT NULL,
    week_pattern VARCHAR(60) NOT NULL,
    room         VARCHAR(40) NOT NULL,
    CONSTRAINT fk_slots_section FOREIGN KEY (section_id) REFERENCES class_sections (section_id) ON DELETE CASCADE,
    CONSTRAINT chk_slots_day CHECK (day_of_week BETWEEN 2 AND 8),
    CONSTRAINT chk_slots_periods CHECK (start_period >= 1 AND end_period >= start_period AND end_period <= 12)
);

CREATE INDEX idx_schedule_slots_section
    ON schedule_slots (section_id);

CREATE TABLE registrations (
    registration_id VARCHAR(50) PRIMARY KEY,
    student_id      VARCHAR(30) NOT NULL,
    section_id      VARCHAR(30) NOT NULL,
    period_id       VARCHAR(30) NOT NULL,
    registered_at   TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status          VARCHAR(20) NOT NULL,
    CONSTRAINT fk_registrations_student FOREIGN KEY (student_id) REFERENCES students (student_id),
    CONSTRAINT fk_registrations_section FOREIGN KEY (section_id) REFERENCES class_sections (section_id),
    CONSTRAINT fk_registrations_period FOREIGN KEY (period_id) REFERENCES registration_periods (period_id),
    CONSTRAINT chk_registrations_status CHECK (status IN ('REGISTERED', 'DROPPED', 'CANCELLED'))
);

-- QT06: Prevent duplicate active registrations for the same student and section (double-submit protection)
CREATE UNIQUE INDEX uq_registrations_active_student_section
    ON registrations (student_id, section_id)
    WHERE status = 'REGISTERED';

CREATE INDEX idx_registrations_student_period_status
    ON registrations (student_id, period_id, status);

CREATE INDEX idx_registrations_section_status
    ON registrations (section_id, status);

CREATE TABLE audit_logs (
    log_id      BIGSERIAL PRIMARY KEY,
    actor_id    VARCHAR(30) NOT NULL,
    actor_role  VARCHAR(20) NOT NULL,
    action      VARCHAR(50) NOT NULL,
    target_id   VARCHAR(64) NOT NULL,
    result_code VARCHAR(30) NOT NULL,
    detail      TEXT        NULL,
    created_at  TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_logs_actor_created
    ON audit_logs (actor_id, created_at DESC);

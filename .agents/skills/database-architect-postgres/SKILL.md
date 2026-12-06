---
name: database-architect-postgres
description: >-
  Best practices, schema templates, 3NF database design guidelines (for Chapter 3 ERD / MVP schema),
  and concurrency locking patterns (QT05, QT06, QT07) for IT3120 Online Credit Registration System.
---

# Database Architect PostgreSQL Skill for IT3120

Skill này cung cấp các nguyên tắc chuẩn hóa dữ liệu, quy tắc ánh xạ mô hình thực thể miền ở Lab 03 sang cơ sở dữ liệu quan hệ (PostgreSQL 14+) phục vụ **MVP / Chương 3–5**, và mẫu **xử lý tranh chấp đăng ký đồng thời (`QT05`–`QT07`)** đã chốt ở **Lab 04 & Lab 05** của đồ án **Hệ thống Đăng ký Tín chỉ Trực tuyến**.

---

## 1. Quy trình Thiết kế CSDL 3 Mức theo Chuẩn SOICT

```text
Mức 1: Conceptual (Khái niệm — Lab 03 Phần A & B)
   1 abstract + 8 Domain Entities & Value Object: User, Student, AcademicStaff,
   RegistrationPeriod, Course, AcademicRecord, ClassSection, ScheduleSlot, Registration
           │
           ▼
Mức 2: Logical (Logic — Chuẩn hóa 3NF)
   Ánh xạ Kế thừa, Bảng liên kết N-N, Ràng buộc Khóa ngoại & ENUM
           │
           ▼
Mức 3: Physical (Vật lý — PostgreSQL 14+)
   DDL + Ràng buộc toàn vẹn CHECK + B-Tree Index + Partial Unique Index
```

---

## 2. Quy tắc Ánh xạ Kế thừa & Quan hệ (Inheritance & Associations)

### 2.1. Ánh xạ Kế thừa: Lựa chọn Mô hình Class Table (Table-per-Type)
* **Thực thể cha:** `User` $\to$ bảng `users` (lưu trữ `user_id`, `full_name`, `email`, `password_hash`, `role`, `created_at`).
* **Thực thể con (khớp phạm vi 2 Primary Actors chuẩn):**
  * `Student` (`STUDENT`) $\to$ bảng `students` (`student_id` vừa là PK vừa là FK tham chiếu đến `users(user_id)`, lưu thêm `major`, `cohort`).
  * `AcademicStaff` (`ACADEMIC_STAFF`) $\to$ bảng `academic_staff` (`staff_id` vừa là PK vừa là FK tham chiếu đến `users(user_id)`, lưu thêm `department`).
* **Lưu ý phạm vi:** Không tạo bảng riêng cho giảng viên; tên giảng viên phụ trách được lưu ở dạng cột mô tả `instructor_name` trên bảng `class_sections`.
* **Lý do chọn:** Đạt chuẩn 3NF, không lãng phí cột NULL (khác với Single-Table), tách biệt rành mạch thông tin chuyên biệt và phân quyền theo **2 tác nhân chuẩn (`Sinh viên`, `Cán bộ Phòng Đào tạo`)**.

### 2.2. Ánh xạ các Quan hệ Trọng tâm (`Lab 03`) & Cột Vận hành MVP
* **`Course` $\leftrightarrow$ `Course` (Tiên quyết — `QT02`):** Bảng liên kết `course_prerequisites` (`course_id`, `prerequisite_course_id`) *(tương đương `prereq_course_id` trên sơ đồ `erd.puml`)*.
* **`Student` $\leftrightarrow$ `Course` (Kết quả học tập — `QT02`):** Bảng `academic_records` (`record_id`, `student_id`, `course_id`, `semester_id`, `grade`, `passed`).
* **`ClassSection` $\to$ `ScheduleSlot` (`Value Object`, Composition — `QT04`):** Bảng `schedule_slots` (`slot_id`, `section_id`, `day_of_week`, `start_period`, `end_period`, `week_pattern`, `room`).
* **`Student` $\leftrightarrow$ `ClassSection` (Đăng ký — `QT05`, `QT06`, `QT07`):** Bảng `registrations` (`registration_id`, `student_id`, `section_id`, `period_id`, `registered_at`, `updated_at`, `status`).
* **Cột & Bảng vận hành MVP (`UC06`–`UC09`, `NFR05`, `NFR07`):** `users.password_hash` (xác thực BCrypt/JWT), `registration_periods.staff_id` (người cấu hình đợt), `class_sections.approved_by` (cán bộ phê duyệt lớp cuối đợt), và bảng `audit_logs` (`log_id`, `actor_id`, `actor_role`, `action`, `target_id`, `result_code`, `detail`, `created_at`).

---

## 3. Tiêu chuẩn PostgreSQL 14+ DDL (Khớp 100% Lab 03–05)

1. **Khóa chính & Khóa ngoại:**
   * Sử dụng `VARCHAR(64)` (khớp mã chuỗi `userId`, `periodId`, `courseId`, `sectionId`, `registrationId` trong Lab 03–05) hoặc `UUID`.
   * Đặt tên Constraint rõ ràng: `fk_<table_name>_<ref_table>`, `chk_<table_name>_<rule>`, `uq_<table_name>_<cols>`.
   * Ánh xạ khóa ngoại `period_id`, `course_id`, `student_id`, `section_id` thực hiện tại tầng `Sql*Repository` (Entity miền chỉ giữ tham chiếu đối tượng).
2. **Kiểu dữ liệu Liệt kê (`ENUM` — Đủ 3 Enum đã chốt ở Lab 03–04):**
   * `period_status_enum`: `DRAFT`, `OPEN`, `CLOSED`, `FINALIZED` (`PeriodStatus`).
   * `section_status_enum`: `OPEN`, `CONFIRMED`, `CANCELLED` (`SectionStatus`).
   * `registration_status_enum`: `REGISTERED`, `DROPPED`, `CANCELLED` (`RegistrationStatus`).
3. **Ràng buộc Toàn vẹn & Chỉ mục (`Integrity Constraints & Indexes`):**
   * Tín chỉ & hạn mức đợt (`QT03`): `CHECK (credits > 0)` trên `courses`; `CHECK (min_credits >= 0 AND max_credits >= min_credits)` trên `registration_periods`.
   * Sĩ số lớp (`QT05`): `CHECK (min_slots >= 0 AND max_slots > 0 AND enrolled_count >= 0 AND enrolled_count <= max_slots)` trên `class_sections`.
   * Chống gửi đúp / trùng đăng ký (`QT06`): Partial Unique Index cho bản ghi đang hiệu lực:
     ```sql
     CREATE UNIQUE INDEX uq_registrations_active_student_section
     ON registrations (student_id, section_id)
     WHERE status = 'REGISTERED';
     ```
   * Chỉ mục B-Tree tối ưu hiệu năng tra cứu & kiểm tra quy chế (`NFR01` $\le 2\text{s}$ / $\le 3\text{s}$): đánh index trên `period_id`, `course_id`, `student_id`, `section_id`, `status`.

---

## 4. Thiết kế Xử lý Tranh chấp Đăng ký (`QT05` & `QT07` — Lab 04 / Lab 05)

Khi có 1.500–2.000 sinh viên truy cập đồng thời vào một lớp sắp đầy sĩ số (`enrolled_count` cận `max_slots`), hệ thống áp dụng mẫu **Cập nhật nguyên tử mức dòng có điều kiện (*Conditional Atomic Update*)** kết hợp `ACID Transaction` (`SqlSectionRepository.atomicIncrementEnrollment()`):

### Mẫu chuẩn Đã chốt: Atomic Update mức dòng + ACID Transaction (`QT05`, `QT06`, `QT07`)

```sql
BEGIN;

-- Bước 1: Tăng sĩ số nguyên tử có điều kiện ngay trên bản ghi lớp học phần (QT05)
-- PostgreSQL tự động khóa mức dòng (Row-Level Exclusive Lock) chỉ trên section_id này
UPDATE class_sections
SET    enrolled_count = enrolled_count + 1
WHERE  section_id = :sectionId
  AND  status = 'OPEN'
  AND  enrolled_count < max_slots;
-- Kiểm tra affectedRows == 1; nếu == 0 -> ROLLBACK và trả mã lỗi "QT05"

-- Bước 2: Chèn bản ghi đăng ký mới (Partial Unique Index chặn gửi đúp QT06)
INSERT INTO registrations (registration_id, student_id, section_id, period_id, registered_at, status)
VALUES (:registrationId, :studentId, :sectionId, :periodId, CURRENT_TIMESTAMP, 'REGISTERED');

-- Bước 3: Ghi Audit Log (NFR07) và xác nhận giao dịch
COMMIT;
```

* **Với thao tác Hủy / Đổi lớp (`UC04` — `QT07`):**
  * **Hủy lớp:** Thực thi trong `ACID Transaction` cập nhật phiếu cũ sang `'DROPPED'` (`markAsDropped()`) và gọi `atomicDecrementEnrollment()` (`SET enrolled_count = enrolled_count - 1 WHERE section_id = :sectionId AND enrolled_count > 0`).
  * **Đổi lớp A $\to$ B:** Thực thi tăng chỗ lớp B (`atomicIncrementEnrollment`), đánh dấu `'DROPPED'` phiếu lớp A, giảm chỗ lớp A và lưu phiếu mới lớp B trong **cùng một `ACID Transaction`**; nếu bất kỳ bước nào của lớp B thất bại thì `ROLLBACK` toàn bộ để bảo toàn lớp A.

---

## 5. Kiểm soát Tính Đồng bộ

Khi tạo DDL PostgreSQL, script `schema.sql` / `seed.sql` hoặc cập nhật thiết kế, kiểm tra đồng bộ tại 5 điểm:
1. Nguồn chuẩn & quy tắc nghiệp vụ: `docs/boi-canh-va-pham-vi.md` (`QT01`–`QT08`).
2. Đặc tả lớp thiết kế & thuộc tính: `labs/lab-03/02-ThietKeLop-va-CongTac.md`.
3. Vòng đời Enum & thuật toán SQL lõi: `labs/lab-04/02-Activity-State-MethodDesign.md`.
4. Kiến trúc, ADR & REST API: `labs/lab-05/01-ThietKeKienTruc.md`, `labs/lab-05/02-TrienKhai-API-va-UI.md`.
5. Sơ đồ lớp & triển khai: `diagrams/lab-03/`, `diagrams/lab-05/deployment-diagram.puml`.

---
name: database-architect-postgres
description: >-
  Best practices, schema templates, 3NF database design guidelines (for Chapter 3 ERD extension),
  and concurrency locking patterns (QT05) for IT3120 Online Credit Registration System.
---

# Database Architect PostgreSQL Skill for IT3120

Skill này cung cấp các nguyên tắc chuẩn hóa dữ liệu, quy tắc ánh xạ mô hình thực thể sang cơ sở dữ liệu quan hệ (PostgreSQL 14+) để mở rộng **ERD ở Chương 3 Báo cáo**, và các mẫu **xử lý tranh chấp đăng ký đồng thời (`QT05`)** cho **Lab 05 / Chương 5** của đồ án **Hệ thống Đăng ký Tín chỉ Trực tuyến**.

---

## 1. Quy trình Thiết kế CSDL 3 Mức theo Chuẩn SOICT

```text
Mức 1: Conceptual (Khái niệm)
   Domain Model (~6–9 thực thể cốt lõi: Student, AcademicStaff, Instructor,
   Course, Prerequisite, RegistrationPeriod, ClassSection, ClassSchedule, Registration)
           │
           ▼
Mức 2: Logical (Logic)
   Chuẩn hóa 3NF + Ánh xạ Quan hệ & Kế thừa
           │
           ▼
Mức 3: Physical (Vật lý)
   PostgreSQL 14+ DDL + Ràng buộc toàn vẹn & Chỉ mục (Index)
```

---

## 2. Quy tắc Ánh xạ Kế thừa & Quan hệ (Inheritance & Associations)

### 2.1. Ánh xạ Kế thừa: Lựa chọn Mô hình Class Table (Table-per-Type)
* **Thực thể cha:** `User` $\to$ bảng `users` (lưu trữ `id`, `email`, `password_hash`, `full_name`, `role`, `status`, `created_at`).
* **Thực thể con:**
  * `Student` $\to$ bảng `students` (`id` vừa là PK vừa là FK tham chiếu đến `users(id)`, lưu thêm `student_code`, `cohort`, `max_credits_limit`).
  * `Instructor` $\to$ bảng `instructors` (`id` vừa là PK vừa là FK tham chiếu đến `users(id)`, lưu thêm `staff_code`, `department`).
  * `AcademicStaff` $\to$ bảng `academic_staff` (`id` vừa là PK vừa là FK tham chiếu đến `users(id)`, lưu thêm `staff_code`, `office_unit`).
* **Lý do chọn cho Báo cáo:** Đạt chuẩn 3NF, không lãng phí cột NULL (khác với Single-Table), dễ bảo trì và phân quyền theo 3 tác nhân chuẩn (`Sinh viên`, `Cán bộ Phòng Đào tạo`, `Giảng viên`).

### 2.2. Ánh xạ Quan hệ Nhiều - Nhiều ($N - N$)
* Luôn tạo bảng trung gian (Join Table) có khóa chính phức hợp hoặc khóa thay thế (surrogate key):
  * Giữa `Course` và `Course` (Tiên quyết — `QT02`): Bảng `prerequisites` (`course_id`, `prerequisite_course_id`).
  * Giữa `Student` và `ClassSection` (Đăng ký — `QT05`, `QT06`): Bảng `registrations` (`id`, `student_id`, `section_id`, `period_id`, `status`, `created_at`, `updated_at`).

---

## 3. Tiêu chuẩn PostgreSQL 14+ DDL

1. **Khóa chính & Khóa ngoại:**
   * Sử dụng `VARCHAR(64)` hoặc `UUID` với extension `"uuid-ossp"`.
   * Luôn đặt tên Constraint rõ ràng: `fk_<table_name>_<ref_table>`, `chk_<table_name>_<rule>`, `uq_<table_name>_<cols>`.
2. **Kiểu dữ liệu Liệt kê (ENUM):**
   * Chỉ định nghĩa các ENUM trong phạm vi Đăng ký Tín chỉ:
     * `section_status_enum`: `DRAFT`, `OPEN`, `FULL`, `CLOSED`, `CANCELLED`.
     * `registration_status_enum`: `REGISTERED`, `CANCELLED`.
3. **Ràng buộc Toàn vẹn (Integrity Constraints):**
   * Tín chỉ học phần (`QT03`): `CHECK (credits > 0)`.
   * Sĩ số lớp (`QT05`): `CHECK (max_slots > 0 AND current_slots >= 0 AND current_slots <= max_slots)`.
   * Chống trùng lớp cùng học phần trong kỳ (`QT06`): Ràng buộc duy nhất hoặc kiểm tra nghiệp vụ ở tầng Service trước khi ghi.

---

## 4. Thiết kế Xử lý Tranh chấp Đăng ký (`QT05` — Lab 05 / Chương 5)

Khi có 1.500–2.000 sinh viên truy cập đồng thời vào một lớp sắp đầy sĩ số (`current_slots` cận `max_slots`), hệ thống cần áp dụng giao dịch nguyên tử (atomic) bằng một trong hai cơ chế:

### Lựa chọn 1: Khóa bi quan (Pessimistic Locking)
Khóa dòng `class_sections` ngay khi đọc để chặn race condition:
```sql
BEGIN;

SELECT current_slots, max_slots, status
FROM class_sections
WHERE id = 'SEC_12345'
FOR UPDATE;

-- Kiểm tra lớp đang OPEN và current_slots < max_slots (QT05)
-- Nếu còn chỗ:
INSERT INTO registrations (id, student_id, section_id, status)
VALUES ('REG_999', 'SV_20240001', 'SEC_12345', 'REGISTERED');

UPDATE class_sections
SET current_slots = current_slots + 1,
    status = CASE WHEN current_slots + 1 >= max_slots THEN 'FULL'::section_status_enum ELSE status END
WHERE id = 'SEC_12345';

COMMIT;
```

### Lựa chọn 2: Cập nhật có điều kiện / Khóa lạc quan (Conditional Update / Optimistic Locking)
Cập nhật nguyên tử kèm điều kiện sĩ số và `version`:
```sql
UPDATE class_sections
SET current_slots = current_slots + 1,
    version = version + 1,
    status = CASE WHEN current_slots + 1 >= max_slots THEN 'FULL'::section_status_enum ELSE status END
WHERE id = 'SEC_12345'
  AND status = 'OPEN'
  AND version = :old_version
  AND current_slots < max_slots;
```
*(Nếu số dòng bị ảnh hưởng bằng `0`, giao dịch rollback và báo hết chỗ / yêu cầu chọn lớp khác).*

---

## 5. Kiểm soát Tính Đồng bộ

Khi cập nhật thực thể hoặc ràng buộc dữ liệu, Agent kiểm tra và đồng bộ tại 4 điểm:
1. Quy ước chuẩn: `docs/boi-canh-va-pham-vi.md` (`QT01`–`QT08`).
2. Sơ đồ lớp & miền: `diagrams/lab-03/`.
3. Đặc tả cấu trúc & thiết kế lớp: `labs/lab-03/`.
4. Quyết định kiến trúc giao dịch đồng thời: `labs/lab-05/`.

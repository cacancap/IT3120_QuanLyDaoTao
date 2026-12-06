# IT3120 — MVP Hệ thống Đăng ký Tín chỉ Trực tuyến

Mã nguồn MVP được xây dựng bám sát thiết kế hướng đối tượng (Lab 01–05) và cơ sở dữ liệu 3NF (`diagrams/lab-03/erd.puml`) cho đề tài **Hệ thống Đăng ký Tín chỉ Trực tuyến**.

## 1. Phạm vi Milestone 1 (Đã hoàn thiện)

- **Kiến trúc Backend 4 tầng (DIP + Strategy OCP):**
  - `api`: Controllers (`AuthController`, `PeriodQueryController`, `RegistrationController`, `AdminPlaceholderController`), `GlobalExceptionHandler` chuẩn hóa `ActionResult<T>` (`{ success, code, message, data }`) và bộ mã lỗi `QT01`–`QT08`.
  - `application`: `RuleValidationService` + 6 Strategy Rules (`IRegistrationRule` cho `QT01`–`QT06`, `QT08`), `RegistrationService` (`TransactionTemplate` + khóa nguyên tử `QT05` và đổi lớp nguyên tử `QT07`), `AuthService`, `AuditLogService`.
  - `domain`: Entities (`User`, `Student`, `AcademicStaff`, `RegistrationPeriod`, `Course`, `AcademicRecord`, `ScheduleSlot`, `ClassSection`, `Registration`) và 6 giao diện repository (`I*Repository`).
  - `infrastructure`: `Sql*Repository` dùng `NamedParameterJdbcTemplate` (PostgreSQL 16 + Flyway `V1`–`V2`), `JwtTokenProvider`, `JwtAuthenticationFilter`, `SecurityConfig`.
- **Frontend Student Portal (`SCR00`–`SCR03`):**
  - `SCR00` (`/login`): Đăng nhập JWT + điền nhanh tài khoản demo.
  - `SCR01` (`/student/search`): Tra cứu lớp học phần mở (`UC01`), hiển thị môn tiên quyết (`QT02`), sĩ số thực tế (`QT05`), đăng ký (`UC02`), đổi lớp nhanh (`UC04`).
  - `SCR02` (Modal): Đổi lớp nguyên tử (`QT07`) và hủy lớp phương án (b) kèm cảnh báo mềm `QT03`.
  - `SCR03` (`/student/timetable`): Thời khóa biểu theo tuần (`Thứ 2`–`Chủ nhật`, `Tiết 1`–`12`), thanh tiến độ tín chỉ `[12–24 TC]` và chế độ chỉ đọc khi đợt `FINALIZED` (`QT08`).
- **Milestone 2 (Kế hoạch tiếp theo):** Admin Portal (`SCR04`–`SCR05`: `UC06`–`UC09`, chốt đợt `FINALIZED`, xuất CSV) và Nginx Reverse Proxy.

## 2. Yêu cầu môi trường & Cấu hình CSDL

- **Docker Desktop** (PostgreSQL 16)
- **JDK 21+** (đã xác thực trên OpenJDK 25 với `--release 21`) + Maven Wrapper (`.\mvnw.cmd`)
- **Node.js 20+** & `npm`

> **Lưu ý cổng PostgreSQL:** `mvp/docker-compose.yml` ánh xạ container `it3120-postgres` ra cổng host **`5433`** (`5433:5432`) nhằm tránh xung đột với các service PostgreSQL cục bộ khác trên cổng `5432`. `application.yml` mặc định kết nối `localhost:5433/it3120_registration`.

## 3. Hướng dẫn chạy & kiểm thử (Windows PowerShell)

### Bước 1: Khởi động PostgreSQL 16
```powershell
Set-Location d:\SourceCodes\Java_SourceCodes\IT3120_QuanLyDaoTao\mvp
docker compose up -d
```

### Bước 2: Chạy bộ kiểm thử Backend (Unit + Integration + Tranh chấp 50 luồng QT05)
```powershell
Set-Location d:\SourceCodes\Java_SourceCodes\IT3120_QuanLyDaoTao\mvp\backend
.\mvnw.cmd test
```

### Bước 3: Khởi động Backend API (`http://localhost:8080`)
```powershell
Set-Location d:\SourceCodes\Java_SourceCodes\IT3120_QuanLyDaoTao\mvp\backend
.\mvnw.cmd spring-boot:run
```

### Bước 4: Cài đặt & chạy Frontend (`http://localhost:5173`)
```powershell
Set-Location d:\SourceCodes\Java_SourceCodes\IT3120_QuanLyDaoTao\mvp\frontend
npm install
npm run dev
```
Để build bản production:
```powershell
npm run build
```

## 4. Tài khoản Demo & Kịch bản kiểm chứng

Mật khẩu chung cho tất cả tài khoản demo: **`123456`**

| Tài khoản | Vai trò | Mục đích kiểm chứng |
| :--- | :--- | :--- |
| `20235001` | Sinh viên (Nguyễn Văn An) | Chưa qua `IT3100` và chưa học `IT3160` $\rightarrow$ thử đăng ký `172920` (`IT4409`), `172889` (`IT3120`), hoặc `172876` (`IT3190`) để xem chặn tiên quyết **`QT02`**; chọn đợt `20252_D1` để xem thời khóa biểu chỉ đọc **`QT08`**. |
| `20235002` | Sinh viên (Trần Thị Bình) | Đủ tiên quyết mọi môn $\rightarrow$ thử đăng ký `172889` (`99/100` còn 1 chỗ **`QT05`**), đăng ký `172864` (`IT3100`) rồi `172874` (`IT3080`) để xem trùng lịch **`QT04`** (Thứ 4 T10–12), đổi lớp sang `172888` (`100/100` đầy $\rightarrow$ giữ nguyên lớp cũ **`QT07`**), xem lớp 2 buổi/tuần `172921` (`IT4409`), và hủy lớp `< 12 TC` (phương án **b** cảnh báo mềm **`QT03`**). |
| `staff01` | Cán bộ Phòng Đào tạo | Kiểm chứng RBAC (`ACADEMIC_STAFF`) và `/api/v1/admin/ping` (Milestone 2 placeholder). |

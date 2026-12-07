# IT3120 — MVP Hệ thống Đăng ký Tín chỉ Trực tuyến

Mã nguồn MVP được xây dựng bám sát thiết kế hướng đối tượng (Lab 01–05) và cơ sở dữ liệu 3NF (`diagrams/lab-03/erd.puml`) cho đề tài **Hệ thống Đăng ký Tín chỉ Trực tuyến** (Milestone 1 + Milestone 2 đã hoàn thiện).

## 1. Kiến trúc & Phạm vi đã triển khai

- **Kiến trúc Backend 4 tầng (DIP + Strategy OCP):**
  - `api`: Controllers (`AuthController`, `PeriodQueryController`, `RegistrationController`, `TrainingAdminController`), `GlobalExceptionHandler` chuẩn hóa `ActionResult<T>` (`{ success, code, message, data }`) và bộ mã lỗi `QT01`–`QT08`.
  - `application`: `RuleValidationService` + 6 Strategy Rules (`IRegistrationRule` cho `QT01`–`QT06`, `QT08`), `RegistrationService` (`UC01`–`UC05`, khóa nguyên tử `QT05` và đổi lớp nguyên tử `QT07`), `AdminRegistrationService` (`UC06`–`UC09`, xuất CSV UTF-8 BOM), `AuthService`, `AuditLogService`.
  - `domain`: Entities (`User`, `Student`, `AcademicStaff`, `RegistrationPeriod`, `Course`, `AcademicRecord`, `ScheduleSlot`, `ClassSection`, `Registration`) và 7 giao diện repository (`I*Repository`).
  - `infrastructure`: `Sql*Repository` dùng `NamedParameterJdbcTemplate` (PostgreSQL 16 + Flyway `V1`–`V3`), `JwtTokenProvider`, `JwtAuthenticationFilter`, `SecurityConfig`.
- **Frontend Student Portal (`SCR00`–`SCR03`):**
  - `SCR00` (`/login`): Đăng nhập JWT + điền nhanh tài khoản demo.
  - `SCR01` (`/student/search`): Tra cứu lớp học phần mở (`UC01`), hiển thị môn tiên quyết (`QT02`), sĩ số thực tế (`QT05`), đăng ký (`UC02`), đổi lớp nhanh (`UC04`).
  - `SCR02` (Modal): Đổi lớp nguyên tử (`QT07`) và hủy lớp phương án (b) kèm cảnh báo mềm `QT03`.
  - `SCR03` (`/student/timetable`): Thời khóa biểu theo tuần (`Thứ 2`–`Chủ nhật`, `Tiết 1`–`12`), thanh tiến độ tín chỉ `[12–24 TC]` và chế độ chỉ đọc khi đợt `FINALIZED` (`QT08`).
- **Frontend Admin Portal (`SCR04`–`SCR05`) & Hạ tầng 3 tầng (`Nginx`):**
  - `SCR04` (`/admin/periods`): Cấu hình đợt đăng ký & mở/đóng cổng (`UC06`), thêm/sửa lớp học phần và điều chỉnh sĩ số (`UC07`).
  - `SCR05` (`/admin/finalize`): Bảng KPI & thống kê tỷ lệ lấp đầy (`UC08`), xử lý lớp thiếu sĩ số (`CONFIRMED` / `CANCELLED` hàng loạt), chốt đợt `FINALIZED` (`QT08`) và tải danh sách lớp CSV chuẩn UTF-8 BOM (`UC09`).
  - `mvp/nginx/nginx.conf`: Reverse Proxy `Nginx` có Rate Limiting (`20 req/s`, burst `40`) cho `/api/v1/registrations`, bám sát Biểu đồ Triển khai 3 tầng Lab 05.

## 2. Yêu cầu môi trường & Cấu hình CSDL

- **Docker Desktop** (PostgreSQL 16; tùy chọn chạy cả stack 3 tầng với Nginx)
- **JDK 21+** (đã xác thực trên OpenJDK 25 với `--release 21`) + Maven Wrapper (`.\mvnw.cmd`)
- **Node.js 20+** & `npm`

> **Lưu ý cổng:**
> - `mvp/docker-compose.yml` ánh xạ PostgreSQL (`it3120-postgres`) ra cổng host **`5433`** (`5433:5432`) nhằm tránh xung đột với PostgreSQL cục bộ trên cổng `5432`.
> - Khi chạy full stack qua Nginx (`--profile full`), cổng web công khai mặc định là **`8088`** (`http://localhost:8088`).

## 3. Hướng dẫn chạy & kiểm thử (Windows PowerShell)

### Cách A: Chạy Dev (PostgreSQL Docker + Backend & Frontend chạy trực tiếp)

```powershell
# 1. Khởi động PostgreSQL 16 (cổng 5433)
Set-Location d:\SourceCodes\Java_SourceCodes\IT3120_QuanLyDaoTao\mvp
docker compose up -d

# 2. Chạy toàn bộ kiểm thử Backend (Unit + Concurrency QT05 50 luồng + Admin UC06-UC09)
Set-Location d:\SourceCodes\Java_SourceCodes\IT3120_QuanLyDaoTao\mvp\backend
.\mvnw.cmd test

# 3. Khởi động Backend API (http://localhost:8080)
.\mvnw.cmd spring-boot:run

# 4. Mở PowerShell thứ hai — chạy Frontend (http://localhost:5173)
Set-Location d:\SourceCodes\Java_SourceCodes\IT3120_QuanLyDaoTao\mvp\frontend
npm install
npm run dev
```

### Cách B: Chạy kiến trúc 3 tầng hoàn chỉnh qua Nginx (`--profile full`)
```powershell
Set-Location d:\SourceCodes\Java_SourceCodes\IT3120_QuanLyDaoTao\mvp
docker compose --profile full up -d --build
# Truy cập ứng dụng tại http://localhost:8088
```

## 4. Tài khoản Demo & Kịch bản kiểm chứng (`V1`–`V3`)

Mật khẩu chung cho tất cả tài khoản demo: **`123456`**

| Tài khoản | Vai trò | Mục đích kiểm chứng trọng tâm |
| :--- | :--- | :--- |
| `20235001` | Sinh viên (Nguyễn Văn An) | Thiếu tiên quyết `IT3100`, `IT3160` $\rightarrow$ thử đăng ký `IT3120`, `IT4409`, `IT3190`, `IT4785` để xem chặn **`QT02`**; chọn đợt `20252_D1` để xem thời khóa biểu chỉ đọc **`QT08`**. |
| `20235002` | Sinh viên (Trần Thị Bình) | Đủ tiên quyết mọi môn (18 học phần IT1/CS, trong đó chuỗi lớp `173101`–`173108` không trùng lịch đạt 30 TC) $\rightarrow$ test đăng ký lớp cuối `172889` (`99/100` **`QT05`**), trùng lịch **`QT04`**, đổi lớp **`QT07`**, hủy lớp `< 12 TC` cảnh báo mềm **`QT03`**. |
| `20235099` | Sinh viên (Lê Hoàng Cường) | Đã có sẵn **22/24 TC** trong đợt `20261_D1` $\rightarrow$ bấm đăng ký thêm lớp `173105` (`IT4785`, 3 TC) hoặc `173106` (`IT4043`, 3 TC) để thấy lỗi vượt `24 TC` (**`QT03`** — `422`) chỉ với 1 click. |
| `staff01` | Cán bộ Phòng Đào tạo | Vào `SCR04` mở/đóng đợt, thêm lớp & sửa `maxSlots`; vào `SCR05` chọn đợt **`20261_D2` (`CLOSED`)** để xử lý 2 lớp thiếu sĩ số (`179003`, `179004`), bấm **Chốt đợt (`FINALIZED`)** và tải file **CSV** mở trực tiếp trên Excel. |

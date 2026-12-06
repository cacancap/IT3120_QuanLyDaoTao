# IT3120 — MVP Hệ thống Đăng ký Tín chỉ Trực tuyến

Mã nguồn MVP được xây dựng bám sát thiết kế hướng đối tượng (Lab 01–05) và cơ sở dữ liệu 3NF (`diagrams/lab-03/erd.puml`) cho đề tài **Hệ thống Đăng ký Tín chỉ Trực tuyến**.

---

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

---

## 2. Bước 0 — Cài đặt môi trường từ đầu (cho thành viên mới)

Nếu máy bạn **chưa cài gì** (chưa có Docker, PostgreSQL, Java, Node.js), hãy cài theo danh sách dưới đây:

| Công cụ | Phiên bản tối thiểu | Tải trực tiếp | Lệnh cài nhanh trên Windows (`winget`) |
| :--- | :--- | :--- | :--- |
| **Git** | Mới nhất | [git-scm.com](https://git-scm.com/downloads) | `winget install Git.Git` |
| **JDK** | **21+** (khuyên dùng 21 LTS) | [adoptium.net](https://adoptium.net/) | `winget install EclipseAdoptium.Temurin.21.JDK` |
| **Node.js** | **20+ LTS** (kèm `npm`) | [nodejs.org](https://nodejs.org/) | `winget install OpenJS.NodeJS.LTS` |
| **CSDL (chọn 1 trong 2)** | **Docker Desktop** *(khuyên dùng)* **hoặc PostgreSQL 16** | [docker.com](https://www.docker.com/products/docker-desktop/) · [postgresql.org](https://www.postgresql.org/download/) | `winget install Docker.DockerDesktop` *(hoặc `PostgreSQL.PostgreSQL.16`)* |

> **Dành cho macOS (Homebrew):**
> `brew install git openjdk@21 node` và `brew install --cask docker` (hoặc `brew install postgresql@16`).

Sau khi cài xong, **mở một cửa sổ terminal mới** và kiểm tra các lệnh sau đều hiển thị đúng phiên bản:

```powershell
git --version
java -version    # Phải từ 21 trở lên
node -v          # Phải từ v20 trở lên
npm -v
docker --version # Nếu dùng Cách A (Docker)
```

---

## 3. Hướng dẫn chạy từ đầu tới cuối

> Các lệnh bên dưới giả định bạn đang đứng ở **thư mục gốc của repository** (`IT3120_QuanLyDaoTao/`).

### Bước 1: Chuẩn bị cơ sở dữ liệu PostgreSQL 16

Chọn **1 trong 2 cách** phù hợp với máy bạn:

#### Cách A (Khuyên dùng): Dùng Docker Desktop
1. Mở ứng dụng **Docker Desktop** và chờ đến khi trạng thái báo **Running**.
2. Chạy lệnh khởi động PostgreSQL 16:
   ```powershell
   cd mvp
   docker compose up -d --wait
   ```
> **Lưu ý cổng `5433`:** `mvp/docker-compose.yml` ánh xạ container `it3120-postgres` ra cổng host **`5433`** (`5433:5432`) để không đụng với PostgreSQL cục bộ (nếu có) ở cổng `5432`. `application.yml` đã cấu hình sẵn `localhost:5433/it3120_registration`.

#### Cách B (Không cần cài Docker): Dùng PostgreSQL 16 cài trực tiếp trên máy
1. Trong lúc cài PostgreSQL 16 (hoặc qua pgAdmin / `psql`), khởi động service PostgreSQL cục bộ (mặc định cổng **`5432`**).
2. Mở terminal và chạy đúng 2 lệnh SQL sau để tạo user & database khớp cấu hình Backend:
   ```powershell
   psql -U postgres -c "CREATE USER it3120 WITH PASSWORD 'it3120_dev_pass';"
   psql -U postgres -c "CREATE DATABASE it3120_registration OWNER it3120;"
   ```
3. Ở terminal sẽ chạy Backend (Bước 2 & Bước 4), trỏ cổng DB về `5432`:
   - **Windows PowerShell:** `$env:DB_PORT="5432"`
   - **macOS / Linux:** `export DB_PORT=5432`

---

### Bước 2: Khởi động Backend & Tự động nạp Schema + Seed Data (`http://localhost:8080`)

> **Không cần chạy file SQL thủ công!**
> Hệ thống sử dụng **Flyway** (`spring.flyway.enabled: true`). Ngay khi Backend khởi động lần đầu vào database trống, Flyway sẽ **tự động thực thi tuần tự**:
> 1. `V1__init_schema.sql`: Tạo toàn bộ 9 bảng 3NF, khóa ngoại, index và ràng buộc `CHECK`.
> 2. `V2__seed_demo_data.sql`: Nạp sẵn 61 tài khoản demo, **11 học phần HUST IT1**, **12 cạnh DAG tiên quyết**, **25 lớp học phần** và **27 khung lịch học thực tế kỳ `20261`**.

Mở terminal tại thư mục gốc repo và chạy:

- **Windows PowerShell:**
  ```powershell
  cd mvp/backend
  .\mvnw.cmd spring-boot:run
  ```
- **macOS / Linux:**
  ```bash
  cd mvp/backend
  ./mvnw spring-boot:run
  ```

Chờ đến khi log hiện `Started RegistrationApplication` là API đã sẵn sàng tại `http://localhost:8080`.

---

### Bước 3: Cài đặt & chạy Frontend (`http://localhost:5173`)

Mở **một cửa sổ terminal thứ hai** tại thư mục gốc repo:

```powershell
cd mvp/frontend
npm install
npm run dev
```

Mở trình duyệt vào **`http://localhost:5173`** để sử dụng hệ thống.

*(Tùy chọn)* Để kiểm tra build production của Frontend:
```powershell
npm run build
```

---

### Bước 4: Chạy bộ kiểm thử tự động Backend (Unit + Integration + Tranh chấp 50 luồng `QT05`)

Đảm bảo PostgreSQL (Bước 1) đang chạy, mở terminal tại `mvp/backend`:

- **Windows PowerShell:**
  ```powershell
  .\mvnw.cmd test
  ```
- **macOS / Linux:**
  ```bash
  ./mvnw test
  ```

Kết quả đạt chuẩn khi toàn bộ **13 tests** (`ScheduleSlotTest`, `RegistrationRulesUnitTest`, `RegistrationIntegrationAndConcurrencyTest`) báo **`Failures: 0, Errors: 0, Skipped: 0`**.

---

## 4. Reset dữ liệu demo về nguyên trạng (1 lệnh)

Khi bạn đã đăng ký/hủy thử nhiều lớp hoặc vừa `git pull` bản `V2__seed_demo_data.sql` mới, hãy dừng Backend (`Ctrl + C`) rồi chạy **1 lệnh** dưới đây để xóa sạch và nạp lại seed data:

- **Nếu dùng Cách A (Docker) — Windows PowerShell:**
  ```powershell
  powershell -ExecutionPolicy Bypass -File .\mvp\reset-db.ps1
  ```
- **Nếu dùng Cách A (Docker) — macOS / Linux:**
  ```bash
  docker compose -f mvp/docker-compose.yml down -v && docker compose -f mvp/docker-compose.yml up -d --wait postgres
  ```
- **Nếu dùng Cách B (PostgreSQL cục bộ):**
  ```powershell
  psql -U postgres -c "DROP DATABASE IF EXISTS it3120_registration; CREATE DATABASE it3120_registration OWNER it3120;"
  ```

Sau đó chạy lại Backend (`.\mvnw.cmd spring-boot:run` hoặc `.\mvnw.cmd test`), Flyway sẽ tự động tái tạo bảng và nạp mới toàn bộ dữ liệu demo.

---

## 5. Tài khoản Demo & Kịch bản kiểm chứng

Mật khẩu chung cho tất cả tài khoản demo: **`123456`**

| Tài khoản | Vai trò | Mục đích kiểm chứng |
| :--- | :--- | :--- |
| `20235001` | Sinh viên (Nguyễn Văn An) | Chưa qua `IT3100` và chưa học `IT3160` $\rightarrow$ thử đăng ký `172920` (`IT4409`), `172889` (`IT3120`), hoặc `172876` (`IT3190`) để xem chặn tiên quyết **`QT02`**; chọn đợt `20252_D1` để xem thời khóa biểu chỉ đọc **`QT08`**. |
| `20235002` | Sinh viên (Trần Thị Bình) | Đủ tiên quyết mọi môn $\rightarrow$ thử đăng ký `172889` (`99/100` còn 1 chỗ **`QT05`**), đăng ký `172864` (`IT3100`) rồi `172874` (`IT3080`) để xem trùng lịch **`QT04`** (Thứ 4 T10–12), đổi lớp sang `172888` (`100/100` đầy $\rightarrow$ giữ nguyên lớp cũ **`QT07`**), xem lớp 2 buổi/tuần `172921` (`IT4409`), và hủy lớp `< 12 TC` (phương án **b** cảnh báo mềm **`QT03`**). |
| `staff01` | Cán bộ Phòng Đào tạo | Kiểm chứng RBAC (`ACADEMIC_STAFF`) và `/api/v1/admin/ping` (Milestone 2 placeholder). |

---

## 6. Xử lý lỗi thường gặp (Troubleshooting)

1. **`failed to connect to the docker API ... dockerDesktopLinuxEngine`:**
   - **Nguyên nhân:** Docker Desktop chưa được mở hoặc đang khởi động dở.
   - **Cách sửa:** Mở Docker Desktop, chờ biểu tượng cá voi góc dưới hết xoay (trạng thái *Engine running*) rồi chạy lại `docker compose up -d --wait`.
2. **Lỗi Flyway `Validate failed: Migration checksum mismatch for migration version 2`:**
   - **Nguyên nhân:** File `V2__seed_demo_data.sql` vừa được cập nhật mới sau lần chạy trước của bạn.
   - **Cách sửa:** Chạy lệnh reset 1 dòng ở **Mục 4** (`.\mvp\reset-db.ps1`) rồi khởi động lại Backend.
3. **Lỗi Maven `release version 21 not supported` hoặc `JAVA_HOME is not defined`:**
   - **Nguyên nhân:** Máy chưa cài JDK 21+ hoặc `JAVA_HOME` đang trỏ vào JDK cũ (JDK 8/11/17).
   - **Cách sửa:** Cài JDK 21+ (Mục 2), trỏ biến môi trường `JAVA_HOME` tới thư mục JDK 21+, mở lại terminal mới và kiểm tra `java -version`.
4. **Xung đột cổng `5433`, `8080`, hoặc `5173`:**
   - **Cách sửa:** Đổi cổng DB qua `$env:POSTGRES_PORT="5434"; $env:DB_PORT="5434"`, hoặc đổi cổng Backend qua `$env:SERVER_PORT="8081"`.
5. **Windows PowerShell báo `running scripts is disabled on this system` khi chạy `reset-db.ps1`:**
   - **Cách sửa:** Chạy kèm cờ bypass đúng như hướng dẫn: `powershell -ExecutionPolicy Bypass -File .\mvp\reset-db.ps1`.

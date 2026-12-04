# Hợp đồng Thiết kế Chung & Quy trình Song song 4 Thành viên (Lab 04 – Lab 05 – Báo cáo Cuối kỳ)

* **Tài liệu nguồn chuẩn:** [Bối cảnh, Phạm vi & Quy ước Chuẩn](boi-canh-va-pham-vi.md) · [Lab 03 — Phần B (Design Contract)](../labs/lab-03/02-ThietKeLop-va-CongTac.md) · [Khung Báo cáo Cuối kỳ](../report/report-outline.md)
* **Mục đích:** Khóa cứng các quy ước giao diện chung (**Pha 0**) và chia quyền sở hữu file rời nhau hoàn toàn cho 4 thành viên để làm song song trên GitHub mà **không xảy ra Merge Conflict**.

---

## 1. Pha 0 — 4 Quy ước Giao diện Chung (Bắt buộc cho cả 4 thành viên)

### Quy ước 1 — Định danh Lớp, Thuộc tính, Phương thức & Enum (Giữ 100% từ Lab 03)

Mọi sơ đồ hành vi (Lab 04), sơ đồ kiến trúc và đặc tả JSON API (Lab 05) **bắt buộc dùng đúng nguyên văn** các định danh tiếng Anh `PascalCase`/`camelCase` đã chốt tại [Lab 03 — Phần B](../labs/lab-03/02-ThietKeLop-va-CongTac.md#3-đặc-tả-chi-tiết-thuộc-tính-phương-thức-enums--dto):

* **Tầng Thực thể miền (`Domain Layer`):**
  * `User` *(<<abstract>>)*: `userId`, `fullName`, `email`, `getRole()`
  * `Student` *(kế thừa `User`)*: `major`, `cohort`, `academicRecords`, `getPassedCourseIds()`, `hasPassedCourse(courseId)`
  * `AcademicStaff` *(kế thừa `User`)*: `department`, `getDepartment()`
  * `RegistrationPeriod`: `periodId`, `semesterId`, `openAt`, `closeAt`, `minCredits`, `maxCredits`, `status: PeriodStatus`, `isOpen(atTime)`, `isWithinMaxCredits(totalCredits)`, `isWithinMinCredits(totalCredits)`, `closePeriod()`, `finalizePeriod()`
  * `Course`: `courseId`, `courseName`, `credits`, `prerequisites`, `checkPrerequisites(passedCourseIds)`
  * `AcademicRecord`: `recordId`, `course`, `semesterId`, `grade`, `passed`, `isPassed()`, `getCourseId()`
  * `ClassSection`: `sectionId`, `period`, `course`, `instructorName`, `minSlots`, `maxSlots`, `enrolledCount`, `status: SectionStatus`, `scheduleSlots`, `hasAvailableSlot()`, `getRemainingSlots()`, `incrementEnrollment()`, `decrementEnrollment()`, `isUnderEnrolled()`, `updateMaxCapacity(newMax)`, `confirmOpen()`, `cancelSection()`, `hasScheduleConflict(other)`
  * `ScheduleSlot` *(<<Value Object>>)*: `dayOfWeek`, `startPeriod`, `endPeriod`, `weekPattern`, `room`, `conflictsWith(other)`, `toDisplayString()`
  * `Registration`: `registrationId`, `student`, `section`, `registeredAt`, `status: RegistrationStatus`, `isActive()`, `markAsDropped()`, `markAsCancelledByAdmin()`
* **Enums trạng thái:**
  * `PeriodStatus`: `DRAFT`, `OPEN`, `CLOSED`, `FINALIZED`
  * `SectionStatus`: `OPEN`, `CONFIRMED`, `CANCELLED`
  * `RegistrationStatus`: `REGISTERED`, `DROPPED`, `CANCELLED`
* **DTO / Context:** `ValidationContext`, `ValidationResult(valid, errorCode, message)`, `ActionResult(success, message, data)`, `PeriodConfigDTO`, `SectionStatDTO`, `ClassRosterDTO`, `TimetableView`.
* **Tầng Boundary – Controller – Service – Repository:**
  * Boundary & Controller: `RegistrationPage`, `RegistrationController`, `TrainingAdminController`
  * Service & Strategy Rules: `RuleValidationService`, `IRegistrationRule` (`PeriodOpenRule`, `DuplicateCourseRule`, `PrerequisiteRule`, `CreditLimitRule`, `ScheduleConflictRule`, `CapacityRule`), `RosterAndReportService`
  * Repository Interfaces & Implementations: `IStudentRepository`, `IPeriodRepository`, `ISectionRepository`, `IRegistrationRepository` và `SqlStudentRepository`, `SqlPeriodRepository`, `SqlSectionRepository`, `SqlRegistrationRepository`

> **Lưu ý thống nhất:** Không tự ý đổi sang tên tiếng Việt cho lớp thiết kế, không thêm vai trò nằm ngoài phạm vi 2 Primary Actors (`Sinh viên`, `Cán bộ Phòng Đào tạo`) và không tự thêm lớp trung gian rỗng trái với hợp đồng Lab 03.

---

### Quy ước 2 — Bảng Mã lỗi Nghiệp vụ Chuẩn (`errorCode` ↔ HTTP Status)

Dùng thống nhất cho `Use Case Scenario`, `Sequence Diagram`, `Method Design` (Lab 04) và `REST API Design` (Lab 05):

| Quy tắc / NFR | `errorCode` chuẩn | HTTP Status | Thông điệp mẫu hiển thị |
| :---: | :--- | :---: | :--- |
| `QT01` / `QT08` | `ERR_PERIOD_CLOSED` | `403 Forbidden` | Ngoài thời hạn đăng ký hoặc đợt đã chốt chỉ đọc. |
| `QT06` | `ERR_DUPLICATE_COURSE` | `409 Conflict` | Sinh viên đã đăng ký học phần này trong học kỳ hiện hành. |
| `QT02` | `ERR_PREREQUISITE_NOT_MET` | `422 Unprocessable Entity` | Chưa hoàn thành học phần tiên quyết yêu cầu. |
| `QT03` *(đăng ký)* | `ERR_CREDIT_LIMIT_EXCEEDED` | `422 Unprocessable Entity` | Vượt quá hạn mức tín chỉ tối đa của đợt đăng ký. |
| `QT03` *(hủy lớp)* | `ERR_CREDIT_BELOW_MIN` | `422 Unprocessable Entity` | Tổng tín chỉ sau khi hủy thấp hơn ngưỡng tối thiểu quy định. |
| `QT04` | `ERR_SCHEDULE_CONFLICT` | `409 Conflict` | Trùng khung giờ học với lớp học phần đã đăng ký. |
| `QT05` | `ERR_SECTION_FULL` | `409 Conflict` | Lớp học phần đã đủ sĩ số tối đa. |
| `NFR02` | `ERR_TRANSACTION_FAILED` | `500 Internal Server Error` | Lỗi giao dịch hệ thống, vui lòng thử lại. |

---

### Quy ước 3 — Thứ tự Luồng `UC02` & Hậu xử lý (Khớp 1-1 giữa TV1 ↔ TV2)

1. **Thứ tự kiểm tra 6 quy tắc trong `RuleValidationService.validateRegistration(context)`:**
   `PeriodOpenRule` (`QT01`) $\rightarrow$ `DuplicateCourseRule` (`QT06`) $\rightarrow$ `PrerequisiteRule` (`QT02`) $\rightarrow$ `CreditLimitRule` (`QT03`) $\rightarrow$ `ScheduleConflictRule` (`QT04`) $\rightarrow$ `CapacityRule` (`QT05` — lọc sớm).
2. **Giao dịch nguyên tử (`ACID Transaction`):**
   `ISectionRepository.atomicIncrementEnrollment(sectionId)` *(câu lệnh SQL `UPDATE ... WHERE enrolled_count < max_slots`)* $\rightarrow$ khởi tạo `new Registration(student, section, REGISTERED)` $\rightarrow$ `IRegistrationRepository.save(registration)`.
3. **Hậu xử lý sau khi Commit thành công (2 nhánh song song):**
   * Trong `Activity Diagram` (TV2): thể hiện bằng khối `Fork/Join` cho 2 nhánh song song: **(a)** Ghi nhật ký kiểm toán (`Audit Log` — `NFR07`) và **(b)** Trả `ActionResult(true, ...)` để `RegistrationPage` cập nhật Thời khóa biểu cá nhân (`F08`) & số chỗ trống.
   * Trong `Use Case Scenario`, `Sequence Diagram` & `Communication Diagram` (TV1): thể hiện rõ bước ghi `Audit Log` (`NFR07`) và trả `ActionResult(true, ...)` trước khi `RegistrationPage.showResult()` / `renderTimetable()` ở bước cuối.

---

### Quy ước 4 — Kiến trúc & Stack Triển khai Chuẩn (Khớp 1-1 giữa TV3 ↔ TV4)

* **Kiến trúc logic (`Layered Architecture` — Modular Monolith 4 tầng):**
  1. `Presentation Layer`: `RegistrationPage`, `AdminWebUI`, REST API Endpoints (`/api/v1/...`)
  2. `Application / Business Logic Layer`: `RegistrationController`, `TrainingAdminController`, `RuleValidationService` + 6 `IRegistrationRule`, `RosterAndReportService`, `AuditLogComponent`
  3. `Data Access Layer`: 4 interface `I*Repository` & 4 cài đặt `Sql*Repository`
  4. `Data Store`: CSDL quan hệ `PostgreSQL` & `Audit Log Storage`
* **Triển khai vật lý (`Deployment` — 3 tầng hạ tầng):**
  * `Client Tier`: Trình duyệt Web (`HTTPS / TLS 1.3`, JWT/Session Cookie).
  * `Application Tier`: `Nginx` (Reverse Proxy / Load Balancer) $\rightarrow$ `Application Server` (`Spring Boot / Java REST API`, Connection Pool).
  * `Data Tier`: `PostgreSQL Primary` *(ACID Transaction + Row-level atomic `UPDATE` cho `QT05` + `UNIQUE` constraint cho `QT06`)* và `PostgreSQL Read Replica / Audit Log Storage` *(phục vụ tra cứu thống kê `UC08`–`UC09` và giảm tải giờ cao điểm 1.500–2.000 CCU)*.
* **Quy ước REST API:**
  * Base path: `/api/v1`
  * Thuộc tính JSON dùng đúng `camelCase` của Lab 03 (`studentId`, `sectionId`, `periodId`, `courseId`, `enrolledCount`, `maxSlots`, `minSlots`, `registeredAt`, `status`...).
  * JSON Response Envelope thống nhất:

```json
{
  "success": true,
  "errorCode": null,
  "message": "Thông điệp tiếng Việt rõ ràng cho người dùng",
  "data": {}
}
```

---

## 2. Pha 1 — Phân công Nhánh GitHub & Quyền Sở hữu File Riêng biệt (0% Merge Conflict)

Mỗi thành viên tách một nhánh riêng từ `main` và **chỉ tạo/sửa đúng các file được giao dưới đây**:

| Thành viên | Nhánh GitHub cá nhân | File `.md` sở hữu | File `.puml` & ảnh `.png` sở hữu | Mục Báo cáo |
| :---: | :--- | :--- | :--- | :--- |
| **TV1** | `feat/tv1-lab04-interaction` | • [01-KichBan-Sequence-Communication.md](../labs/lab-04/01-KichBan-Sequence-Communication.md) | • `diagrams/lab-04/uc02-dang-ky-sequence.puml`<br>• `diagrams/lab-04/uc02-dang-ky-communication.puml`<br>• `renders/lab-04/uc02-dang-ky-sequence.png`<br>• `renders/lab-04/uc02-dang-ky-communication.png` | Chương 4 (`4.1`, `4.3`) |
| **TV2** | `feat/tv2-lab04-activity-state` | • [02-Activity-State-MethodDesign.md](../labs/lab-04/02-Activity-State-MethodDesign.md)<br>• [chuong-6-ket-luan.md](../report/chuong-6-ket-luan.md) | • `diagrams/lab-04/uc02-dang-ky-activity.puml`<br>• `diagrams/lab-04/state-lop-hoc-phan.puml`<br>• `diagrams/lab-04/state-phieu-dang-ky.puml`<br>• `renders/lab-04/uc02-dang-ky-activity.png`<br>• `renders/lab-04/state-lop-hoc-phan.png`<br>• `renders/lab-04/state-phieu-dang-ky.png` | Chương 4 (`4.2`, `4.4`, `4.5`) & Chương 6 |
| **TV3** | `feat/tv3-lab05-architecture` | • [01-ThietKeKienTruc.md](../labs/lab-05/01-ThietKeKienTruc.md) | • `diagrams/lab-05/layered-architecture.puml`<br>• `diagrams/lab-05/ea-view-3-tang.puml`<br>• `diagrams/lab-05/component-dependency.puml`<br>• `renders/lab-05/layered-architecture.png`<br>• `renders/lab-05/ea-view-3-tang.png`<br>• `renders/lab-05/component-dependency.png` | Chương 5 (`5.1`, `5.2`) |
| **TV4** | `feat/tv4-lab05-deployment-api` | • [02-TrienKhai-va-REST-API.md](../labs/lab-05/02-TrienKhai-va-REST-API.md) | • `diagrams/lab-05/deployment-diagram.puml`<br>• `renders/lab-05/deployment-diagram.png` | Chương 5 (`5.3`, `5.4`) |

---

## 3. Quy tắc Làm việc trên GitHub & Chuẩn PlantUML

### 3.1. Danh sách file khóa trong Pha 1 (Cấm sửa trên nhánh cá nhân)

Để bảo đảm 4 Pull Request gộp vào `main` không bao giờ đụng nhau, **KHÔNG thành viên nào sửa các file dùng chung sau trong Pha 1**:
* `labs/lab-04/README.md`
* `labs/lab-05/README.md`
* `report/report-outline.md`
* `docs/*` và `AGENTS.md`

### 3.2. Lệnh Git nhanh cho từng thành viên

```bash
# 1. Cập nhật main mới nhất (đã có Hợp đồng thiết kế và 5 file khung sườn)
git checkout main
git pull origin main

# 2. Tách nhánh cá nhân (ví dụ TV1)
git checkout -b feat/tv1-lab04-interaction

# 3. Sau khi viết xong .md, .puml và render .png đúng thư mục được giao:
git status
git add <chi-add-cac-file-duoc-giao>
git commit -m "feat(lab04): hoan thanh phan cong TV1"
git push -u origin feat/tv1-lab04-interaction
```

### 3.3. Quy ước PlantUML chung (khớp Lab 01–Lab 03)

Mỗi file `.puml` đặt trong `diagrams/lab-04/` hoặc `diagrams/lab-05/` cần có khối `skinparam` đồng nhất:

```plantuml
skinparam handwritten false
skinparam shadowing false
skinparam defaultFontName "Arial"
skinparam defaultFontSize 12
skinparam roundcorner 8
```

Sau khi viết `.puml`, mỗi thành viên tự render ảnh `.png` tương ứng vào `renders/lab-04/` hoặc `renders/lab-05/` (bằng `.\scripts\render.ps1` nếu có `scripts/plantuml.jar`, hoặc bằng VS Code PlantUML / PlantUML Server).

---

## 4. Pha 2 — Review Chéo Pull Request & Đóng gói Cuối kỳ

1. **Review chéo theo cặp trên GitHub:**
   * `TV1` $\leftrightarrow$ `TV2`: Kiểm tra chéo `Scenario`, `Sequence`, `Communication`, `Activity`, `State Machine`, `Method Design` bảo đảm 100% trùng tên phương thức Lab 03, đúng bảng 8 `errorCode` và khớp bước ghi `Audit Log` (`NFR07`).
   * `TV3` $\leftrightarrow$ `TV4`: Kiểm tra chéo tên Component giữa `layered-architecture.puml` $\leftrightarrow$ `deployment-diagram.puml`, đối chiếu mã lỗi HTTP giữa `REST API` và `ADR`.
2. **Merge 4 PR vào `main`:** Vì 4 nhánh sở hữu các file hoàn toàn tách biệt, các PR có thể merge độc lập theo thứ tự hoàn thành.
3. **1 PR Tổng hợp cuối (`chore/finalize-lab04-lab05`):**
   * Sau khi cả 4 PR đã vào `main`, tạo 1 nhánh cuối để tick hoàn thành checklist trong [labs/lab-04/README.md](../labs/lab-04/README.md) và [labs/lab-05/README.md](../labs/lab-05/README.md).
   * Rà soát link ảnh, đánh số Hình/Bảng (`Hình 4.x`, `Hình 5.x`) và đồng bộ lên Google Docs theo [Khung Báo cáo Cuối kỳ](../report/report-outline.md).

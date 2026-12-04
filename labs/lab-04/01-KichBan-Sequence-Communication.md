# Lab 04 — Phần 1: Kịch bản Use Case, Sequence Diagram & Communication Diagram (`UC02`)

* **Thành viên phụ trách:** **TV1** *(Nhánh GitHub: `feat/tv1-lab04-interaction`)*
* **Hợp đồng bắt buộc:** [Hợp đồng Thiết kế Lab 04–05](../../docs/hop-dong-thiet-ke-lab04-lab05.md) · [Lab 03 — Phần B](../lab-03/02-ThietKeLop-va-CongTac.md) · [Đề bài Lab 04](../../docs/specs/Lab04_Behaviour_Analysis.md)
* **Ánh xạ Báo cáo:** Nguồn trực tiếp cho **Mục 4.1 (`Use Case Scenario`)** và **Mục 4.3 (`Sequence Diagram & Communication Diagram`)** trong Chương 4 Báo cáo.
* **File PlantUML & Ảnh thuộc quyền sở hữu TV1:**
  * `diagrams/lab-04/uc02-dang-ky-sequence.puml` $\rightarrow$ `renders/lab-04/uc02-dang-ky-sequence.png`
  * `diagrams/lab-04/uc02-dang-ky-communication.puml` $\rightarrow$ `renders/lab-04/uc02-dang-ky-communication.png`

---

## 1. Use Case Scenario Chi tiết — `UC02: Đăng ký lớp học phần`

> **Hướng dẫn điền (TV1):** Kế thừa đặc tả `UC02` từ [02-MoHinhYeuCau.md](../lab-02/02-MoHinhYeuCau.md) và Bảng cộng tác 10 bước tại [Lab 03 Mục 5](../lab-03/02-ThietKeLop-va-CongTac.md#5-bảng-cộng-tác-lớp-cho-chức-năng-đăng-ký-lớp-học-phần-uc02). Dùng đúng thứ tự quy tắc `QT01 -> QT06 -> QT02 -> QT03 -> QT04 -> QT05`, ghi rõ bước ghi `Audit Log` (`NFR07`) sau commit và gắn đúng mã `errorCode` trong Quy ước 2.

* **Tác nhân chính:** `Sinh viên`
* **Điều kiện tiên quyết (`Preconditions`):**
  * *(TODO: Sinh viên đã đăng nhập hợp lệ; đợt đăng ký ở trạng thái `OPEN`; danh sách lớp mở đã hiển thị trên `RegistrationPage`.)*
* **Điều kiện hậu nghiệm (`Postconditions`):**
  * *Thành công:* Bản ghi `Registration` (`REGISTERED`) được lưu bền vững, `ClassSection.enrolledCount` tăng thêm `1` nguyên tử, `Audit Log` được ghi nhận (`NFR07`), Thời khóa biểu (`F08`) cập nhật ngay.
  * *Thất bại:* Dữ liệu CSDL giữ nguyên trạng thái trước giao dịch (Rollback toàn vẹn nếu lỗi lưu).

### 1.1. Luồng Thành công Chính (`Main Success Scenario`)

| Bước | Bên thực hiện | Mô tả hành động chi tiết | Tham chiếu Class / Operation (Lab 03) |
| :---: | :--- | :--- | :--- |
| **1** | `Sinh viên` | Chọn lớp học phần và bấm nút *"Đăng ký"* trên giao diện. | `RegistrationPage.onSubmitRegister(...)` |
| **2** | `Hệ thống` | *(TODO: Chuyển tiếp yêu cầu tới `RegistrationController.registerSection(studentId, sectionId, periodId)` và nạp ngữ cảnh `period`, `student`, `section`, `activeRegistrations` qua 4 `I*Repository`.)* | `RegistrationController.registerSection()`, 4 `I*Repository` |
| **3** | `Hệ thống` | *(TODO: Gọi `RuleValidationService.validateRegistration(context)` đánh giá lần lượt `QT01 -> QT06 -> QT02 -> QT03 -> QT04 -> QT05`.)* | `RuleValidationService.validateRegistration()` |
| **4** | `Hệ thống / CSDL` | *(TODO: Chạy giao dịch ACID: gọi `atomicIncrementEnrollment(sectionId)` (`WHERE enrolled_count < max_slots`), tạo `new Registration(student, section, REGISTERED)` và `save(registration)`.)* | `ISectionRepository.atomicIncrementEnrollment()`, `IRegistrationRepository.save()` |
| **5** | `Hệ thống` | *(TODO: Hậu xử lý sau Commit: ghi `Audit Log` (`NFR07`) và trả `ActionResult(true, ..., registration)` để `RegistrationPage` gọi `showResult()` / `renderTimetable()` (`F08`).)* | `AuditLogComponent`, `RegistrationPage.showResult()`, `RegistrationPage.renderTimetable()` |

### 1.2. Các Luồng Thay thế & Ngoại lệ (`Alternative & Exception Flows`)

| Mã luồng | Điểm rẽ nhánh | Nguyên nhân (`QT` / `NFR`) | Mã lỗi chuẩn (`errorCode`) | Cách xử lý & Phản hồi người dùng |
| :--- | :--- | :--- | :--- | :--- |
| **`E1`** | Bước 3 | Ngoài thời hạn đăng ký hoặc đợt đã chốt (`QT01` / `QT08`) | `ERR_PERIOD_CLOSED` | *(TODO: `PeriodOpenRule` trả `ValidationResult(false, ...)` $\rightarrow$ không mở giao dịch ghi, hiển thị thông báo đóng cổng.)* |
| **`E2a`** | Bước 3 | Đã đăng ký học phần này trong kỳ (`QT06`) | `ERR_DUPLICATE_COURSE` | *(TODO: Dừng kiểm tra ngay, trả `ActionResult(false, ...)` giữ nguyên dữ liệu.)* |
| **`E2b`** | Bước 3 | Thiếu học phần tiên quyết (`QT02`) | `ERR_PREREQUISITE_NOT_MET` | *(TODO: Chỉ rõ mã học phần tiên quyết còn thiếu trong thông điệp.)* |
| **`E2c`** | Bước 3 | Vượt trần tín chỉ tối đa (`QT03`) | `ERR_CREDIT_LIMIT_EXCEEDED` | *(TODO: Thông báo số tín chỉ hiện tại và `maxCredits`.)* |
| **`E2d`** | Bước 3 | Trùng khung giờ học (`QT04`) | `ERR_SCHEDULE_CONFLICT` | *(TODO: Chỉ rõ mã lớp và `ScheduleSlot` bị trùng.)* |
| **`E3`** | Bước 3 hoặc Bước 4 | Lớp đã đủ `maxSlots` hoặc thua tranh chấp slot cuối (`QT05`) | `ERR_SECTION_FULL` | *(TODO: `CapacityRule` chặn sớm hoặc `atomicIncrementEnrollment()` trả `false` $\rightarrow$ rollback, gợi ý lớp khác.)* |
| **`E4`** | Bước 4 | Lỗi kết nối / lỗi ghi CSDL (`NFR02`) | `ERR_TRANSACTION_FAILED` | *(TODO: Rollback toàn bộ giao dịch bao gồm `-1` chỗ đã tăng, trả `ActionResult(false, ...)`.)* |

---

## 2. Sequence Diagram — Luồng `Đăng ký lớp học phần` (`UC02`)

> **Hướng dẫn điền (TV1):** Hoàn thiện [uc02-dang-ky-sequence.puml](../../diagrams/lab-04/uc02-dang-ky-sequence.puml) có Lifeline (`Sinh viên`, `RegistrationPage`, `RegistrationController`, `I*Repository`, `RuleValidationService`, `Registration`, `AuditLogComponent`), thanh Activation, khung `alt` / `opt` cho các ngoại lệ `E1`–`E4`, rồi xuất PNG vào `renders/lab-04/uc02-dang-ky-sequence.png`.

![Sequence Diagram UC02](../../renders/lab-04/uc02-dang-ky-sequence.png)
*Hình 4.2. Biểu đồ tuần tự (Sequence Diagram) cho Use Case `UC02` — Đăng ký lớp học phần (mã nguồn: [uc02-dang-ky-sequence.puml](../../diagrams/lab-04/uc02-dang-ky-sequence.puml)).*

### 2.1. Bảng Đối chiếu `Sequence Message` $\leftrightarrow$ `Lab 03 Operation`

| STT Thông điệp | Bên gửi $\rightarrow$ Bên nhận | Thông điệp trên Sequence Diagram | Lớp & Phương thức tương ứng ở Lab 03 |
| :---: | :--- | :--- | :--- |
| **1** | `Sinh viên` $\rightarrow$ `RegistrationPage` | `submitRegister(sectionId)` | `RegistrationPage.onSubmitRegister(studentId, sectionId, periodId)` |
| **2** | *(TODO: Điền đủ toàn bộ các thông điệp khớp 1-1 với sơ đồ PlantUML và Mục 3 & 5 của Lab 03)* | `...` | `...` |

---

## 3. Communication Diagram — Luồng `Đăng ký lớp học phần` (`UC02`)

> **Hướng dẫn điền (TV1):** Hoàn thiện [uc02-dang-ky-communication.puml](../../diagrams/lab-04/uc02-dang-ky-communication.puml) sử dụng **cùng tập Objects và Messages** với Sequence Diagram ở Mục 2, đánh số thứ tự phân cấp (`1`, `1.1`, `1.2`, ..., `1.10`) để thuận tiện cho TV2 đối chiếu chéo.

![Communication Diagram UC02](../../renders/lab-04/uc02-dang-ky-communication.png)
*Hình 4.3. Biểu đồ cộng tác (Communication Diagram) cho Use Case `UC02` — Đăng ký lớp học phần (mã nguồn: [uc02-dang-ky-communication.puml](../../diagrams/lab-04/uc02-dang-ky-communication.puml)).*

### 3.1. Bảng Đối chiếu Thứ tự Phân cấp giữa Communication và Sequence

| Số thứ tự phân cấp | Đường liên kết (`Link`) | Thông điệp (`Message`) | Khớp STT ở Sequence Diagram |
| :---: | :--- | :--- | :---: |
| **`1`** | `Sinh viên` — `RegistrationPage` | `onSubmitRegister(studentId, sectionId, periodId)` | `1` |
| **`1.1`** | *(TODO: Điền tiếp `1.1`, `1.2`... tương ứng 1-1 với Sequence Diagram)* | `...` | `...` |

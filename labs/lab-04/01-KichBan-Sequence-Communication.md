# Lab 04 — Phần 1: Kịch bản Ca sử dụng, Biểu đồ Tuần tự & Biểu đồ Cộng tác (`UC02`)

* **Đề tài:** Hệ thống Đăng ký Tín chỉ Trực tuyến (*Online Credit Registration System*).
* **Tài liệu tham chiếu:** [Bối cảnh & Phạm vi](../../docs/boi-canh-va-pham-vi.md) · [Đề bài Lab 04](../../docs/specs/Lab04_Behaviour_Analysis.md) · [Lab 02 — Yêu cầu](../lab-02/02-MoHinhYeuCau.md) · [Lab 03 — Phần B (Design Contract)](../lab-03/02-ThietKeLop-va-CongTac.md)
* **Ánh xạ báo cáo:** Nguồn trực tiếp cho **Mục 4.1 (`Use Case Scenario`)** và **Mục 4.2 (`Sequence Diagram & Communication Diagram`)** trong Chương 4 Báo cáo.

---

## 1. Đặc tả Kịch bản Ca sử dụng (`Use Case Scenario`) — `UC02: Đăng ký lớp học phần`

> **Khái niệm môn học:** **Kịch bản Ca sử dụng (`Use Case Scenario`)** phân rã chi tiết luồng tương tác từng bước giữa tác nhân và hệ thống dưới góc nhìn hành vi, là cầu nối trực tiếp từ đặc tả yêu cầu (`Lab 02`) và hợp đồng lớp thiết kế (`Lab 03`) sang các biểu đồ tuần tự (`Sequence`), cộng tác (`Communication`) và hoạt động (`Activity`).

| Hạng mục | Nội dung kịch bản chuẩn hóa cho `UC02` |
| :--- | :--- |
| **Mã & Tên Use Case** | `UC02` — Đăng ký lớp học phần (*Register Class Section*) |
| **Bối cảnh vận hành** | Quy mô ~10.000 sinh viên, ~500 lớp học phần mở/học kỳ; đáp ứng **1.500–2.000 sinh viên truy cập đồng thời** giờ cao điểm với thời gian xác nhận $\le 3$ giây (`NFR01`) và **0% vượt sĩ số tối đa** (`NFR02`, `QT05`). |
| **Tác nhân chính** | `Sinh viên` (`Student`) |
| **Tiền điều kiện (`Preconditions`)** | Sinh viên đã xác thực phiên đăng nhập hợp lệ; đợt đăng ký hiện hành (`RegistrationPeriod`) đang ở trạng thái `OPEN` (`QT01`); danh mục lớp mở đã được hiển thị trên màn hình `RegistrationPage` (`UC01`). |
| **Hậu điều kiện (`Postconditions`)** | **Thành công:** `ClassSection.enrolledCount` tăng `+1` nguyên tử; một bản ghi `Registration` mới ở trạng thái `REGISTERED` được lưu bền vững; nhật ký kiểm toán (`Audit Log`) được ghi nhận (`NFR07`); danh sách lớp đã đăng ký và Thời khóa biểu cá nhân (`F08`) cập nhật tức thời.<br>**Thất bại / Ngoại lệ:** Toàn bộ dữ liệu sĩ số và bảng đăng ký giữ nguyên (hoặc được rollback toàn vẹn nếu phát sinh lỗi CSDL), hiển thị rõ mã lỗi quy chế để sinh viên xử lý. |
| **Quy tắc & NFR chi phối** | `QT01`–`QT06`, `QT08`, `NFR01`, `NFR02`, `NFR04`, `NFR05`, `NFR07` |

### 1.1. Luồng Thành công Chính (`Main Success Scenario`)

| Bước | Bên thực hiện | Mô tả hành động chi tiết | Lớp / Phương thức thực thi (`Lab 03`) |
| :---: | :--- | :--- | :--- |
| **1** | `Student` | Tại màn hình tra cứu lớp mở, chọn một lớp học phần mục tiêu còn chỗ và bấm nút **"Đăng ký"**. | `RegistrationPage.onSubmitRegister(studentId, sectionId, periodId)` |
| **2** | `RegistrationPage` | Tiếp nhận sự kiện người dùng và chuyển tham số yêu cầu tới bộ điều phối phân hệ Sinh viên. | `RegistrationController.registerSection(studentId, sectionId, periodId)` |
| **3** | `RegistrationController` | Kiểm tra tính hợp lệ cơ bản của tham số đầu vào (`studentId`, `sectionId`, `periodId` không rỗng) và nạp đồng bộ 4 thành phần ngữ cảnh từ tầng lưu trữ: đợt đăng ký (`period`), hồ sơ & lịch sử học phần đã đạt của sinh viên (`student` kèm `academicRecords`), thông tin lớp học phần mục tiêu (`targetSection` kèm `course` & `scheduleSlots`), và danh sách phiếu `REGISTERED` hiện có trong đợt (`activeRegistrations`). | `IPeriodRepository.findById()`, `IStudentRepository.findById()`, `ISectionRepository.findById()`, `IRegistrationRepository.findActiveByStudentAndPeriod()` |
| **4** | `RegistrationController` | Đóng gói dữ liệu vào đối tượng `ValidationContext` và ủy quyền cho dịch vụ kiểm tra quy chế học vụ. | `RuleValidationService.validateRegistration(ctx)` |
| **5** | `RuleValidationService` | Duyệt lần lượt theo cơ chế đa hình danh sách 6 chiến lược `IRegistrationRule` theo thứ tự tối ưu dừng sớm (*Fail-Fast*): `PeriodOpenRule` (`QT01`) $\rightarrow$ `DuplicateCourseRule` (`QT06`) $\rightarrow$ `PrerequisiteRule` (`QT02`) $\rightarrow$ `CreditLimitRule` (`QT03`) $\rightarrow$ `ScheduleConflictRule` (`QT04`) $\rightarrow$ `CapacityRule` (`QT05` — lọc sớm). Tất cả 6 quy tắc đều trả về hợp lệ. | `IRegistrationRule.validate(ctx)` |
| **6** | `RegistrationController` | Bắt đầu giao dịch CSDL (`ACID Transaction`) và gọi cập nhật tăng sĩ số nguyên tử mức dòng (`UPDATE class_sections SET enrolled_count = enrolled_count + 1 WHERE section_id = :sectionId AND status = 'OPEN' AND enrolled_count < max_slots`), trả về `true`. | `ISectionRepository.atomicIncrementEnrollment(sectionId)` |
| **7** | `RegistrationController` | Khởi tạo thực thể phiếu đăng ký mới ở trạng thái `REGISTERED` kèm dấu thời gian `registeredAt`. | `new Registration(student, targetSection, REGISTERED)` |
| **8** | `RegistrationController` | Lưu bền vững thực thể `Registration` mới vào CSDL và xác nhận hoàn tất giao dịch (`COMMIT TRANSACTION`). | `IRegistrationRepository.save(registration)` |
| **9** | `Hệ thống` | Thực hiện hậu xử lý: ghi nhận nhật ký kiểm toán thao tác (`Audit Log` — `NFR07`) và đóng gói kết quả `ActionResult(true, "SUCCESS", "Đăng ký lớp học phần thành công", savedReg)` trả về cho lớp biên. | `Audit Log` (`NFR07`), `ActionResult` |
| **10** | `RegistrationPage` | Hiển thị thông báo xác nhận thành công, cập nhật số chỗ trống của lớp học phần và làm mới danh sách lớp đã đăng ký cùng lưới Thời khóa biểu tuần (`F08`). | `RegistrationPage.showResult()`, `RegistrationPage.renderTimetable()` |

### 1.2. Các Luồng Thay thế & Ngoại lệ (`Alternative & Exception Flows`)

| Mã luồng | Điểm rẽ nhánh | Nguyên nhân (`QT` / `NFR`) | Mã lỗi (`code`) | Cách xử lý & Phản hồi tới người dùng |
| :---: | :---: | :--- | :---: | :--- |
| **`E1`** | Bước `3` | Không tìm thấy `RegistrationPeriod`, `Student` hoặc `ClassSection` tương ứng trong CSDL. | `ERR_NOT_FOUND` | Dừng luồng ngay trước bước kiểm tra quy chế, trả về `ActionResult(false, "ERR_NOT_FOUND", "Dữ liệu đăng ký không tồn tại", null)`. |
| **`E2`** | Bước `5` | Đợt chưa mở, đã hết hạn (`QT01`) hoặc đã chốt chỉ đọc `FINALIZED` (`QT08`). | `QT01` / `QT08` | `PeriodOpenRule` phát hiện `period.isOpen(requestedAt) == false`; dừng ngay không mở giao dịch ghi, hiển thị thông báo đóng cổng/đã chốt và vô hiệu hóa thao tác đăng ký. |
| **`E3`** | Bước `5` | Vi phạm một trong các quy chế học vụ: trùng học phần (`QT06`), thiếu môn tiên quyết (`QT02`), vượt giới hạn `maxCredits` (`QT03`), hoặc trùng khung giờ `ScheduleSlot` (`QT04`). | `QT06` / `QT02` / `QT03` / `QT04` | Chiến lược `IRegistrationRule` tương ứng trả `ValidationResult(false, code, message)`; `RuleValidationService` dừng sớm (*Fail-Fast*), trả `ActionResult` nêu đích danh mã môn thiếu, số tín chỉ vượt hoặc mã lớp bị trùng lịch để sinh viên điều chỉnh lựa chọn. |
| **`E4`** | Bước `5` hoặc `6` | Lớp đã đủ sĩ số tối đa (`CapacityRule` lọc sớm) hoặc vừa hết chỗ đúng mili-giây xác nhận do tranh chấp slot cuối (`QT05` — *Race Condition*, `atomicIncrementEnrollment()` trả `false`). | `QT05` | Nếu tại Bước `6`, hệ thống thực hiện `ROLLBACK TRANSACTION` (sĩ số giữ nguyên `enrolledCount <= maxSlots`), trả `ActionResult(false, "QT05", "Lớp học phần đã hết chỗ", null)` để `RegistrationPage` cảnh báo và gợi ý chọn lớp khác cùng học phần. |
| **`E5`** | Bước `8` | Sinh viên gửi đúp hai yêu cầu giống hệt nhau đồng thời vượt qua bước đọc ban đầu, vi phạm ràng buộc duy nhất `uq_registrations_active_student_section` tại CSDL (`QT06`). | `QT06` | Bắt `DuplicateKeyException`, thực hiện `ROLLBACK TRANSACTION` (hoàn tác bước `+1` sĩ số tại Bước `6`) và trả về mã lỗi `QT06`. |
| **`E6`** | Bước `6` hoặc `8` | Lỗi kết nối hoặc lỗi hạ tầng CSDL khi đang ghi giao dịch (`NFR02`). | `ERR_SYSTEM` | Thực hiện `ROLLBACK TRANSACTION` toàn phần (đảm bảo không bị lệch sĩ số hoặc tạo phiếu mồ côi), ghi nhật ký lỗi kỹ thuật nội bộ và trả về `ActionResult(false, "ERR_SYSTEM", "Hệ thống tạm thời gián đoạn, vui lòng thử lại", null)`. |

---

## 2. Biểu đồ Tuần tự (`Sequence Diagram`) cho `UC02`

### 2.1. Xác định các Đối tượng Tham gia (`Participants`) và Trách nhiệm

Thay vì đưa toàn bộ các lớp trong mô hình thiết kế vào một sơ đồ, chỉ những đối tượng trực tiếp tham gia trao đổi thông điệp trong kịch bản `UC02` mới được chọn làm `Lifeline`:

| Ca sử dụng | Đối tượng (`Participant`) | Vai trò / Phân loại | Trách nhiệm trong tương tác |
| :---: | :--- | :--- | :--- |
| `UC02` | `Student` | `Actor` | Khởi tạo thao tác chọn và gửi yêu cầu đăng ký lớp học phần; tiếp nhận kết quả phản hồi hoặc thông báo lỗi. |
| `UC02` | `RegistrationPage` | `Boundary` | Tiếp nhận sự kiện bấm đăng ký từ sinh viên, chuyển tham số tới `Controller` và cập nhật thông báo / thời khóa biểu lên giao diện. |
| `UC02` | `RegistrationController` | `Control` | Điều phối toàn bộ luồng đăng ký: nạp dữ liệu từ các Repository, gọi kiểm tra quy chế, giữ chỗ nguyên tử, khởi tạo và lưu phiếu đăng ký. |
| `UC02` | `RuleValidationService` & `IRegistrationRule` | `Service / Interface` | Đóng gói ngữ cảnh `ValidationContext` và duyệt thực thi tuần tự 6 quy chế học vụ (`QT01`–`QT06`). |
| `UC02` | `IPeriodRepository`, `IStudentRepository`, `ISectionRepository`, `IRegistrationRepository` | `Repository Interfaces` | Truy xuất đợt đăng ký, hồ sơ & lịch sử điểm sinh viên, thông tin lớp, phiếu hiện có; cập nhật tăng sĩ số nguyên tử (`atomicIncrementEnrollment`) và lưu phiếu mới. |
| `UC02` | `Registration` | `Entity` | Được khởi tạo ở trạng thái `REGISTERED` khi toàn bộ điều kiện hợp lệ và giữ chỗ thành công. |

### 2.2. Biểu đồ Tuần tự cho `UC02` — Đăng ký lớp học phần

![Biểu đồ Tuần tự UC02](../../renders/lab-04/uc02-dang-ky-sequence.png)
*Hình 4.1. Biểu đồ tuần tự (Sequence Diagram) cho Use Case `UC02` — Đăng ký lớp học phần (mã nguồn: [uc02-dang-ky-sequence.puml](../../diagrams/lab-04/uc02-dang-ky-sequence.puml)).*

### 2.3. Kiểm tra Tính nhất quán với Mô hình Lớp Thiết kế (`Lab 03`)

**Bảng 4.2.** Đối chiếu tính nhất quán giữa `Sequence Diagram (UC02)` và `Design Class Diagram`:

| Thông điệp trên Sequence Diagram | Đối tượng nhận | Phương thức tương ứng (`Lab 03`) | Vai trò trong luồng `UC02` |
| :--- | :--- | :--- | :--- |
| `onSubmitRegister(studentId, sectionId, periodId)` | `RegistrationPage` | `RegistrationPage.onSubmitRegister()` | Tiếp nhận sự kiện bấm đăng ký từ `Student` trên giao diện web. |
| `registerSection(studentId, sectionId, periodId)` | `RegistrationController` | `RegistrationController.registerSection()` | Tiếp nhận yêu cầu đăng ký và điều phối toàn bộ giao dịch. |
| `findById(periodId)` | `IPeriodRepository` | `IPeriodRepository.findById()` | Nạp thông tin `RegistrationPeriod` để kiểm tra thời hạn mở cổng và hạn mức tín chỉ. |
| `findById(studentId)` | `IStudentRepository` | `IStudentRepository.findById()` | Nạp hồ sơ `Student` kèm lịch sử `AcademicRecord` phục vụ kiểm tra tiên quyết. |
| `findById(sectionId)` | `ISectionRepository` | `ISectionRepository.findById()` | Nạp thông tin `ClassSection` mục tiêu (sĩ số, học phần, lịch học). |
| `findActiveByStudentAndPeriod(studentId, periodId)` | `IRegistrationRepository` | `IRegistrationRepository.findActiveByStudentAndPeriod()` | Lấy danh sách phiếu `REGISTERED` hiện tại để kiểm tra trùng lịch, trùng môn và tổng tín chỉ. |
| `validateRegistration(ctx)` | `RuleValidationService` | `RuleValidationService.validateRegistration()` | Điều phối kiểm tra toàn bộ bộ quy chế học vụ trên ngữ cảnh `ValidationContext`. |
| `validate(ctx)` | `IRegistrationRule` | `IRegistrationRule.validate()` | Thực thi đa hình từng quy tắc độc lập từ `QT01` đến `QT06`. |
| `atomicIncrementEnrollment(sectionId)` | `ISectionRepository` | `ISectionRepository.atomicIncrementEnrollment()` | Tăng sĩ số lớp học phần nguyên tử ở tầng CSDL nhằm chống tranh chấp đồng thời (`QT05`). |
| `<<create>> new(student, targetSection, REGISTERED)` | `Registration` | Hàm khởi tạo (`Constructor`) của `Registration` | Khởi tạo thực thể phiếu đăng ký hợp lệ ở trạng thái ban đầu `REGISTERED`. |
| `save(registration)` | `IRegistrationRepository` | `IRegistrationRepository.save()` | Lưu bền vững bản ghi phiếu đăng ký mới vào cơ sở dữ liệu. |

---

## 3. Biểu đồ Cộng tác (`Communication Diagram`) cho `UC02`

### 3.1. Biểu đồ Cộng tác cho Kịch bản `UC02` — Đăng ký lớp học phần

![Biểu đồ Cộng tác UC02](../../renders/lab-04/uc02-dang-ky-communication.png)
*Hình 4.2. Biểu đồ cộng tác (Communication Diagram) cho Use Case `UC02` — Đăng ký lớp học phần (mã nguồn: [uc02-dang-ky-communication.puml](../../diagrams/lab-04/uc02-dang-ky-communication.puml)).*

### 3.2. Đối chiếu Góc nhìn với Biểu đồ Tuần tự

* **Nhất quán hoàn toàn về kịch bản:** Cả 10 đối tượng và 11 thông điệp đánh số phân cấp (`1` đến `1.1.8`) trên *Hình 4.2* tương ứng 1–1 với các `Lifeline` và lời gọi hàm trên *Hình 4.1*. Các nhánh điều kiện `alt` và vòng lặp `loop` của `Sequence Diagram` được biểu diễn gọn bằng guard condition (`[valid]`, `[updated]`) và ký hiệu lặp (`*[QT01..QT06]`).
* **Làm nổi bật cấu trúc cộng tác (*Collaboration Structure*):** Khác với `Sequence Diagram` nhấn mạnh trục thời gian từ trên xuống dưới, `Communication Diagram` cho thấy trực quan vai trò **điểm điều phối trung tâm** của `:RegistrationController` — kết nối trực tiếp tới 4 giao diện `Repository`, `:RuleValidationService` và `:Registration`. Đồng thời, sơ đồ khẳng định tính đóng gói của mẫu *Strategy*: `:RegistrationController` không liên kết trực tiếp với `:IRegistrationRule`, mà chỉ cộng tác gián tiếp thông qua `:RuleValidationService`.
* **Phát hiện sớm mức độ phụ thuộc (*Coupling*):** Nhìn vào số lượng liên kết (*Links*) và thông điệp trên cùng liên kết, `:ISectionRepository` và `:IRegistrationRepository` đều được `:RegistrationController` gọi **2 lần** trong cùng một phiên xử lý (1 lần đọc dữ liệu ngữ cảnh ở bước `1.1.3` / `1.1.4`, và 1 lần ghi cập nhật ở bước `1.1.6` / `1.1.8`), xác nhận cần bọc các bước `1.1.6`–`1.1.8` trong cùng một `ACID Transaction` khi cài đặt.

| Thứ tự phân cấp (`Communication`) | Đường liên kết (`Sender` $\rightarrow$ `Receiver`) | Thông điệp (`Message`) | Khớp STT trên `Sequence Diagram` |
| :---: | :--- | :--- | :---: |
| **`1`** | `Student` $\rightarrow$ `:RegistrationPage` | `onSubmitRegister(studentId, sectionId, periodId)` | `1` |
| **`1.1`** | `:RegistrationPage` $\rightarrow$ `:RegistrationController` | `registerSection(studentId, sectionId, periodId)` | `2` |
| **`1.1.1`** | `:RegistrationController` $\rightarrow$ `:IPeriodRepository` | `findById(periodId)` | `3` |
| **`1.1.2`** | `:RegistrationController` $\rightarrow$ `:IStudentRepository` | `findById(studentId)` | `5` |
| **`1.1.3`** | `:RegistrationController` $\rightarrow$ `:ISectionRepository` | `findById(sectionId)` | `7` |
| **`1.1.4`** | `:RegistrationController` $\rightarrow$ `:IRegistrationRepository` | `findActiveByStudentAndPeriod(studentId, periodId)` | `9` |
| **`1.1.5`** | `:RegistrationController` $\rightarrow$ `:RuleValidationService` | `validateRegistration(ctx)` | `11` |
| **`1.1.5.1`** | `:RuleValidationService` $\rightarrow$ `:IRegistrationRule` | `*[QT01..QT06] validate(ctx)` | `12` |
| **`1.1.6`** | `:RegistrationController` $\rightarrow$ `:ISectionRepository` | `[valid] atomicIncrementEnrollment(sectionId)` | `17` |
| **`1.1.7`** | `:RegistrationController` $\rightarrow$ `:Registration` | `[updated] <<create>> new(student, targetSection, REGISTERED)` | `21` |
| **`1.1.8`** | `:RegistrationController` $\rightarrow$ `:IRegistrationRepository` | `[updated] save(registration)` | `22` |

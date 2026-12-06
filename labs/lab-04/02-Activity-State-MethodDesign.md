# Lab 04 — Phần 2: Biểu đồ Hoạt động, Máy Trạng thái & Thiết kế Phương thức

* **Đề tài:** Hệ thống Đăng ký Tín chỉ Trực tuyến (*Online Credit Registration System*).
* **Tài liệu tham chiếu:** [Bối cảnh & Phạm vi](../../docs/boi-canh-va-pham-vi.md) · [Đề bài Lab 04](../../docs/specs/Lab04_Behaviour_Analysis.md) · [Lab 03 — Phần B (Design Contract)](../lab-03/02-ThietKeLop-va-CongTac.md) · [Lab 04 — Phần 1](01-KichBan-Sequence-Communication.md)
* **Ánh xạ báo cáo:** Nguồn trực tiếp cho **Mục 4.3 (`Activity Diagram`)**, **Mục 4.4 (`State Machine Diagram`)** và **Mục 4.5 (`Method Design`)** trong Chương 4 Báo cáo.

---

## 1. Biểu đồ Hoạt động (`Activity Diagram`) — Quy trình Đăng ký lớp học phần (`UC02`)

### 1.1. Sơ đồ Hoạt động Phân làn với Nhánh Song song (`Fork/Join`)

![Biểu đồ Hoạt động UC02](../../renders/lab-04/uc02-dang-ky-activity.png)
*Hình 4.3. Biểu đồ hoạt động phân làn (Activity Diagram Swimlanes) cho quy trình `UC02` — Đăng ký lớp học phần (mã nguồn: [uc02-dang-ky-activity.puml](../../diagrams/lab-04/uc02-dang-ky-activity.puml)).*

### 1.2. Diễn giải Luồng xử lý, Các Điểm quyết định & Nhánh Song song

* **Phân định 2 làn xử lý (`Swimlane`):**
  * Làn **`Sinh viên`** chỉ chứa các hành động nghiệp vụ do người dùng thực hiện (chọn lớp học phần cần đăng ký, gửi yêu cầu, quyết định chọn lớp khác hay dừng lại khi có lỗi, xem kết quả và Thời khóa biểu mới).
  * Làn **`Hệ thống`** đảm nhận toàn bộ bước nạp dữ liệu ngữ cảnh (`RegistrationPeriod`, `Student`, `ClassSection`, `activeRegistrations`), đánh giá bộ quy chế `QT01`–`QT06`, cập nhật sĩ số nguyên tử `QT05`, khởi tạo & lưu đối tượng `Registration` (`REGISTERED`), ghi vết kiểm toán (`NFR07`) và làm mới Thời khóa biểu cá nhân (`F08`).
* **Hai cổng kiểm soát điều kiện (`Decision Nodes`) then chốt:**
  1. **Kiểm tra quy chế `QT01`–`QT06`:** Chặn sớm các trường hợp ngoài khung giờ mở đợt (`QT01`/`QT08`), trùng học phần (`QT06`), thiếu học phần tiên quyết (`QT02`), vượt trần tín chỉ (`QT03`) hoặc trùng lịch học (`QT04`); cho phép sinh viên linh hoạt quay lại danh sách lớp mở chọn lớp khác hoặc kết thúc luồng.
  2. **Kiểm tra cập nhật sĩ số nguyên tử (`QT05`):** Bảo vệ quy tắc sức chứa ở thời điểm ghi nhận thực tế, xử lý tình huống hai sinh viên cùng bấm đăng ký chỗ cuối cùng sát nhau (*Race Condition*) mà không làm vượt `maxSlots` hay tạo phiếu thừa.
* **Khối xử lý song song (`Fork / Join`) sau khi lưu giao dịch:** Ngay sau khi khởi tạo và lưu bền vững đối tượng `Registration` trong giao dịch ACID, hệ thống tách 2 tác vụ độc lập chạy đồng thời trước khi hội tụ (`Join`) trả kết quả cuối cho sinh viên:
  1. **Nhánh 1 — Ghi nhật ký kiểm toán (`Audit Log` — `NFR07`):** Lưu vết định danh sinh viên, mã lớp học phần, dấu thời gian và kết quả đăng ký để phục vụ tra soát hậu kiểm.
  2. **Nhánh 2 — Cập nhật kết quả & Thời khóa biểu cá nhân (`F08`):** Đồng bộ danh sách lớp `REGISTERED`, tổng số tín chỉ hiện tại và lưới Thời khóa biểu tuần.
* **Điểm kết thúc rõ ràng:** Mọi nhánh thất bại hoặc hủy thao tác đều dừng sạch sẽ mà không sinh ra phiếu đăng ký hợp lệ hay làm sai lệch sĩ số lớp.

---

## 2. Biểu đồ Máy Trạng thái (`State Machine Diagram`) cho Các Thực thể Lõi

### 2.1. Vòng đời của `Registration` (`RegistrationStatus`)

![State Machine Registration](../../renders/lab-04/state-phieu-dang-ky.png)
*Hình 4.4. Biểu đồ máy trạng thái mô tả vòng đời của `Registration` (mã nguồn: [state-phieu-dang-ky.puml](../../diagrams/lab-04/state-phieu-dang-ky.puml)).*

### 2.2. Vòng đời của `ClassSection` (`SectionStatus`)

![State Machine ClassSection](../../renders/lab-04/state-lop-hoc-phan.png)
*Hình 4.5. Biểu đồ máy trạng thái mô tả vòng đời của `ClassSection` (mã nguồn: [state-lop-hoc-phan.puml](../../diagrams/lab-04/state-lop-hoc-phan.puml)).*

### 2.3. Vòng đời của `RegistrationPeriod` (`PeriodStatus`)

![State Machine RegistrationPeriod](../../renders/lab-04/state-dot-dang-ky.png)
*Hình 4.6. Biểu đồ máy trạng thái mô tả vòng đời của `RegistrationPeriod` (mã nguồn: [state-dot-dang-ky.puml](../../diagrams/lab-04/state-dot-dang-ky.puml)).*

### 2.4. Đặc tả Sự kiện Chuyển Trạng thái và Các Quy tắc Kiểm soát Vòng đời

**Bảng 4.3.** Đặc tả chuyển trạng thái (`State Transition Table`) của 3 thực thể lõi:

| Thực thể | Chuyển đổi trạng thái | Sự kiện kích hoạt (`Trigger`) & Tác nhân | Điều kiện bảo vệ (`Guard Condition`) | Tác động kèm theo (`Action`) |
| :--- | :--- | :--- | :--- | :--- |
| `Registration` | `[*]` $\rightarrow$ `REGISTERED` | `registerSection()` (`Sinh viên`) | Thỏa mãn `QT01`–`QT06` và giữ chỗ nguyên tử thành công | Khởi tạo phiếu, ghi nhận `registeredAt` |
| `Registration` | `REGISTERED` $\rightarrow$ `DROPPED` | `dropSection()` / `switchSection()` (`Sinh viên`) | `period.isOpen(now) == true` (`QT01`) | Gọi `markAsDropped()`, giảm sĩ số lớp cũ (`QT07`) |
| `Registration` | `REGISTERED` $\rightarrow$ `CANCELLED` | `closeSectionAndCancelRegistrations()` (`Cán bộ Phòng Đào tạo`) | Đợt ở trạng thái `CLOSED` và lớp bị quyết định đóng (`UC09`) | Gọi `markAsCancelledByAdmin()` hàng loạt |
| `Registration` | `REGISTERED` $\rightarrow$ `[*]` *(khóa chỉ đọc)* | `finalizePeriod()` (`Cán bộ Phòng Đào tạo`) | Đợt chuyển `FINALIZED` (`UC09`) | Cố định phiếu ở chế độ chỉ đọc để xuất danh sách chính thức theo `QT08` |
| `ClassSection` | `OPEN` $\rightarrow$ `CONFIRMED` | Chốt đợt / `confirmSectionKeepOpen()` (`Cán bộ Phòng Đào tạo`) | Đạt `enrolledCount >= minSlots` hoặc được cán bộ phê duyệt giữ mở (`UC09`) | Gọi `confirmOpen()`, lưu vết phê duyệt (`NFR07`) |
| `ClassSection` | `OPEN` $\rightarrow$ `CANCELLED` | `closeSectionAndCancelRegistrations()` (`Cán bộ Phòng Đào tạo`) | `isUnderEnrolled() == true` và đợt đã `CLOSED` (`UC09`) | Gọi `cancelSection()`, hủy toàn bộ phiếu `REGISTERED` thuộc lớp |
| `RegistrationPeriod` | `DRAFT` $\rightarrow$ `OPEN` | Thời gian hệ thống / kích hoạt mở (`Hệ thống` / `Cán bộ Phòng Đào tạo`) | `openAt <= now <= closeAt` | Mở cổng tiếp nhận `UC02`, `UC04` |
| `RegistrationPeriod` | `OPEN` $\rightarrow$ `CLOSED` | Hết hạn hoặc `closePeriod()` (`Hệ thống` / `Cán bộ Phòng Đào tạo`) | `now > closeAt` hoặc đóng thủ công | Chặn mọi thao tác đăng ký/rút/đổi lớp của sinh viên |
| `RegistrationPeriod` | `CLOSED` $\rightarrow$ `FINALIZED` | `finalizePeriodAndExportRosters()` (`Cán bộ Phòng Đào tạo`) | Không còn lớp thiếu sĩ số chưa được phê duyệt đóng/mở (`UC09`) | Gọi `finalizePeriod()`, khóa dữ liệu chỉ đọc (`QT08`) |

---

## 3. Kiểm tra Nhất quán Mô hình & Thiết kế Phương thức Chi tiết (`Method Design`)

### 3.1. Kiểm tra Tính nhất quán giữa Mô hình Chức năng – Cấu trúc – Hành vi

**Bảng 4.4.** Đối chiếu tính nhất quán giữa 3 góc nhìn mô hình (`Lab 02` – `Lab 03` – `Lab 04`):

| Thành phần Hành vi (`Lab 04`) | Thành phần Cấu trúc (`Lab 03`) | Thành phần Chức năng (`Lab 02`) | Minh chứng ánh xạ cụ thể trong hệ thống |
| :--- | :--- | :--- | :--- |
| **Participant** | Design Class / Interface | Actor & System Boundary | 10/10 đối tượng trên *Hình 4.1* và *Hình 4.2* ánh xạ trực tiếp từ Lab 03 (`Student`, `RegistrationPage`, `RegistrationController`, `RuleValidationService`, `IRegistrationRule`, 4 `I*Repository`, `Registration`). |
| **Sequence Message** | Method / Operation | Bước xử lý trong Main & Alternative Flows | 100% thông điệp (`onSubmitRegister`, `registerSection`, `validateRegistration`, `validate`, `atomicIncrementEnrollment`, `save`...) đều tồn tại đúng chữ ký phương thức trong `Design Class Diagram`. |
| **State & Transition** | Thuộc tính `status` (`Enum`) & Ràng buộc `CHECK` | Quy tắc nghiệp vụ vòng đời (`QT01`, `QT07`, `QT08`) | Ba bộ trạng thái khớp từng giá trị với `RegistrationStatus` (`REGISTERED`, `DROPPED`, `CANCELLED`), `SectionStatus` (`OPEN`, `CONFIRMED`, `CANCELLED`) và `PeriodStatus` (`DRAFT`, `OPEN`, `CLOSED`, `FINALIZED`). |
| **Activity & Decision** | Tầng `Service` & `Repository` | Luồng công việc `UC02` & Quy tắc `QT01`–`QT06` | Hai cổng quyết định trên `Activity Diagram` tương ứng trực tiếp với hai khối `alt` trên `Sequence Diagram` (kiểm tra quy chế học vụ và cập nhật sĩ số nguyên tử), đồng thời khối `Fork/Join` bao phủ hậu xử lý `NFR07` và `F08`. |

### 3.2. Thiết kế Chi tiết các Phương thức Lõi (`Method Design`)

#### 1. Phương thức `RegistrationController.registerSection()`

| Hạng mục | Nội dung đặc tả chi tiết |
| :--- | :--- |
| **Chữ ký phương thức** | `+ registerSection(studentId: String, sectionId: String, periodId: String): ActionResult` |
| **Trách nhiệm (`Responsibility`)** | Điều phối trọn vẹn một giao dịch đăng ký lớp học phần: nạp dữ liệu ngữ cảnh, kích hoạt kiểm tra 6 quy chế học vụ (`QT01`–`QT06`), giữ chỗ nguyên tử, khởi tạo và lưu phiếu đăng ký mới kèm ghi nhận nhật ký kiểm toán (`NFR07`). |
| **Tham số đầu vào (`Parameters`)** | `studentId`: mã định danh sinh viên; `sectionId`: mã lớp học phần mục tiêu; `periodId`: mã đợt đăng ký hiện hành. |
| **Giá trị trả về (`Return Value`)** | Đối tượng `ActionResult(success: boolean, code: String, message: String, data: Registration)` phản hồi cho `RegistrationPage`. |
| **Tiền điều kiện (`Preconditions`)** | Các chuỗi `studentId`, `sectionId`, `periodId` khác `null`/rỗng; sinh viên đã xác thực hợp lệ trên màn hình đăng ký học phần. |
| **Hậu điều kiện (`Postconditions`)** | **Thành công:** `enrolled_count` của lớp tăng thêm `1`; một bản ghi `Registration` trạng thái `REGISTERED` được lưu bền vững vào CSDL và ghi `Audit Log`.<br>**Thất bại:** Dữ liệu sĩ số và bảng đăng ký không bị thay đổi (*rollback* toàn bộ nếu xảy ra lỗi ghi). |

**Thuật toán xử lý:**

```text
METHOD registerSection(studentId, sectionId, periodId):
1. Kiểm tra tính hợp lệ đầu vào (studentId, sectionId, periodId không null/rỗng).
2. Nạp dữ liệu ngữ cảnh qua các Repository:
   period              <- periodRepo.findById(periodId)
   student             <- studentRepo.findById(studentId)   // kèm academicRecords
   targetSection       <- sectionRepo.findById(sectionId)   // kèm course & scheduleSlots
   IF period == null OR student == null OR targetSection == null:
       RETURN ActionResult(false, "ERR_NOT_FOUND", "Dữ liệu đăng ký không tồn tại", null)
   activeRegistrations <- regRepo.findActiveByStudentAndPeriod(studentId, periodId)
3. Đóng gói ngữ cảnh:
   ctx <- new ValidationContext(student, period, targetSection, null, activeRegistrations, LocalDateTime.now())
4. Kiểm tra toàn bộ quy chế học vụ (QT01 - QT06):
   result <- ruleService.validateRegistration(ctx)
   IF result.valid == false:
       RETURN ActionResult(false, result.errorCode, result.message, null)
5. Bắt đầu giao dịch CSDL (BEGIN TRANSACTION):
   updated <- sectionRepo.atomicIncrementEnrollment(sectionId)
   IF updated == false:
       ROLLBACK TRANSACTION
       RETURN ActionResult(false, "QT05", "Lớp học phần đã hết chỗ", null)
   newReg   <- new Registration(generateId(), student, targetSection, LocalDateTime.now(), REGISTERED)
   savedReg <- regRepo.save(newReg)
   COMMIT TRANSACTION
6. Hậu xử lý & phản hồi:
   auditLog.record("REGISTER_SECTION", studentId, sectionId, savedReg.getRegistrationId())  // NFR07
   RETURN ActionResult(true, "SUCCESS", "Đăng ký lớp học phần thành công", savedReg)
```

*(Ghi chú: Lời gọi khởi tạo đầy đủ `new Registration(generateId(), student, targetSection, LocalDateTime.now(), REGISTERED)` tự sinh mã định danh `registrationId` và dấu thời gian `registeredAt`, tương ứng với dạng viết gọn `new(student, targetSection, REGISTERED)` trên Sequence/Communication Diagram và Bảng 4.2.)*

**Xử lý ngoại lệ:**
* Bắt `DuplicateKeyException` từ ràng buộc `uq_registrations_active_student_section` (trường hợp sinh viên gửi đúp hai yêu cầu giống hệt nhau trong cùng mili-giây) $\rightarrow$ `ROLLBACK` giao dịch (hoàn tác bước tăng sĩ số) và trả về mã `"QT06"`.
* Bắt `DataAccessException` / lỗi kết nối CSDL $\rightarrow$ `ROLLBACK` giao dịch, ghi nhật ký lỗi hệ thống và trả về mã `"ERR_SYSTEM"` để không lộ thông tin nội bộ ra giao diện.

---

#### 2. Phương thức `RuleValidationService.validateRegistration()`

| Hạng mục | Nội dung đặc tả chi tiết |
| :--- | :--- |
| **Chữ ký phương thức** | `+ validateRegistration(ctx: ValidationContext): ValidationResult` |
| **Trách nhiệm (`Responsibility`)** | Thực thi lần lượt toàn bộ tập quy chế đăng ký `registrationRules` (`QT01`–`QT06`) theo cơ chế đa hình `IRegistrationRule` và áp dụng chiến lược dừng sớm (*Fail-Fast*) khi phát hiện vi phạm đầu tiên. |
| **Tham số đầu vào (`Parameters`)** | `ctx`: đối tượng `ValidationContext` chứa đầy đủ ảnh chụp dữ liệu (`student`, `period`, `targetSection`, `previousSection`, `activeRegistrations`, `requestedAt`). |
| **Giá trị trả về (`Return Value`)** | `ValidationResult(valid: boolean, errorCode: String, message: String)` — trả về `valid = true` nếu vượt qua toàn bộ 6 quy chế, hoặc trả ngay mã quy chế bị vi phạm đầu tiên (`"QT01"` … `"QT06"`). |
| **Tiền điều kiện (`Preconditions`)** | `ctx` khác `null` với các trường bắt buộc đã được nạp đủ; danh sách `registrationRules` đã được đăng ký các quy chế theo thứ tự ưu tiên (`QT01` $\rightarrow$ `QT06` $\rightarrow$ `QT02` $\rightarrow$ `QT03` $\rightarrow$ `QT04` $\rightarrow$ `QT05`). |
| **Hậu điều kiện (`Postconditions`)** | Không làm thay đổi trạng thái của bất kỳ thực thể miền nào trong `ctx` (thuần túy đọc và kiểm tra — *Side-Effect Free*). |

**Thuật toán xử lý (`Processing Logic`):**

```text
METHOD validateRegistration(ctx):
1. IF ctx == null OR ctx.period == null OR ctx.student == null OR ctx.targetSection == null:
       THROW IllegalArgumentException("ValidationContext thiếu dữ liệu bắt buộc")
2. FOR EACH rule IN this.registrationRules:
       res <- rule.validate(ctx)
       IF res.valid == false:
           RETURN ValidationResult(false, rule.getRuleCode(), res.message)
3. RETURN ValidationResult(true, "OK", "Hợp lệ mọi quy chế học vụ")
```

**Xử lý ngoại lệ (`Exception & Error Handling`):**
* Nếu `ctx` thiếu thành phần bắt buộc (ví dụ `RegistrationPeriod == null`), ném `IllegalArgumentException` để ngăn lỗi `NullPointerException` rò rỉ từ bên trong từng lớp Rule.
* Khi nhà trường bổ sung quy chế mới qua `registerRule(rule)`, phương thức `validateRegistration()` tự động bao phủ mà không cần sửa đổi thân hàm (tuân thủ nguyên lý **OCP** — `NFR06`).

---

#### 3. Phương thức `ClassSection.hasScheduleConflict()`

| Hạng mục | Nội dung đặc tả chi tiết |
| :--- | :--- |
| **Chữ ký phương thức** | `+ hasScheduleConflict(other: ClassSection): boolean` |
| **Trách nhiệm (`Responsibility`)** | Kiểm tra xem lớp học phần hiện tại có bị trùng khung giờ học với một lớp học phần khác hay không (thực thi trực tiếp nguyên lý *Information Expert* cho `ScheduleConflictRule` — `QT04`). |
| **Tham số đầu vào (`Parameters`)** | `other`: đối tượng `ClassSection` cần so sánh (thuộc danh sách các lớp sinh viên đã đăng ký ở trạng thái `REGISTERED`). |
| **Giá trị trả về (`Return Value`)** | `true` nếu tồn tại ít nhất một cặp buổi học (`ScheduleSlot`) giữa hai lớp bị giao nhau về thứ, tiết học và tuần học; `false` nếu hoàn toàn không xung đột. |
| **Tiền điều kiện (`Preconditions`)** | Danh sách `scheduleSlots` của cả lớp hiện tại và lớp `other` đã được nạp đầy đủ (mỗi buổi có `startPeriod <= endPeriod`). |
| **Hậu điều kiện (`Postconditions`)** | Trả về kết quả `boolean` chính xác; trạng thái của hai đối tượng `ClassSection` và các `ScheduleSlot` bên trong không thay đổi. |

**Thuật toán xử lý (`Processing Logic`):**

```text
METHOD ClassSection.hasScheduleConflict(other):
1. IF other == null OR this.scheduleSlots.isEmpty() OR other.scheduleSlots.isEmpty():
       RETURN false
2. FOR EACH slotA IN this.scheduleSlots:
       FOR EACH slotB IN other.scheduleSlots:
           IF slotA.conflictsWith(slotB) == true:
               RETURN true
3. RETURN false

// Phép kiểm tra giao khung giờ trên Value Object ScheduleSlot:
METHOD ScheduleSlot.conflictsWith(other):
1. IF this.dayOfWeek != other.dayOfWeek:
       RETURN false
2. periodOverlap <- (this.startPeriod <= other.endPeriod)
                AND (other.startPeriod <= this.endPeriod)
   IF NOT periodOverlap:
       RETURN false
3. weeksA <- parseWeekSet(this.weekPattern)   // VD: "25-32,34" -> {25..32, 34}
   weeksB <- parseWeekSet(other.weekPattern)
   RETURN NOT intersection(weeksA, weeksB).isEmpty()
```

**Xử lý ngoại lệ (`Exception & Error Handling`):**
* Nếu chuỗi `weekPattern` bị sai định dạng (không khớp mẫu số/khoảng `a-b`), hàm phụ trợ `parseWeekSet()` ném `InvalidScheduleFormatException` và ghi cảnh báo dữ liệu học vụ thay vì bỏ qua âm thầm gây xếp trùng lịch cho sinh viên.

---

#### 4. Phương thức `SqlSectionRepository.atomicIncrementEnrollment()`

| Hạng mục | Nội dung đặc tả chi tiết |
| :--- | :--- |
| **Chữ ký phương thức** | `+ atomicIncrementEnrollment(sectionId: String): boolean` |
| **Trách nhiệm (`Responsibility`)** | Tăng `enrolled_count` lên `1` đơn vị một cách nguyên tử trực tiếp tại tầng cơ sở dữ liệu với điều kiện lớp đang mở và còn chỗ trống, triệt tiêu lỗi tranh chấp đồng thời (*Race Condition* — `QT05`). |
| **Tham số đầu vào (`Parameters`)** | `sectionId`: mã lớp học phần cần giữ chỗ. |
| **Giá trị trả về (`Return Value`)** | `true` nếu cập nhật thành công đúng `1` bản ghi (giữ chỗ thành công); `false` nếu không có bản ghi nào được cập nhật (lớp vừa hết chỗ hoặc đã bị đóng). |
| **Tiền điều kiện (`Preconditions`)** | Kết nối CSDL từ `dataSource` hoạt động và đang nằm trong cùng một giao dịch (`Transaction`) với bước lưu `Registration`. |
| **Hậu điều kiện (`Postconditions`)** | Nếu trả về `true`, `enrolled_count` tăng thêm `1` và luôn thỏa bất biến `enrolled_count <= max_slots`; nếu trả về `false`, giá trị trong bảng `class_sections` giữ nguyên. |

**Thuật toán và câu lệnh SQL thực thi:**

```sql
UPDATE class_sections
SET    enrolled_count = enrolled_count + 1
WHERE  section_id = :sectionId
  AND  status = 'OPEN'
  AND  enrolled_count < max_slots;
```

```text
METHOD atomicIncrementEnrollment(sectionId):
1. Chuẩn bị câu lệnh PreparedStatement với tham số :sectionId (chống SQL Injection).
2. Thực thi câu lệnh UPDATE trên kết nối giao dịch hiện tại:
   affectedRows <- preparedStatement.executeUpdate()
   // Hệ quản trị CSDL tự động khóa mức dòng (Row-Level Exclusive Lock)
   // trên bản ghi section_id trong suốt thời gian câu lệnh thực thi.
3. RETURN (affectedRows == 1)
```

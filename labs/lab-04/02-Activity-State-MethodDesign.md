# Lab 04 — Phần 2: Activity Diagram, State Machine Diagram & Method Design

* **Thành viên phụ trách:** **TV2** *(Nhánh GitHub: `feat/tv2-lab04-activity-state`)*
* **Hợp đồng bắt buộc:** [Hợp đồng Thiết kế Lab 04–05](../../docs/hop-dong-thiet-ke-lab04-lab05.md) · [Lab 03 — Phần B](../lab-03/02-ThietKeLop-va-CongTac.md) · [Đề bài Lab 04](../../docs/specs/Lab04_Behaviour_Analysis.md)
* **Ánh xạ Báo cáo:** Nguồn trực tiếp cho **Mục 4.2 (`Activity Diagram`)**, **Mục 4.4 (`State Machine Diagram`)**, **Mục 4.5 (`Method Design`)** trong Chương 4 (và **Chương 6** tại [chuong-6-ket-luan.md](../../report/chuong-6-ket-luan.md)).
* **File PlantUML & Ảnh thuộc quyền sở hữu TV2:**
  * `diagrams/lab-04/uc02-dang-ky-activity.puml` $\rightarrow$ `renders/lab-04/uc02-dang-ky-activity.png`
  * `diagrams/lab-04/state-lop-hoc-phan.puml` $\rightarrow$ `renders/lab-04/state-lop-hoc-phan.png`
  * `diagrams/lab-04/state-phieu-dang-ky.puml` $\rightarrow$ `renders/lab-04/state-phieu-dang-ky.png`

---

## 1. Activity Diagram (Swimlanes & Fork/Join) — `UC02: Đăng ký lớp học phần`

> **Hướng dẫn điền (TV2):** Hoàn thiện [uc02-dang-ky-activity.puml](../../diagrams/lab-04/uc02-dang-ky-activity.puml) với **3 Swimlanes** (`Sinh viên` | `Hệ thống / Bộ kiểm tra quy chế` | `CSDL`), các `Decision Nodes` cho `QT01`–`QT06`, cập nhật nguyên tử `QT05` tại làn `CSDL`, và khối `Fork/Join` cho 2 nhánh hậu xử lý sau commit: **(a)** Ghi `Audit Log` (`NFR07`) và **(b)** Cập nhật Thời khóa biểu (`F08`) + hiển thị kết quả trên `RegistrationPage`.

![Activity Diagram UC02](../../renders/lab-04/uc02-dang-ky-activity.png)
*Hình 4.1. Biểu đồ hoạt động (Activity Diagram Swimlanes) cho Use Case `UC02` — Đăng ký lớp học phần (mã nguồn: [uc02-dang-ky-activity.puml](../../diagrams/lab-04/uc02-dang-ky-activity.puml)).*

### Giải thích Luồng hoạt động & Nhánh song song (`Fork/Join`)

* *(TODO: Mô tả ngắn gọn vai trò từng Swimlane, điểm rẽ nhánh thất bại trả mã lỗi `errorCode` chuẩn và giải thích tại sao dùng `Fork/Join` sau bước commit giao dịch.)*

---

## 2. State Machine Diagram & State Transition Table

> **Hướng dẫn điền (TV2):** Dùng đúng các Enum trạng thái đã khóa ở Lab 03:
> * `SectionStatus`: `OPEN`, `CONFIRMED`, `CANCELLED`
> * `RegistrationStatus`: `REGISTERED`, `DROPPED`, `CANCELLED`

### 2.1. Vòng đời đối tượng `ClassSection`

![State Machine ClassSection](../../renders/lab-04/state-lop-hoc-phan.png)
*Hình 4.4. Biểu đồ trạng thái (State Machine Diagram) của đối tượng `ClassSection` (mã nguồn: [state-lop-hoc-phan.puml](../../diagrams/lab-04/state-lop-hoc-phan.puml)).*

| Trạng thái nguồn (`Source`) | Sự kiện kích hoạt (`Trigger`) | Điều kiện canh (`Guard`) | Hành động (`Action`) | Trạng thái đích (`Target`) |
| :--- | :--- | :--- | :--- | :--- |
| `[*]` *(Khởi tạo)* | `addNewSection()` (`UC07`) | Đợt ở trạng thái `DRAFT` hoặc `OPEN` | Khởi tạo `enrolledCount = 0`, `status = OPEN` | **`OPEN`** |
| **`OPEN`** | `registerSection()` (`UC02`) | `enrolledCount < maxSlots` | `atomicIncrementEnrollment()` (`+1`) | **`OPEN`** *(nội tại)* |
| **`OPEN`** | `dropSection()` (`UC04`) | `enrolledCount > 0` và `period.isOpen()` | `atomicDecrementEnrollment()` (`-1`) | **`OPEN`** *(nội tại)* |
| **`OPEN`** | `decideUnderEnrolledSection(..., keepOpen=true)` / `finalizeRegistrationPeriod()` (`UC09`) | *(TODO: Bổ sung điều kiện đủ sĩ số `enrolledCount >= minSlots` hoặc Cán bộ Phòng Đào tạo xác nhận giữ mở)* | `confirmOpen()` | **`CONFIRMED`** |
| **`OPEN`** | `decideUnderEnrolledSection(..., keepOpen=false)` (`UC09`) | `enrolledCount < minSlots` | `cancelSection()`, `batchUpdateStatusBySection(..., CANCELLED)` | **`CANCELLED`** |

### 2.2. Vòng đời đối tượng `Registration`

![State Machine Registration](../../renders/lab-04/state-phieu-dang-ky.png)
*Hình 4.5. Biểu đồ trạng thái (State Machine Diagram) của đối tượng `Registration` (mã nguồn: [state-phieu-dang-ky.puml](../../diagrams/lab-04/state-phieu-dang-ky.puml)).*

| Trạng thái nguồn (`Source`) | Sự kiện kích hoạt (`Trigger`) | Điều kiện canh (`Guard`) | Hành động (`Action`) | Trạng thái đích (`Target`) |
| :--- | :--- | :--- | :--- | :--- |
| `[*]` *(Khởi tạo)* | `registerSection()` / `switchSection()` | `ValidationResult.valid == true` và giữ chỗ thành công | `new Registration(student, section, REGISTERED)`, `save()` | **`REGISTERED`** |
| **`REGISTERED`** | `dropSection()` / `switchSection()` (`UC04`) | `period.isOpen()` và đạt `QT03` (`minCredits`) | `markAsDropped()`, `atomicDecrementEnrollment()` | **`DROPPED`** |
| **`REGISTERED`** | `closeSectionAndCancelRegistrations()` (`UC09`) | Lớp bị hủy do thiếu sĩ số (`enrolledCount < minSlots`) | `markAsCancelledByAdmin()` | **`CANCELLED`** |

---

## 3. Chuyển tiếp sang `Method Design` (4 Phương thức Lõi)

> **Hướng dẫn điền (TV2):** Mỗi phương thức phải trình bày đủ **5 thành phần bắt buộc** theo `Lab04_Behaviour_Analysis.md` Mục 10: (1) `Responsibility`, (2) `Parameters`, (3) `Return Value`, (4) `Preconditions / Postconditions`, (5) `Algorithm / Pseudocode` (dùng đúng mã lỗi `errorCode` trong Hợp đồng Pha 0).

### 3.1. `RegistrationController.registerSection(studentId, sectionId, periodId)`

1. **Responsibility:** *(TODO: Điều phối quy trình đăng ký lớp học phần `UC02` từ lúc nạp ngữ cảnh, kiểm tra quy chế đến thực thi giao dịch nguyên tử và ghi nhận kết quả.)*
2. **Parameters:** `studentId: String`, `sectionId: String`, `periodId: String`
3. **Return Value:** `ActionResult` *(chứa `success`, `message`, `data: Registration` hoặc `errorCode`)*
4. **Preconditions / Postconditions:**
   * *Pre:* *(TODO)*
   * *Post:* *(TODO)*
5. **Algorithm / Logic:**
   ```text
   // TODO: Pseudocode từng bước khớp Sequence Diagram và bảng errorCode chuẩn
   ```

### 3.2. `RuleValidationService.validateRegistration(context)`

1. **Responsibility:** *(TODO: Duyệt lần lượt 6 chiến lược `IRegistrationRule` theo thứ tự `QT01 -> QT06 -> QT02 -> QT03 -> QT04 -> QT05`.)*
2. **Parameters:** `context: ValidationContext`
3. **Return Value:** `ValidationResult(valid: boolean, errorCode: String, message: String)`
4. **Preconditions / Postconditions:**
   * *Pre:* *(TODO)*
   * *Post:* *(TODO)*
5. **Algorithm / Logic:**
   ```text
   // TODO: Vòng lặp kiểm tra từng rule, fail-fast trả về ValidationResult ngay khi gặp vi phạm đầu tiên
   ```

### 3.3. `ISectionRepository.atomicIncrementEnrollment(sectionId)`

1. **Responsibility:** *(TODO: Tăng `enrolledCount` lên `1` một cách nguyên tử ở tầng CSDL để chống race condition theo `QT05`.)*
2. **Parameters:** `sectionId: String`
3. **Return Value:** `boolean` (`true` nếu cập nhật được 1 dòng, `false` nếu lớp đã đầy hoặc không còn mở)
4. **Preconditions / Postconditions:**
   * *Pre:* *(TODO)*
   * *Post:* *(TODO)*
5. **Algorithm / Logic:**
   ```sql
   -- TODO: UPDATE class_section SET enrolled_count = enrolled_count + 1
   -- WHERE section_id = :sectionId AND status = 'OPEN' AND enrolled_count < max_slots;
   ```

### 3.4. `RegistrationController.switchSection(studentId, oldSectionId, newSectionId, periodId)`

1. **Responsibility:** *(TODO: Điều phối đổi từ lớp A sang lớp B cùng học phần (`UC04`, `QT07`) trong một giao dịch ACID bảo đảm nếu lớp B thất bại thì giữ nguyên lớp A.)*
2. **Parameters:** `studentId: String`, `oldSectionId: String`, `newSectionId: String`, `periodId: String`
3. **Return Value:** `ActionResult`
4. **Preconditions / Postconditions:**
   * *Pre:* *(TODO)*
   * *Post:* *(TODO)*
5. **Algorithm / Logic:**
   ```text
   // TODO: Mở transaction -> kiểm tra QT01 & quy chế cho newSectionId (loại trừ oldSection khỏi activeRegistrations)
   // -> atomicIncrementEnrollment(newSectionId) -> markAsDropped(oldRegistration) -> atomicDecrementEnrollment(oldSectionId)
   // -> new Registration(newSectionId) -> commit (rollback toàn bộ nếu bất kỳ bước nào lỗi)
   ```

# Lab 04 — Phân tích Hành vi Hệ thống (Behaviour Analysis)

* **Trạng thái:** Đã hoàn thành đầy đủ (`5/5` sản phẩm hành vi + `Method Design` + `6` sơ đồ PlantUML đồng bộ 100% với Lab 03).
* **Tài liệu nguồn chuẩn:** [Bối cảnh, Phạm vi và Quy ước Chuẩn](../../docs/boi-canh-va-pham-vi.md)
* **Đề bài & slide hướng dẫn:** [Lab04_Behaviour_Analysis.md](../../docs/specs/Lab04_Behaviour_Analysis.md)
* **Thư mục sơ đồ PlantUML:** [diagrams/lab-04/](../../diagrams/lab-04/)

## Đầu vào kế thừa

* Use Case **Đăng ký lớp học phần (`UC02`)** và **Hủy/Đổi lớp học phần (`UC04`)** từ [Lab 02](../../labs/lab-02/02-MoHinhYeuCau.md).
* `Analysis Class Diagram`, `Design Class Diagram` và trách nhiệm/phương thức các lớp từ [Lab 03 — Phần B](../../labs/lab-03/02-ThietKeLop-va-CongTac.md).

## Tài liệu Đầu ra của Lab 04

1. [01-KichBan-Sequence-Communication.md](01-KichBan-Sequence-Communication.md): `Use Case Scenario (UC02)` (Main + 6 luồng ngoại lệ `E1`–`E6`), `Sequence Diagram`, bảng đối chiếu 11 thông điệp với Lab 03 và `Communication Diagram` đánh số phân cấp `1` $\rightarrow$ `1.1.8`.
2. [02-Activity-State-MethodDesign.md](02-Activity-State-MethodDesign.md): `Activity Diagram` (2 Swimlanes + `Fork/Join`), 3 `State Machine Diagrams` (`Registration`, `ClassSection`, `RegistrationPeriod`) kèm `State Transition Table`, Bảng đối chiếu nhất quán 3 góc nhìn và `Method Design` chi tiết cho 4 phương thức lõi.

## Checklist 05 Sản phẩm Bắt buộc (theo `Lab04_Behaviour_Analysis.md`)

- [x] **1. Use Case Scenario** phân rã từng bước (`Main Success Scenario` 10 bước + 6 nhánh `Alternative/Exception Flows` theo `QT01`–`QT08` và `NFR02`, `NFR07`).
- [x] **2. Sequence Diagram** ([uc02-dang-ky-sequence.puml](../../diagrams/lab-04/uc02-dang-ky-sequence.puml)): thể hiện rõ 10 Lifelines, Activation, `group`/`loop`/`alt` kiểm tra `QT01`–`QT06` và khóa slot `QT05`; kèm Bảng 4.2 đối chiếu 1-1 `Sequence Message <-> Lab 03 Operation`.
- [x] **3. Communication Diagram** ([uc02-dang-ky-communication.puml](../../diagrams/lab-04/uc02-dang-ky-communication.puml)): sử dụng cùng tập 10 đối tượng và 11 thông điệp với Sequence Diagram, đánh số thứ tự phân cấp `1` $\rightarrow$ `1.1.8`.
- [x] **4. Activity Diagram (Swimlanes)** ([uc02-dang-ky-activity.puml](../../diagrams/lab-04/uc02-dang-ky-activity.puml)): phân làn rõ trách nhiệm (`Sinh viên`, `Hệ thống`), có 2 `Decision Nodes` (`QT01`–`QT06`, `QT05`), vòng lặp chọn lại và khối xử lý song song `Fork/Join` (`Audit Log` `NFR07` + cập nhật TKB `F08`).
- [x] **5. State Machine Diagram**: mô hình hóa vòng đời 3 thực thể lõi **`Registration`** ([state-phieu-dang-ky.puml](../../diagrams/lab-04/state-phieu-dang-ky.puml)), **`ClassSection`** ([state-lop-hoc-phan.puml](../../diagrams/lab-04/state-lop-hoc-phan.puml)) và **`RegistrationPeriod`** ([state-dot-dang-ky.puml](../../diagrams/lab-04/state-dot-dang-ky.puml)) kèm **State Transition Table** (`Bảng 4.3`).
- [x] **Chuyển tiếp Method Design** *(Mục 10 của spec)*: đặc tả đầy đủ 5 hạng mục (`Responsibility`, `Parameters`, `Return Value`, `Pre/Postconditions`, `Algorithm/SQL & Exception Handling`) cho 4 phương thức trọng tâm (`RegistrationController.registerSection()`, `RuleValidationService.validateRegistration()`, `ClassSection.hasScheduleConflict()`, `SqlSectionRepository.atomicIncrementEnrollment()`).

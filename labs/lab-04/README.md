# Lab 04 — Phân tích Hành vi Hệ thống (Behaviour Analysis)

* **Trạng thái:** Khung chuẩn bị (chưa soạn nội dung chi tiết).
* **Tài liệu nguồn chuẩn:** [Bối cảnh, Phạm vi và Quy ước Chuẩn](../../docs/boi-canh-va-pham-vi.md)
* **Đề bài & slide hướng dẫn:** [Lab04_Behaviour_Analysis.md](../../docs/specs/Lab04_Behaviour_Analysis.md)
* **Thư mục sơ đồ PlantUML:** [diagrams/lab-04/](../../diagrams/lab-04/)

## Đầu vào kế thừa

* Use Case **Đăng ký lớp học phần** (và **Hủy/Đổi lớp học phần**) từ Lab 02.
* `Analysis Class Diagram`, `Design Class Diagram` và trách nhiệm/phương thức các lớp từ Lab 03.

## Checklist 05 sản phẩm bắt buộc (theo `Lab04_Behaviour_Analysis.md`)

- [ ] **1. Use Case Scenario** phân rã từng bước (Main Success Scenario + Alternative/Exception Flows theo `QT01`–`QT08`).
- [ ] **2. Sequence Diagram** (PlantUML trong `diagrams/lab-04/`): thể hiện rõ Lifeline, Activation, `alt`/`opt` kiểm tra điều kiện và khóa slot; kèm bảng đối chiếu `Sequence Message <-> Operation` với Lab 03.
- [ ] **3. Communication Diagram**: sử dụng cùng tập Objects & Messages với Sequence Diagram, đánh số thứ tự phân cấp.
- [ ] **4. Activity Diagram (Swimlanes)**: phân làn rõ trách nhiệm (`Sinh viên`, `Hệ thống / Bộ kiểm tra quy chế`, `CSDL`), có Decision Nodes và nhánh xử lý song song (`Fork/Join`) nếu phù hợp.
- [ ] **5. State Machine Diagram**: mô hình hóa vòng đời đối tượng **`ClassSection`** (và/hoặc **`Registration`**) kèm **State Transition Table** (`Trạng thái nguồn | Trigger | Guard | Action | Trạng thái đích`).
- [ ] **Chuyển tiếp Method Design** *(Mục 10 của spec)*: đặc tả 5 nội dung cho các phương thức trọng tâm (`Responsibility`, `Parameters`, `Return Value`, `Pre/Postconditions`, `Algorithm/Logic`).

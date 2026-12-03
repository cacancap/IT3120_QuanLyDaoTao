# Lab 03 — Phân tích Miền và Thiết kế Lớp (Structural Analysis & Class Design)

* **Trạng thái:** Khung chuẩn bị (chưa soạn nội dung chi tiết).
* **Tài liệu nguồn chuẩn:** [Bối cảnh, Phạm vi và Quy ước Chuẩn](../../docs/boi-canh-va-pham-vi.md)
* **Đề bài & slide hướng dẫn:** [Lab03_OOAD.md](../../docs/specs/Lab03_OOAD.md)
* **Thư mục sơ đồ PlantUML:** [diagrams/lab-03/](../../diagrams/lab-03/)

## Đầu vào kế thừa

* `BR01`–`BR05`, `QT01`–`QT08`, `System Functions F01`–`F14`, và đặc tả 4 Use Case (`UC02`, `UC04`, `UC07`, `UC09`) từ Lab 02 (luồng trọng tâm thiết kế chi tiết: **Đăng ký lớp học phần `UC02`**).

## Checklist đầu ra bắt buộc (theo `Lab03_OOAD.md`)

### Phần A — Structural Analysis (7 bước miền)
- [ ] **Noun & Verb Extraction** và **Từ điển thực thể (Noun Dictionary)**.
- [ ] **Danh mục Domain Concepts & Key Information**.
- [ ] **Concept Map / Domain Model** kèm **Multiplicity** và bản nghĩa quan hệ.
- [ ] **UML Analysis Class Diagram** (`diagrams/lab-03/`).
- [ ] **Object Diagram (Instance Snapshot)** cho 1 kịch bản đăng ký tín chỉ cụ thể.
- [ ] **Bảng đối chiếu `System Functions <-> Domain Concepts`** kiểm tra tính đầy đủ.

### Phần B — Object / Class Design (06 tài liệu bàn giao)
- [ ] **1. Danh sách Design Classes** (áp dụng mô hình BCE + Repository) kèm lý do chuyển đổi từ Analysis Class.
- [ ] **2. Bảng CRC (Class – Responsibility – Collaborators)** hoàn chỉnh.
- [ ] **3. Bảng đặc tả thuộc tính và phương thức chi tiết** (kiểu dữ liệu, tham số, giá trị trả về).
- [ ] **4. Sơ đồ Design Class Diagram phiên bản cuối (UML)** (`diagrams/lab-03/`).
- [ ] **5. Bảng cộng tác lớp cho chức năng `Đăng ký lớp học phần`** (gồm luồng chính và **tối thiểu 2 luồng ngoại lệ** theo `QT01`–`QT06`).
- [ ] **6. Bảng tự đánh giá thiết kế** ($\ge 3$ vấn đề phát hiện, cách điều chỉnh và lý do kỹ thuật) + Checklist 10 tiêu chí.

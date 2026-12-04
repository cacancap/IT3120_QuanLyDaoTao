# Lab 03 — Phân tích Miền và Thiết kế Lớp (Structural Analysis & Class Design)

* **Trạng thái:** Đang thực hiện — **Đã hoàn thành Phần A (Structural Analysis)**; chuẩn bị sang Phần B (Object / Class Design).
* **Tài liệu nguồn chuẩn:** [Bối cảnh, Phạm vi và Quy ước Chuẩn](../../docs/boi-canh-va-pham-vi.md)
* **Đề bài & slide hướng dẫn:** [Lab03_OOAD.md](../../docs/specs/Lab03_OOAD.md)
* **Thư mục sơ đồ PlantUML:** [diagrams/lab-03/](../../diagrams/lab-03/)

## Hồ sơ bàn giao trong thư mục

| Tệp | Nội dung chính | Trạng thái |
| :--- | :--- | :---: |
| [01-PhanTichMien-va-AnalysisClass.md](01-PhanTichMien-va-AnalysisClass.md) | **Phần A — Structural Analysis:** Trích xuất danh/động từ, Từ điển miền (8 Entity/VO + 4 Action), Key Information, Concept Map & 10 Multiplicity, Analysis Class Diagram, Object Snapshot & Đối chiếu `F01`–`F12` | **Hoàn thành** |
| [analysis-class-diagram.puml](../../diagrams/lab-03/analysis-class-diagram.puml) | Sơ đồ PlantUML UML Analysis Class Diagram (8 lớp miền, 10 quan hệ & multiplicity) | **Hoàn thành** |
| [object-diagram-snapshot.puml](../../diagrams/lab-03/object-diagram-snapshot.puml) | Sơ đồ PlantUML Object Diagram minh họa kịch bản SV `20225001` đăng ký lớp `152301` (`IT3120`) | **Hoàn thành** |
| `02-ThietKeLop-va-CongTac.md` | **Phần B — Object / Class Design:** Chuyển đổi Design Classes (4 tầng BCE + Strategy + Repository DIP), CRC, Đặc tả thuộc tính/phương thức, Class Diagrams, Cộng tác lớp & Tự đánh giá thiết kế | Chưa soạn |

## Đầu vào kế thừa

* `BR01`–`BR05`, `QT01`–`QT08`, `System Functions F01`–`F12`, và đặc tả 4 Use Case (`UC02`, `UC04`, `UC07`, `UC09`) từ Lab 02 (2 Primary Actors: `Sinh viên`, `Cán bộ Phòng Đào tạo`; luồng trọng tâm thiết kế chi tiết: **Đăng ký lớp học phần `UC02`**).

## Checklist đầu ra bắt buộc (theo `Lab03_OOAD.md`)

### Phần A — Structural Analysis (7 bước miền)
- [x] **Noun & Verb Extraction** và **Từ điển thực thể (Noun Dictionary)**. *(Tại [01-PhanTichMien-va-AnalysisClass.md](01-PhanTichMien-va-AnalysisClass.md))*
- [x] **Danh mục Domain Concepts & Key Information**. *(Tại [01-PhanTichMien-va-AnalysisClass.md](01-PhanTichMien-va-AnalysisClass.md))*
- [x] **Concept Map / Domain Model** kèm **Multiplicity** và bản nghĩa quan hệ. *(Tại [01-PhanTichMien-va-AnalysisClass.md](01-PhanTichMien-va-AnalysisClass.md))*
- [x] **UML Analysis Class Diagram** ([analysis-class-diagram.puml](../../diagrams/lab-03/analysis-class-diagram.puml)).
- [x] **Object Diagram (Instance Snapshot)** cho 1 kịch bản đăng ký tín chỉ cụ thể ([object-diagram-snapshot.puml](../../diagrams/lab-03/object-diagram-snapshot.puml)).
- [x] **Bảng đối chiếu `System Functions <-> Domain Concepts`** kiểm tra tính đầy đủ (`12/12` `F01`–`F12`). *(Tại [01-PhanTichMien-va-AnalysisClass.md](01-PhanTichMien-va-AnalysisClass.md))*

### Phần B — Object / Class Design (06 tài liệu bàn giao)
- [ ] **1. Danh sách Design Classes** (áp dụng mô hình BCE + Repository) kèm lý do chuyển đổi từ Analysis Class.
- [ ] **2. Bảng CRC (Class – Responsibility – Collaborators)** hoàn chỉnh.
- [ ] **3. Bảng đặc tả thuộc tính và phương thức chi tiết** (kiểu dữ liệu, tham số, giá trị trả về).
- [ ] **4. Sơ đồ Design Class Diagram phiên bản cuối (UML)** (`diagrams/lab-03/`).
- [ ] **5. Bảng cộng tác lớp cho chức năng `Đăng ký lớp học phần`** (gồm luồng chính và **tối thiểu 2 luồng ngoại lệ** theo `QT01`–`QT06`).
- [ ] **6. Bảng tự đánh giá thiết kế** ($\ge 3$ vấn đề phát hiện, cách điều chỉnh và lý do kỹ thuật) + Checklist 10 tiêu chí.

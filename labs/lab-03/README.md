# Lab 03 — Phân tích Miền và Thiết kế Lớp (Structural Analysis & Class Design)

* **Trạng thái:** **Hoàn thành (Phần A + 6/6 tài liệu Phần B theo `Lab03_OOAD.md`)** — đã khóa *"Hợp đồng thiết kế"* sẵn sàng sang Lab 04 và Lab 05.
* **Tài liệu nguồn chuẩn:** [Bối cảnh, Phạm vi và Quy ước Chuẩn](../../docs/boi-canh-va-pham-vi.md)
* **Đề bài & slide hướng dẫn:** [Lab03_OOAD.md](../../docs/specs/Lab03_OOAD.md)
* **Thư mục sơ đồ PlantUML:** [diagrams/lab-03/](../../diagrams/lab-03/)

## Hồ sơ bàn giao trong thư mục

| Tệp | Nội dung chính | Trạng thái |
| :--- | :--- | :---: |
| [01-PhanTichMien-va-AnalysisClass.md](01-PhanTichMien-va-AnalysisClass.md) | **Phần A — Structural Analysis:** Trích xuất danh/động từ, Từ điển miền (8 Entity/VO + 4 Action), Key Information, Concept Map & 10 Multiplicity, Analysis Class Diagram, Object Snapshot & Đối chiếu `F01`–`F12` | **Hoàn thành** |
| [analysis-class-diagram.puml](../../diagrams/lab-03/analysis-class-diagram.puml) | Sơ đồ PlantUML UML Analysis Class Diagram (8 lớp miền, 10 quan hệ & multiplicity) | **Hoàn thành** |
| [object-diagram-snapshot.puml](../../diagrams/lab-03/object-diagram-snapshot.puml) | Sơ đồ PlantUML Object Diagram minh họa kịch bản SV `20225001` đăng ký lớp `152301` (`IT3120`) | **Hoàn thành** |
| [02-ThietKeLop-va-CongTac.md](02-ThietKeLop-va-CongTac.md) | **Phần B — Object / Class Design:** Chuyển đổi Design Classes (BCE + Strategy + Repository DIP), CRC, Đặc tả thuộc tính/phương thức/Enums, 3 Design Class Diagrams, Bảng cộng tác `UC02` (Happy Path + 4 ngoại lệ), Đánh giá SOLID/GRASP, Tự đánh giá 5 vấn đề & Checklist 10 tiêu chí | **Hoàn thành** |
| [design-class-domain.puml](../../diagrams/lab-03/design-class-domain.puml) | Sơ đồ PlantUML Design Class Diagram — Tầng Thực thể miền & 3 Enums trạng thái | **Hoàn thành** |
| [design-class-layers.puml](../../diagrams/lab-03/design-class-layers.puml) | Sơ đồ PlantUML Design Class Diagram — Tầng Boundary, Controller, Service & Repository (DIP) | **Hoàn thành** |
| [design-class-rules-strategy.puml](../../diagrams/lab-03/design-class-rules-strategy.puml) | Sơ đồ PlantUML Design Class Diagram — Bộ kiểm tra quy chế (`Strategy Pattern` & OCP cho `QT01`–`QT06`) | **Hoàn thành** |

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
- [x] **1. Danh sách Design Classes** (áp dụng mô hình BCE + Strategy + Repository DIP) kèm lý do chuyển đổi từ Analysis Class. *(Tại [02-ThietKeLop-va-CongTac.md](02-ThietKeLop-va-CongTac.md))*
- [x] **2. Bảng CRC (Class – Responsibility – Collaborators)** hoàn chỉnh. *(Tại [02-ThietKeLop-va-CongTac.md](02-ThietKeLop-va-CongTac.md))*
- [x] **3. Bảng đặc tả thuộc tính và phương thức chi tiết** (kiểu dữ liệu, tham số, giá trị trả về, 3 Enums & DTO/Context). *(Tại [02-ThietKeLop-va-CongTac.md](02-ThietKeLop-va-CongTac.md))*
- [x] **4. Sơ đồ Design Class Diagram phiên bản cuối (UML)** ([design-class-domain.puml](../../diagrams/lab-03/design-class-domain.puml), [design-class-layers.puml](../../diagrams/lab-03/design-class-layers.puml), [design-class-rules-strategy.puml](../../diagrams/lab-03/design-class-rules-strategy.puml)).
- [x] **5. Bảng cộng tác lớp cho chức năng `Đăng ký lớp học phần`** (luồng chính 10 bước và **4 luồng ngoại lệ** theo `QT01`–`QT06`, `NFR02`). *(Tại [02-ThietKeLop-va-CongTac.md](02-ThietKeLop-va-CongTac.md))*
- [x] **6. Bảng tự đánh giá thiết kế** (5 vấn đề phát hiện, cách điều chỉnh và lý do kỹ thuật) + Checklist 10 tiêu chí. *(Tại [02-ThietKeLop-va-CongTac.md](02-ThietKeLop-va-CongTac.md))*

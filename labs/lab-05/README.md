# Lab 05 — Thiết kế Kiến trúc, Giao diện API & Giao diện Người dùng (`Architecture Design`)

* **Trạng thái:** Đã hoàn thành đầy đủ (`7/7` sản phẩm cốt lõi theo `Lab05_Architecture_Design.md` + `Package`/`Deployment Diagram`, `REST API Design` & `UI Design` + `5` sơ đồ PlantUML).
* **Tài liệu nguồn chuẩn:** [Bối cảnh, Phạm vi và Quy ước Chuẩn](../../docs/boi-canh-va-pham-vi.md)
* **Đề bài & slide hướng dẫn:** [Lab05_Architecture_Design.md](../../docs/specs/Lab05_Architecture_Design.md)
* **Thư mục sơ đồ PlantUML:** [diagrams/lab-05/](../../diagrams/lab-05/)

## Đầu vào kế thừa

* `System Function List F01`–`F12` và `NFR01`–`NFR07` từ [Lab 02 — Phần 3](../lab-02/03-MoHinhChucNang.md).
* `Domain Model` & `Design Classes` từ [Lab 03 — Phần B](../lab-03/02-ThietKeLop-va-CongTac.md).
* Các mô hình hành vi và `Method Design` từ [Lab 04](../lab-04/README.md).

## Tài liệu Đầu ra của Lab 05

1. [01-ThietKeKienTruc.md](01-ThietKeKienTruc.md): Trọn bộ `07` sản phẩm cốt lõi của `Lab05_Architecture_Design.md` (`Quality Attribute Matrix`, `Layered Architecture` & `EA View 3 tầng`, `Layer/Component Responsibility Matrix`, `Package & Dependency Diagram DIP`, ánh xạ `F01`–`F12`, ánh xạ 8 Domain Concepts, `ADR-01`–`ADR-04`) kèm Kịch bản kiểm chứng kiến trúc (`Architecture Walkthrough`).
2. [02-TrienKhai-API-va-UI.md](02-TrienKhai-API-va-UI.md): `Deployment Diagram` 3 tầng, đặc tả `REST API` (`/api/v1`) cho cả Phân hệ Sinh viên (`UC01`–`UC05`) & Phân hệ Cán bộ Phòng Đào tạo (`UC06`–`UC09`), mã lỗi chuẩn hóa (`QT01`–`QT08`), gói tin JSON mẫu và `UI Design` (`Screen Flow SCR00`–`SCR05` & bảng cảnh báo quy chế).

## Checklist 07 Sản phẩm Bắt buộc (theo `Lab05_Architecture_Design.md`) & Phần Mở rộng Báo cáo

### Phần 1 — Bộ 07 sản phẩm cốt lõi theo `Lab05_Architecture_Design.md`
- [x] **1. `Quality Attribute–Architecture Implication Matrix`** (`Bảng 5.1` — 4 nhóm thuộc tính chất lượng từ `NFR01`–`NFR07`: *Performance & Concurrency*, *Reliability & Data Integrity*, *Maintainability*, *Security*).
- [x] **2. `Architecture Diagram`**: mô hình Layered Architecture 4 tầng ([layered-architecture.puml](../../diagrams/lab-05/layered-architecture.puml)) và góc nhìn Enterprise Architecture 3 tầng ([ea-view-3-tang.puml](../../diagrams/lab-05/ea-view-3-tang.puml)).
- [x] **3. `Layer / Component Responsibility Matrix`**: bảng trách nhiệm 4 tầng & 9 thành phần kèm lý do tách/gộp Component.
- [x] **4. `Dependency Diagram`** ([package-dependency.puml](../../diagrams/lab-05/package-dependency.puml)) kèm giải thích các hướng phụ thuộc và nguyên lý DIP (`infrastructure` $\dashrightarrow$ `domain`).
- [x] **5. `Function–Component Mapping Matrix`**: ánh xạ đầy đủ `F01`–`F12` (`12/12`).
- [x] **6. `Domain Concept–Component Mapping Matrix`**: ánh xạ đủ 8 Domain Concepts kèm giải thích tường minh lý do không ánh xạ 1–1.
- [x] **7. `Architecture Decision Notes`** (`ADR-01`–`ADR-04`: quyết định, lý do, lợi ích, hạn chế — đặc biệt cơ chế khóa nguyên tử `QT05`, ACID `QT07` và *Partial Unique Index* `QT06`) kèm kịch bản kiểm chứng 4 tầng.

### Phần 2 — Mở rộng cho Chương 5 Báo cáo Cuối kỳ
- [x] **Package Diagram & Deployment Diagram** ([deployment-diagram.puml](../../diagrams/lab-05/deployment-diagram.puml) — `Client Device` – `Application Server (Nginx + REST API)` – `Database Server (PostgreSQL)`).
- [x] **Interface Design (`REST API`)**: quy ước `/api/v1`, bảng mã lỗi HTTP đồng nhất `Lab 04`, danh sách endpoint đầy đủ cho cả Phân hệ Sinh viên (`UC01`–`UC05`) & Phân hệ Cán bộ Phòng Đào tạo (`UC06`–`UC09`), và đặc tả JSON cho `UC02`.
- [x] **UI Design (`Screen Flow & Warnings`)**: luồng màn hình `SCR00`–`SCR05` ([screen-flow.puml](../../diagrams/lab-05/screen-flow.puml)), đặc tả bố cục màn hình (`Bảng 5.5`) và cơ chế cảnh báo quy chế (`Bảng 5.6`).

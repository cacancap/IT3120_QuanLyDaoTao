# Lab 05 — Thiết kế Kiến trúc & Giao diện API (Architecture Design)

* **Trạng thái:** Khung chuẩn bị (chưa soạn nội dung chi tiết).
* **Tài liệu nguồn chuẩn:** [Bối cảnh, Phạm vi và Quy ước Chuẩn](../../docs/boi-canh-va-pham-vi.md)
* **Đề bài & slide hướng dẫn:** [Lab05_Architecture_Design.md](../../docs/specs/Lab05_Architecture_Design.md)
* **Thư mục sơ đồ PlantUML:** [diagrams/lab-05/](../../diagrams/lab-05/)

## Đầu vào kế thừa

* `System Function List F01`–`F12` và `NFR01`–`NFR07` từ Lab 02.
* `Domain Model` & `Design Classes` từ Lab 03.
* Các mô hình hành vi và `Method Design` từ Lab 04.

## Checklist 07 sản phẩm bắt buộc (theo `Lab05_Architecture_Design.md`) & Phần mở rộng Báo cáo

### Phần 1 — Bộ 07 sản phẩm cốt lõi theo `Lab05_Architecture_Design.md`
- [ ] **1. `Quality Attribute–Architecture Implication Matrix`** (chọn $\ge 3$ thuộc tính chất lượng từ `NFR01`–`NFR07`: *Performance, Reliability/Data Integrity, Security, Maintainability, Scalability*).
- [ ] **2. `Architecture Diagram`** (`diagrams/lab-05/`): mô hình Layered Architecture (Presentation / Application-Business / Data Access / Data Store) và góc nhìn Enterprise Architecture (EA View 3 tầng).
- [ ] **3. `Layer / Component Responsibility Matrix`**.
- [ ] **4. `Dependency Diagram`** (hoặc thể hiện rõ trên Architecture Diagram) kèm giải thích các phụ thuộc chính.
- [ ] **5. `Function–Component Mapping Matrix`** (ánh xạ đủ `F01`–`F12`).
- [ ] **6. `Domain Concept–Component Mapping Matrix`** (kèm giải thích lý do không ánh xạ 1–1).
- [ ] **7. `Architecture Decision Notes`** (quyết định, lý do, lợi ích, hạn chế — đặc biệt thiết kế xử lý đồng thời / khóa giao dịch cho `QT05`).

### Phần 2 — Mở rộng cho Chương 5 Báo cáo Cuối kỳ
- [ ] **Package Diagram / Deployment Diagram** (Client – App Server – Database Server).
- [ ] **Interface Design (REST API)**: quy ước chung, danh sách endpoint, đặc tả JSON request/response và bảng mã lỗi HTTP cho 4 Use Case cốt lõi Phân hệ Sinh viên.

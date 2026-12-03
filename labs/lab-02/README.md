# Lab 02 — Mô hình hóa Nghiệp vụ, Yêu cầu và Chức năng

* **Trạng thái:** Đang thực hiện — **Đã hoàn thành Phần 1 (Business Modeling)**; Phần 2 & Phần 3 chuẩn bị thực hiện tiếp.
* **Tài liệu nguồn chuẩn:** [Bối cảnh, Phạm vi và Quy ước Chuẩn](../../docs/boi-canh-va-pham-vi.md)
* **Đề bài & slide hướng dẫn:** [Lab02_OOAD.md](../../docs/specs/Lab02_OOAD.md)
* **Thư mục sơ đồ PlantUML:** [diagrams/lab-02/](../../diagrams/lab-02/)

## Hồ sơ bàn giao trong thư mục

| Tệp | Nội dung chính | Trạng thái |
| :--- | :--- | :---: |
| [01-MoHinhNghiepVu.md](01-MoHinhNghiepVu.md) | **Phần 1 — Business Modeling:** Phạm vi & JTBD, `P01`–`P06`, AS-IS (Phiếu giấy + Excel), `PP01`–`PP05`, TO-BE (BPMN Swimlane), GAP Analysis, Luồng ngoại lệ & `QT01`–`QT08` | **Hoàn thành** |
| [as-is-phieu-giay-swimlane.puml](../../diagrams/lab-02/as-is-phieu-giay-swimlane.puml) | Sơ đồ PlantUML Swimlane cho quy trình hiện tại AS-IS (3 làn bơi) | **Hoàn thành** |
| [to-be-dang-ky-swimlane.puml](../../diagrams/lab-02/to-be-dang-ky-swimlane.puml) | Sơ đồ PlantUML Swimlane cho quy trình tương lai TO-BE luồng lõi `P02`–`P03` (2 làn nghiệp vụ: Sinh viên, Hệ thống Đăng ký Tín chỉ) | **Hoàn thành** |
| `02-MoHinhYeuCau.md` | **Phần 2 — Requirement Modeling:** `BR01`–`BR05`, `FR01`–`FR10`, `NFR01`–`NFR06`, Stakeholders/Actors, `BUC01`–`BUC06`, `UC01`–`UC10` & Đặc tả chi tiết 4 UC cốt lõi | Chưa soạn |
| `03-MoHinhChucNang.md` | **Phần 3 — Functional Modeling:** Cây phân rã 14 System Functions (`F01`–`F14`), Danh mục chức năng & Ma trận truy vết tổng hợp | Chưa soạn |

## Đầu vào kế thừa

* Kết quả Lab 01 (`UN01`–`UN10`, `G1`–`G4`, `User Problem Statement`, `Business Problem`, `Lean UX Canvas`).
* 8 Quy tắc nghiệp vụ cốt lõi `QT01`–`QT08` và chỉ tiêu KPI tại [Bối cảnh & Phạm vi](../../docs/boi-canh-va-pham-vi.md#4-tám-quy-tắc-nghiệp-vụ-cốt-lõi-qt01qt08).

## Checklist 08 sản phẩm bắt buộc (theo `Lab02_OOAD.md`)

- [ ] **1. Stakeholder & Actor List** (phân loại chi tiết *Primary / Secondary / External*). *(Ở Phần 2)*
- [x] **2. JTBD (Jobs-To-Be-Done)** & Bản phân tích vấn đề nghiệp vụ. *(Tại [01-MoHinhNghiepVu.md](01-MoHinhNghiepVu.md))*
- [x] **3. Mô hình quy trình AS-IS, Bảng Pain Points (`PP01`–`PP05`) và Quy trình TO-BE** (có sơ đồ Swimlane / BPMN, phân tích GAP, bảng luồng ngoại lệ và `QT01`–`QT08`). *(Tại [01-MoHinhNghiepVu.md](01-MoHinhNghiepVu.md) & `diagrams/lab-02/`)*
- [ ] **4. Bảng danh mục Business Requirements (`BR01`–`BR05`)** chuẩn hóa, gắn chỉ số kiểm chứng. *(Ở Phần 2)*
- [ ] **5. Bảng danh mục System Requirements** gồm `FR01`–`FR10` (MoSCoW) và `NFR01`–`NFR06` (có ngưỡng & cách kiểm chứng) + **Phạm vi và ranh giới hệ thống**. *(Ở Phần 2)*
- [ ] **6. Business Use Case (`BUC01`–`BUC06`), System Use Case List (`UC01`–`UC10`) & Sơ đồ Use Case Diagram (UML chuẩn)** (PlantUML trong `diagrams/lab-02/`, thể hiện System boundary, Actors, `<<include>>`, `<<extend>>`) + **Đặc tả chi tiết 4 UC cốt lõi Phân hệ Sinh viên**. *(Ở Phần 2)*
- [ ] **7. Cây phân rã chức năng (`Functional Decomposition` $\ge 10$ System Functions, `F01`–`F14`) & Bảng `System Function List`**. *(Ở Phần 3)*
- [ ] **8. Ma trận truy vết toàn diện:** `BR -> SR (FR/NFR) -> Use Cases -> System Functions`. *(Ở Phần 3)*

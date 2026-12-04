# Lab 02 — Mô hình hóa Nghiệp vụ, Yêu cầu và Chức năng

* **Trạng thái:** **Hoàn thành (8/8 sản phẩm theo `Lab02_OOAD.md`)** — đã hoàn tất đủ Phần 1, Phần 2 và Phần 3.
* **Tài liệu nguồn chuẩn:** [Bối cảnh, Phạm vi và Quy ước Chuẩn](../../docs/boi-canh-va-pham-vi.md)
* **Đề bài & slide hướng dẫn:** [Lab02_OOAD.md](../../docs/specs/Lab02_OOAD.md)
* **Thư mục sơ đồ PlantUML:** [diagrams/lab-02/](../../diagrams/lab-02/) · **Ảnh kết xuất PNG:** [renders/lab-02/](../../renders/lab-02/)

## Hồ sơ bàn giao trong thư mục

| Tệp | Nội dung chính | Trạng thái |
| :--- | :--- | :---: |
| [01-MoHinhNghiepVu.md](01-MoHinhNghiepVu.md) | **Phần 1 — Business Modeling:** Phạm vi & JTBD, `P01`–`P06`, AS-IS (Phiếu giấy + Excel), `PP01`–`PP05`, TO-BE (BPMN Swimlane), GAP Analysis, Luồng ngoại lệ & `QT01`–`QT08` | **Hoàn thành** |
| [as-is-phieu-giay-swimlane.puml](../../diagrams/lab-02/as-is-phieu-giay-swimlane.puml) | Sơ đồ PlantUML Swimlane cho quy trình hiện tại AS-IS (2 làn bơi: Cán bộ Phòng Đào tạo, Sinh viên) | **Hoàn thành** |
| [to-be-dang-ky-swimlane.puml](../../diagrams/lab-02/to-be-dang-ky-swimlane.puml) | Sơ đồ PlantUML Swimlane cho quy trình tương lai TO-BE luồng lõi `P02`–`P03` (2 làn nghiệp vụ: Sinh viên, Hệ thống Đăng ký Tín chỉ) | **Hoàn thành** |
| [02-MoHinhYeuCau.md](02-MoHinhYeuCau.md) | **Phần 2 — Requirement Modeling:** Phạm vi, `BR01`–`BR05`, `FR01`–`FR11`, `NFR01`–`NFR07`, Stakeholders/Actors (2 Primary Actors), `UC01`–`UC09` & Đặc tả chi tiết `UC02`, `UC04`, `UC07`, `UC09` | **Hoàn thành** |
| [use-case-tong-quan.puml](../../diagrams/lab-02/use-case-tong-quan.puml) | Sơ đồ PlantUML Use Case tổng quan (2 Primary Actors, 9 Use Cases, `<<include>>` / `<<extend>>`) | **Hoàn thành** |
| [03-MoHinhChucNang.md](03-MoHinhChucNang.md) | **Phần 3 — Functional Modeling:** Cây phân rã 12 System Functions (`F01`–`F12`), Danh mục & mô tả chi tiết `F09`–`F12`, Mapping `FR/NFR -> F`, Ma trận truy vết 4 tầng & Giả định kỹ thuật | **Hoàn thành** |
| [functional-decomposition-wbs.puml](../../diagrams/lab-02/functional-decomposition-wbs.puml) | Sơ đồ PlantUML WBS cho cây phân rã 12 System Functions (`F01`–`F12`) chia 3 phân hệ | **Hoàn thành** |

## Đầu vào kế thừa

* Kết quả Lab 01 (`UN01`–`UN08`, `G1`–`G4`, `User Problem Statement`, `Business Problem`, `Lean UX Canvas`).
* 8 Quy tắc nghiệp vụ cốt lõi `QT01`–`QT08` và chỉ tiêu KPI tại [Bối cảnh & Phạm vi](../../docs/boi-canh-va-pham-vi.md#4-tám-quy-tắc-nghiệp-vụ-cốt-lõi-qt01qt08).

## Checklist 08 sản phẩm bắt buộc (theo `Lab02_OOAD.md`)

- [x] **1. Stakeholder & Actor List** (phân loại chi tiết *Primary / Secondary / External*). *(Tại [02-MoHinhYeuCau.md](02-MoHinhYeuCau.md))*
- [x] **2. JTBD (Jobs-To-Be-Done)** & Bản phân tích vấn đề nghiệp vụ. *(Tại [01-MoHinhNghiepVu.md](01-MoHinhNghiepVu.md))*
- [x] **3. Mô hình quy trình AS-IS, Bảng Pain Points (`PP01`–`PP05`) và Quy trình TO-BE** (có sơ đồ Swimlane / BPMN, phân tích GAP, bảng luồng ngoại lệ và `QT01`–`QT08`). *(Tại [01-MoHinhNghiepVu.md](01-MoHinhNghiepVu.md) & `diagrams/lab-02/`)*
- [x] **4. Bảng danh mục Business Requirements (`BR01`–`BR05`)** chuẩn hóa, gắn chỉ số kiểm chứng. *(Tại [02-MoHinhYeuCau.md](02-MoHinhYeuCau.md))*
- [x] **5. Bảng danh mục System Requirements** gồm `FR01`–`FR11` (MoSCoW) và `NFR01`–`NFR07` (có ngưỡng & cách kiểm chứng) + **Phạm vi và ranh giới hệ thống**. *(Tại [02-MoHinhYeuCau.md](02-MoHinhYeuCau.md))*
- [x] **6. System Use Case List (`UC01`–`UC09`) & Sơ đồ Use Case Diagram (UML chuẩn)** (PlantUML trong `diagrams/lab-02/`, thể hiện System boundary, 2 Primary Actors, `<<include>>`, `<<extend>>`) + **Đặc tả chi tiết 4 UC đại diện (`UC02`, `UC04`, `UC07`, `UC09`)**. *(Tại [02-MoHinhYeuCau.md](02-MoHinhYeuCau.md) & `diagrams/lab-02/`)*
- [x] **7. Cây phân rã chức năng (`Functional Decomposition` $\ge 10$ System Functions, `F01`–`F12`) & Bảng `System Function List`**. *(Tại [03-MoHinhChucNang.md](03-MoHinhChucNang.md) & `diagrams/lab-02/`)*
- [x] **8. Ma trận truy vết toàn diện:** `BR -> SR (FR/NFR) -> Use Cases -> System Functions`. *(Tại [03-MoHinhChucNang.md](03-MoHinhChucNang.md))*

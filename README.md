# IT3120 — Phân tích và Thiết kế Hệ thống Đăng ký Tín chỉ Trực tuyến

Kho lưu trữ hồ sơ phân tích, thiết kế, sơ đồ UML/PlantUML và tài liệu tổng hợp báo cáo học phần **Phân tích và Thiết kế Hệ thống (IT3120)** cho đề tài **Hệ thống Đăng ký Tín chỉ Trực tuyến** (*Online Credit Registration System*).

## Tài liệu nền tảng & Định hướng

* **Nguồn chuẩn duy nhất (Bối cảnh, bộ số liệu giả định, phạm vi 2 tầng, `QT01`–`QT08`, mã truy vết):** [docs/boi-canh-va-pham-vi.md](docs/boi-canh-va-pham-vi.md)
* **Quy tắc làm việc cho nhóm & agent:** [AGENTS.md](AGENTS.md)
* **Khung tổng hợp Báo cáo Cuối kỳ (ánh xạ 5 Lab $\leftrightarrow$ Google Docs):** [report/report-outline.md](report/report-outline.md)
* **Báo cáo nhóm trên Google Docs:** [báo cáo - Google Docs](https://docs.google.com/document/d/1ujy_xP0gYEthWZowK3cPXdjXhvWOyJdSzGeAK5ViKpM/edit?tab=t.eaq0qd5i4vu9)

## Lộ trình 5 Bài Thực hành (`Lab 01` – `Lab 05`)

| Lab | Nội dung trọng tâm | Đề bài chuẩn (`docs/specs/`) | Thư mục bài làm (`labs/`) | Sơ đồ nguồn (`diagrams/`) | Trạng thái |
| :---: | :--- | :--- | :--- | :--- | :---: |
| **Lab 01** | Khám phá vấn đề, User Needs, Canvas, Lean UX, System Request | [Lab01_OOAD.md](docs/specs/Lab01_OOAD.md) | [labs/lab-01/](labs/lab-01/README.md) | `diagrams/lab-01/` *(HTML Canvas)* | Hoàn thành |
| **Lab 02** | Business Modeling (AS-IS/TO-BE/BPMN), Requirement (BR/FR/NFR), Use Case & Cây chức năng | [Lab02_OOAD.md](docs/specs/Lab02_OOAD.md) | [labs/lab-02/](labs/lab-02/README.md) | `diagrams/lab-02/` | Hoàn thành |
| **Lab 03** | Structural Analysis (Domain, Analysis Class, Object) & Class Design (BCE, CRC, Collaboration) | [Lab03_OOAD.md](docs/specs/Lab03_OOAD.md) | [labs/lab-03/](labs/lab-03/README.md) | `diagrams/lab-03/` | Hoàn thành |
| **Lab 04** | Behavioral Analysis (`Use Case Scenario`, `Sequence`, `Communication`, `Activity`, `State Machine`, `Method Design`) | [Lab04_Behaviour_Analysis.md](docs/specs/Lab04_Behaviour_Analysis.md) | [labs/lab-04/](labs/lab-04/README.md) | `diagrams/lab-04/` | Hoàn thành |
| **Lab 05** | Architecture Design (`Quality Attributes`, `Layered/EA View`, `Components`, `Package DIP`, `Deployment`), `REST API` & `UI Design` | [Lab05_Architecture_Design.md](docs/specs/Lab05_Architecture_Design.md) | [labs/lab-05/](labs/lab-05/README.md) | `diagrams/lab-05/` | Hoàn thành |

## Kết xuất sơ đồ PlantUML

Toàn bộ mã nguồn `.puml` trong `diagrams/` được kết xuất sang ảnh PNG trong thư mục `renders/` theo một trong các cách sau:

```powershell
# 1. Render cục bộ (cần Java, Graphviz và scripts/plantuml.jar)
.\scripts\render.ps1

# 2. Render trực tuyến qua PlantUML Server (khi máy chưa cài plantuml.jar / Graphviz)
python .\scripts\render-puml-online.py
```

* **Tự động hóa trên GitHub:** Workflow [.github/workflows/render-plantuml.yml](.github/workflows/render-plantuml.yml) tự động chạy khi `push` thay đổi trong `diagrams/**/*.puml` lên `main` (hoặc kích hoạt thủ công qua `workflow_dispatch`) để render và commit ảnh `.png` vào `renders/`.

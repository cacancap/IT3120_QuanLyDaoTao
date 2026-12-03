# IT3120 — Phân tích và Thiết kế Hệ thống Đăng ký Tín chỉ Trực tuyến

Kho lưu trữ hồ sơ phân tích, thiết kế, sơ đồ UML/PlantUML và tài liệu tổng hợp báo cáo học phần **Phân tích và Thiết kế Hệ thống (IT3120)** cho đề tài **Hệ thống Đăng ký Tín chỉ Trực tuyến** (*Online Credit Registration System*).

## Tài liệu nền tảng & Định hướng

* **Nguồn chuẩn duy nhất (Bối cảnh, bộ số liệu giả định, phạm vi 2 tầng, `QT01`–`QT08`, mã truy vết):** [docs/boi-canh-va-pham-vi.md](docs/boi-canh-va-pham-vi.md)
* **Quy tắc làm việc cho nhóm & agent:** [AGENTS.md](AGENTS.md)
* **Khung tổng hợp Báo cáo Cuối kỳ (ánh xạ 5 Lab $\leftrightarrow$ Google Docs):** [report/report-outline.md](report/report-outline.md)
* **Báo cáo nhóm trên Google Docs:** [báo cáo - Google Docs](https://docs.google.com/document/d/1ujy_xP0gYEthWZowK3cPXdjXhvWOyJdSzGeAK5ViKpM/edit?tab=t.eaq0qd5i4vu9)

## Lộ trình 5 Bài Thực hành (`Lab 01` – `Lab 05`)

| Lab | Nội dung trọng tâm | Đề bài chuẩn (`docs/specs/`) | Thư mục bài làm (`labs/`) | Sơ đồ PlantUML (`diagrams/`) |
| :---: | :--- | :--- | :--- | :--- |
| **Lab 01** | Khám phá vấn đề, User Needs, Canvas, Lean UX, System Request | [Lab01_OOAD.md](docs/specs/Lab01_OOAD.md) | [labs/lab-01/](labs/lab-01/README.md) | *(Mermaid / Figma Canvas)* |
| **Lab 02** | Business Modeling (AS-IS/TO-BE/BPMN), Requirement (BR/FR/NFR), Use Case & Cây chức năng | [Lab02_OOAD.md](docs/specs/Lab02_OOAD.md) | [labs/lab-02/](labs/lab-02/README.md) | `diagrams/lab-02/` |
| **Lab 03** | Structural Analysis (Domain, Analysis Class, Object) & Class Design (BCE, CRC, Collaboration) | [Lab03_OOAD.md](docs/specs/Lab03_OOAD.md) | [labs/lab-03/](labs/lab-03/README.md) | `diagrams/lab-03/` |
| **Lab 04** | Behavioral Analysis (Sequence, Communication, Activity, State Machine, Method Design) | [Lab04_Behaviour_Analysis.md](docs/specs/Lab04_Behaviour_Analysis.md) | [labs/lab-04/](labs/lab-04/README.md) | `diagrams/lab-04/` |
| **Lab 05** | Architecture Design (Quality Attributes, Layered/EA View, Components, Mapping) & REST API | [Lab05_Architecture_Design.md](docs/specs/Lab05_Architecture_Design.md) | [labs/lab-05/](labs/lab-05/README.md) | `diagrams/lab-05/` |

## Kết xuất sơ đồ PlantUML

Toàn bộ mã nguồn `.puml` trong `diagrams/` có thể kết xuất sang ảnh PNG trong thư mục `renders/` bằng lệnh:

```powershell
.\scripts\render.ps1
```

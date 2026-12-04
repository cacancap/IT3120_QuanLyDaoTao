# Lab 05 — Phần 1: Thiết kế Kiến trúc Hệ thống (07 Sản phẩm Cốt lõi)

* **Thành viên phụ trách:** **TV3** *(Nhánh GitHub: `feat/tv3-lab05-architecture`)*
* **Hợp đồng bắt buộc:** [Hợp đồng Thiết kế Lab 04–05](../../docs/hop-dong-thiet-ke-lab04-lab05.md) · [Lab 02 — Yêu cầu](../lab-02/02-MoHinhYeuCau.md) · [Lab 03 — Phần B](../lab-03/02-ThietKeLop-va-CongTac.md) · [Đề bài Lab 05](../../docs/specs/Lab05_Architecture_Design.md)
* **Ánh xạ Báo cáo:** Nguồn trực tiếp cho **Mục 5.1 (`Quality Attributes & Architectural Implications`)** và **Mục 5.2 (`Kiến trúc phân lớp, EA View, Components, Dependency & Mapping Matrices`)** trong Chương 5 Báo cáo.
* **File PlantUML & Ảnh thuộc quyền sở hữu TV3:**
  * `diagrams/lab-05/layered-architecture.puml` $\rightarrow$ `renders/lab-05/layered-architecture.png`
  * `diagrams/lab-05/ea-view-3-tang.puml` $\rightarrow$ `renders/lab-05/ea-view-3-tang.png`
  * `diagrams/lab-05/component-dependency.puml` $\rightarrow$ `renders/lab-05/component-dependency.png`

---

## 1. Quality Attribute–Architecture Implication Matrix (`NFR01`–`NFR07`)

> **Hướng dẫn điền (TV3):** Chọn tối thiểu 3 (khuyến nghị 5) thuộc tính chất lượng từ `NFR01`–`NFR07` (kèm đúng bộ số liệu `1.500–2.000 CCU`, `<= 2 giây`, `<= 3 giây`, `0% vượt maxSlots`, `>= 99% uptime`) và chỉ rõ hệ quả lên kiến trúc Modular Layered Monolith 4 tầng.

| Mã NFR | Thuộc tính chất lượng | Chỉ tiêu định lượng (KPI / NFR) | Tác động & Quyết định kiến trúc tương ứng |
| :---: | :--- | :--- | :--- |
| **`NFR01`** | Hiệu năng (`Performance`) | Tra cứu $\le 2\text{s}$; Xác nhận $\le 3\text{s}$ tại 1.500–2.000 CCU | *(TODO: Connection Pool, Index tối ưu, tách truy vấn thống kê đọc sang Read Replica.)* |
| **`NFR02`** | Độ tin cậy & Toàn vẹn dữ liệu (`Reliability / Integrity`) | **0%** vượt `maxSlots` (`QT05`); Rollback toàn vẹn (`QT07`) | *(TODO: Giao dịch ACID PostgreSQL + câu lệnh nguyên tử `UPDATE ... WHERE enrolled_count < max_slots`.)* |
| **`NFR03`** | Độ sẵn sàng (`Availability`) | Uptime $\ge 99\%$ trong khung giờ mở cổng | *(TODO: Nginx Reverse Proxy / Load Balancing, Stateless API Server dễ nhân bản ngang.)* |
| **`NFR05`** | Bảo mật (`Security`) | Phân quyền rõ 2 Primary Actors (`Sinh viên`, `Cán bộ Phòng Đào tạo`) | *(TODO: HTTPS/TLS 1.3, xác thực JWT/Session, RBAC tại tầng API/Controller, Audit Log `NFR07`.)* |
| **`NFR06`** | Khả năng bảo trì & mở rộng (`Maintainability`) | Thêm/sửa quy tắc học vụ (`QT01`–`QT08`) không sửa luồng lõi | *(TODO: Strategy Pattern `IRegistrationRule`, DIP với 4 `I*Repository`.)* |

---

## 2. Architecture Diagram (`Layered Architecture` & `EA View 3 tầng`)

> **Hướng dẫn điền (TV3):** Hoàn thiện [layered-architecture.puml](../../diagrams/lab-05/layered-architecture.puml) (4 tầng: `Presentation`, `Application / Business Logic`, `Data Access`, `Data Store`) và [ea-view-3-tang.puml](../../diagrams/lab-05/ea-view-3-tang.puml) (góc nhìn Enterprise Architecture 3 tầng: `Business Layer`, `Application Layer`, `Technology Layer`), giữ đúng tên Component trong Hợp đồng Quy ước 4.

![Layered Architecture Diagram](../../renders/lab-05/layered-architecture.png)
*Hình 5.1. Kiến trúc phân lớp 4 tầng (Layered Architecture) của Hệ thống Đăng ký Tín chỉ Trực tuyến (mã nguồn: [layered-architecture.puml](../../diagrams/lab-05/layered-architecture.puml)).*

![Enterprise Architecture 3-Layer View](../../renders/lab-05/ea-view-3-tang.png)
*Hình 5.2. Mô hình kiến trúc doanh nghiệp 3 tầng (Enterprise Architecture View) (mã nguồn: [ea-view-3-tang.puml](../../diagrams/lab-05/ea-view-3-tang.puml)).*

---

## 3. Layer / Component Responsibility Matrix

| Tầng (`Layer`) | Thành phần (`Component`) | Các lớp chính (từ Lab 03) | Trách nhiệm cốt lõi |
| :--- | :--- | :--- | :--- |
| **Presentation Layer** | `Student Web UI` & `REST API Endpoints` | `RegistrationPage`, `/api/v1/*` | *(TODO)* |
| **Presentation Layer** | `Admin Web UI` | `AdminWebUI` | *(TODO)* |
| **Application / Business Logic Layer** | `Registration Orchestrator` | `RegistrationController` | *(TODO)* |
| **Application / Business Logic Layer** | `Academic Admin Orchestrator` | `TrainingAdminController` | *(TODO)* |
| **Application / Business Logic Layer** | `Rule Validation Engine` | `RuleValidationService`, `IRegistrationRule` + 6 Rules | *(TODO)* |
| **Application / Business Logic Layer** | `Roster & Report Engine` | `RosterAndReportService` | *(TODO)* |
| **Application / Business Logic Layer** | `Audit & Security Component` | `AuditLogComponent` | *(TODO)* |
| **Data Access Layer** | `Repository Module` | `I*Repository` & `Sql*Repository` | *(TODO)* |
| **Data Store** | `Primary Relational DB` & `Audit Log Storage` | `PostgreSQL Primary`, `Read Replica` | *(TODO)* |

---

## 4. Dependency Diagram & Giải thích Hướng phụ thuộc

> **Hướng dẫn điền (TV3):** Hoàn thiện [component-dependency.puml](../../diagrams/lab-05/component-dependency.puml) thể hiện rõ phụ thuộc một chiều từ trên xuống và **Dependency Inversion Principle (DIP)** giữa tầng `Application / Business Logic` và tầng `Data Access` (tầng nghiệp vụ phụ thuộc vào `I*Repository`, `Sql*Repository` cài đặt ngược lại).

![Component Dependency Diagram](../../renders/lab-05/component-dependency.png)
*Hình 5.3. Biểu đồ phụ thuộc thành phần (Component Dependency Diagram) thể hiện nguyên tắc DIP (mã nguồn: [component-dependency.puml](../../diagrams/lab-05/component-dependency.puml)).*

* **Giải thích hướng phụ thuộc chính:** *(TODO: Vì sao không có chu trình phụ thuộc; ý nghĩa của DIP khi tách `I*Repository` khỏi `Sql*Repository`.)*

---

## 5. Function–Component Mapping Matrix (`F01`–`F12`)

> **Hướng dẫn điền (TV3):** Ánh xạ đủ cả **12 System Functions (`F01`–`F12`)** từ [03-MoHinhChucNang.md](../lab-02/03-MoHinhChucNang.md) vào các Component ở Mục 3.

| Mã | Chức năng hệ thống (`System Function`) | Presentation Component | Business / Service Component | Data Access Component |
| :---: | :--- | :--- | :--- | :--- |
| **`F01`** | Thiết lập và cấu hình đợt đăng ký | `Admin Web UI` | `TrainingAdminController` | `IPeriodRepository` / `SqlPeriodRepository` |
| **`F02`** | Quản lý danh mục lớp học phần mở | *(TODO)* | *(TODO)* | *(TODO)* |
| **`F03`** | Theo dõi thống kê sĩ số và lớp thiếu sĩ số | *(TODO)* | *(TODO)* | *(TODO)* |
| **`F04`** | Xử lý đóng lớp thiếu sĩ số & giữ lớp đủ điều kiện | *(TODO)* | *(TODO)* | *(TODO)* |
| **`F05`** | Chốt kết quả khóa đợt & xuất danh sách lớp | *(TODO)* | *(TODO)* | *(TODO)* |
| **`F06`** | Tra cứu và lọc lớp học phần mở | *(TODO)* | *(TODO)* | *(TODO)* |
| **`F07`** | Xem chi tiết lớp, lịch học và chỗ trống | *(TODO)* | *(TODO)* | *(TODO)* |
| **`F08`** | Xem kết quả đăng ký và Thời khóa biểu cá nhân | *(TODO)* | *(TODO)* | *(TODO)* |
| **`F09`** | Kiểm tra điều kiện và quy chế đăng ký tự động | *(TODO)* | *(TODO)* | *(TODO)* |
| **`F10`** | Thực hiện đăng ký và giữ chỗ nguyên tử | *(TODO)* | *(TODO)* | *(TODO)* |
| **`F11`** | Thực hiện hủy hoặc đổi lớp học phần an toàn | *(TODO)* | *(TODO)* | *(TODO)* |
| **`F12`** | Ghi nhận giao dịch đồng bộ kết quả tức thì | *(TODO)* | *(TODO)* | *(TODO)* |

---

## 6. Domain Concept–Component Mapping Matrix

> **Hướng dẫn điền (TV3):** Ánh xạ đủ **8 Domain Concepts** từ Lab 03 Phần A (`Student`, `AcademicStaff`, `RegistrationPeriod`, `Course`, `AcademicRecord`, `ClassSection`, `ScheduleSlot`, `Registration`) và giải thích rõ **tại sao Domain Concept và Architectural Component KHÔNG ánh xạ 1–1**.

| Khái niệm miền (`Domain Concept`) | Thành phần kiến trúc chính sử dụng / quản lý | Ghi chú vai trò |
| :--- | :--- | :--- |
| `Student` | *(TODO)* | *(TODO)* |
| `AcademicStaff` | *(TODO)* | *(TODO)* |
| `RegistrationPeriod` | *(TODO)* | *(TODO)* |
| `Course` | *(TODO)* | *(TODO)* |
| `AcademicRecord` | *(TODO)* | *(TODO)* |
| `ClassSection` | *(TODO)* | *(TODO)* |
| `ScheduleSlot` *(Value Object)* | *(TODO)* | *(TODO)* |
| `Registration` | *(TODO)* | *(TODO)* |

* **Lý do không ánh xạ 1–1 giữa Domain Concept và Component:** *(TODO: Một Component như `RuleValidationEngine` phối hợp nhiều Domain Concepts cùng lúc như `Student`, `Course`, `RegistrationPeriod`, `ClassSection`, `ScheduleSlot`, `Registration`; ngược lại một Domain Concept như `ClassSection` đi qua cả `Student Web UI`, `Registration Orchestrator`, `Roster & Report Engine` và `ISectionRepository`.)*

---

## 7. Architecture Decision Notes (`ADR`)

> **Hướng dẫn điền (TV3):** Trình bày các quyết định kiến trúc trọng yếu theo mẫu `Quyết định | Lý do chọn | Lợi ích | Hạn chế / Trade-off`.

### ADR-01 — Kiến trúc Modular Layered Monolith 4 tầng thay vì Microservices
* **Quyết định:** *(TODO)*
* **Lý do chọn:** *(TODO)*
* **Lợi ích:** *(TODO)*
* **Hạn chế / Đánh đổi:** *(TODO)*

### ADR-02 — Cơ chế khóa nguyên tử `QT05` & Giao dịch ACID `QT07` tại CSDL (`atomicIncrementEnrollment`)
* **Quyết định:** *(TODO: Kết hợp `CapacityRule` lọc sớm + câu lệnh `UPDATE class_section SET enrolled_count = enrolled_count + 1 WHERE section_id = ? AND enrolled_count < max_slots` ở tầng PostgreSQL trong cùng giao dịch ACID.)*
* **Lý do chọn:** *(TODO: Chống tuyệt đối vượt `maxSlots` khi 1.500–2.000 CCU mà không khóa bi quan toàn bảng.)*
* **Lợi ích / Hạn chế:** *(TODO)*

### ADR-03 — Strategy Pattern cho Bộ kiểm tra quy chế (`IRegistrationRule`, `NFR06`)
* **Quyết định:** *(TODO)*
* **Lý do chọn / Lợi ích / Hạn chế:** *(TODO)*

### ADR-04 — Phân tách 4 Repository Interfaces chuyên biệt (DIP / ISP) & Read Replica cho thống kê (`UC08`–`UC09`)
* **Quyết định:** *(TODO)*
* **Lý do chọn / Lợi ích / Hạn chế:** *(TODO)*

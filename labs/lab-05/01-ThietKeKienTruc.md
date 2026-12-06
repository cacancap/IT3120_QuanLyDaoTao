# Lab 05 — Phần 1: Thiết kế Kiến trúc Hệ thống (07 Sản phẩm Cốt lõi)

* **Đề tài:** Hệ thống Đăng ký Tín chỉ Trực tuyến (*Online Credit Registration System*).
* **Tài liệu tham chiếu:** [Bối cảnh & Phạm vi](../../docs/boi-canh-va-pham-vi.md) · [Đề bài Lab 05](../../docs/specs/Lab05_Architecture_Design.md) · [Lab 02 — Chức năng](../lab-02/03-MoHinhChucNang.md) · [Lab 03 — Phần B](../lab-03/02-ThietKeLop-va-CongTac.md) · [Lab 04 — Hành vi](../lab-04/02-Activity-State-MethodDesign.md)
* **Ánh xạ báo cáo:** Nguồn trực tiếp cho **Mục 5.1 (`Quality Attributes & Kiến trúc Hệ thống`)** và **Mục 5.2 (`EA View, Trách nhiệm, Phụ thuộc, Ánh xạ & ADR`)** trong Chương 5 Báo cáo.

---

## 1. Ma trận Thuộc tính Chất lượng & Quyết định Kiến trúc (`Quality Attribute–Architecture Implication Matrix`)

Hệ thống áp dụng **Kiến trúc phân lớp 4 tầng (`Layered Architecture` — Modular Monolith)** gồm: `Presentation Layer`, `Application / Business Layer`, `Data Access Layer` và `Data Store`. Lựa chọn này giải quyết trực tiếp 4 nhóm thuộc tính chất lượng trọng yếu trích xuất từ `NFR01`–`NFR07`:

**Bảng 5.1.** Định hướng thuộc tính chất lượng và giải pháp kiến trúc tương ứng:

| Thuộc tính chất lượng | Yêu cầu thực tế của hệ thống (`NFR` / `KPI`) | Tác động & Giải pháp kiến trúc |
| :--- | :--- | :--- |
| **Performance & Concurrency** *(Hiệu năng & Đồng thời — `NFR01`)* | Phản hồi tra cứu $\le 2$ giây, đăng ký/hủy lớp $\le 3$ giây; hỗ trợ **1.500–2.000 sinh viên** truy cập đồng thời trong giờ cao điểm mở cổng (~500 lớp/kỳ, ~10.000 sinh viên). | Bố trí chỉ mục B-Tree trên các cột khóa truy vấn chính (`period_id`, `course_id`, `student_id`, `section_id`, `status`) tại CSDL; kiểm tra quy chế theo chiến lược *Fail-Fast*; dùng `DatabaseConnectionPool` và cập nhật sĩ số nguyên tử mức dòng (`atomicIncrementEnrollment`) thay vì khóa toàn bảng. |
| **Reliability & Data Integrity** *(Độ tin cậy, Khả dụng & Toàn vẹn — `NFR02`, `NFR03`, `NFR07`)* | Tuyệt đối **0%** vượt `maxSlots` (`QT05`), không tạo phiếu trùng (`QT06`), bảo toàn lớp cũ khi đổi lớp lỗi (`QT07`), duy trì độ khả dụng **$\ge 99\%$ uptime**, sao lưu định kỳ và lưu vết thao tác. | Bọc thao tác giữ chỗ và lưu phiếu trong `ACID Transaction`; bảo vệ kép tại `Data Store` bằng ràng buộc `CHECK (enrolled_count <= max_slots)` và *Partial Unique Index* (`uq_registrations_active_student_section`); giới hạn lưu lượng (*Rate Limiting*) tại Nginx; sao lưu hằng ngày và ghi `Audit Log`. |
| **Maintainability** *(Khả năng bảo trì & mở rộng — `NFR06`)* | Quy chế học vụ (`QT01`–`QT08`) có thể thay đổi hoặc bổ sung theo từng học kỳ mà không phải sửa lõi luồng đăng ký. | Tách khối kiểm tra quy chế (`RuleValidationService` và `IRegistrationRule`) theo mẫu *Strategy* (nguyên lý **OCP**), đồng thời tách nghiệp vụ khỏi CSDL qua 4 giao diện `I*Repository` (nguyên lý **DIP**). |
| **Security** *(An toàn truy cập — `NFR05`)* | Mã hóa truyền tải qua HTTPS/TLS; phân tách chặt chẽ quyền giữa **Sinh viên** (`UC01`–`UC05`) và **Cán bộ Phòng Đào tạo** (`UC06`–`UC09`). | Tách 2 cổng giao diện độc lập (`Student Registration UI`, `Training Admin UI`), chấm dứt mã hóa TLS tại lớp Reverse Proxy và kiểm tra phân quyền JWT (`STUDENT` / `ACADEMIC_STAFF`) ngay đầu vào `RegistrationController` / `TrainingAdminController`. |

---

## 2. Biểu đồ Kiến trúc (`Architecture Diagram` — Layered & EA View 3 tầng)

### 2.1. Kiến trúc Logic Phân lớp 4 tầng (`Layered Architecture`)

![Kiến trúc logic phân lớp 4 tầng](../../renders/lab-05/layered-architecture.png)
*Hình 5.1. Sơ đồ kiến trúc logic phân lớp 4 tầng của Hệ thống Đăng ký Tín chỉ Trực tuyến (mã nguồn: [layered-architecture.puml](../../diagrams/lab-05/layered-architecture.puml)).*

* **Lý do lựa chọn:** Phù hợp quy mô ~10.000 sinh viên và 1.500–2.000 người dùng đồng thời của một trường đại học; giữ cấu trúc rành mạch giữa giao diện web, lõi kiểm tra quy chế (`QT01`–`QT08`) và tầng truy xuất dữ liệu quan hệ mà không gánh chi phí phức tạp về giao dịch phân tán (như Microservices) khi xử lý ràng buộc nguyên tử `QT05` và `QT07`.
* **Hạn chế nhận diện:** Việc triển khai trong một đơn vị ứng dụng Backend duy nhất khiến mọi thành phần dùng chung tài nguyên máy chủ ứng dụng; cần kiểm soát chặt bằng `Connection Pooling`, `Rate Limiting` tại Nginx và chỉ mục DB để tránh luồng thống kê (`UC08`–`UC09`) ảnh hưởng độ trễ đăng ký giờ cao điểm.

### 2.2. Góc nhìn Kiến trúc Doanh nghiệp 3 tầng (`Enterprise Architecture View`)

![Góc nhìn Kiến trúc Doanh nghiệp 3 tầng](../../renders/lab-05/ea-view-3-tang.png)
*Hình 5.2. Mô hình Kiến trúc Doanh nghiệp 3 tầng (`Business` – `Application` – `Data`) của hệ thống (mã nguồn: [ea-view-3-tang.puml](../../diagrams/lab-05/ea-view-3-tang.puml)).*

**Bảng 5.2a.** Ánh xạ giữa Dịch vụ Ứng dụng (`Application Layer`) và Đối tượng Dữ liệu (`Data Layer`):

| Dịch vụ Ứng dụng (`Application Layer`) | Đối tượng Dữ liệu sử dụng (`Data Layer`) |
| :--- | :--- |
| `Registration Management` | `Student & Academic Data`, `Class Section Data`, `Registration Data`, `Audit Log Data` |
| `Academic Rule Validation` | `Student & Academic Data`, `Course & Schedule Data`, `Registration Period Data`, `Class Section Data` |
| `Period & Roster Management` | `Registration Period Data`, `Class Section Data`, `Registration Data`, `Audit Log Data` |

---

## 3. Ma trận Trách nhiệm Tầng & Thành phần (`Layer / Component Responsibility Matrix`)

### 3.1. Trách nhiệm theo 4 Tầng Kiến trúc

| Tầng (`Layer`) | Trách nhiệm tổng quát |
| :--- | :--- |
| **Presentation Layer (Web Frontend)** | Tiếp nhận thao tác người dùng, hiển thị danh mục lớp mở, Thời khóa biểu tuần, thông báo lỗi quy chế cụ thể (`NFR04`) và gửi yêu cầu HTTP/REST JSON tới Backend. |
| **Application / Business Layer (Backend)** | Xác thực phân quyền, điều phối quy trình đăng ký/hủy/đổi lớp và quản trị đợt, đóng gói ngữ cảnh kiểm tra quy chế (`QT01`–`QT06`), quản lý giao dịch ACID (`QT05`, `QT07`) và ghi `Audit Log`. |
| **Data Access Layer** | Cung cấp các giao diện trừu tượng (`I*Repository`) và cài đặt truy vấn SQL/JDBC qua `DatabaseConnectionPool`, thực thi câu lệnh cập nhật sĩ số nguyên tử mức dòng. |
| **Data Store** | Lưu trữ bền vững dữ liệu quan hệ 3NF trên `PostgreSQL`, bảo đảm bất biến toàn vẹn dữ liệu bằng khóa ngoại, ràng buộc `CHECK`, *Partial Unique Index* và sao lưu định kỳ. |

### 3.2. Danh sách & Trách nhiệm 9 Thành phần (`Component List`)

| Tầng (`Layer`) | Thành phần (`Component`) | Lớp / Giao diện đại diện (`Lab 03`) | Trách nhiệm cốt lõi |
| :--- | :--- | :--- | :--- |
| `Presentation` | `Student Registration UI` | `RegistrationPage` (`SCR01`–`SCR03`) | Tra cứu lớp mở (`UC01`), gửi yêu cầu đăng ký (`UC02`), hủy/đổi lớp (`UC04`) và dựng lưới Thời khóa biểu cá nhân (`UC05`). |
| `Presentation` | `Training Admin UI` | Giao diện quản trị (`SCR04`–`SCR05`) | Cấu hình đợt (`UC06`), quản lý danh mục lớp mở (`UC07`), theo dõi sĩ số (`UC08`) và chốt/xuất danh sách lớp (`UC09`). |
| `Application / Business` | `Registration Management` | `RegistrationController` | Điều phối toàn bộ luồng Phân hệ Sinh viên (`UC01`, `UC02`, `UC04`, `UC05`), điều khiển biên giao dịch ACID và ghi `Audit Log`. |
| `Application / Business` | `Academic Rule Validation` | `RuleValidationService`, `IRegistrationRule` (6 Rules) | Thực thi đa hình bộ 6 quy chế (`QT01`–`QT06`) theo chiến lược *Fail-Fast*, trả mã lỗi rõ nguyên nhân. |
| `Application / Business` | `Period & Roster Management` | `TrainingAdminController`, `RosterAndReportService` | Điều phối cấu hình đợt, điều chỉnh sĩ số, lọc & đóng/giữ mở lớp thiếu sĩ số, khóa đợt `FINALIZED` (`QT08`) và kết xuất `ClassRosterDTO`. |
| `Data Access` | `Student & Academic Data Access` | `IStudentRepository`, `SqlStudentRepository` | Truy xuất hồ sơ `Student` kèm lịch sử học phần đã đạt (`AcademicRecord`) phục vụ kiểm tra tiên quyết (`QT02`). |
| `Data Access` | `Section & Period Data Access` | `IPeriodRepository`, `ISectionRepository`, `SqlPeriodRepository`, `SqlSectionRepository` | Truy xuất/cập nhật đợt đăng ký, tìm kiếm lớp mở và thực thi `atomicIncrementEnrollment()` / `atomicDecrementEnrollment()` (`QT05`, `QT07`). |
| `Data Access` | `Registration Data Access` | `IRegistrationRepository`, `SqlRegistrationRepository` | Truy vấn danh sách phiếu hiệu lực, lưu phiếu `REGISTERED`, cập nhật trạng thái `DROPPED` và `batchUpdateStatusBySection(..., CANCELLED)`. |
| `Data Store` | `Course Registration DB` | `PostgreSQL DBMS` | Lưu trữ 3NF, thực thi khóa mức dòng (*Row-Level Exclusive Lock*), `CHECK` và *Partial Unique Index*. |

* **Lý do tách / gộp Component:** Tách `Student Registration UI` và `Training Admin UI` để cô lập hoàn toàn phân quyền ngay từ giao diện; tách `Academic Rule Validation` khỏi `Registration Management` nhằm giữ nguyên tắc **SRP/OCP** khi bổ sung quy chế mới (`NFR06`); đồng thời gộp `Period` và `Section` vào `Section & Period Data Access` vì mỗi `ClassSection` luôn gắn chặt với một `RegistrationPeriod` trong các truy vấn lọc và khóa sĩ số.

---

## 4. Biểu đồ Gói Mã nguồn & Phụ thuộc (`Package & Dependency Diagram`)

![Biểu đồ Gói Mã nguồn và Phụ thuộc](../../renders/lab-05/package-dependency.png)
*Hình 5.3. Biểu đồ gói mã nguồn (Package Diagram) và quan hệ phụ thuộc tuân thủ DIP của dịch vụ Backend (mã nguồn: [package-dependency.puml](../../diagrams/lab-05/package-dependency.puml)).*

Ở mức tổ chức mã nguồn Backend, hệ thống được chia thành **4 gói chính** ánh xạ trực tiếp với kiến trúc 4 tầng:
* **`api`** (`controllers`, `dto`): tiếp nhận yêu cầu HTTP/JSON, kiểm tra xác thực JWT và chuyển đổi DTO (`ActionResult`, `PeriodConfigDTO`, `SectionStatDTO`, `ClassRosterDTO`, `TimetableView`).
* **`application`** (`services`, `rules`): chứa `RuleValidationService`, `RosterAndReportService` và 6 lớp cài đặt `IRegistrationRule` (`QT01`–`QT06`).
* **`domain`** (`entities`, `repositories`): chứa lõi thực thể miền (`User` $\rightarrow$ `Student`, `AcademicStaff`, `RegistrationPeriod`, `Course`, `ClassSection`, `ScheduleSlot`, `AcademicRecord`, `Registration`) và **4 giao diện `I*Repository`**.
* **`infrastructure`** (`config`, `persistence`): chứa `DatabaseConnectionPool` và 4 lớp cài đặt SQL (`Sql*Repository`).

**Bảng giải thích các hướng phụ thuộc chính:**

| Phụ thuộc (`Source` $\rightarrow$ `Target`) | Ý nghĩa kiến trúc & Nguyên tắc kiểm soát |
| :--- | :--- |
| `Presentation` $\rightarrow$ `api` (`RegistrationController`, `TrainingAdminController`) | Giao tiếp một chiều qua HTTP/REST JSON; Frontend **không** gọi trực tiếp Service hay Data Access. |
| `api` $\rightarrow$ `application` & `domain` | Controller gọi dịch vụ kiểm tra quy chế/báo cáo và làm việc qua các giao diện `I*Repository` cùng thực thể miền, không phụ thuộc cài đặt SQL. |
| `application` $\rightarrow$ `domain` | Toàn bộ quy chế `QT01`–`QT06` và xử lý chốt đợt vận hành thuần trên mô hình đối tượng miền, dễ dàng viết *Unit Test* độc lập CSDL. |
| `infrastructure` $\dashrightarrow$ `domain` (`<<implements>>`) | **Nguyên lý Đảo ngược Phụ thuộc (DIP):** Tầng hạ tầng phụ thuộc ngược vào các interface `I*Repository` trong `domain`; không tồn tại chu trình phụ thuộc ngược từ `domain`/`application` xuống `infrastructure`. |

---

## 5. Ma trận Ánh xạ Chức năng – Thành phần (`Function–Component Mapping Matrix`)

Ánh xạ đầy đủ cả **12 System Functions (`F01`–`F12`)** từ [Lab 02 — Phần 3](../lab-02/03-MoHinhChucNang.md) vào các thành phần kiến trúc:

| Mã | Chức năng hệ thống (`System Function`) | Presentation Component | Application / Business Component | Data Access Component |
| :---: | :--- | :--- | :--- | :--- |
| **`F01`** | Cấu hình đợt đăng ký & hạn mức tín chỉ | `Training Admin UI` | `Period & Roster Management` | `Section & Period Data Access` |
| **`F02`** | Quản lý danh mục lớp học phần mở & chỉ tiêu sĩ số | `Training Admin UI` | `Period & Roster Management` | `Section & Period Data Access` |
| **`F03`** | Theo dõi tỷ lệ lấp đầy & cảnh báo lớp quá tải/thiếu sĩ số | `Training Admin UI` | `Period & Roster Management` | `Section & Period Data Access`, `Registration Data Access` |
| **`F04`** | Đóng cổng, lọc & hủy lớp thiếu sĩ số tối thiểu | `Training Admin UI` | `Period & Roster Management` | `Section & Period Data Access`, `Registration Data Access` |
| **`F05`** | Chốt kết quả chỉ đọc & kết xuất danh sách lớp chính thức | `Training Admin UI` | `Period & Roster Management` | `Section & Period Data Access`, `Registration Data Access` |
| **`F06`** | Tìm kiếm & lọc danh mục lớp học phần mở | `Student Registration UI` | `Registration Management` | `Section & Period Data Access` |
| **`F07`** | Hiển thị chi tiết lớp mở & số chỗ trống thời gian thực | `Student Registration UI` | `Registration Management` | `Section & Period Data Access` |
| **`F08`** | Tổng hợp kết quả đăng ký & dựng lưới Thời khóa biểu tuần | `Student Registration UI` | `Registration Management` | `Registration Data Access`, `Section & Period Data Access` |
| **`F09`** | Kiểm tra thời hạn mở cổng & điều kiện học vụ (`QT01`–`QT04`, `QT06`) | `Student Registration UI` | `Academic Rule Validation` | `Student & Academic Data Access`, `Section & Period Data Access`, `Registration Data Access` |
| **`F10`** | Khóa & cập nhật sĩ số nguyên tử, lưu bản ghi đăng ký (`QT05`) | `Student Registration UI` | `Registration Management`, `Academic Rule Validation` | `Section & Period Data Access`, `Registration Data Access` |
| **`F11`** | Xử lý hủy lớp & hoàn trả chỗ trống tức thời (`QT07`) | `Student Registration UI` | `Registration Management`, `Academic Rule Validation` | `Section & Period Data Access`, `Registration Data Access` |
| **`F12`** | Xử lý đổi lớp nguyên tử bảo toàn lớp cũ (`QT07`) | `Student Registration UI` | `Registration Management`, `Academic Rule Validation` | `Section & Period Data Access`, `Registration Data Access` |

---

## 6. Ma trận Ánh xạ Khái niệm Miền – Thành phần (`Domain Concept–Component Mapping Matrix`)

Ánh xạ đủ **8 Domain Concepts** từ [Lab 03 — Phần A](../lab-03/01-PhanTichMien-va-AnalysisClass.md) vào các thành phần kiến trúc:

| Khái niệm miền (`Domain Concept`) | Thành phần xử lý nghiệp vụ (`Business Component`) | Thành phần truy xuất / lưu trữ (`Data Access`) |
| :--- | :--- | :--- |
| `Student` | `Registration Management`, `Academic Rule Validation` | `Student & Academic Data Access` |
| `AcademicStaff` | `Period & Roster Management` | `Student & Academic Data Access` *(xác thực danh tính qua `User`)* |
| `RegistrationPeriod` | `Period & Roster Management`, `Academic Rule Validation` | `Section & Period Data Access` |
| `Course` | `Academic Rule Validation`, `Registration Management` | `Section & Period Data Access`, `Student & Academic Data Access` |
| `AcademicRecord` | `Academic Rule Validation` *(kiểm tra `QT02`)* | `Student & Academic Data Access` |
| `ClassSection` | `Registration Management`, `Academic Rule Validation`, `Period & Roster Management` | `Section & Period Data Access` |
| `ScheduleSlot` *(Value Object)* | `Academic Rule Validation` (`QT04`), `Registration Management` (`F08`), `Period & Roster Management` (`F02`) | `Section & Period Data Access` |
| `Registration` | `Registration Management`, `Academic Rule Validation`, `Period & Roster Management` | `Registration Data Access` |

* **Lý do không ánh xạ 1–1 giữa Domain Concept và Component kiến trúc:**
  * *Domain Concept* phản ánh các khái niệm dữ liệu và hành vi nghiệp vụ cốt lõi của bài toán (trả lời câu hỏi hệ thống **lưu và biểu diễn cái gì**), trong khi *Architectural Component* được tổ chức theo **mục đích xử lý, chu kỳ thay đổi và ranh giới bảo mật/tải** (trả lời câu hỏi **xử lý ở đâu và tách tầng thế nào**).
  * Ví dụ cụ thể: Thành phần **`Academic Rule Validation`** không sở hữu riêng một thực thể đơn lẻ mà cần phối hợp cùng lúc **7 Domain Concepts** (`Student`, `AcademicRecord`, `RegistrationPeriod`, `Course`, `ClassSection`, `ScheduleSlot`, `Registration`) để kiểm tra `QT01`–`QT06`; ngược lại, khái niệm **`ClassSection`** tham gia xuyên suốt cả 3 thành phần nghiệp vụ (`Registration Management` khi tra cứu/đăng ký, `Academic Rule Validation` khi kiểm tra trùng lịch/sĩ số và `Period & Roster Management` khi mở/chốt/hủy lớp thiếu sĩ số).

---

## 7. Ghi chú Quyết định Kiến trúc (`Architecture Decision Notes — ADR`) & Kịch bản Kiểm chứng

### 7.1. Ghi chú Quyết định Kiến trúc (`ADR-01` – `ADR-04`)

| Mã ADR | Quyết định kiến trúc | Lý do lựa chọn | Lợi ích đạt được | Hạn chế & Giải pháp kiểm soát |
| :--- | :--- | :--- | :--- | :--- |
| **`ADR-01`** | Áp dụng **Layered Architecture 4 tầng (Modular Monolith)** chia 4 package `api`, `application`, `domain`, `infrastructure`. | Quy mô ~10.000 SV, ~500 lớp/kỳ với 1.500–2.000 CCU cần bảo đảm giao dịch ACID chặt chẽ hơn là phân tán nhiều service. | Triển khai gọn, dễ debug, dễ bảo đảm toàn vẹn giao dịch `QT05`/`QT07` và phân chia rạch ròi trách nhiệm giữa các tầng. | Chung một tiến trình ứng dụng dễ bị ảnh hưởng nếu có truy vấn nặng; giảm thiểu bằng `Connection Pooling`, index DB và tách đường đọc/thống kê. |
| **`ADR-02`** | Thực thi **`atomicIncrementEnrollment()` mức dòng (`QT05`)** trong `ACID Transaction` (`QT07`) kết hợp ràng buộc `CHECK` & *Partial Unique Index* (`QT06`). | Nếu chỉ kiểm tra sĩ số bằng `SELECT` ở tầng Service sẽ xảy ra *Race Condition* vượt `maxSlots` khi hàng trăm sinh viên cùng bấm vào slot cuối. | Bảo đảm tuyệt đối **0% vượt sĩ số tối đa**, không tạo phiếu đăng ký trùng khi bấm đúp, hoàn tác toàn vẹn lớp cũ khi đổi lớp lỗi. | Phát sinh cạnh tranh khóa mức dòng trên các lớp "hot" ở giây đầu mở cổng; xử lý nhanh nhờ chỉ update 1 dòng theo khóa chính `section_id` (độ trễ rất thấp) và dùng `Rate Limiting` tại Nginx. |
| **`ADR-03`** | Áp dụng **Strategy Pattern (`IRegistrationRule`)** cho `QT01`–`QT06` và **DIP (4 `I*Repository`)**. | Quy chế đào tạo tín chỉ có thể thay đổi theo năm học/học kỳ (`NFR06`) và tầng lưu trữ cần tách khỏi logic nghiệp vụ. | Thêm/sửa/tắt một quy tắc chỉ cần viết lớp mới cài `IRegistrationRule` (đạt **OCP**); dễ thay thế hạ tầng lưu trữ hoặc chạy *Unit Test* giả lập Repository. | Tăng số lượng lớp và interface trong mã nguồn so với viết trực tiếp trong Controller; bù lại giúp hệ thống tránh phình to thành *God Class*. |
| **`ADR-04`** | Tách **2 cổng UI (`Student` / `Admin`)**, đặt **Nginx Reverse Proxy** (HTTPS/TLS + Rate Limiting) trước REST API và cách ly **PostgreSQL** trong mạng nội bộ. | Đáp ứng `NFR03` ($\ge 99\%$ uptime), `NFR05` (phân quyền chặt 2 Primary Actors) và chống quá tải giờ mở cổng (`NFR01`). | Ngăn truy cập trái phép vào CSDL từ Internet, giảm tải cho Backend trước lưu lượng đột biến và tách biệt luồng sử dụng hai nhóm người dùng. | Thêm điểm cấu hình Reverse Proxy và quản lý chứng chỉ TLS ở lớp vận hành hạ tầng. |

### 7.2. Kịch bản Thực nghiệm Kiểm chứng Kiến trúc (*Architecture Walkthrough*)

Minh họa một lượt xử lý thực tế xuyên qua cả 4 tầng của kiến trúc khi **Sinh viên `20235001`** bấm đăng ký lớp **`152304` (Học phần `IT3120`)** trong đợt **`20261_D1`**:

1. **`Presentation Layer` (`Student Registration UI`):** `RegistrationPage` gửi yêu cầu `POST /api/v1/registrations` với `{ "periodId": "20261_D1", "sectionId": "152304" }` kèm `Authorization: Bearer <JWT>` qua HTTPS tới Nginx Reverse Proxy.
2. **`Application / Business Layer` (`Registration Management`):** Sau khi Nginx chuyển tiếp qua HTTP nội bộ, `RegistrationController` giải mã JWT lấy `studentId = "20235001"` (vai trò `STUDENT`) và nạp ngữ cảnh từ 4 `I*Repository`.
3. **`Application / Business Layer` (`Academic Rule Validation`):** `RuleValidationService` thực thi tuần tự 6 `IRegistrationRule` theo chiến lược *Fail-Fast* (`QT01` mở cổng $\rightarrow$ `QT06` chưa đăng ký `IT3120` $\rightarrow$ `QT02` đã đạt môn tiên quyết $\rightarrow$ `QT03` không vượt trần tín chỉ $\rightarrow$ `QT04` không trùng `ScheduleSlot` $\rightarrow$ `QT05` còn chỗ).
4. **`Data Access Layer` & `Data Store` (`Section & Period Data Access` $\rightarrow$ `PostgreSQL`):** Trong cùng `ACID Transaction`, `SqlSectionRepository.atomicIncrementEnrollment("152304")` chạy câu lệnh `UPDATE class_sections SET enrolled_count = enrolled_count + 1 WHERE section_id = '152304' AND status = 'OPEN' AND enrolled_count < max_slots` (khóa mức dòng chỉ trên bản ghi `152304`).
5. **`Data Access Layer` & `Data Store` (`Registration Data Access` $\rightarrow$ `PostgreSQL`):** `SqlRegistrationRepository.save()` chèn bản ghi `Registration` (`REGISTERED`) thỏa *Partial Unique Index*, sau đó commit giao dịch và ghi nhận `Audit Log` (`NFR07`).
6. **`Presentation Layer`:** API trả về HTTP `201 Created` với `ActionResult(true, "SUCCESS", ...)` trong $\le 3$ giây (`NFR01`); `Student Registration UI` cập nhật số chỗ còn trống và hiển thị lớp `IT3120` ngay trên lưới Thời khóa biểu tuần.

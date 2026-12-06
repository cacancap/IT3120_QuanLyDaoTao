# Quy tắc làm việc cho agent — IT3120 (Hệ thống Đăng ký Tín chỉ Trực tuyến)

## 1. Phạm vi đề tài và nguồn tham chiếu

* **Đề tài:** Phân tích và Thiết kế **Hệ thống Đăng ký Tín chỉ Trực tuyến** (*Online Credit Registration System*) cho một trường đại học đào tạo theo học chế tín chỉ.
* **Nguồn chuẩn duy nhất (Single Source of Truth):** Luôn bám sát [Bối cảnh, Phạm vi và Quy ước Chuẩn](docs/boi-canh-va-pham-vi.md) về bối cảnh, bộ số liệu giả định, phạm vi 2 tầng, 8 quy tắc nghiệp vụ `QT01`–`QT08` và quy ước mã truy vết.
* **Phạm vi 2 tầng:**
  * *Mức tổng quan toàn hệ thống:* 2 tác nhân chuẩn (`Sinh viên`, `Cán bộ Phòng Đào tạo`) và 6 quy trình (`P01`–`P06`) từ mở đợt đến chốt & xuất danh sách lớp (bên thụ hưởng ngoại tuyến là giảng viên nằm ngoài tác nhân tương tác hệ thống).
  * *Mức thiết kế & đặc tả chi tiết trọng tâm:* Đặc tả chi tiết 4 Use Case đại diện tại Lab 02 (`UC02`, `UC04`, `UC07`, `UC09`); thiết kế hướng đối tượng, hành vi và REST API (Lab 03–05) giữ trọng tâm ở **Phân hệ Sinh viên** (*Tra cứu lớp mở*, *Đăng ký lớp học phần*, *Hủy/Đổi lớp học phần*, *Xem kết quả & Thời khóa biểu cá nhân*).
* **Đề bài từng Lab & khung báo cáo:** Đối chiếu đầy đủ với 5 đề bài tại `docs/specs/` ([Lab 01](docs/specs/Lab01_OOAD.md) · [Lab 02](docs/specs/Lab02_OOAD.md) · [Lab 03](docs/specs/Lab03_OOAD.md) · [Lab 04](docs/specs/Lab04_Behaviour_Analysis.md) · [Lab 05](docs/specs/Lab05_Architecture_Design.md)) và [Khung Báo cáo Cuối kỳ](report/report-outline.md).

## 2. Nguyên tắc giả định nhất quán

* Nhóm **được phép xây dựng bối cảnh và số liệu giả định hợp lý** để minh họa phương pháp phân tích, thiết kế.
* Mọi số liệu giả định (bối cảnh trường ~10.000 SV, ~500 lớp/kỳ mới chuyển đổi sang học chế tín chỉ, hiện đăng ký bằng phiếu giấy kết hợp nhập & rà soát Excel thủ công; hiện trạng 20–30 phút/lượt, 15–20% lỗi quy chế, chốt lớp 3–5 ngày $\rightarrow$ mục tiêu $\le 5$ phút, $< 1\%$ lỗi, 0% vượt sĩ số tối đa, phản hồi tra cứu $\le 2$ giây, kiểm tra & xác nhận $\le 3$ giây, chốt lớp $< 1$ ngày, uptime $\ge 99\%$) phải **ghi chú minh bạch là số liệu giả định minh họa phương pháp** và **giữ khớp 100% xuyên suốt** từ Lab 01 (`Canvas`, `Business Problem`) $\rightarrow$ Lab 02 (`BR`, `NFR`) $\rightarrow$ Lab 05 (`Quality Attributes`, `Architecture`).
* Tránh viết `User Problem Statement` hoặc `Business Problem` theo kiểu nhảy thẳng vào tính năng (như *"vì chưa có web..."*); tập trung nêu rõ nút thắt vận hành/trải nghiệm, nguyên nhân gốc và tác động đo được.

## 3. Giải thích khái niệm môn học

Nhóm gồm sinh viên đang học Phân tích và Thiết kế Hướng đối tượng (OOAD):

* Khi giới thiệu thuật ngữ hoặc chữ viết tắt lần đầu, nêu tên chuẩn, giải thích ngắn gọn bằng tiếng Việt và chỉ rõ khái niệm dùng ở đầu ra nào.
* Minh họa bằng tình huống thực tế của **Hệ thống Đăng ký Tín chỉ Trực tuyến** (ví dụ: `BR` là *giảm tỷ lệ đăng ký sai quy chế xuống < 1%*; `FR` là *tự động kiểm tra trùng lịch và tiên quyết khi sinh viên bấm đăng ký*; `Use Case` là *Đăng ký lớp học phần*; `System Function` là *Kiểm tra trùng lịch học* hoặc *Khóa và trừ sĩ số lớp nguyên tử*).
* Khi hướng dẫn lập bảng hoặc sơ đồ, nêu rõ **đầu vào cần kế thừa, quy ước mã và cách tự kiểm tra tính nhất quán** với các Lab trước.

## 4. Đầu ra bắt buộc theo 5 Lab

### Lab 01 — Khám phá vấn đề (`labs/lab-01/`)
* Danh sách `User Needs` (`UN01`–`UN08`), nhóm nhu cầu Affinity (`G1`–`G4`), và 1 mục minh họa chứng minh nhu cầu trọng tâm bằng bộ số liệu giả định nhất quán.
* `User Problem Statement` và `User Problem Statement Canvas` (đủ ô, có liên kết số liệu).
* `Business Problem` đủ 5 thành phần (Context, Current State, Problem, Impact, Desired State) và chuỗi nhân quả 4 cấp.
* `Lean UX Canvas` đủ 8 ô, giả thuyết `H1` đúng mẫu, và kế hoạch thử nghiệm `MVP / Experiment Plan`.
* `System Request` đủ 11 mục và `Problem Discovery Report` đủ 5 phần kèm câu hỏi phản biện slide 54.

### Lab 02 — Nghiệp vụ, Yêu cầu và Chức năng (`labs/lab-02/`)
* `Stakeholder & Actor List` (phân loại Primary / Secondary / External; 2 Primary Actors) và `JTBD`.
* Mô hình `AS-IS`, bảng `Pain Points` (`PP01`–`PP05`), mô hình `TO-BE` (có sơ đồ quy trình / BPMN Swimlane + phân tích GAP), bảng luồng ngoại lệ và 8 quy tắc nghiệp vụ `QT01`–`QT08`.
* Danh mục `Business Requirements` (`BR01`–`BR05`), `Functional Requirements` (`FR01`–`FR11`, ưu tiên MoSCoW), `Non-functional Requirements` (`NFR01`–`NFR07`, có tiêu chí kiểm chứng) và mô tả phạm vi/ranh giới hệ thống.
* `System Use Case List` (`UC01`–`UC09`), sơ đồ `Use Case Diagram (UML)` (có `<<include>>`/`<<extend>>`) và **đặc tả chi tiết 4 UC đại diện (`UC02`, `UC04`, `UC07`, `UC09`)**.
* Cây phân rã chức năng (`Functional Decomposition` tối thiểu **10 System Functions**, đề xuất `F01`–`F12`), `System Function List` và **Ma trận truy vết toàn diện** `BR -> FR/NFR -> UC -> Functions`.

### Lab 03 — Phân tích miền và Thiết kế lớp (`labs/lab-03/`)
* **Phần A (Structural Analysis):** `Noun/Verb Extraction` $\rightarrow$ `Noun Dictionary` $\rightarrow$ `Domain Model / Concept Map` $\rightarrow$ `Multiplicity` $\rightarrow$ `Analysis Class Diagram` $\rightarrow$ `Object Diagram` (kịch bản cụ thể) $\rightarrow$ Đối chiếu `System Functions` với `Domain Concepts`.
* **Phần B (Class Design — 6 tài liệu bắt buộc):** Danh sách `Design Classes` (mô hình BCE + Repository) kèm lý do chuyển đổi, `Bảng CRC`, Đặc tả thuộc tính (kiểu dữ liệu) và phương thức (tham số, kiểu trả về), `Design Class Diagram (UML)`, `Bảng cộng tác lớp` cho luồng trọng tâm **Đăng ký lớp học phần** (luồng chính + tối thiểu 2 luồng ngoại lệ), và `Bảng tự đánh giá thiết kế` ($\ge 3$ vấn đề, cách sửa và lý do kỹ thuật).

### Lab 04 — Phân tích hành vi (`labs/lab-04/`)
* Đủ **5 sản phẩm bắt buộc** cho luồng trọng tâm **Đăng ký lớp học phần**:
  1. `Use Case Scenario` (Main Flow đánh số bước + Alternative/Exception Flows).
  2. `Sequence Diagram` (có `alt`/`opt` xử lý ngoại lệ và đối chiếu Message $\leftrightarrow$ Operation với Lab 03).
  3. `Communication Diagram` (dùng cùng tập Objects/Messages với Sequence Diagram, đánh số phân cấp).
  4. `Activity Diagram` (có Swimlanes, Decision Nodes, nhánh xử lý song song `Fork/Join` nếu phù hợp).
  5. `State Machine Diagram` (vòng đời `ClassSection` và/hoặc `Registration` kèm `State Transition Table`) + chuyển tiếp sang `Method Design` cho các phương thức lõi.

### Lab 05 — Thiết kế kiến trúc & Giao diện API (`labs/lab-05/`)
* Đủ **7 sản phẩm bắt buộc** của `Lab05_Architecture_Design.md`:
  1. `Quality Attribute–Architecture Implication Matrix` ($\ge 3$ thuộc tính chất lượng).
  2. `Architecture Diagram` (Layered Architecture + EA View 3 tầng).
  3. `Layer/Component Responsibility Matrix`.
  4. `Dependency Diagram` & giải thích hướng phụ thuộc.
  5. `Function–Component Mapping Matrix`.
  6. `Domain Concept–Component Mapping Matrix`.
  7. `Architecture Decision Notes` (quyết định, lý do, lợi ích, hạn chế — đặc biệt cơ chế khóa giao dịch atomic cho `QT05`).
* Mở rộng cho Chương 5 Báo cáo: `Package Diagram`, `Deployment Diagram` (Client – App Server/Nginx – PostgreSQL), thiết kế `Interface (REST API)` (quy ước `/api/v1`, bảng mã lỗi đồng nhất `QT01`–`QT08` với Lab 04, danh sách endpoint cho `UC01`–`UC09`, đặc tả JSON mẫu `UC02`) và `UI Design` (Screen Flow `SCR00`–`SCR05`, bảng cảnh báo quy chế).

## 5. Quy ước thư mục, sơ đồ và đồng bộ

* Bài làm từng Lab đặt tại `labs/lab-01/` … `labs/lab-05/`; không sửa nội dung các đề bài gốc trong `docs/specs/`.
* Sơ đồ PlantUML đặt tại `diagrams/lab-02/` … `diagrams/lab-05/`; ảnh kết xuất đặt trong `renders/` thông qua `scripts/render.ps1`, `scripts/render-puml-online.py` hoặc GitHub Actions `.github/workflows/render-plantuml.yml`. Có thể dùng Mermaid trực tiếp trong Markdown cho sơ đồ nhanh và PlantUML cho biểu đồ UML chuẩn nộp báo cáo.
* Tài liệu đồng bộ Báo cáo cuối kỳ tham chiếu tại [report/report-outline.md](report/report-outline.md) và chỉ đồng bộ lên Google Docs khi người dùng yêu cầu.

## 6. Quy ước phát triển MVP (`mvp/`)

* **Nhánh & Thư mục làm việc:** Mã nguồn MVP phát triển trên nhánh **`feat/mvp`** (tạo PR về `main`) và đặt trọn trong thư mục **`mvp/`** (`mvp/backend/`, `mvp/frontend/`, `mvp/docker-compose.yml`). Không làm thay đổi tài liệu đã hoàn thành ở `docs/`, `labs/`, `diagrams/`, `report/`.
* **Tech Stack chuẩn:**
  * *Backend:* Java 21 target (chạy trên OpenJDK 25) + Spring Boot 3.5.x + Maven Wrapper (`./mvnw` / `mvnw.cmd`) + Spring JDBC (`NamedParameterJdbcTemplate`) + Flyway + Spring Security / JWT (`JJWT`).
  * *Frontend:* React 18 + Vite + TypeScript + Tailwind CSS.
  * *Database:* PostgreSQL 16 (chạy qua Docker Compose).
* **Tuân thủ kiến trúc Lab 03–05:**
  * Chia 4 gói rõ ràng (`api`, `application`, `domain`, `infrastructure`) theo nguyên lý DIP (4 giao diện `I*Repository`) và OCP/Strategy (`IRegistrationRule` cho `QT01`–`QT06`).
  * Khung phản hồi API thống nhất `ActionResult` (`{ success, code, message, data }`) với bộ mã lỗi chuẩn `QT01`–`QT08`, `ERR_NOT_FOUND`, `ERR_AUTH`, `ERR_SYSTEM`.
  * **Quy ước `QT03` khi hủy lớp (`GD04` — Phương án b):** Trong thời gian đợt đang `OPEN`, cho phép sinh viên hủy lớp ngay cả khi tổng tín chỉ còn lại dưới `minCredits`, kèm cảnh báo mềm trên API/UI; ngưỡng `maxCredits` vẫn kiểm soát cứng khi đăng ký/đổi lớp.
* **Lộ trình 2 Milestone:**
  * *Milestone 1:* Hoàn thiện Core Backend + Student Portal (`SCR00`–`SCR03`: `UC01`, `UC02`, `UC04`, `UC05`) + kiểm thử tranh chấp `QT05` và đổi lớp nguyên tử `QT07`.
  * *Milestone 2:* Hoàn thiện Admin Portal (`SCR04`–`SCR05`: `UC06`–`UC09`, chốt đợt `FINALIZED` & xuất CSV) + Nginx Reverse Proxy.

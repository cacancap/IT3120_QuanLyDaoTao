# Lab 03 — Phần A: Phân tích Cấu trúc Miền & Mô hình Lớp Phân tích (`Structural Analysis`)

* **Đề tài:** Hệ thống Đăng ký Tín chỉ Trực tuyến (*Online Credit Registration System*).
* **Chuẩn tham chiếu:** [Bối cảnh & Phạm vi](../../docs/boi-canh-va-pham-vi.md) · [Đề bài Lab 03](../../docs/specs/Lab03_OOAD.md#3-phần-a-structural-analysis--domain-modeling--analysis-class) · [Lab 02 — Phần 2](../../labs/lab-02/02-MoHinhYeuCau.md) · [Lab 02 — Phần 3](../../labs/lab-02/03-MoHinhChucNang.md)
* **Ánh xạ báo cáo:** Nguồn trực tiếp cho **Mục 3.1. Phân tích cấu trúc** (Chương 3 Báo cáo), đồng bộ 2 Primary Actors (`Sinh viên`, `Cán bộ Phòng Đào tạo`) và chuẩn hóa quy ước tên lớp/thuộc tính tiếng Anh (`PascalCase` / `camelCase`) xuyên suốt để khớp hoàn toàn với Phần B.

---

## 1. Trích xuất Danh từ / Động từ (`Noun & Verb Extraction`)

> **Khái niệm môn học:** **Domain Concept (Khái niệm miền)** là đối tượng, thực thể, sự kiện hoặc cụm thông tin có ý nghĩa sống còn trong nghiệp vụ cần được hệ thống lưu trữ và quản lý. Bước trích xuất danh từ giúp lọc ra các khái niệm thực thể/giá trị (*Entity / Value Object*) và tách riêng các động từ hành vi để chuyển sang `System Functions` hoặc phương thức ở Phần B.

Từ đặc tả quy trình `P01`–`P06` và 4 Use Case đại diện (`UC02`, `UC04`, `UC07`, `UC09`):
* **Cụm danh từ chính:** *Sinh viên, Cán bộ Phòng Đào tạo, Đợt đăng ký (học kỳ, khung giờ mở/đóng, hạn mức tín chỉ), Học phần (tên môn, số tín chỉ, môn tiên quyết), Kết quả học tập (điểm số, trạng thái đạt), Lớp học phần (mã lớp, giảng viên phụ trách, sĩ số tối thiểu/tối đa/hiện tại), Lịch học (thứ, tiết bắt đầu/kết thúc, tuần học, phòng học), Phiếu đăng ký học phần (mã đăng ký, thời gian đăng ký, trạng thái)*.
* **Động từ hành động chính:** *mở đợt đăng ký, tra cứu lớp mở, đăng ký lớp, hủy/đổi lớp, kiểm tra quy chế, chốt danh sách*.

---

## 2. Từ điển Miền Nghiệp vụ (`Noun Dictionary`)

| Thuật ngữ (`Term`) | Phân loại (`Type`) | Ý nghĩa nghiệp vụ (`Description`) | Ghi chú thiết kế (`Note`) |
| :--- | :--- | :--- | :--- |
| **Sinh viên** | Entity | Người học tham gia tra cứu, đăng ký, hủy/đổi lớp và xem thời khóa biểu. | Giữ lại (`Student`) |
| **Cán bộ Phòng Đào tạo** | Entity | Người cấu hình đợt, quản lý lớp mở, theo dõi sĩ số và chốt danh sách. | Giữ lại (`AcademicStaff`) |
| **Đợt đăng ký** | Entity | Khung thời gian mở/đóng cổng, hạn mức tín chỉ và trạng thái đợt theo học kỳ. | Giữ lại (`RegistrationPeriod`) |
| **Học phần** | Entity | Môn học trong chương trình đào tạo và điều kiện tiên quyết (`QT02`). | Giữ lại (`Course`) |
| **Lớp học phần** | Entity | Lớp mở cụ thể của một học phần trong kỳ (giảng viên phụ trách, sĩ số, trạng thái). | Giữ lại (`ClassSection`) |
| **Kết quả học tập** | Entity | Lịch sử các học phần sinh viên đã hoàn thành ở các kỳ trước. | Giữ lại (`AcademicRecord`) — kiểm tra `QT02` |
| **Phiếu đăng ký học phần** | Entity | Bản ghi giao dịch xác nhận sinh viên đăng ký, rút hoặc bị gỡ khỏi lớp học phần. | Giữ lại (`Registration`) |
| **Lịch học** | Value Object | Khung thời gian và phòng học (`thứ`, `tiết`, `tuần`, `phòng`). | Giữ lại (`ScheduleSlot`) — *Immutable* |
| **Đăng ký** | Action | Hành động sinh viên gửi yêu cầu đăng ký lớp học phần. | Loại $\rightarrow$ `UC02` / `F09`, `F10` |
| **Hủy / Đổi lớp** | Action | Hành động sinh viên rút lớp hoặc chuyển sang lớp mới cùng học phần. | Loại $\rightarrow$ `UC04` / `F11`, `F12` |
| **Chốt danh sách** | Action | Hành động đóng cổng, xử lý lớp thiếu sĩ số và khóa chỉ đọc kết quả cuối đợt. | Loại $\rightarrow$ `UC09` / `F04`, `F05` |
| **Mở đợt đăng ký** | Action | Hành động thiết lập khung giờ, hạn mức tín chỉ và kích hoạt cổng đăng ký. | Loại $\rightarrow$ `UC06` / `F01` |

*(Lưu ý phạm vi: Theo phạm vi 2 tác nhân chuẩn đã chốt, hệ thống không có phân hệ đăng nhập riêng cho Giảng viên nên không tách thực thể `Instructor`; thông tin giảng viên được quản lý dưới dạng thuộc tính mô tả `instructorName` trên thực thể `ClassSection`.)*

---

## 3. Danh mục Domain Concepts & Thông tin chính (`Key Information`)

| Khái niệm miền | Tên lớp phân tích | Thông tin chính (`Key Information`) | Ý nghĩa phục vụ đăng ký & kiểm tra quy chế |
| :--- | :--- | :--- | :--- |
| **Sinh viên** | `Student` | `studentId`, `fullName`, `major`, `cohort` | Định danh người học thực hiện tra cứu, đăng ký, hủy/đổi lớp và xem Thời khóa biểu. |
| **Cán bộ Phòng Đào tạo** | `AcademicStaff` | `staffId`, `fullName`, `department` | Định danh cán bộ phụ trách mở đợt, quản lý lớp mở và chốt danh sách cuối đợt. |
| **Đợt đăng ký** | `RegistrationPeriod` | `periodId`, `semesterId`, `openAt`, `closeAt`, `minCredits`, `maxCredits`, `status` | Kiểm tra khung giờ mở cổng (`QT01`), đối chiếu hạn mức tín chỉ (`QT03`) và khóa chỉ đọc (`QT08`). |
| **Học phần** | `Course` | `courseId`, `courseName`, `credits` | Cung cấp thông tin môn học, số tín chỉ và danh sách học phần tiên quyết (`QT02`, `QT03`, `QT06`). |
| **Kết quả học tập** | `AcademicRecord` | `recordId`, `semesterId`, `grade`, `passed` | Lưu lịch sử các học phần sinh viên đã đạt ở kỳ trước để đối chiếu điều kiện tiên quyết (`QT02`). |
| **Lớp học phần** | `ClassSection` | `sectionId`, `instructorName`, `minSlots`, `maxSlots`, `enrolledCount`, `status` | Hiển thị sĩ số trống theo thời gian thực, kiểm tra giới hạn sĩ số (`QT05`) và lọc lớp thiếu sĩ số tối thiểu. |
| **Lịch học** *(Value Object)* | `ScheduleSlot` | `dayOfWeek`, `startPeriod`, `endPeriod`, `weekPattern`, `room` | Dựng Thời khóa biểu cá nhân và đối chiếu giao cắt khung giờ để chặn trùng lịch (`QT04`). |
| **Phiếu đăng ký học phần** | `Registration` | `registrationId`, `registeredAt`, `status` | Ghi nhận kết quả đăng ký, trạng thái rút/đổi hoặc hủy do đóng lớp (`QT07`), phục vụ xuất danh sách lớp. |

---

## 4. Bản đồ Khái niệm (`Concept Map`) & Bội số Quan hệ (`Multiplicity`)

### 4.1. Bản đồ Khái niệm (`Concept Map`)

```mermaid
flowchart TD
    CBDT["Cán bộ Phòng Đào tạo (AcademicStaff)"] -->|"cấu hình / mở"| Dot["Đợt đăng ký (RegistrationPeriod)"]
    CBDT -->|"quản lý mở / hủy"| LHP["Lớp học phần (ClassSection)"]
    Dot -->|"tổ chức"| LHP
    HP["Học phần (Course)"] -->|"là tiên quyết của"| HP
    HP -->|"mở thành"| LHP
    LHP -->|"có khung giờ"| LH["Lịch học (ScheduleSlot)"]
    SV["Sinh viên (Student)"] -->|"sở hữu"| KQ["Kết quả học tập (AcademicRecord)"]
    KQ -->|"ghi nhận của"| HP
    SV -->|"thực hiện"| PDK["Phiếu đăng ký học phần (Registration)"]
    PDK -->|"đăng ký vào"| LHP
```

### 4.2. Bảng Xác định `Multiplicity` & Ngữ nghĩa 10 Quan hệ

| STT | Lớp 1 | Multiplicity | Lớp 2 | Loại quan hệ | Giải thích ý nghĩa hai đầu quan hệ |
| :---: | :--- | :---: | :--- | :--- | :--- |
| **1** | **Cán bộ Phòng Đào tạo** (`AcademicStaff`) | `1` — `0..*` | **Đợt đăng ký** (`RegistrationPeriod`) | Association | Một cán bộ Phòng Đào tạo có thể chưa cấu hình hoặc cấu hình nhiều đợt đăng ký qua các học kỳ; mỗi đợt do một cán bộ khởi tạo. |
| **2** | **Cán bộ Phòng Đào tạo** (`AcademicStaff`) | `1..*` — `0..*` | **Lớp học phần** (`ClassSection`) | Association | Nhiều cán bộ Phòng Đào tạo có thể phối hợp quản lý, điều chỉnh danh mục lớp học phần mở; mỗi lớp học phần do ít nhất một cán bộ phụ trách quản lý. |
| **3** | **Đợt đăng ký** (`RegistrationPeriod`) | `1` — `0..*` | **Lớp học phần** (`ClassSection`) | Aggregation | Mỗi `RegistrationPeriod` đại diện cho kỳ tổ chức đăng ký của một học kỳ (gồm cả đợt chính và đợt điều chỉnh) và tổ chức `0` (khi mới khởi tạo ở `F01`) hoặc nhiều lớp học phần mở; mỗi lớp học phần mở đều thuộc về một đợt đăng ký xác định. |
| **4** | **Học phần** (`Course` — tiên quyết) | `0..*` — `0..*` | **Học phần** (`Course` — môn sau) | Self-Association | Một học phần có thể yêu cầu nhiều học phần tiên quyết hoặc là tiên quyết cho nhiều học phần khác (`QT02`). |
| **5** | **Học phần** (`Course`) | `1` — `0..*` | **Lớp học phần** (`ClassSection`) | Association | Một học phần có thể chưa mở lớp trong kỳ hoặc được mở thành nhiều lớp học phần; mỗi lớp chỉ thuộc đúng một học phần (`QT06`). |
| **6** | **Lớp học phần** (`ClassSection`) | `1` — `1..*` | **Lịch học** (`ScheduleSlot` — Value Object) | Composition | Mỗi lớp học phần có ít nhất một (hoặc nhiều buổi/tuần) khung giờ học; lịch học không tồn tại độc lập khi lớp bị xóa (`QT04`). |
| **7** | **Sinh viên** (`Student`) | `1` — `0..*` | **Kết quả học tập** (`AcademicRecord`) | Composition | Một sinh viên mới nhập học có thể chưa có kết quả tích lũy (`0`), hoặc có nhiều bản ghi kết quả học phần; mỗi kết quả thuộc về duy nhất một sinh viên. |
| **8** | **Kết quả học tập** (`AcademicRecord`) | `0..*` — `1` | **Học phần** (`Course`) | Association | Mỗi bản ghi kết quả gắn với đúng một học phần; một học phần có thể xuất hiện trong bảng điểm của nhiều sinh viên. |
| **9** | **Sinh viên** (`Student`) | `1` — `0..*` | **Phiếu đăng ký học phần** (`Registration`) | Association | Một sinh viên có thể chưa đăng ký lớp nào hoặc có nhiều phiếu đăng ký học phần; mỗi phiếu thuộc về duy nhất một sinh viên. |
| **10** | **Phiếu đăng ký học phần** (`Registration`) | `0..*` — `1` | **Lớp học phần** (`ClassSection`) | Association | Mỗi phiếu đăng ký ghi nhận đăng ký vào đúng một lớp học phần; một lớp học phần có thể có `0` hoặc nhiều phiếu đăng ký từ các sinh viên. |

---

## 5. Sơ đồ Lớp Phân tích (`UML Analysis Class Diagram`)

![Sơ đồ Lớp Phân tích — Analysis Class Diagram](../../renders/lab-03/analysis-class-diagram.png)

*Hình 3.1. Sơ đồ Lớp Phân tích miền Hệ thống Đăng ký Tín chỉ Trực tuyến (mã nguồn PlantUML: [analysis-class-diagram.puml](../../diagrams/lab-03/analysis-class-diagram.puml)).*

* **Đặc điểm mức phân tích:** Sơ đồ biểu diễn chuẩn UML gồm 8 lớp miền (`AcademicStaff`, `RegistrationPeriod`, `Student`, `AcademicRecord`, `Course`, `ClassSection`, `ScheduleSlot <<Value Object>>`, `Registration`), tên thuộc tính phân tích và 10 mối quan hệ kèm `Multiplicity` khớp Bảng 4.2, **chưa đưa kiểu dữ liệu cài đặt hay phương thức kỹ thuật** (sẽ chuyển đổi ở Phần B).

---

## 6. Mô hình Đối tượng Thực nghiệm (`Object Diagram Snapshot`)

![Biểu đồ Đối tượng Thực nghiệm — Object Diagram](../../renders/lab-03/object-diagram-snapshot.png)

*Hình 3.2. Biểu đồ Đối tượng Thực nghiệm cho kịch bản sinh viên `20225001` đăng ký lớp `152301` (`IT3120`) (mã nguồn PlantUML: [object-diagram-snapshot.puml](../../diagrams/lab-03/object-diagram-snapshot.puml)).*

**Kịch bản kiểm chứng cụ thể tại thời điểm chạy:**
1. **Bối cảnh mở đợt & mở lớp:** `staff01 : AcademicStaff` cấu hình `period20252 : RegistrationPeriod` (`semesterId = "20252"`, `minCredits = 12`, `maxCredits = 24`, `status = "OPEN"`) và mở `sec152301 : ClassSection` của môn `courseMain : Course` (`IT3120` — 3 tín chỉ, yêu cầu tiên quyết môn `coursePre : Course` `IT3011`), với `slot01 : ScheduleSlot` (*Thứ 3, tiết 1–3, phòng D3-301*), `maxSlots = 60`, `enrolledCount = 44`.
2. **Kiểm tra điều kiện & ghi nhận đăng ký (`QT01`–`QT06`):** Sinh viên `sv20225001 : Student` (Trần Minh Quân, K67) có bản ghi `record01 : AcademicRecord` (`passed = true`) gắn với `coursePre` (`IT3011`), không trùng lịch và chưa vượt 24 tín chỉ. Khi bấm đăng ký `sec152301`, hệ thống tạo mới `reg001 : Registration` (`status = "REGISTERED"`) nối `sv20225001` $\leftrightarrow$ `sec152301` và cập nhật `enrolledCount = 45` (còn `15` chỗ trống).

---

## 7. Đối chiếu `System Functions (F01–F12)` $\leftrightarrow$ `Domain Concepts`

| Mã Function | Tên chức năng hệ thống (Lab 02 Phần 3) | Khái niệm miền tham gia (`Domain Concepts`) | Đánh giá độ đầy đủ |
| :---: | :--- | :--- | :---: |
| **`F01`** | Cấu hình đợt đăng ký & hạn mức tín chỉ | `AcademicStaff`, `RegistrationPeriod` | Đạt |
| **`F02`** | Quản lý danh mục lớp học phần mở & chỉ tiêu sĩ số | `AcademicStaff`, `RegistrationPeriod`, `Course`, `ClassSection`, `ScheduleSlot` | Đạt |
| **`F03`** | Theo dõi tỷ lệ lấp đầy & cảnh báo lớp quá tải/thiếu sĩ số | `AcademicStaff`, `RegistrationPeriod`, `ClassSection`, `Course` | Đạt |
| **`F04`** | Đóng cổng, lọc & hủy lớp thiếu sĩ số tối thiểu | `AcademicStaff`, `RegistrationPeriod`, `ClassSection`, `Registration` | Đạt |
| **`F05`** | Chốt kết quả chỉ đọc & kết xuất danh sách lớp chính thức | `AcademicStaff`, `RegistrationPeriod`, `ClassSection`, `Registration`, `Student` | Đạt |
| **`F06`** | Tìm kiếm & lọc danh mục lớp học phần mở | `RegistrationPeriod`, `Course`, `ClassSection`, `ScheduleSlot` | Đạt |
| **`F07`** | Hiển thị chi tiết lớp mở & số chỗ trống thời gian thực | `Course`, `ClassSection`, `ScheduleSlot` | Đạt |
| **`F08`** | Tổng hợp kết quả đăng ký & dựng lưới Thời khóa biểu tuần | `Student`, `Registration`, `ClassSection`, `Course`, `ScheduleSlot` | Đạt |
| **`F09`** | Kiểm tra thời hạn mở cổng & điều kiện học vụ (`QT01`–`QT04`, `QT06`) | `Student`, `AcademicRecord`, `RegistrationPeriod`, `Course`, `ClassSection`, `ScheduleSlot`, `Registration` | Đạt |
| **`F10`** | Khóa & cập nhật sĩ số nguyên tử, lưu bản ghi đăng ký (`QT05`) | `Student`, `ClassSection`, `Registration` | Đạt |
| **`F11`** | Xử lý hủy lớp & hoàn trả chỗ trống tức thời (`QT07`) | `Student`, `RegistrationPeriod`, `Course`, `ClassSection`, `Registration` | Đạt |
| **`F12`** | Xử lý đổi lớp nguyên tử bảo toàn lớp cũ (`QT07`) | `Student`, `RegistrationPeriod`, `Course`, `ClassSection`, `ScheduleSlot`, `Registration` | Đạt |

**Kết luận kiểm tra Phần A:** Toàn bộ **12/12 `System Functions` (`F01`–`F12`)** đều có đầy đủ các khái niệm và thuộc tính hỗ trợ từ tập 8 `Domain Concepts`; ngược lại, cả 8 khái niệm miền đều phục vụ ít nhất một chức năng hệ thống (không dư thừa khái niệm ngoài phạm vi), sẵn sàng chuyển sang **Phần B — Thiết kế Lớp Phần mềm (`Object / Class Design`)**.

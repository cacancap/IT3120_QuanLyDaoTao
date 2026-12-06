# Lab 05 — Phần 2: Kiến trúc Triển khai, Giao diện Lập trình (`REST API`) & Giao diện Người dùng (`UI`)

* **Đề tài:** Hệ thống Đăng ký Tín chỉ Trực tuyến (*Online Credit Registration System*).
* **Tài liệu tham chiếu:** [Bối cảnh & Phạm vi](../../docs/boi-canh-va-pham-vi.md) · [Lab 03 — Phần B](../lab-03/02-ThietKeLop-va-CongTac.md) · [Lab 04 — Hành vi](../lab-04/02-Activity-State-MethodDesign.md) · [Lab 05 — Phần 1](01-ThietKeKienTruc.md)
* **Ánh xạ báo cáo:** Nguồn trực tiếp cho **Mục 5.3 (`Deployment Diagram`)**, **Mục 5.4 (`REST API Design`)** và **Mục 5.5 (`UI Design`)** trong Chương 5 Báo cáo.

---

## 1. Biểu đồ Triển khai (`Deployment Diagram`)

Hệ thống được triển khai theo mô hình **3 nút vật lý/ảo hóa** tách biệt giữa máy khách, máy chủ ứng dụng và máy chủ cơ sở dữ liệu trong vùng mạng nội bộ:

![Biểu đồ Triển khai Vật lý 3 tầng](../../renders/lab-05/deployment-diagram.png)
*Hình 5.4. Biểu đồ triển khai vật lý (Deployment Diagram) 3 tầng của Hệ thống Đăng ký Tín chỉ Trực tuyến (mã nguồn: [deployment-diagram.puml](../../diagrams/lab-05/deployment-diagram.puml)).*

* **`Client Device` (`Web Browser`):** Sinh viên và Cán bộ Phòng Đào tạo truy cập trực tiếp qua trình duyệt web mà không cần cài đặt phần mềm chuyên biệt; giao diện chạy dạng ứng dụng web đơn trang (*SPA*) gồm hai phân hệ `Student Portal` (`UC01`–`UC05`) và `Admin Portal` (`UC06`–`UC09`), trao đổi dữ liệu qua giao thức **HTTPS (Port 443)**.
* **`Application Server` (`Linux / Docker Host`):** Bố trí **Reverse Proxy (`Nginx`)** ở lớp ngoài để chấm dứt kết nối mã hóa TLS (`NFR05`), thực hiện giới hạn lưu lượng (*Rate Limiting* — `NFR03`) chống nghẽn cục bộ khi 1.500–2.000 sinh viên truy cập đồng thời lúc mở cổng, và chuyển tiếp yêu cầu qua HTTP nội bộ tới dịch vụ Backend (`Course Registration REST API Service`).
* **`Database Server` (`Private Network – Dedicated DB Host`):** Máy chủ **`PostgreSQL`** được đặt trong vùng mạng riêng, chặn hoàn toàn truy cập trực tiếp từ Internet và chỉ cho phép kết nối từ `Application Server` qua cổng **TCP/IP 5432** thông qua `Connection Pooling`. Cơ sở dữ liệu lưu trữ lược đồ quan hệ chuẩn 3NF kèm hệ thống chỉ mục B-Tree, ràng buộc `CHECK`, *Partial Unique Index* và lịch sao lưu hằng ngày (`NFR07`).

---

## 2. Thiết kế Giao diện Lập trình (`REST API Design`)

### 2.1. Quy ước Chung và Bảng Mã lỗi Chuẩn hóa

Hệ thống cung cấp giao diện RESTful API sử dụng định dạng JSON qua HTTPS (`NFR05`), đặt dưới tiền tố chung **`/api/v1`**. Mọi yêu cầu phải đính kèm tiêu đề xác thực `Authorization: Bearer <JWT>` chứa định danh `userId` và vai trò (**`STUDENT`** hoặc **`ACADEMIC_STAFF`**); nhóm đường dẫn `/admin/*` chỉ cho phép vai trò **`ACADEMIC_STAFF`**.

Toàn bộ API dùng chung một khung phản hồi thống nhất theo lớp `ActionResult`:

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "Mô tả kết quả",
  "data": {}
}
```

**Bảng 5.2.** Quy ước mã lỗi chuẩn hóa theo quy chế học vụ (`QT01`–`QT08`) và hệ thống *(đồng nhất 1–1 với Lab 04)*:

| Mã lỗi (`code`) | HTTP Status | Ý nghĩa nghiệp vụ | Use Case áp dụng |
| :--- | :---: | :--- | :--- |
| `SUCCESS` | `200` / `201` | Thao tác thực hiện thành công. | `UC01`–`UC09` |
| `QT01` | `409` | Ngoài khung thời gian mở đợt đăng ký (trạng thái đợt khác `OPEN`). | `UC02`, `UC04` |
| `QT02` | `422` | Sinh viên chưa đạt đủ học phần tiên quyết. | `UC02`, `UC04` *(khi đổi lớp)* |
| `QT03` | `422` | Tổng tín chỉ vượt `maxCredits` khi đăng ký hoặc dưới `minCredits` khi hủy. | `UC02`, `UC04` |
| `QT04` | `409` | Trùng khung giờ học (thứ, tiết, tuần) với lớp đã đăng ký. | `UC02`, `UC04` *(khi đổi lớp)* |
| `QT05` | `409` | Lớp hết chỗ (`enrolledCount == maxSlots`) hoặc thua tranh chấp chỗ cuối. | `UC02`, `UC04` *(khi đổi lớp)* |
| `QT06` | `409` | Trùng mã học phần đã đăng ký trong kỳ hoặc gửi đúp yêu cầu. | `UC02` |
| `QT08` | `403` | Đợt đã chốt `FINALIZED` (khóa chỉ đọc), không cho phép thay đổi. | `UC02`, `UC04`, `UC09` |
| `ERR_NOT_FOUND` | `404` | Không tìm thấy mã đợt, lớp học phần hoặc phiếu đăng ký. | `UC01`–`UC09` |
| `ERR_AUTH` | `401` / `403` | Chưa đăng nhập, hết phiên token hoặc không đúng vai trò. | `UC01`–`UC09` |
| `ERR_SYSTEM` | `500` | Lỗi kết nối CSDL hoặc ngoại lệ hệ thống (đã rollback giao dịch). | `UC01`–`UC09` |

### 2.2. Đặc tả Endpoint — Phân hệ Sinh viên (`UC01`–`UC05`)

Các Endpoint dưới đây ánh xạ trực tiếp tới **`RegistrationController`**. Định danh sinh viên (`studentId`) luôn được trích xuất an toàn từ JWT Token ở phía máy chủ thay vì tin cậy giá trị gửi từ Client nhằm đảm bảo bảo mật (`NFR05`).

**Bảng 5.3.** Đặc tả REST API cho Phân hệ Sinh viên (`/api/v1`):

| UC & Chức năng | HTTP Method & Endpoint | Đầu vào (`Query` / `Path` / `Body`) | Đầu ra & Mã lỗi chính |
| :--- | :--- | :--- | :--- |
| **`UC01`** — Tra cứu lớp mở | `GET /api/v1/sections` | Query: `periodId` *(bắt buộc)*, `keyword`, `onlyAvailable` | `200`: Danh sách `ClassSection` kèm `enrolledCount`, `maxSlots`, `scheduleSlots`. Lỗi: `404` (`ERR_NOT_FOUND`). |
| **`UC02`** — Đăng ký lớp học phần | `POST /api/v1/registrations` | Body: `{ periodId, sectionId }` | `201`: `Registration` (`REGISTERED`). Lỗi: `QT01`–`QT06`, `QT08`, `404`. |
| **`UC04`** — Hủy lớp đã đăng ký | `DELETE /api/v1/registrations/{sectionId}` | Path: `sectionId`; Query: `periodId` | `200`: Đánh dấu `DROPPED`, trả `1` chỗ (`QT07`), trả `remainingCredits`. Lỗi: `QT01`, `QT03`, `QT08`, `404`. |
| **`UC04`** — Đổi lớp cùng học phần | `PUT /api/v1/registrations/switch` | Body: `{ periodId, oldSectionId, newSectionId }` | `200`: Hủy lớp cũ và đăng ký lớp mới trong cùng `ACID Transaction` (`QT07`). Lỗi: `QT01`, `QT02`–`QT05`, `QT08`, `404`. |
| **`UC05`** — Xem kết quả & TKB | `GET /api/v1/registrations/timetable` | Query: `periodId` | `200`: `TimetableView` (`totalCredits`, `minCredits`, `maxCredits`, danh sách lớp `REGISTERED` & `scheduleSlots`). |

### 2.3. Đặc tả Endpoint — Phân hệ Cán bộ Phòng Đào tạo (`UC06`–`UC09`)

Các Endpoint quản trị ánh xạ trực tiếp tới **`TrainingAdminController`** và chỉ chấp nhận yêu cầu từ tài khoản có vai trò **`ACADEMIC_STAFF`**.

**Bảng 5.4.** Đặc tả REST API cho Phân hệ Cán bộ Phòng Đào tạo (`/api/v1`):

| UC & Chức năng | HTTP Method & Endpoint | Đầu vào (`Query` / `Path` / `Body`) | Đầu ra & Mã lỗi chính |
| :--- | :--- | :--- | :--- |
| **`UC06`** — Cấu hình đợt đăng ký | `PUT /api/v1/admin/periods/{periodId}` | Path: `periodId`; Body: `PeriodConfigDTO` (`semesterId`, `openAt`, `closeAt`, `minCredits`, `maxCredits`) | `200`: Đối tượng `RegistrationPeriod` đã lưu/cập nhật. Lỗi: `400`, `403`. |
| **`UC07`** — Thêm / Sửa lớp & Điều chỉnh sĩ số | `POST /api/v1/admin/sections`, `PUT /api/v1/admin/sections/{sectionId}` và `PATCH /api/v1/admin/sections/{sectionId}/capacity` | Body: thông tin `ClassSection` kèm `scheduleSlots` hoặc `{ newMax }` | `200` / `201`: Tạo lớp `OPEN` mới, cập nhật lịch/phòng học hoặc điều chỉnh `maxSlots`. Lỗi: `400`, `404`, `403` (`QT08`). |
| **`UC08`** — Thống kê sĩ số đợt | `GET /api/v1/admin/periods/{periodId}/statistics` | Path: `periodId` | `200`: Danh sách `SectionStatDTO` (sĩ số, tỷ lệ lấp đầy, cảnh báo đầy/thiếu). |
| **`UC08`** — Lọc lớp thiếu sĩ số | `GET /api/v1/admin/periods/{periodId}/under-enrolled` | Path: `periodId` | `200`: Danh sách `ClassSection` có `enrolledCount < minSlots`. |
| **`UC09`** — Quyết định lớp thiếu sĩ số | `PATCH /api/v1/admin/sections/{sectionId}/decision` | Path: `sectionId`; Body: `{ keepOpen: true / false }` | `200`: `true` chuyển `CONFIRMED`; `false` chuyển `CANCELLED` và hủy hàng loạt phiếu liên quan. |
| **`UC09`** — Chốt đợt & Xuất danh sách | `POST /api/v1/admin/periods/{periodId}/finalize` | Path: `periodId` | `200`: Chuyển đợt sang `FINALIZED` (`QT08`), kích hoạt sao lưu CSDL và trả danh sách `ClassRosterDTO`. |

### 2.4. Minh họa Gói tin JSON cho Luồng Lõi `Đăng ký lớp học phần` (`UC02`)

Dưới đây là cấu trúc gói tin chuẩn cho endpoint **`POST /api/v1/registrations`** sử dụng thống nhất tên thuộc tính `camelCase` của `Lab 03`:

* **Request Body:**

```json
{
  "periodId": "20261_D1",
  "sectionId": "152304"
}
```

* **Response Thành công (`201 Created`):**

```json
{
  "success": true,
  "code": "SUCCESS",
  "message": "Đăng ký lớp học phần thành công",
  "data": {
    "registrationId": "REG_20261_001",
    "sectionId": "152304",
    "status": "REGISTERED",
    "registeredAt": "2026-08-20T09:15:30"
  }
}
```

* **Response Vi phạm Quy chế (`409 Conflict` — Ví dụ trùng lịch `QT04`):**

```json
{
  "success": false,
  "code": "QT04",
  "message": "Trùng lịch Thứ 4 (Tiết 1-3, tuần 25-32) với lớp 152102",
  "data": null
}
```

* **Response Lớp vừa hết chỗ (`409 Conflict` — Tranh chấp slot cuối `QT05`):**

```json
{
  "success": false,
  "code": "QT05",
  "message": "Lớp học phần 152304 đã đủ sĩ số tối đa",
  "data": null
}
```

---

## 3. Thiết kế Giao diện Người dùng (`UI Design`)

Giao diện người dùng được thiết kế dạng ứng dụng web đơn trang (*SPA*) tối ưu cho trình duyệt máy tính/laptop, tách biệt hai cổng truy cập **`Student Portal`** (`UC01`–`UC05`) và **`Admin Portal`** (`UC06`–`UC09`), đáp ứng tiêu chí dễ sử dụng (`NFR04`): hiển thị lưới Thời khóa biểu trực quan theo tuần, cảnh báo rõ nguyên nhân vi phạm quy chế (`QT01`–`QT08`) và giúp sinh viên hoàn tất một lượt đăng ký trong thời gian mục tiêu **$\le 5$ phút** *(trong đó thao tác tìm kiếm và đăng ký 1 học phần $\le 2$ phút)*.

### 3.1. Sơ đồ Luồng Màn hình (`Screen Flow Diagram`)

Sau khi đăng nhập tại `SCR00`, hệ thống điều hướng tự động theo vai trò trong JWT Token sang nhóm màn hình Sinh viên (`SCR01`–`SCR03`) hoặc nhóm màn hình Cán bộ Phòng Đào tạo (`SCR04`–`SCR05`):

![Sơ đồ luồng chuyển màn hình](../../renders/lab-05/screen-flow.png)
*Hình 5.5. Sơ đồ luồng chuyển màn hình (Screen Flow Diagram) của hệ thống (mã nguồn: [screen-flow.puml](../../diagrams/lab-05/screen-flow.puml)).*

### 3.2. Đặc tả các Màn hình Chính

**Bảng 5.5.** Đặc tả bố cục, thành phần tương tác và API liên kết cho các màn hình cốt lõi:

| Mã & Tên màn hình | UC & API liên kết | Thành phần giao diện chính | Trạng thái & Phản hồi UI |
| :--- | :--- | :--- | :--- |
| **`SCR01`** — Tra cứu & Đăng ký lớp mở | `UC01`, `UC02` (`GET /api/v1/sections`, `POST /api/v1/registrations`) | Thanh trạng thái đợt (thời gian đóng cổng, số tín chỉ đã đăng ký / tối đa); ô tìm kiếm mã/tên học phần; bộ lọc *"Chỉ lớp còn chỗ"*; bảng lớp mở hiển thị lịch học, phòng, sĩ số (`48/60`) và nút **Đăng ký**. | Cập nhật ngay sĩ số sau khi đăng ký; hiện thanh cảnh báo đỏ nêu rõ mã quy chế (`QT01`–`QT06`) nếu thất bại; khóa nút **Đăng ký** khi lớp đầy hoặc cổng đóng. |
| **`SCR02`** — Hộp thoại Hủy / Đổi lớp | `UC04` (`DELETE /api/v1/registrations/{sectionId}`, `PUT /api/v1/registrations/switch`) | Hộp thoại xác nhận hiển thị mã lớp cũ, tên học phần, số tín chỉ sẽ giảm; nếu chọn **Đổi lớp** thì hiển thị danh sách lớp khác cùng `courseId` đang còn chỗ để chọn và xác nhận. | Bắt buộc xác nhận trước khi hủy để tránh bấm nhầm; cảnh báo nếu tổng tín chỉ còn lại thấp hơn `minCredits` (`QT03`) hoặc lớp mới trùng lịch (`QT04`). |
| **`SCR03`** — Kết quả & Thời khóa biểu | **`UC05`** (`GET /api/v1/registrations/timetable`) | Thẻ tóm tắt tổng tín chỉ (`hiện có / minCredits – maxCredits`) và trạng thái đợt; bảng danh sách lớp `REGISTERED` (có nút **Hủy/Đổi** `UC04` khi đợt `OPEN`); lưới thời khóa biểu trực quan theo Thứ 2 – Chủ nhật và Tiết 1 – 12. | Tự động chuyển sang chế độ chỉ đọc (ẩn nút **Hủy/Đổi**, hiện nhãn *"Đã chốt chính thức"*) khi đợt ở trạng thái `FINALIZED` (`QT08`). |
| **`SCR04` & `SCR05`** — Quản trị đợt & Chốt lớp | `UC06`–`UC09` (`PUT /admin/periods/{periodId}`, `GET statistics`, `PATCH decision`, `POST finalize`) | Biểu mẫu cấu hình thời gian mở/đóng và ngưỡng tín chỉ; bảng thống kê tỷ lệ lấp đầy tô màu cảnh báo lớp đầy (`100%`) và lớp dưới `minSlots`; nút chọn **Giữ mở (`CONFIRMED`)** hoặc **Đóng lớp (`CANCELLED`)** và nút **Chốt & Xuất danh sách**. | Yêu cầu hộp thoại xác nhận hai bước khi **Đóng lớp thiếu sĩ số** (hiện rõ số sinh viên bị ảnh hưởng) và khi **Chốt toàn đợt `FINALIZED`**. |

### 3.3. Cơ chế Hiển thị Cảnh báo Quy chế & Lưu ý Hoàn thiện Wireframe

**Bảng 5.6.** Cơ chế hiển thị phản hồi trạng thái và cảnh báo vi phạm quy chế trên UI (`NFR04`):

| Tình huống / Mã lỗi | Hình thức hiển thị trên UI | Nội dung thông báo mẫu & Hành động gợi ý |
| :--- | :--- | :--- |
| Đợt đóng hoặc đã chốt (`QT01`, `QT08`) | Banner cố định đầu trang (màu cam/xám) + vô hiệu hóa nút Đăng ký/Hủy | *"Cổng đăng ký hiện đã đóng (hoặc đã chốt chính thức). Bạn chỉ có thể xem thời khóa biểu."* |
| Thiếu môn tiên quyết (`QT02`) | Toast/Alert đỏ ngay trên dòng lớp chọn | *"Chưa đạt học phần tiên quyết: `IT3011` – Cấu trúc dữ liệu và giải thuật."* |
| Vượt / thiếu tín chỉ (`QT03`) | Alert đỏ + tô đỏ thanh tiến độ tín chỉ | *"Tổng tín chỉ dự kiến (`25 TC`) vượt giới hạn tối đa của đợt (`24 TC`)."* |
| Trùng lịch học (`QT04`) | Alert đỏ chỉ đích danh lớp xung đột | *"Trùng lịch Thứ 4 (Tiết 1–3, tuần 25–32) với lớp `152102` – Cơ sở dữ liệu."* |
| Hết chỗ / Trùng môn (`QT05`, `QT06`) | Alert đỏ + đổi trạng thái nút thành `"Đã đầy"` / `"Đã đăng ký"` | *"Lớp `152304` vừa hết chỗ trống. Vui lòng chọn mã lớp khác cùng học phần."* |

> **Lưu ý hiệu chỉnh Wireframe khi xuất Báo cáo Cuối kỳ (`SCR01` & `SCR03`):**
> * Trên khung danh sách lớp đã đăng ký kèm nút **[Đổi]** / **[Hủy]**, dùng đúng mã **`UC05` / `UC04`** (thay cho nhãn `UC03` nhầm trên bản nháp).
> * Thống nhất dùng tên trường chuẩn tiếng Anh `enrolledCount / maxSlots`, `minCredits`, `maxCredits` khớp 1–1 với đặc tả DTO ở Lab 03 và JSON API ở Mục 2.

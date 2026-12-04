# Lab 05 — Phần 2: Kiến trúc Triển khai & Thiết kế Giao diện REST API

* **Thành viên phụ trách:** **TV4** *(Nhánh GitHub: `feat/tv4-lab05-deployment-api`)*
* **Hợp đồng bắt buộc:** [Hợp đồng Thiết kế Lab 04–05](../../docs/hop-dong-thiet-ke-lab04-lab05.md) · [Lab 02 — Yêu cầu](../lab-02/02-MoHinhYeuCau.md) · [Lab 03 — Phần B](../lab-03/02-ThietKeLop-va-CongTac.md)
* **Ánh xạ Báo cáo:** Nguồn trực tiếp cho **Mục 5.3 (`Package & Deployment Diagram`)** và **Mục 5.4 (`Thiết kế Giao diện REST API` cho 4 UC Phân hệ Sinh viên)** trong Chương 5 Báo cáo.
* **File PlantUML & Ảnh thuộc quyền sở hữu TV4:**
  * `diagrams/lab-05/deployment-diagram.puml` $\rightarrow$ `renders/lab-05/deployment-diagram.png`

---

## 1. Kiến trúc Triển khai (`Package & Deployment Diagram`)

> **Hướng dẫn điền (TV4):** Hoàn thiện [deployment-diagram.puml](../../diagrams/lab-05/deployment-diagram.puml) khớp 100% với **Quy ước 4** trong Hợp đồng Pha 0 (`Client Tier`: Web Browser HTTPS/TLS 1.3 $\rightarrow$ `Application Tier`: Nginx Reverse Proxy + Spring Boot / Java REST API Server $\rightarrow$ `Data Tier`: PostgreSQL Primary + Read Replica / Audit Log Storage).

![Deployment Diagram](../../renders/lab-05/deployment-diagram.png)
*Hình 5.4. Biểu đồ triển khai vật lý (Deployment Diagram) 3 tầng của Hệ thống Đăng ký Tín chỉ Trực tuyến (mã nguồn: [deployment-diagram.puml](../../diagrams/lab-05/deployment-diagram.puml)).*

### Giải thích cấu hình các nút triển khai (đáp ứng 1.500–2.000 CCU & `NFR01`–`NFR03`)

* **Client Tier (`Trình duyệt Web`):** *(TODO: Giao tiếp HTTPS/TLS 1.3, đính kèm JWT Bearer Token hoặc Session Cookie.)*
* **Application Tier (`Nginx` + `Spring Boot / Java REST API Server`):** *(TODO: Cân bằng tải, kết nối Connection Pool tới DB, stateless cho phép scale ngang.)*
* **Data Tier (`PostgreSQL Primary` + `Read Replica / Audit Log Storage`):** *(TODO: Primary xử lý giao dịch ghi/khóa sĩ số nguyên tử `QT05` & ACID `QT07`; Read Replica giảm tải truy vấn tra cứu `UC01` và báo cáo `UC08`–`UC09`.)*

---

## 2. Thiết kế Giao diện REST API (Trọng tâm 4 Use Case Phân hệ Sinh viên)

### 2.1. Quy ước Chung

* **Base URL:** `/api/v1`
* **Định dạng dữ liệu:** `application/json; charset=UTF-8`, đặt tên trường theo `camelCase` khớp 100% thuộc tính lớp ở Lab 03 (`studentId`, `sectionId`, `periodId`, `courseId`, `enrolledCount`, `maxSlots`, `scheduleSlots`, `registeredAt`, `status`...).
* **Xác thực & Phân quyền:** `Authorization: Bearer <JWT>` (`Sinh viên` chỉ truy xuất/thao tác trên `studentId` của chính mình).
* **Cấu trúc Response Envelope chuẩn:**

```json
{
  "success": true,
  "errorCode": null,
  "message": "Thông điệp kết quả tiếng Việt",
  "data": {}
}
```

### 2.2. Danh sách Endpoint cho 4 Use Case Lõi Phân hệ Sinh viên

| Use Case | Chức năng (`F`) | HTTP Method & Endpoint | Phương thức `RegistrationController` tương ứng |
| :---: | :--- | :--- | :--- |
| **`UC01`** | `F06`, `F07` | `GET /api/v1/periods/{periodId}/sections?keyword=...` | `searchOpenSections(periodId, keyword)` |
| **`UC02`** | `F09`, `F10`, `F12` | `POST /api/v1/registrations` | `registerSection(studentId, sectionId, periodId)` |
| **`UC04`** *(Hủy)* | `F11`, `F12` | `DELETE /api/v1/registrations/sections/{sectionId}?periodId=...` | `dropSection(studentId, sectionId, periodId)` |
| **`UC04`** *(Đổi)* | `F09`, `F11`, `F12` | `POST /api/v1/registrations/switch` | `switchSection(studentId, oldSectionId, newSectionId, periodId)` |
| **`UC05`** | `F08` | `GET /api/v1/students/me/timetable?periodId=...` | `getStudentTimetable(studentId, periodId)` |

### 2.3. Đặc tả Chi tiết Request / Response JSON

#### a) `UC01` — Tra cứu danh sách lớp học phần mở (`GET /api/v1/periods/{periodId}/sections`)
* *(TODO: Query params `periodId`, `keyword`; JSON Response `200 OK` chứa danh sách `ClassSection` kèm `course`, `scheduleSlots`, `enrolledCount`, `maxSlots`, `remainingSlots`, `status`.)*

#### b) `UC02` — Đăng ký lớp học phần (`POST /api/v1/registrations`)
* **Request Body:**
```json
{
  "periodId": "DOT-20251-CHINH",
  "sectionId": "152301"
}
```
*(Ghi chú: `studentId` được trích xuất an toàn từ ngữ cảnh JWT của sinh viên đăng nhập, hoặc truyền đối chiếu qua phiên xác thực.)*
* **Response `201 Created` (Thành công):**
```json
{
  "success": true,
  "errorCode": null,
  "message": "Đăng ký lớp học phần thành công!",
  "data": {
    "registrationId": "REG-20251-000128",
    "sectionId": "152301",
    "courseId": "IT3120",
    "status": "REGISTERED",
    "registeredAt": "2025-08-20T09:15:30"
  }
}
```
* **Response Lỗi (`403` / `409` / `422`):** *(TODO: Bổ sung ví dụ mẫu trả về `ERR_SCHEDULE_CONFLICT` hoặc `ERR_SECTION_FULL` theo đúng Quy ước 2.)*

#### c) `UC04` — Hủy lớp (`DELETE`) & Đổi lớp học phần (`POST /api/v1/registrations/switch`)
* *(TODO: Đặc tả Request `oldSectionId`, `newSectionId`, `periodId` và Response `200 OK` / `409` / `422` bảo đảm nguyên tử `QT07`.)*

#### d) `UC05` — Xem kết quả đăng ký & Thời khóa biểu cá nhân (`GET /api/v1/students/me/timetable`)
* *(TODO: Đặc tả Response `TimetableView` chứa danh sách các `Registration` đang `REGISTERED`, tổng số tín chỉ đã giữ và chi tiết `ScheduleSlot` theo Thứ/Tiết/Tuần/Phòng.)*

### 2.4. Bảng Mã lỗi HTTP & Nghiệp vụ Chuẩn (Khớp Quy ước 2)

| HTTP Status | `errorCode` chuẩn | Quy tắc / NFR | Điều kiện phát sinh & Thông điệp gợi ý |
| :---: | :--- | :---: | :--- |
| `400 Bad Request` | `ERR_INVALID_REQUEST` | Đầu vào | Thiếu tham số bắt buộc hoặc định dạng `periodId` / `sectionId` không hợp lệ. |
| `401 Unauthorized` | `ERR_UNAUTHENTICATED` | `NFR05` | Chưa đăng nhập hoặc JWT hết hạn. |
| `403 Forbidden` | `ERR_PERIOD_CLOSED` | `QT01` / `QT08` | Ngoài thời hạn đăng ký hoặc đợt đã chốt chỉ đọc (`FINALIZED`). |
| `409 Conflict` | `ERR_DUPLICATE_COURSE` | `QT06` | Sinh viên đã đăng ký học phần này trong học kỳ hiện hành. |
| `409 Conflict` | `ERR_SCHEDULE_CONFLICT` | `QT04` | Trùng khung giờ học với lớp học phần đã đăng ký. |
| `409 Conflict` | `ERR_SECTION_FULL` | `QT05` | Lớp học phần đã đủ sĩ số tối đa (`maxSlots`). |
| `422 Unprocessable Entity` | `ERR_PREREQUISITE_NOT_MET` | `QT02` | Chưa hoàn thành học phần tiên quyết yêu cầu. |
| `422 Unprocessable Entity` | `ERR_CREDIT_LIMIT_EXCEEDED` | `QT03` | Vượt quá hạn mức tín chỉ tối đa (`maxCredits`) của đợt đăng ký. |
| `422 Unprocessable Entity` | `ERR_CREDIT_BELOW_MIN` | `QT03` | Tổng tín chỉ sau khi hủy thấp hơn ngưỡng tối thiểu (`minCredits`). |
| `500 Internal Server Error` | `ERR_TRANSACTION_FAILED` | `NFR02` | Lỗi giao dịch hệ thống/CSDL, giao dịch đã được rollback an toàn. |

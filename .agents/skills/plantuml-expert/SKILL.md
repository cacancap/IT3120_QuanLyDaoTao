---
name: plantuml-expert
description: >-
  Expert guidelines, design templates, and best practices for creating and rendering PlantUML diagrams
  for IT3120 System Design (Use Case, Activity with Swimlanes, BCE Sequence, Class, State Machine, Architecture, ERD).
---

# PlantUML Expert Skill for IT3120 (System Analysis & Design)

Skill này cung cấp các tiêu chuẩn, khuôn mẫu và chỉ dẫn kỹ thuật để tạo các biểu đồ PlantUML chất lượng học thuật cao cho đồ án **IT3120 - Hệ thống Đăng ký Tín chỉ Trực tuyến** (*Online Credit Registration System*).

---

## 1. Nguyên tắc Tạo Biểu đồ Chuẩn Học thuật

1. **Giao diện & Màu sắc (Styling):**
   * Luôn sử dụng skinparam hiện đại, rõ ràng, tương phản tốt khi in ấn hoặc chèn vào tài liệu DOCX/PDF:
     ```plantuml
     skinparam handwritten false
     skinparam shadowing false
     skinparam defaultFontName "Arial"
     skinparam defaultFontSize 12
     skinparam roundcorner 8
     ```
2. **Ngôn ngữ:**
   * Tiêu đề biểu đồ (`title`), chú thích (`note`) và thông báo nghiệp vụ: **Tiếng Việt có dấu**.
   * Tên class, method, attribute: **Tiếng Anh** theo chuẩn `PascalCase` và `camelCase`.
3. **Phân rã Thư mục Lưu trữ (theo từng Lab):**
   * `diagrams/lab-02/`: Use Case tổng quan, BPMN/Activity quy trình `AS-IS` và `TO-BE`.
   * `diagrams/lab-03/`: Domain Model, Analysis Class Diagram, Object Diagram, Design Class Diagram.
   * `diagrams/lab-04/`: Sequence Diagram, Communication Diagram, Activity Diagram (Swimlanes), State Machine Diagram.
   * `diagrams/lab-05/`: Architecture Diagram (Layered / EA View), Component & Dependency Diagram, Package / Deployment Diagram.

---

## 2. Khuôn mẫu Các Loại Biểu đồ Cốt lõi

### Mẫu 1: Biểu đồ Trình tự Phân tích theo Mẫu BCE (BCE Sequence Diagram)
* **Quy chuẩn:** Phải có Actor, Boundary (`boundary`), Control (`control`), Entity/Repository (`entity`/`database`).
* **Tính nhất quán:** Tên lớp, phương thức và quy tắc kiểm tra (`QT01`–`QT08`) phải khớp với [Bối cảnh & Phạm vi](docs/boi-canh-va-pham-vi.md) và thiết kế lớp tại `labs/lab-03/`.

```plantuml
@startuml uc02-dang-ky-lop-sequence
title Biểu đồ Trình tự: UC02 Đăng ký lớp học phần (BCE Pattern)
autonumber
skinparam responseMessageBelowArrow true

actor "Sinh viên" as Student
boundary "RegistrationPage" as Page <<boundary>>
control "RegistrationController" as Ctrl <<control>>
control "ValidationService" as Val <<control>>
entity "ClassSection" as Sec <<entity>>
entity "Registration" as Reg <<entity>>
database "PostgreSQL" as DB

Student -> Page : Chọn mã lớp và bấm "Đăng ký"
activate Page
Page -> Ctrl : registerSection(studentId, sectionId)
activate Ctrl

Ctrl -> Val : validateRules(studentId, sectionId)
activate Val
note right of Val : Kiểm tra QT01 (Thời hạn), QT02 (Tiên quyết),\nQT03 (Giới hạn tín chỉ), QT04 (Trùng lịch),\nQT06 (Trùng học phần)
Val --> Ctrl : validationResult
deactivate Val

alt Vi phạm quy tắc (QT01–QT04, QT06)
    Ctrl --> Page : Trả về thông báo lỗi quy chế
    Page --> Student : Hiển thị lý do từ chối cụ thể
else Đủ điều kiện quy chế
    Ctrl -> Sec : reserveSlotAtomic(sectionId)
    note right of Sec : Kiểm tra & trừ sĩ số nguyên tử (QT05)
    Sec -> DB : UPDATE class_sections ... WHERE current_slots < max_slots
    alt Lớp đã đầy (hết chỗ)
        Sec --> Ctrl : false (SLOT_FULL)
        Ctrl --> Page : Thông báo lớp hết chỗ
        Page --> Student : Gợi ý chọn lớp khác
    else Giữ chỗ thành công
        Sec --> Ctrl : true
        Ctrl -> Reg : create(studentId, sectionId, "REGISTERED")
        Reg -> DB : INSERT INTO registrations ...
        Ctrl --> Page : Đăng ký thành công
        Page --> Student : Cập nhật kết quả & TKB cá nhân
    end
end

deactivate Ctrl
deactivate Page
@enduml
```

### Mẫu 2: Biểu đồ Hoạt động Phân làn (Activity Diagram with Swimlanes)
* Thể hiện rõ các làn hoạt động (`Sinh viên`, `Hệ thống (Controller / Service)`).
* Làm nổi bật các điểm rẽ nhánh quyết định (Decision) kiểm tra `QT01`–`QT06`.

```plantuml
@startuml uc02-dang-ky-lop-activity
title Biểu đồ Hoạt động: UC02 Đăng ký lớp học phần
|#EBF5FB|Sinh viên|
start
:Truy cập cổng đăng ký học phần;
:Tra cứu và chọn lớp học phần muốn đăng ký;
:Nhấn nút "Đăng ký";

|#E8F8F5|Hệ thống (Controller / Service)|
:Kiểm tra thời gian mở cổng đăng ký (QT01);
if (Đợt đăng ký đang mở?) then (không)
  #Pink:Báo lỗi ngoài thời hạn đăng ký;
  |Sinh viên|
  :Xem thông báo từ chối;
  stop
else (có)
endif

:Kiểm tra trùng học phần trong kỳ (QT06);
:Kiểm tra học phần tiên quyết (QT02);
:Kiểm tra giới hạn tín chỉ min/max (QT03);
:Kiểm tra trùng lịch học (QT04);

if (Đáp ứng mọi điều kiện quy chế?) then (không)
  #Pink:Báo lỗi vi phạm quy tắc tương ứng;
  |Sinh viên|
  :Xem chi tiết lỗi và điều chỉnh lựa chọn;
  stop
else (có)
endif

:Khóa và kiểm tra sĩ số lớp còn chỗ (QT05);
if (Còn chỗ trống?) then (không)
  #Pink:Báo lỗi lớp đã đầy sĩ số tối đa;
  |Sinh viên|
  :Chọn lớp học phần khác thay thế;
  stop
else (có)
  :Tăng sĩ số lớp và lưu phiếu đăng ký (REGISTERED);
  |Sinh viên|
  #PaleGreen:Nhận xác nhận và xem TKB cập nhật;
  stop
endif
@enduml
```

### Mẫu 3: Biểu đồ Máy Trạng thái (State Machine Diagram)
* Dùng cho vòng đời thực thể cốt lõi: `ClassSection` (`LopHocPhan`) và `Registration` (`PhieuDangKy`).

```plantuml
@startuml state-class-section
title Vòng đời Trạng thái của Lớp học phần (ClassSection)
hide empty description

[*] --> DRAFT : Cán bộ PĐT tạo lớp dự kiến
DRAFT --> OPEN : Mở cổng đăng ký (P01, QT01)
OPEN --> FULL : Đạt sĩ số tối đa (QT05)
FULL --> OPEN : Sinh viên hủy lớp, giải phóng chỗ (QT07)
OPEN --> CLOSED : Đóng cổng & chốt lớp đủ sĩ số (P06)
FULL --> CLOSED : Đóng cổng & chốt danh sách lớp (P06)
OPEN --> CANCELLED : Hủy lớp không đủ sĩ số tối thiểu (P06)
CLOSED --> [*]
CANCELLED --> [*]
@enduml
```

---

## 3. Quy trình Kiểm thử & Kết xuất Ảnh Biểu đồ

Sau khi tạo hoặc chỉnh sửa file `.puml`, Agent hoặc người dùng có thể kết xuất ngay sang PNG bằng PowerShell:

```powershell
# Chạy script render cục bộ nếu có plantuml.jar
./scripts/render.ps1

# Hoặc kiểm tra cú pháp nhanh qua công cụ dòng lệnh nếu máy có Java:
java -jar ./scripts/plantuml.jar -syntax diagrams/lab-03/domain-model.puml
```

Toàn bộ ảnh sẽ được đưa vào thư mục `renders/` với cấu trúc thư mục con tương ứng, sẵn sàng để chèn vào báo cáo.

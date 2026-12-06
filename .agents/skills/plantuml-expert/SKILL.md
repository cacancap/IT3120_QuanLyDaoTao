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
* **Quy chuẩn:** Phải có Actor, Boundary (`boundary`), Control (`control`), Entity/Repository (`entity`/`interface`).
* **Tính nhất quán:** Tên lớp, phương thức và quy tắc kiểm tra (`QT01`–`QT08`) phải khớp với [Bối cảnh & Phạm vi](docs/boi-canh-va-pham-vi.md) và thiết kế lớp tại `labs/lab-03/02-ThietKeLop-va-CongTac.md`.

```plantuml
@startuml uc02-dang-ky-sequence
title Biểu đồ Tuần tự (Sequence Diagram): UC02 — Đăng ký lớp học phần
autonumber
skinparam responseMessageBelowArrow true

actor "Student" as Student
boundary "RegistrationPage" as Page <<boundary>>
control "RegistrationController" as Ctrl <<control>>
control "RuleValidationService" as RuleSvc <<control>>
participant "IRegistrationRule" as Rule <<interface>>
participant "ISectionRepository" as SectionRepo <<interface>>
participant "IRegistrationRepository" as RegRepo <<interface>>
entity "Registration" as Reg <<entity>>

Student -> Page : onSubmitRegister(studentId, sectionId, periodId)
activate Page
Page -> Ctrl : registerSection(studentId, sectionId, periodId)
activate Ctrl

Ctrl -> RuleSvc : validateRegistration(ctx)
activate RuleSvc
loop [Với từng rule trong registrationRules (QT01 -> QT06)]
    RuleSvc -> Rule : validate(ctx)
    Rule --> RuleSvc : ruleResult: ValidationResult
end
RuleSvc --> Ctrl : validationResult
deactivate RuleSvc

alt [validationResult.valid == false (Vi phạm QT01–QT06 / QT08)]
    Ctrl --> Page : ActionResult(false, errorCode, message, null)
    Page --> Student : Hiển thị lý do từ chối cụ thể
else [validationResult.valid == true]
    Ctrl -> SectionRepo : atomicIncrementEnrollment(sectionId)
    note right of SectionRepo : UPDATE class_sections SET enrolled_count = enrolled_count + 1\nWHERE section_id = :sectionId AND status = 'OPEN' AND enrolled_count < max_slots
    alt [updated == false (Hết chỗ đồng thời - QT05)]
        SectionRepo --> Ctrl : false
        Ctrl --> Page : ActionResult(false, "QT05", "Lớp học phần đã hết chỗ", null)
        Page --> Student : Thông báo hết chỗ, gợi ý chọn lớp khác
    else [updated == true]
        SectionRepo --> Ctrl : true
        create Reg
        Ctrl -> Reg : <<create>> new(student, targetSection, REGISTERED)
        Ctrl -> RegRepo : save(registration)
        RegRepo --> Ctrl : savedReg
        Ctrl --> Page : ActionResult(true, "SUCCESS", "Đăng ký lớp học phần thành công", savedReg)
        Page --> Student : showResult() & renderTimetable() (F08)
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
* Dùng cho vòng đời 3 thực thể cốt lõi khớp Enum ở Lab 03: `ClassSection` (`SectionStatus`: `OPEN`, `CONFIRMED`, `CANCELLED`), `Registration` (`RegistrationStatus`: `REGISTERED`, `DROPPED`, `CANCELLED`) và `RegistrationPeriod` (`PeriodStatus`: `DRAFT`, `OPEN`, `CLOSED`, `FINALIZED`).

```plantuml
@startuml state-lop-hoc-phan
title Biểu đồ Máy Trạng thái: Vòng đời của ClassSection (SectionStatus)
hide empty description

[*] --> OPEN : addNewSection()\n[enrolledCount = 0]
OPEN --> CONFIRMED : chốt đợt [enrolledCount >= minSlots]\nhoặc confirmSectionKeepOpen()
OPEN --> CANCELLED : closeSectionAndCancelRegistrations()\n[isUnderEnrolled() == true && đợt đã CLOSED]
CONFIRMED --> [*]
CANCELLED --> [*]
@enduml
```

---

## 3. Quy trình Kiểm thử & Kết xuất Ảnh Biểu đồ

Sau khi tạo hoặc chỉnh sửa file `.puml`, ảnh được kết xuất vào thư mục `renders/` (giữ nguyên cấu trúc thư mục con `lab-02` … `lab-05`) qua 3 cách:

```powershell
# Cách 1: Chạy script cục bộ nếu máy có scripts/plantuml.jar + Graphviz
.\scripts\render.ps1

# Cách 2: Render qua PlantUML Server (khi máy chưa cài plantuml.jar / Graphviz)
python .\scripts\render-puml-online.py

# Cách 3: Tự động hóa trên GitHub Actions khi push lên main
# Workflow: .github/workflows/render-plantuml.yml
```

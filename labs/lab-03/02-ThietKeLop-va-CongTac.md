# Lab 03 — Phần B: Thiết kế Lớp Phần mềm & Luồng Cộng tác (`Object / Class Design`)

* **Đề tài:** Hệ thống Đăng ký Tín chỉ Trực tuyến (*Online Credit Registration System*).
* **Chuẩn tham chiếu:** [Bối cảnh & Phạm vi](../../docs/boi-canh-va-pham-vi.md) · [Đề bài Lab 03](../../docs/specs/Lab03_OOAD.md#4-phần-b-object--class-design-thiết-kế-lớp-phần-mềm) · [Lab 03 — Phần A](01-PhanTichMien-va-AnalysisClass.md) · [Lab 02 — Phần 2 & 3](../../labs/lab-02/02-MoHinhYeuCau.md)
* **Ánh xạ báo cáo:** Nguồn trực tiếp cho **Mục 3.2. Thiết kế lớp và đối tượng** (Chương 3 Báo cáo), chuẩn hóa trên phạm vi **2 Primary Actors (`Sinh viên`, `Cán bộ Phòng Đào tạo`)**, `UC01`–`UC09`, `F01`–`F12`, `QT01`–`QT08` và khóa **"Hợp đồng thiết kế" (Design Contract)** làm đầu vào cho Lab 04 và Lab 05.

---

## 1. Chuyển đổi từ Analysis Class sang Design Class

> **Khái niệm môn học:** **Analysis Class (Lớp phân tích)** mô tả khái niệm thực tế và quan hệ nghiệp vụ; **Design Class (Lớp thiết kế)** cụ thể hóa thành các lớp phần mềm có kiểu dữ liệu, hành vi, tính đóng gói và phân tách trách nhiệm theo mô hình **BCE (*Boundary – Control – Entity*) + Repository & Strategy** để sẵn sàng hiện thực hóa.

| Lớp phân tích (Phần A) | Design Class / Interface (Phần B) | Loại | Quyết định | Lý do kiến trúc và UC / QT hỗ trợ |
| :--- | :--- | :--- | :--- | :--- |
| *(Trừu tượng hóa `Student` & `AcademicStaff`)* | `User` | `<<abstract>> class` | **Bổ sung mới** | Rút trích thuộc tính định danh chung (`userId`, `fullName`, `email`) và phương thức trừu tượng `getRole()`, loại bỏ trùng lặp và dễ mở rộng vai trò mới. |
| `Student` | `Student` *(kế thừa `User`)* | `class` | **Giữ lại & bổ sung hành vi** | Bổ sung thông tin chuyên biệt (`major`, `cohort`), tập `academicRecords` và hành vi truy xuất tập mã học phần đã đạt phục vụ kiểm tra tiên quyết (`UC01`–`UC05`, `QT02`). |
| `AcademicStaff` | `AcademicStaff` *(kế thừa `User`)* | `class` | **Giữ lại & tinh chỉnh** | Kế thừa `User`, lưu `department` để ghi nhận cán bộ Phòng Đào tạo phụ trách mở đợt, quản lý lớp mở và chốt danh sách (`UC06`–`UC09`). |
| `RegistrationPeriod` | `RegistrationPeriod` | `class` | **Giữ lại & bổ sung hành vi** | Quản lý học kỳ, khung giờ, hạn mức tín chỉ và `PeriodStatus`; bổ sung `isOpen()`, kiểm tra hạn mức tín chỉ, `closePeriod()` và `finalizePeriod()` (`UC02`, `UC04`, `UC06`, `UC09`, `QT01`, `QT03`, `QT08`). |
| `Course` | `Course` | `class` | **Giữ lại & bổ sung hành vi** | Cung cấp số tín chỉ, danh sách tiên quyết và phương thức `checkPrerequisites()` (`UC01`–`UC04`, `QT02`, `QT03`, `QT06`). |
| `AcademicRecord` | `AcademicRecord` | `class` | **Giữ lại & tinh chỉnh** | Lưu lịch sử học phần đã hoàn thành gắn trực tiếp qua `course: Course` (bỏ raw `studentId` vì thuộc sở hữu Composition của `Student`), thêm `isPassed()` (`UC02`, `QT02`). |
| `ClassSection` | `ClassSection` | `class` | **Giữ lại & bổ sung hành vi** | Giữ tham chiếu `period`, `course`, `scheduleSlots` (bỏ raw `periodId`), bổ sung kiểm tra/cập nhật sĩ số, `isUnderEnrolled()`, `confirmOpen()`, `cancelSection()`, `hasScheduleConflict()` (`UC01`–`UC04`, `UC07`–`UC09`, `QT04`, `QT05`, `QT07`). |
| `ScheduleSlot` *(Value Object)* | `ScheduleSlot` | `<<Value Object>> class` | **Giữ lại & bổ sung hành vi** | Biểu diễn khung giờ học bất biến, bổ sung `conflictsWith()` kiểm tra trùng giờ và `toDisplayString()` dựng Thời khóa biểu (`UC01`–`UC05`, `QT04`). |
| `Registration` | `Registration` | `class` | **Giữ lại & tinh chỉnh** | Giữ tham chiếu `student` và `section` (bỏ raw `studentId`), quản lý vòng đời `RegistrationStatus` qua `isActive()`, `markAsDropped()`, `markAsCancelledByAdmin()` (`UC02`, `UC04`, `UC05`, `UC09`, `QT07`). |
| *(Chưa có — Boundary)* | `RegistrationPage` | `<<boundary>> class` | **Bổ sung mới** | Lớp biên giao diện web phía Sinh viên tiếp nhận thao tác tra cứu, đăng ký, hủy/đổi lớp và hiển thị `ActionResult` / `TimetableView` (`UC01`, `UC02`, `UC04`, `UC05`). |
| *(Chưa có — Controller)* | `RegistrationController` | `class` | **Bổ sung mới** | Điều phối toàn bộ nhóm chức năng Phân hệ Sinh viên: tra cứu (`UC01`), đăng ký (`UC02`), hủy/đổi lớp (`UC04`) và xem kết quả/TKB (`UC05`). |
| *(Chưa có — Controller)* | `TrainingAdminController` | `class` | **Bổ sung mới** | Điều phối nhóm chức năng Cán bộ Phòng Đào tạo: cấu hình đợt (`UC06`), quản lý lớp mở (`UC07`), theo dõi sĩ số (`UC08`), xử lý lớp thiếu sĩ số và chốt danh sách (`UC09`). |
| *(Chưa có — Service)* | `RuleValidationService` | `class` | **Bổ sung mới** | Điều hành bộ kiểm tra quy chế học vụ `QT01`–`QT06`; duyệt danh sách `IRegistrationRule` cho thao tác đăng ký (`UC02`, `UC03`) và hủy/đổi lớp (`UC04`). |
| *(Chưa có — Strategy)* | `IRegistrationRule` & 6 lớp Rule | `<<interface>>` + 6 `class` | **Bổ sung mới** | Áp dụng *Strategy Pattern* tách 6 quy tắc (`PeriodOpenRule`, `PrerequisiteRule`, `CreditLimitRule`, `ScheduleConflictRule`, `CapacityRule`, `DuplicateCourseRule`) bảo đảm nguyên lý OCP (`NFR06`). |
| *(Chưa có — Service)* | `RosterAndReportService` | `class` | **Bổ sung mới** | Xử lý thống kê sĩ số (`UC08`), lọc và thực thi quyết định đóng/giữ mở lớp thiếu sĩ số, khóa đợt `FINALIZED` và kết xuất danh sách chính thức (`UC09`, `QT08`). |
| *(Chưa có — Repository)* | `IStudentRepository`, `IPeriodRepository`, `ISectionRepository`, `IRegistrationRepository` & 4 `Sql*Repository` | 4 `<<interface>>` + 4 `class` | **Bổ sung mới** | Tách biệt tầng nghiệp vụ khỏi SQL/DB theo *DIP* và *ISP*; thực thi câu lệnh cập nhật nguyên tử `QT05` và giao dịch ACID (`QT07`, `NFR02`). |

---

## 2. Bảng CRC (`Class – Responsibility – Collaborators`)

### Nhóm A — Tầng Giao diện & Điều phối (`Boundary & Controller Layer`)

| Class | Trách nhiệm chính (`Responsibility`) | Lớp cộng tác (`Collaborators`) |
| :--- | :--- | :--- |
| **`RegistrationPage`** *(Boundary)* | Hiển thị danh sách lớp mở, tiếp nhận yêu cầu đăng ký/hủy/đổi lớp từ Sinh viên và render thông báo kết quả hoặc Thời khóa biểu tuần. | `RegistrationController` |
| **`RegistrationController`** | Điều phối 4 luồng chính của Sinh viên (`UC01`, `UC02`, `UC04`, `UC05`): tra cứu lớp mở; nạp ngữ cảnh qua Repository và gọi `RuleValidationService` trước khi khóa sĩ số nguyên tử & lưu phiếu đăng ký; điều phối hủy/đổi lớp an toàn; tổng hợp `TimetableView`. | `RuleValidationService`, `IStudentRepository`, `IPeriodRepository`, `ISectionRepository`, `IRegistrationRepository`, `ClassSection`, `Registration` |
| **`TrainingAdminController`** | Điều phối 4 luồng nghiệp vụ của Cán bộ Phòng Đào tạo (`UC06`–`UC09`): cấu hình `RegistrationPeriod`, thêm/sửa/cập nhật sức chứa `ClassSection`, xem thống kê/lớp thiếu sĩ số, xác nhận giữ mở hoặc hủy lớp thiếu sĩ số và chốt xuất danh sách lớp. | `RosterAndReportService`, `IPeriodRepository`, `ISectionRepository`, `AcademicStaff`, `RegistrationPeriod`, `ClassSection` |

### Nhóm B — Tầng Thực thể miền (`Domain Layer`)

| Class / Abstract Class | Trách nhiệm chính (`Responsibility`) | Lớp cộng tác (`Collaborators`) |
| :--- | :--- | :--- |
| **`User`** *(abstract)* | Lưu định danh chung (`userId`, `fullName`, `email`) và khai báo phương thức trừu tượng `getRole()`. | *(Không có)* |
| **`Student`** | Lưu `major`, `cohort`, danh sách `AcademicRecord`; trích xuất tập mã học phần đã đạt để kiểm tra tiên quyết (`QT02`). | `User`, `AcademicRecord` |
| **`AcademicStaff`** | Lưu đơn vị công tác (`department`), cài đặt `getRole()` xác định cán bộ Phòng Đào tạo phụ trách mở đợt và chốt danh sách. | `User` |
| **`RegistrationPeriod`** | Lưu khung thời gian, hạn mức tín chỉ, `PeriodStatus`; tự kiểm tra `isOpen()` (`QT01`), ngưỡng tín chỉ (`QT03`), đóng cổng và khóa chỉ đọc `FINALIZED` (`QT08`). | `PeriodStatus` |
| **`Course`** | Lưu mã, tên, số tín chỉ và danh sách học phần tiên quyết; tự kiểm tra điều kiện tiên quyết `checkPrerequisites()` (`QT02`). | `Course` *(tự liên kết)* |
| **`AcademicRecord`** | Lưu kết quả học tập gắn với `Course` và xác nhận đạt `isPassed()` (`QT02`). | `Course` |
| **`ClassSection`** | Lưu sĩ số tối thiểu/tối đa/hiện tại, `SectionStatus`, `RegistrationPeriod`, `Course`, `scheduleSlots`; tự kiểm tra chỗ trống (`QT05`), thiếu sĩ số, trùng lịch (`QT04`), tăng/giảm sĩ số và chuyển trạng thái `CONFIRMED`/`CANCELLED`. | `RegistrationPeriod`, `Course`, `ScheduleSlot`, `SectionStatus` |
| **`ScheduleSlot`** *(Value Object)* | Lưu khung giờ bất biến (`dayOfWeek`, `startPeriod`, `endPeriod`, `weekPattern`, `room`), kiểm tra xung đột `conflictsWith()` (`QT04`) và định dạng hiển thị TKB. | `ScheduleSlot` |
| **`Registration`** | Lưu bản ghi đăng ký nối `Student` và `ClassSection`; quản lý vòng đời `REGISTERED` $\rightarrow$ `DROPPED` / `CANCELLED`. | `Student`, `ClassSection`, `RegistrationStatus` |

### Nhóm C — Tầng Nghiệp vụ & Quy chế (`Service & Rule Layer`)

| Class / Interface | Trách nhiệm chính (`Responsibility`) | Lớp cộng tác (`Collaborators`) |
| :--- | :--- | :--- |
| **`RuleValidationService`** | Quản lý danh sách `IRegistrationRule`, nhận `ValidationContext` và thực thi kiểm tra quy chế cho đăng ký (`UC02`, `UC03`) hoặc hủy/đổi lớp (`UC04`), trả về `ValidationResult` kèm mã lỗi cụ thể. | `IRegistrationRule`, `Student`, `RegistrationPeriod`, `ClassSection`, `Registration` |
| **`IRegistrationRule`** *(interface)* | Định nghĩa hợp đồng chung `validate(context): ValidationResult` và `getRuleCode(): String` theo mẫu *Strategy Pattern* (`NFR06`). | *(Không có)* |
| **`PeriodOpenRule` … `DuplicateCourseRule`** *(6 classes)* | Mỗi lớp cài đặt 1 quy tắc bất biến (`QT01`–`QT06`), độc lập kiểm tra và trả thông báo lỗi rõ nguyên nhân (`NFR04`). | `IRegistrationRule`, `RegistrationPeriod`, `Student`, `Course`, `ClassSection`, `ScheduleSlot`, `Registration` |
| **`RosterAndReportService`** | Tổng hợp thống kê sĩ số (`UC08`), lọc lớp thiếu sĩ số, thực thi quyết định đóng lớp (kèm cập nhật hàng loạt phiếu `CANCELLED`) hoặc giữ mở (`CONFIRMED`), khóa đợt `FINALIZED` (`QT08`) và xuất `ClassRosterDTO` (`UC09`). | `IPeriodRepository`, `ISectionRepository`, `IRegistrationRepository`, `RegistrationPeriod`, `ClassSection`, `Registration` |

### Nhóm D — Tầng Truy cập dữ liệu (`Repository Layer`)

| Interface / Class | Trách nhiệm chính (`Responsibility`) | Lớp cộng tác (`Collaborators`) |
| :--- | :--- | :--- |
| **`IStudentRepository`** *(interface)* | Hợp đồng truy vấn `Student` theo mã và lịch sử `AcademicRecord`. | `Student`, `AcademicRecord` |
| **`IPeriodRepository`** *(interface)* | Hợp đồng truy vấn `RegistrationPeriod` theo mã hoặc đợt đang mở và lưu cấu hình/trạng thái đợt. | `RegistrationPeriod` |
| **`ISectionRepository`** *(interface)* | Hợp đồng tìm kiếm/lọc `ClassSection`, lọc lớp dưới `minSlots`, lưu chỉnh sửa và thực thi `atomicIncrementEnrollment()` / `atomicDecrementEnrollment()` (`QT05`, `QT07`). | `ClassSection`, `Course`, `ScheduleSlot` |
| **`IRegistrationRepository`** *(interface)* | Hợp đồng truy vấn phiếu hiệu lực theo sinh viên hoặc theo lớp, lưu phiếu mới/cập nhật và `batchUpdateStatusBySection()` khi đóng lớp (`UC09`). | `Registration`, `Student`, `ClassSection`, `RegistrationStatus` |
| **`SqlStudentRepository` … `SqlRegistrationRepository`** *(4 classes)* | Cài đặt cụ thể 4 interface bằng truy vấn SQL quan hệ; bảo đảm khóa nguyên tử `WHERE enrolled_count < max_slots` (`QT05`) và giao dịch ACID (`QT07`). | 4 interface `I*Repository` và Domain Entities |

---

## 3. Đặc tả Chi tiết Thuộc tính, Phương thức, Enums & DTO

### 3.1. Quy ước Enums Trạng thái & DTO / Context hỗ trợ

* **Enums trạng thái:**
  * `PeriodStatus`: `DRAFT` *(nháp)*, `OPEN` *(đang mở cổng)*, `CLOSED` *(đã đóng cổng chờ rà soát)*, `FINALIZED` *(đã chốt chỉ đọc — `QT08`)*.
  * `SectionStatus`: `OPEN` *(đang mở đăng ký)*, `CONFIRMED` *(xác nhận giữ mở chính thức)*, `CANCELLED` *(đã đóng/hủy lớp)*.
  * `RegistrationStatus`: `REGISTERED` *(đã đăng ký)*, `DROPPED` *(sinh viên chủ động rút/đổi lớp)*, `CANCELLED` *(bị gỡ do lớp đóng cuối đợt)*.
* **DTO / Context truyền dữ liệu:**
  * `ValidationContext(student: Student, period: RegistrationPeriod, targetSection: ClassSection, previousSection: ClassSection, activeRegistrations: List<Registration>, requestedAt: LocalDateTime)`
  * `ValidationResult(valid: boolean, errorCode: String, message: String)`
  * `ActionResult(success: boolean, message: String, data: Object)`
  * `PeriodConfigDTO`, `SectionStatDTO`, `ClassRosterDTO`, `TimetableView` *(phục vụ `UC05`, `UC06`, `UC08`, `UC09`)*.

### 3.2. Đặc tả Tầng Giao diện & Điều phối (`Boundary & Controller`)

| Tên lớp / Loại | Thuộc tính (`Attributes`) | Phương thức chính (`Methods`) |
| :--- | :--- | :--- |
| **`RegistrationPage`** *(<<boundary>>)* | *(Không giữ trạng thái nghiệp vụ)* | `+ displayOpenSections(list: List<ClassSection>): void`<br>`+ onSubmitRegister(studentId: String, sectionId: String, periodId: String): void`<br>`+ showResult(result: ActionResult): void`<br>`+ renderTimetable(view: TimetableView): void` |
| **`RegistrationController`** *(class)* | `- ruleService: RuleValidationService`<br>`- studentRepo: IStudentRepository`<br>`- periodRepo: IPeriodRepository`<br>`- sectionRepo: ISectionRepository`<br>`- regRepo: IRegistrationRepository` | `+ searchOpenSections(periodId: String, keyword: String): List<ClassSection>`<br>`+ registerSection(studentId: String, sectionId: String, periodId: String): ActionResult`<br>`+ dropSection(studentId: String, sectionId: String, periodId: String): ActionResult`<br>`+ switchSection(studentId: String, oldSectionId: String, newSectionId: String, periodId: String): ActionResult`<br>`+ getStudentTimetable(studentId: String, periodId: String): TimetableView` |
| **`TrainingAdminController`** *(class)* | `- rosterService: RosterAndReportService`<br>`- periodRepo: IPeriodRepository`<br>`- sectionRepo: ISectionRepository` | `+ configurePeriod(staffId: String, dto: PeriodConfigDTO): RegistrationPeriod`<br>`+ addNewSection(periodId: String, newSection: ClassSection): void`<br>`+ updateSection(periodId: String, updatedSection: ClassSection): void`<br>`+ adjustSectionCapacity(sectionId: String, newMax: int): void`<br>`+ viewEnrollmentStatistics(periodId: String): List<SectionStatDTO>`<br>`+ viewUnderEnrolledSections(periodId: String): List<ClassSection>`<br>`+ decideUnderEnrolledSection(sectionId: String, keepOpen: boolean): void`<br>`+ finalizeRegistrationPeriod(periodId: String): List<ClassRosterDTO>` |

### 3.3. Đặc tả Tầng Thực thể miền (`Domain Layer` — 1 abstract, 8 class)

| Tên lớp / Loại | Thuộc tính (`Attributes`) | Phương thức chính (`Methods`) |
| :--- | :--- | :--- |
| **`User`** *(<<abstract>>)* | `# userId: String`<br>`# fullName: String`<br>`# email: String` | `+ getUserId(): String`<br>`+ getFullName(): String`<br>`+ getEmail(): String`<br>`+ {abstract} getRole(): String` |
| **`Student`** *(kế thừa `User`)* | `- major: String`<br>`- cohort: String`<br>`- academicRecords: List<AcademicRecord>` | `+ getRole(): String`<br>`+ getPassedCourseIds(): Set<String>`<br>`+ hasPassedCourse(courseId: String): boolean` |
| **`AcademicStaff`** *(kế thừa `User`)* | `- department: String` | `+ getRole(): String`<br>`+ getDepartment(): String` |
| **`RegistrationPeriod`** *(class)* | `- periodId: String`<br>`- semesterId: String`<br>`- openAt: LocalDateTime`<br>`- closeAt: LocalDateTime`<br>`- minCredits: int`<br>`- maxCredits: int`<br>`- status: PeriodStatus` | `+ isOpen(atTime: LocalDateTime): boolean`<br>`+ isWithinMaxCredits(totalCredits: int): boolean`<br>`+ isWithinMinCredits(totalCredits: int): boolean`<br>`+ updateConfig(openAt: LocalDateTime, closeAt: LocalDateTime, minCredits: int, maxCredits: int): void`<br>`+ closePeriod(): void`<br>`+ finalizePeriod(): void` |
| **`Course`** *(class)* | `- courseId: String`<br>`- courseName: String`<br>`- credits: int`<br>`- prerequisites: List<Course>` | `+ getCourseId(): String`<br>`+ getCredits(): int`<br>`+ getPrerequisites(): List<Course>`<br>`+ checkPrerequisites(passedCourseIds: Set<String>): boolean` |
| **`AcademicRecord`** *(class)* | `- recordId: String`<br>`- course: Course`<br>`- semesterId: String`<br>`- grade: double`<br>`- passed: boolean` | `+ isPassed(): boolean`<br>`+ getCourseId(): String` |
| **`ClassSection`** *(class)* | `- sectionId: String`<br>`- period: RegistrationPeriod`<br>`- course: Course`<br>`- instructorName: String`<br>`- minSlots: int`<br>`- maxSlots: int`<br>`- enrolledCount: int`<br>`- status: SectionStatus`<br>`- scheduleSlots: List<ScheduleSlot>` | `+ hasAvailableSlot(): boolean`<br>`+ getRemainingSlots(): int`<br>`+ incrementEnrollment(): void`<br>`+ decrementEnrollment(): void`<br>`+ isUnderEnrolled(): boolean`<br>`+ updateMaxCapacity(newMax: int): void`<br>`+ confirmOpen(): void`<br>`+ cancelSection(): void`<br>`+ hasScheduleConflict(other: ClassSection): boolean` |
| **`ScheduleSlot`** *(<<Value Object>>)* | `- dayOfWeek: int`<br>`- startPeriod: int`<br>`- endPeriod: int`<br>`- weekPattern: String`<br>`- room: String` | `+ conflictsWith(other: ScheduleSlot): boolean`<br>`+ toDisplayString(): String` |
| **`Registration`** *(class)* | `- registrationId: String`<br>`- student: Student`<br>`- section: ClassSection`<br>`- registeredAt: LocalDateTime`<br>`- status: RegistrationStatus` | `+ isActive(): boolean`<br>`+ markAsDropped(): void`<br>`+ markAsCancelledByAdmin(): void` |

### 3.4. Đặc tả Tầng Nghiệp vụ & Quy chế (`Service & Rule Layer`)

| Tên lớp / Giao diện | Thuộc tính (`Attributes`) | Phương thức chính (`Methods`) |
| :--- | :--- | :--- |
| **`RuleValidationService`** *(class)* | `- registrationRules: List<IRegistrationRule>`<br>`- adjustmentRules: List<IRegistrationRule>` | `+ validateRegistration(context: ValidationContext): ValidationResult`<br>`+ validateDropOrSwitch(context: ValidationContext): ValidationResult`<br>`+ registerRule(rule: IRegistrationRule): void` |
| **`IRegistrationRule`** *(<<interface>>)* | *(Không có thuộc tính)* | `+ validate(context: ValidationContext): ValidationResult`<br>`+ getRuleCode(): String` |
| **6 lớp Rule cài đặt `IRegistrationRule`**: `PeriodOpenRule`, `PrerequisiteRule`, `CreditLimitRule`, `ScheduleConflictRule`, `CapacityRule`, `DuplicateCourseRule` | *(Phi trạng thái)* | `+ validate(context: ValidationContext): ValidationResult` *(kiểm tra tương ứng `QT01`–`QT06`)*<br>`+ getRuleCode(): String` *(trả về `"QT01"` … `"QT06"`)* |
| **`RosterAndReportService`** *(class)* | `- periodRepo: IPeriodRepository`<br>`- sectionRepo: ISectionRepository`<br>`- regRepo: IRegistrationRepository` | `+ generateEnrollmentStats(periodId: String): List<SectionStatDTO>`<br>`+ getUnderEnrolledSections(periodId: String): List<ClassSection>`<br>`+ closeSectionAndCancelRegistrations(sectionId: String): int`<br>`+ confirmSectionKeepOpen(sectionId: String): void`<br>`+ finalizePeriodAndExportRosters(periodId: String): List<ClassRosterDTO>` |

### 3.5. Đặc tả Tầng Truy cập dữ liệu (`Repository Layer`)

| Tên giao diện / Lớp | Thuộc tính (`Attributes`) | Phương thức chính (`Methods`) |
| :--- | :--- | :--- |
| **`IStudentRepository`** *(<<interface>>)* | *(Không có thuộc tính)* | `+ findById(studentId: String): Student`<br>`+ findAcademicRecords(studentId: String): List<AcademicRecord>` |
| **`IPeriodRepository`** *(<<interface>>)* | *(Không có thuộc tính)* | `+ findById(periodId: String): RegistrationPeriod`<br>`+ findActivePeriod(): RegistrationPeriod`<br>`+ save(period: RegistrationPeriod): RegistrationPeriod` |
| **`ISectionRepository`** *(<<interface>>)* | *(Không có thuộc tính)* | `+ findById(sectionId: String): ClassSection`<br>`+ searchOpenSections(periodId: String, keyword: String): List<ClassSection>`<br>`+ findAllByPeriod(periodId: String): List<ClassSection>`<br>`+ findUnderEnrolledByPeriod(periodId: String): List<ClassSection>`<br>`+ atomicIncrementEnrollment(sectionId: String): boolean`<br>`+ atomicDecrementEnrollment(sectionId: String): boolean`<br>`+ save(section: ClassSection): ClassSection` |
| **`IRegistrationRepository`** *(<<interface>>)* | *(Không có thuộc tính)* | `+ findActiveByStudentAndPeriod(studentId: String, periodId: String): List<Registration>`<br>`+ findActiveBySection(sectionId: String): List<Registration>`<br>`+ save(registration: Registration): Registration`<br>`+ batchUpdateStatusBySection(sectionId: String, status: RegistrationStatus): int` |
| **`SqlStudentRepository`**, **`SqlPeriodRepository`**, **`SqlSectionRepository`**, **`SqlRegistrationRepository`** | `- dataSource: DataSource` | Cài đặt đầy đủ 4 interface tương ứng bằng SQL trên CSDL quan hệ; đảm bảo `atomicIncrementEnrollment()` chạy câu lệnh cập nhật có điều kiện `WHERE enrolled_count < max_slots` (`QT05`) và transaction ACID (`QT07`, `UC09`). |

---

## 4. Bộ 3 Sơ đồ Design Class Diagram (UML)

Để sơ đồ rõ nét khi đưa vào báo cáo, Design Class Diagram được tách thành 3 góc nhìn đồng bộ 1-1 với Mục 3:

1. **Sơ đồ 1 — Tầng Thực thể miền & Enums:**
   ![Design Class Diagram — Domain Layer](../../renders/lab-03/design-class-domain.png)
   *Hình 3.3. Biểu đồ lớp thiết kế Tầng Thực thể miền và Enums Trạng thái (mã nguồn: [design-class-domain.puml](../../diagrams/lab-03/design-class-domain.puml)).*

2. **Sơ đồ 2 — Tầng Điều phối, Nghiệp vụ và Truy cập dữ liệu (BCE + DIP):**
   ![Design Class Diagram — Layered Architecture & DIP](../../renders/lab-03/design-class-layers.png)
   *Hình 3.4. Biểu đồ lớp thiết kế Tầng Boundary – Controller – Service – Repository (mã nguồn: [design-class-layers.puml](../../diagrams/lab-03/design-class-layers.puml)).*

3. **Sơ đồ 3 — Bộ Kiểm tra Quy chế Học vụ (Strategy Pattern & OCP):**
   ![Design Class Diagram — Strategy Rules](../../renders/lab-03/design-class-rules-strategy.png)
   *Hình 3.5. Biểu đồ lớp thiết kế Bộ Quy tắc Học vụ theo mẫu Strategy (mã nguồn: [design-class-rules-strategy.puml](../../diagrams/lab-03/design-class-rules-strategy.puml)).*

---

## 5. Bảng Cộng tác Lớp cho Chức năng `Đăng ký lớp học phần` (`UC02`)

### 5.1. Kịch bản Thành công Chính (`Happy Path` — Step-by-Step Message Trace)

| Bước | Bên gửi (`Sender`) | Bên nhận (`Receiver`) | Thông điệp / Lời gọi hàm (`Message`) | Dữ liệu trả về (`Return Data`) |
| :---: | :--- | :--- | :--- | :--- |
| **1** | `RegistrationPage` | `RegistrationController` | `registerSection(studentId, sectionId, periodId)` | Bắt đầu phiên điều phối đăng ký |
| **2** | `RegistrationController` | `IPeriodRepository` | `findById(periodId)` | `RegistrationPeriod` *(đợt hiện hành)* |
| **3** | `RegistrationController` | `IStudentRepository` | `findById(studentId)` | `Student` *(kèm `academicRecords`)* |
| **4** | `RegistrationController` | `ISectionRepository` | `findById(sectionId)` | `ClassSection` *(lớp mục tiêu)* |
| **5** | `RegistrationController` | `IRegistrationRepository` | `findActiveByStudentAndPeriod(studentId, periodId)` | `List<Registration>` *(danh sách lớp đã giữ)* |
| **6** | `RegistrationController` | `RuleValidationService` | `validateRegistration(context: ValidationContext)` | Đánh giá lần lượt `PeriodOpenRule` (`QT01`), `DuplicateCourseRule` (`QT06`), `PrerequisiteRule` (`QT02`), `CreditLimitRule` (`QT03`), `ScheduleConflictRule` (`QT04`), `CapacityRule` (`QT05`) $\rightarrow$ `ValidationResult(valid=true)` |
| **7** | `RegistrationController` | `ISectionRepository` | `atomicIncrementEnrollment(sectionId)` | `true` *(đã tăng `enrolledCount` `+1` nguyên tử theo `QT05`)* |
| **8** | `RegistrationController` | `Registration` | `new Registration(student, section, REGISTERED)` | Đối tượng `Registration` mới |
| **9** | `RegistrationController` | `IRegistrationRepository` | `save(registration)` | `Registration` đã lưu bền vững vào CSDL |
| **10** | `RegistrationController` | `RegistrationPage` | `ActionResult(true, "Đăng ký lớp học phần thành công!", registration)` | Gọi `showResult()` cập nhật TKB và chỗ trống trên UI |

*(Toàn bộ các bước `7`–`9` thực thi trong một giao dịch CSDL ACID tại tầng hạ tầng và được ghi nhận Audit Log theo `NFR07`.)*

### 5.2. Xử lý các Trường hợp Ngoại lệ / Thay thế (`Alternative & Exception Flows`)

| Tình huống ngoại lệ | Lớp phát hiện | Lớp quyết định xử lý | `Registration` có được lưu? | Kết quả trả về cho `RegistrationPage` |
| :--- | :--- | :--- | :---: | :--- |
| **1. Ngoài thời hạn mở cổng (`QT01`) hoặc đợt đã chốt (`QT08`)** | `PeriodOpenRule` *(qua `RegistrationPeriod.isOpen()`)* | `RuleValidationService` $\rightarrow$ `RegistrationController` | **Không** | `ActionResult(false, "Ngoài thời hạn đăng ký hoặc đợt đã chốt", null)` |
| **2. Vi phạm quy chế học vụ (`QT02`, `QT03`, `QT04`, `QT06`)** *(thiếu môn tiên quyết, vượt trần tín chỉ, trùng giờ học hoặc trùng học phần)* | `PrerequisiteRule` / `CreditLimitRule` / `ScheduleConflictRule` / `DuplicateCourseRule` | `RuleValidationService` $\rightarrow$ `RegistrationController` | **Không** | `ActionResult(false, message chỉ rõ mã môn thiếu / lớp trùng / tín chỉ vượt, null)` |
| **3. Lớp vừa hết chỗ đúng lúc xác nhận (`QT05` — Race Condition)** *(vượt qua bước kiểm tra đọc nhưng thua tranh chấp slot cuối)* | `SqlSectionRepository` *(`atomicIncrementEnrollment` trả `false`)* | `RegistrationController` | **Không** *(không trừ âm hoặc vượt `maxSlots`)* | `ActionResult(false, "Lớp đã đủ sĩ số tối đa", null)`; UI gợi ý chọn lớp khác |
| **4. Lỗi kết nối / lỗi lưu CSDL tại bước `9` (`NFR02`)** | `SqlRegistrationRepository` *(`save()` ném lỗi giao dịch)* | `RegistrationController` / Transaction Manager | Khởi tạo trong bộ nhớ nhưng **Rollback toàn bộ giao dịch** *(hoàn lại `-1` chỗ ở bước `7`)* | `ActionResult(false, "Hệ thống tạm bận, vui lòng thử lại", null)` |

---

## 6. Tự đánh giá Thiết kế & Checklist 10 Tiêu chí

### 6.1. Bảng Tự Đánh giá Thiết kế (5 Vấn đề Phát hiện & Điều chỉnh)

| STT | Vấn đề phát hiện trong quá trình thiết kế | Cách điều chỉnh | Lý do kỹ thuật |
| :---: | :--- | :--- | :--- |
| **1** | Nếu đặt cả 6 kiểm tra quy chế (`QT01`–`QT06`) vào một hàm `if/else` dài trong `RegistrationController`, hàm sẽ phình to (*God Method*) và khó thêm quy tắc mới. | Tách `RuleValidationService` dùng **Strategy Pattern** qua giao diện `IRegistrationRule` và 6 lớp Rule độc lập. | Đáp ứng **SRP** và **OCP** (`NFR06`), cho phép Unit Test từng quy tắc riêng biệt. |
| **2** | Nếu gộp mọi thao tác DB vào một interface `IRepository` duy nhất, `TrainingAdminController` sẽ phụ thuộc vào cả truy vấn bảng điểm sinh viên không liên quan. | Chia tách thành **4 giao diện chuyên biệt** (`IStudentRepository`, `IPeriodRepository`, `ISectionRepository`, `IRegistrationRepository`) theo mô hình *DIP*. | Đáp ứng **ISP** và **DIP**, giảm khớp nối giữa các nhóm Use Case. |
| **3** | Ở bản nháp đầu, một số Domain Entity chứa **cả object reference lẫn raw foreign-key ID** trùng lặp (`ClassSection` có cả `periodId` và tham chiếu `RegistrationPeriod`; `Registration` có cả `studentId` và `section`). | Chuẩn hóa hướng đối tượng sạch: giữ tham chiếu miền (`period`, `course`, `student`, `section`) và loại bỏ raw FK ID dư thừa khỏi Entity; ánh xạ khóa ngoại chỉ đặt ở tầng `Sql*Repository`. | Tránh bất đồng bộ hai nguồn dữ liệu ngay trong bộ nhớ đối tượng (*Domain Model Purity*). |
| **4** | Kiểm tra `ClassSection.hasAvailableSlot()` tại tầng Service rồi mới lưu sẽ không chống được tranh chấp chỗ cuối khi 1.500–2.000 SV truy cập đồng thời (`NFR01`, `NFR02`). | Giữ `CapacityRule` để lọc sớm các lớp đã đầy rõ ràng, nhưng giao quyền chốt giữ chỗ cuối cùng cho `ISectionRepository.atomicIncrementEnrollment()` ở tầng CSDL. | Bảo đảm tuyệt đối **0% vượt sĩ số tối đa (`QT05`)** mà không gây nghẽn khóa bảng diện rộng. |
| **5** | `RegistrationController` hiện gọi trực tiếp `RuleValidationService` và 4 `I*Repository` để điều phối đăng ký, hủy/đổi lớp (thay vì thêm lớp trung gian `RegistrationService`). | **Giữ `RegistrationController` gọn cho phạm vi 4 UC lõi** nhưng tách sẵn hợp đồng `RuleValidationService` và `I*Repository` để dễ tách thêm `RegistrationService` khi mở rộng sang Lab 05 hoặc khi thêm luồng thông báo/học phí. | Cân bằng giữa độ gọn của mô hình học thuật OOAD (tránh lớp trung gian rỗng *pass-through*) và khả năng nâng cấp kiến trúc phân tầng ở Lab 05. |

### 6.2. Checklist Tự Đánh giá Thiết kế (10 Tiêu chí chuẩn `Lab03_OOAD.md`)

1. [x] Mỗi lớp có trách nhiệm nghiệp vụ duy nhất, phân định rõ giữa 4 tầng (`Boundary`, `Controller`, `Service & Rule`, `Repository`, `Domain`).
2. [x] Không bỏ sót trách nhiệm nào trong luồng tra cứu, đăng ký, hủy/đổi lớp, cấu hình đợt, điều tiết sĩ số và chốt danh sách (`F01`–`F12`, `UC01`–`UC09`).
3. [x] Toàn bộ thuộc tính có kiểu dữ liệu tường minh, hỗ trợ đầy đủ hành vi của lớp và các DTO/Enums trạng thái.
4. [x] Mọi phương thức có tên, tham số đầu vào và kiểu trả về nhất quán giữa bảng đặc tả và 3 sơ đồ `.puml`.
5. [x] Toàn bộ thông điệp trong Bảng cộng tác lớp `UC02` (Mục 5) đối chiếu 1-1 với phương thức đã khai báo ở Mục 3 và Mục 4.
6. [x] Phụ thuộc giữa các tầng một chiều không chu trình (`Boundary -> Controller -> Service -> Repository Interface -> Domain`).
7. [x] Bao quát đầy đủ 4 nhóm ngoại lệ cốt lõi (`QT01`/`QT08`, `QT02`–`QT04`/`QT06`, tranh chấp `QT05`, lỗi giao dịch `NFR02`).
8. [x] Thiết kế nhất quán hoàn toàn với Use Case (`UC01`–`UC09`), `System Functions` (`F01`–`F12`) và 8 Domain Concepts ở Phần A.
9. [x] Phân bổ đúng tầng kiến trúc làm đầu vào trực tiếp cho Sequence/Communication/State Machine ở Lab 04 và Layered/REST API ở Lab 05.
10. [x] Mọi quyết định bổ sung, tinh chỉnh hoặc đánh đổi lớp đều có lý do kỹ thuật rõ ràng trong Mục 1 và Mục 6.1.

# BÀI THỰC HÀNH 4: BEHAVIOUR ANALYSIS (PHÂN TÍCH HÀNH VI HỆ THỐNG)

> **Học phần:** Phân tích thiết kế hệ thống (IT3120)  
> **Đơn vị:** Đại học Bách Khoa Hà Nội – Trường Công nghệ Thông tin và Truyền thông (SoICT)  
> *Slogan: ONE LOVE. ONE FUTURE.*

---

## MỤC LỤC
1. [Tổng quan & Mục tiêu học tập (Learning Outcomes)](#1-tổng-quan--mục-tiêu-học-tập)
2. [Các khái niệm cốt lõi của Behavioral Modeling](#2-các-khái-niệm-cốt-lõi-của-behavioral-modeling)
3. [Đầu vào giả định & Phạm vi Use Case (Appointment Booking)](#3-đầu-vào-giả-định--phạm-vi-use-case)
4. [Từ Business Problem đến Scenario & Phân rã kịch bản](#4-từ-business-problem-đến-scenario--phân-rã-kịch-bản)
5. [Sequence Diagram – Mô hình hóa tương tác theo thời gian](#5-sequence-diagram--mô-hình-hóa-tương-tác)
6. [Communication Diagram – Mô hình hóa cộng tác đối tượng](#6-communication-diagram--mô-hình-hóa-cộng-tác-đối-tượng)
7. [Activity Diagram – Mô hình hóa luồng xử lý (Workflow)](#7-activity-diagram--mô-hình-hóa-luồng-xử-lý)
8. [State Machine Diagram – Vòng đời của Appointment](#8-state-machine-diagram--vòng-đời-của-appointment)
9. [Tổng kết phương pháp, Quy trình, Lỗi hay gặp & Mapping](#9-tổng-kết-phương-pháp-quy-trình-lỗi-hay-gặp--mapping)
10. [Chuyển tiếp sang Thiết kế chi tiết: Method Design](#10-chuyển-tiếp-sang-thiết-kế-chi-tiết-method-design)
11. [Phụ lục: Ví dụ rút gọn minh họa thêm (Slides 39–42)](#11-phụ-lục-ví-dụ-rút-gọn-minh-họa-thêm)

---

## 1. TỔNG QUAN & MỤC TIÊU HỌC TẬP

* **Behaviour (Hành vi):** Là cách **system hoạt động như thế nào theo thời gian**.

### Mục tiêu học tập (Learning Outcomes – Slide 2)
Sau bài thực hành, sinh viên có thể:
1. Chuyển **Use Case Scenario** thành mô hình hành vi UML (*UML Behavioral Models*).
2. Xác định **Objects** tham gia vào một **Interaction**.
3. Xây dựng **Sequence Diagram** mô tả thứ tự trao đổi thông điệp.
4. Xây dựng **Communication Diagram** thể hiện cấu trúc tương tác.
5. Xây dựng **Activity Diagram** mô tả luồng xử lý và các nhánh điều kiện.
6. Xây dựng **State Machine Diagram** mô tả vòng đời của `Appointment`.
7. Kiểm tra **tính nhất quán** giữa Functional, Structural và Behavioral Models.

---

## 2. CÁC KHÁI NIỆM CỐT LÕI CỦA BEHAVIORAL MODELING

**Behavioral Modeling** tập trung mô tả hành vi của hệ thống thông qua sự tương tác giữa **Actors** và **Objects** theo thời gian *(Slide 3)*:

| Khái niệm | Định nghĩa |
| :--- | :--- |
| **Behavior** | Hành vi mà hệ thống hoặc đối tượng thực hiện. |
| **Interaction** | Sự trao đổi thông điệp giữa các đối tượng. |
| **Event** | Sự kiện kích hoạt một hành vi. |
| **State** | Trạng thái của một đối tượng tại một thời điểm. |
| **Transition** | Sự chuyển đổi từ trạng thái này sang trạng thái khác. |

### Ví dụ dẫn nhập – Appointment Booking *(Slide 4)*
* **Tình huống:** Khi `Pet Owner` đặt lịch, hệ thống phải kiểm tra thông tin thú cưng, tìm bác sĩ, kiểm tra khung giờ, tạo `Appointment` và gửi thông báo.
* **3 Câu hỏi trọng tâm:**
  1. Các đối tượng nào tham gia?
  2. Chúng trao đổi thông điệp gì?
  3. Điều gì xảy ra trước và sau mỗi hành động?

---

## 3. ĐẦU VÀO GIẢ ĐỊNH & PHẠM VI USE CASE

### 3.1 Bộ đầu vào giả định từ hai bài thực hành trước *(Slide 5)*

#### A. Functional Modeling – Use Case: `Appointment Booking`
* **Actor chính:** `Pet Owner`
* **Actor hỗ trợ:** `Receptionist`
* **Actor liên quan:** `Doctor`
* **Mục tiêu:** Chủ thú cưng đặt lịch khám với bác sĩ.
* **Tiền điều kiện:** `Pet Owner` đã có tài khoản và `Pet` đã được đăng ký.
* **Hậu điều kiện:** `Appointment` được tạo và lưu thành công; khách hàng nhận được thông báo xác nhận.

#### B. Structural Modeling – Analysis Classes
| Lớp phân tích (Analysis Class) | Trách nhiệm |
| :--- | :--- |
| `PetOwner` | Quản lý thông tin chủ thú cưng |
| `Pet` | Lưu thông tin thú cưng |
| `Doctor` | Cung cấp thông tin bác sĩ |
| `Appointment` | Quản lý lịch hẹn |
| `Schedule` | Quản lý lịch làm việc |
| `TimeSlot` | Đại diện khung giờ khám |
| `Notification` | Quản lý thông báo |

### 3.2 Review Use Case – Phạm vi thực hành *(Slide 6)*
* **Phạm vi thực hành:** Chỉ tập trung vào **quy trình đặt lịch mới**, **không** mở rộng sang thanh toán, khám bệnh hoặc quản lý hồ sơ điều trị.

#### Sơ đồ Use Case ngữ cảnh (Tái hiện Slide 6)
```mermaid
flowchart LR
    PO([Pet owner])
    REC([Receptionist])
    VET([Vet])

    UC1((Make appointment))
    UC2((Visit pet clinic))
    UC3((Register a new owner))
    UC4((Register a new pet))
    UC5((Manager owners and pets))

    PO --- UC1
    PO --- UC2
    UC1 --- REC
    UC2 --- REC
    UC2 --- VET
    REC --- UC3
    REC --- UC4
    REC --- UC5
```
*(Ghi chú: Tên Use Case `Manager owners and pets` được giữ nguyên theo sơ đồ trên slide 6).*

---

## 4. TỪ BUSINESS PROBLEM ĐẾN SCENARIO & PHÂN RÃ KỊCH BẢN

### 4.1 Từ Business Problem → Scenario *(Slide 7)*
* **Input (Vấn đề nghiệp vụ):**
  * Đặt lịch khó
  * Không biết lịch trống
  * Không có nhắc lịch
* **Yêu cầu:** Chọn **1 scenario cụ thể**.
* **Ví dụ Scenario:** `Pet Owner` đặt lịch khám cho thú cưng, hệ thống kiểm tra lịch trống, xác nhận đặt lịch và gửi nhắc lịch.

### 4.2 Define Use Case Flow *(Slide 8)*

| Phương án luồng | Main Flow | Alternative Flow |
| :--- | :--- | :--- |
| **Luồng 1 (Main Flow 1)** | 1. User chọn ngày<br>2. System hiển thị slot<br>3. User chọn slot<br>4. System tạo appointment<br>5. System gửi notification | • Slot không available<br>• User cancel |
| **Luồng 2 (Main Flow 2)** | 1. User chọn bác sĩ<br>2. System trả lịch trống<br>3. User chọn slot<br>4. System kiểm tra conflict<br>5. System tạo appointment<br>6. System gửi confirmation | • Slot không available<br>• User cancel |

### 4.3 Identify the Main Scenario – Phân rã 11 bước *(Slide 9)*
`Use Case Description` mới chỉ mô tả mục tiêu và kết quả. Để xây dựng Behavioral Model, cần phân rã Use Case thành các bước cụ thể, có thứ tự và có sự tham gia của các đối tượng:

| Bước | Actor / System | Action |
| :---: | :--- | :--- |
| **1** | `Pet Owner` | Chọn chức năng Book Appointment |
| **2** | `System` | Hiển thị danh sách Pet |
| **3** | `Pet Owner` | Chọn Pet cần khám |
| **4** | `Pet Owner` | Chọn dịch vụ khám |
| **5** | `System` | Hiển thị Doctor phù hợp |
| **6** | `Pet Owner` | Chọn Doctor |
| **7** | `System` | Hiển thị các Time Slot khả dụng |
| **8** | `Pet Owner` | Chọn Time Slot |
| **9** | `System` | Kiểm tra lại tính khả dụng |
| **10** | `System` | Tạo Appointment |
| **11** | `System` | Gửi thông báo xác nhận |

### 4.4 Identify Alternative and Exception Flows *(Slide 10)*
Hệ thống không phải lúc nào cũng thực hiện thành công theo Main Success Scenario. Một mô hình hành vi tốt phải mô tả cả những tình huống ngoại lệ và các điều kiện làm thay đổi luồng xử lý:

| Mã | Tình huống | Hành vi hệ thống |
| :---: | :--- | :--- |
| **A1** | Pet chưa đăng ký | Yêu cầu đăng ký Pet |
| **A2** | Không có Doctor phù hợp | Thông báo và cho chọn lại dịch vụ |
| **A3** | Không có Time Slot | Gợi ý ngày hoặc giờ khác |
| **A4** | Time Slot vừa được người khác đặt | Thông báo hết chỗ và yêu cầu chọn lại |
| **A5** | Pet Owner hủy thao tác | Dừng quy trình, không tạo Appointment |

---

## 5. SEQUENCE DIAGRAM – MÔ HÌNH HÓA TƯƠNG TÁC

### 5.1 Khái niệm & Các thành phần UML *(Slide 11)*
* **Mục đích:** Sau khi có kịch bản nghiệp vụ, `Sequence Diagram` thể hiện các thông điệp được trao đổi giữa **Actors** và **Objects** theo **trình tự thời gian**.
* **Các thành phần UML cơ bản:**
  * **Actor:** Tác nhân bên ngoài tương tác với hệ thống.
  * **Lifeline:** Đường nét đứt thẳng đứng biểu diễn sự tồn tại của đối tượng theo thời gian.
  * **Activation (Execution Specification):** Thanh chữ nhật dọc trên lifeline biểu diễn khoảng thời gian đối tượng đang thực thi xử lý.
  * **Message:** Mũi tên trao đổi thông điệp giữa các đối tượng:
    * *Synchronous Message* (nét liền, đầu mũi tên đặc): Gửi đồng bộ và chờ phản hồi.
    * *Asynchronous Message* (nét liền, đầu mũi tên hở): Gửi bất đồng bộ, không chờ xử lý xong.
  * **Return Message (Response):** Mũi tên nét đứt trả kết quả về cho bên gọi.
  * **Destruction:** Dấu `X` ở cuối lifeline đánh dấu đối tượng bị hủy.

```mermaid
sequenceDiagram
    participant O1 as Object 1
    participant O2 as Object 2
    participant O3 as Object 3

    [-> O1: Call
    activate O1
    O1 ->> O2: Synchronous Message
    activate O2
    O2 -->> O1: Response
    O2 -) O3: Asynchronous Message
    deactivate O2
    activate O3
    deactivate O1
    destroy O3
    deactivate O3
```

### 5.2 Identify Objects and Responsibilities *(Slide 12)*
* **Nguyên tắc:** `Sequence Diagram` **không** được xây dựng bằng cách đưa tất cả Class trong Class Diagram vào sơ đồ; cần lựa chọn các đối tượng **thực sự tham gia** vào Use Case và xác định trách nhiệm của từng đối tượng.
* **Câu hỏi kiểm chứng:** *"Nếu bỏ một đối tượng khỏi sơ đồ, chức năng đặt lịch có còn được thực hiện đầy đủ không?"*

| Object | Responsibility |
| :--- | :--- |
| `PetOwner` | Khởi tạo yêu cầu đặt lịch |
| `BookingUI` | Tiếp nhận thông tin đặt lịch |
| `Appointment` | Quản lý thông tin lịch hẹn |
| `Pet` | Cung cấp thông tin thú cưng |
| `Doctor` | Cung cấp thông tin bác sĩ |
| `Schedule` | Kiểm tra lịch làm việc |
| `TimeSlot` | Kiểm tra khung giờ |
| `Notification` | Gửi thông báo xác nhận |

### 5.3 Sequence Diagram – Basic Flow (`Appointment Booking`) *(Slides 13–14)*
* **Phân tích vai trò điều phối (Slide 13):**
  * `PetOwner` khởi tạo quy trình.
  * `BookingUI` điều phối các yêu cầu.
  * `Pet`, `Doctor`, `Schedule` cung cấp dữ liệu cần thiết.
  * `Appointment` thực hiện việc tạo lịch hẹn.
  * `Notification` gửi thông báo.

#### Sơ đồ Sequence Diagram – Basic Flow (Tái hiện Slide 14)
```mermaid
sequenceDiagram
    actor PetOwner
    participant BookingUI
    participant Pet
    participant Doctor
    participant Schedule
    participant Appointment
    participant Notification

    PetOwner ->> BookingUI: bookAppointment()
    BookingUI ->> Pet: getOwnerPets()
    Pet -->> BookingUI: petList

    PetOwner ->> BookingUI: selectPet(petId)
    PetOwner ->> BookingUI: selectService(service)
    BookingUI ->> Doctor: findAvailableDoctors(service)
    Doctor -->> BookingUI: doctorList

    PetOwner ->> BookingUI: selectDoctor(doctorId)
    BookingUI ->> Schedule: getAvailableSlots(doctorId)
    Schedule -->> BookingUI: availableSlots

    PetOwner ->> BookingUI: selectTimeSlot(slotId)
    BookingUI ->> Schedule: checkAvailability(slotId)
    Schedule -->> BookingUI: available

    BookingUI ->> Appointment: createAppointment()
    Appointment -->> BookingUI: appointmentConfirmed

    BookingUI ->> Notification: sendConfirmation()
    Notification -->> BookingUI: sent

    BookingUI -->> PetOwner: displayConfirmation()
```

### 5.4 Sequence Diagram – Alternative Flow với `alt` *(Slide 15)*
* **Giải thích cấu trúc:**
  * `alt` (Alternative Combined Fragment): Chọn một trong các nhánh thực thi dựa trên điều kiện.
  * **Guard Condition:** Điều kiện đặt trong ngoặc vuông `[...]` để xác định nhánh nào được thực hiện.
  * **Nhánh Available `[Time Slot Available]`:** Tiếp tục tạo `Appointment` và trả về `bookingSuccess()`.
  * **Nhánh Unavailable `[Time Slot Unavailable]`:** Thông báo hết chỗ (`showSlotUnavailable()`) và yêu cầu khách hàng chọn khung giờ khác (`selectAnotherSlot()`).

```mermaid
sequenceDiagram
    actor PetOwner
    participant BookingUI
    participant Schedule
    participant Appointment

    PetOwner ->> BookingUI: confirmBooking(slotId)
    BookingUI ->> Schedule: checkAvailability(slotId)

    alt Time Slot Available
        Schedule -->> BookingUI: available
        BookingUI ->> Appointment: createAppointment()
        Appointment -->> BookingUI: confirmed
        BookingUI -->> PetOwner: bookingSuccess()
    else Time Slot Unavailable
        Schedule -->> BookingUI: unavailable
        BookingUI -->> PetOwner: showSlotUnavailable()
        PetOwner ->> BookingUI: selectAnotherSlot()
    end
```

### 5.5 Kiểm tra tính nhất quán với Structural Model *(Slides 16–17)*
`Sequence Diagram` phải nhất quán với `Structural Model`. Một đối tượng không thể thực hiện một trách nhiệm không thuộc về nó hoặc nhận một thông điệp mà mô hình lớp không hỗ trợ.

* **5 Nguyên tắc kiểm tra (Slide 16):**
  1. `Object` trong Sequence Diagram phải có cơ sở trong Structural Model hoặc được bổ sung hợp lý.
  2. `Message` phải tương ứng với một trách nhiệm hoặc `Operation` của đối tượng nhận.
  3. Không giao toàn bộ trách nhiệm nghiệp vụ cho một đối tượng duy nhất.
  4. Thứ tự `Message` phải phù hợp với `Main Flow`.
  5. `ALT`, `OPT` và `LOOP` phải phản ánh các điều kiện đã xác định trong Use Case.

* **Bảng đối chiếu Message ↔ Operation trong Analysis Class Diagram (Slide 17):**

| Message | Object nhận | Operation tương ứng |
| :--- | :--- | :--- |
| `getOwnerPets()` | `Pet` | `getPetsByOwner()` |
| `findAvailableDoctors()` | `Doctor` | `findAvailableDoctors()` |
| `getAvailableSlots()` | `Schedule` | `getAvailableSlots()` |
| `createAppointment()` | `Appointment` | `create()` |
| `sendConfirmation()` | `Notification` | `send()` |

---

## 6. COMMUNICATION DIAGRAM – MÔ HÌNH HÓA CỘNG TÁC ĐỐI TƯỢNG

### 6.1 So sánh Sequence Diagram vs. Communication Diagram *(Slide 18)*
Hai sơ đồ biểu diễn cùng một **Interaction** nhưng nhấn mạnh hai góc nhìn khác nhau:

| Sequence Diagram | Communication Diagram |
| :--- | :--- |
| Nhấn mạnh **thời gian** | Nhấn mạnh **quan hệ cộng tác** |
| Có **Lifeline** | Có **Links** |
| Đọc **từ trên xuống** | Đọc **theo số thứ tự Message** |
| Thể hiện **thứ tự xử lý** rõ ràng | Thể hiện **cấu trúc tương tác** rõ ràng |

### 6.2 Yêu cầu thực hành & Sơ đồ Communication Diagram *(Slides 19–20)*
* **Nguyên tắc:** Không nên tạo một bộ Objects và Messages hoàn toàn khác với Sequence Diagram; sử dụng cùng các đối tượng và thông điệp để xây dựng Communication Diagram.
* **4 bước thực hành:**
  1. Xác định các Object có liên kết với nhau.
  2. Vẽ các Link giữa những đối tượng trao đổi thông điệp.
  3. Đánh số thứ tự Message (hỗ trợ đánh số phân cấp lồng nhau như `1` → `1.1`, `3` → `3.1`...).
  4. Đối chiếu với Sequence Diagram để đảm bảo cùng một kịch bản.

#### Tái hiện Communication Diagram – Appointment Booking *(Slide 20)*
```mermaid
flowchart LR
    PO[PetOwner]
    UI[UI]
    Pet[Pet]
    Doc[Doctor]
    Sch[Schedule]
    App[Appointment]
    Notif[Notification]

    PO -->|"1: bookAppointment()<br/>2: selectPet()<br/>3: selectService()<br/>4: selectDoctor()<br/>5: selectTimeSlot()"| UI
    UI -->|"1.1: getOwnerPets()"| Pet
    UI -->|"3.1: findAvailableDoctors()"| Doc
    UI -->|"4.1: getAvailableSlots()<br/>5.1: checkAvailability()"| Sch
    UI -->|"6: createAppointment()"| App
    UI -->|"7: sendConfirmation()"| Notif
```

---

## 7. ACTIVITY DIAGRAM – MÔ HÌNH HÓA LUỒNG XỬ LÝ

### 7.1 Khái niệm & Thành phần phân tích *(Slides 21–22)*
* **Khi nào dùng Activity Diagram?** Khi muốn mô tả toàn bộ **quy trình nghiệp vụ (Workflow)** bao gồm các bước xử lý, điều kiện rẽ nhánh và luồng thực hiện.
* **4 Câu hỏi cần trả lời (Slide 21):**
  1. Quy trình bắt đầu từ đâu?
  2. Những hoạt động nào được thực hiện?
  3. Điều kiện nào quyết định hướng xử lý?
  4. Khi nào quy trình hoàn thành hoặc bị hủy?
* **4 Yếu tố phân tích khi xây dựng cho Appointment Booking (Slide 22):**
  * Sử dụng `Main Success Scenario` và `Alternative Flows` để xây dựng quy trình đặt lịch, thể hiện cả hoạt động của `Pet Owner` và xử lý của `System`.
  * **Swimlane:** Phân chia trách nhiệm giữa `Pet Owner` và `System`.
  * **Decision Node:** Thể hiện các điều kiện rẽ nhánh.
  * **Control Flow:** Thể hiện thứ tự hoạt động.
  * Các nhánh thất bại cần có hành vi kết thúc hoặc quay lại phù hợp.

### 7.2 Activity Diagram – Appointment Booking Workflow *(Slide 23)*
```mermaid
flowchart TD
    subgraph PO [Pet Owner]
        Start((●)) --> A1[Select Book Appointment]
        A1 --> A2[Select Pet]
        A2 --> A3[Select Service]
        A4[Select Doctor]
        A5[Select Time Slot]
        A6[Select Another Slot] --> EndFail3((◎))
        A7[View Booking Confirmation] --> EndOK((◎))
    end

    subgraph SYS [System]
        S1[Find Available Doctors] --> D1{Doctor available?}
        D1 -- No --> S2[Show No Available Doctor] --> EndFail1((◎))
        S3[Find Available Time Slots] --> D2{Slot available?}
        D2 -- No --> S4[Show No Available Slots] --> EndFail2((◎))
        S5[Validate Time Slot] --> D3{Still available?}
        S6[Show Slot Unavailable]
        S7[Create Appointment] --> S8[Send Confirmation]
    end

    A3 --> S1
    D1 -- Yes --> A4
    A4 --> S3
    D2 -- Yes --> A5
    A5 --> S5
    D3 -- No --> S6 --> A6
    D3 -- Yes --> S7
    S8 --> A7
```

### 7.3 Xử lý song song & Business Rules sau khi tạo Appointment *(Slide 24)*
* **Các hoạt động có thể thực hiện khi Appointment được xác nhận:**
  1. Cập nhật lịch của `Doctor`.
  2. Gửi thông báo cho `Pet Owner`.
  3. Cập nhật dữ liệu thống kê lịch hẹn.
  * $\rightarrow$ Ba hoạt động này có thể được thiết kế như các **nhánh xử lý song song** (dùng thanh `Fork / Join`) nếu quy tắc nghiệp vụ cho phép.
* **Business Rules cần lưu ý:**
  * Một `Time Slot` **không được** có hai `Appointment` cùng chiếm dụng.
  * `Appointment` chỉ được xác nhận **khi việc kiểm tra tính khả dụng thành công**.
  * Thông báo chỉ được gửi **sau khi `Appointment` được tạo thành công**.
  * Lỗi gửi thông báo **không nhất thiết** làm mất `Appointment` đã được xác nhận.

---

## 8. STATE MACHINE DIAGRAM – VÒNG ĐỜI CỦA APPOINTMENT

### 8.1 Trạng thái vòng đời của Appointment *(Slide 25)*
Một `Appointment` không chỉ là một bản ghi dữ liệu tĩnh; trong suốt vòng đời, nó thay đổi trạng thái tùy theo sự kiện và hành động của người dùng hoặc hệ thống. `State Machine Diagram` mô tả vòng đời của một đối tượng: các trạng thái nó trải qua và các điều kiện/sự kiện chuyển trạng thái.

| State | Ý nghĩa |
| :--- | :--- |
| `Draft` | Đang tạo lịch, chưa xác nhận |
| `Pending` | Đang chờ xử lý hoặc xác nhận |
| `Confirmed` | Lịch hẹn đã được xác nhận |
| `Cancelled` | Lịch hẹn bị hủy |
| `Completed` | Lịch khám đã hoàn thành |
| `No-show` | Khách hàng không đến khám |

### 8.2 State Machine Diagram – Appointment Transitions *(Slide 26)*
```mermaid
stateDiagram-v2
    [*] --> Draft
    Draft --> Pending: submitBooking
    Pending --> Cancelled: rejectBooking
    Pending --> Cancelled: cancelBooking
    Pending --> Confirmed: approveBooking
    Confirmed --> Completed: completeAppointment
    Confirmed --> NoShow: markNoShow
    Confirmed --> Cancelled: cancelBooking
    Completed --> [*]
    NoShow --> [*]
    Cancelled --> [*]
```

### 8.3 Câu hỏi kiểm tra & Sản phẩm của bài thực hành *(Slide 26)*
* **5 Câu hỏi kiểm tra:**
  1. Sự kiện nào làm `Appointment` chuyển sang `Confirmed`?
  2. `Appointment` đã `Cancelled` có thể chuyển sang `Completed` không?
  3. Ai có quyền thực hiện `cancelBooking`?
  4. Khi nào hệ thống xác định `No-show`?
  5. Có cần giới hạn thời gian cho việc hủy lịch không?
* **Sản phẩm của bài thực hành (05 sản phẩm):**
  1. `01` Use Case Scenario với Main Flow và Alternative Flows.
  2. `01` Sequence Diagram.
  3. `01` Communication Diagram.
  4. `01` Activity Diagram.
  5. `01` State Machine Diagram.

---

## 9. TỔNG KẾT PHƯƠNG PHÁP, QUY TRÌNH, LỖI HAY GẶP & MAPPING

### 9.1 Tổng kết góc nhìn của 4 mô hình *(Slide 27)*
Mỗi Diagram giải quyết một góc nhìn khác nhau, **không phải vẽ nhiều sơ đồ để lặp lại cùng một nội dung**:

| Mô hình | Câu hỏi cần trả lời | Góc nhìn |
| :--- | :--- | :--- |
| **Sequence Diagram** | Objects tương tác theo thứ tự nào? | Time / Interaction |
| **Communication Diagram** | Objects cộng tác với nhau ra sao? | Collaboration |
| **Activity Diagram** | Quy trình được thực hiện như thế nào? | Workflow |
| **State Machine Diagram** | Object thay đổi trạng thái ra sao? | Lifecycle |

### 9.2 Quy trình thực hành chuẩn *(Slide 28)*
1. **Input – Functional Modeling:** Use Case, Actors, Main Flow, Alternative Flow.
2. **Input – Structural Modeling:** Analysis Class Diagram, Attributes, Relationships, Responsibilities.
3. **Behavior 1 – Sequence Diagram:** Xác định Objects, Messages và thứ tự tương tác.
4. **Behavior 2 – Communication Diagram:** Biểu diễn cấu trúc cộng tác giữa Objects.
5. **Behavior 3 – Activity Diagram:** Mô hình hóa Workflow, Decision và Parallel Activities.
6. **Behavior 4 – State Machine Diagram:** Mô hình hóa Appointment Lifecycle.
7. **Validation:** Kiểm tra tính nhất quán giữa Functional, Structural và Behavioral Models.

### 9.3 Các lỗi hay gặp *(Slide 29)*
* ❌ **Sequence = giống Activity:** Sai — Sequence = interaction, Activity = workflow.
* ❌ **Không có alternative flow:** Hệ quả — System không xử lý lỗi.
* ❌ **State Machine quá đơn giản:** Hệ quả — Thiếu lifecycle.
* ❌ **Không trace về Use Case:** Hệ quả — Mất alignment.

### 9.4 Mapping với Structural Model *(Slide 30)*

| Behaviour Element | Structural Element |
| :--- | :--- |
| `Sequence message` | `Method / Service` |
| `State` | `Attribute (status)` |
| `Activity` | `Use Case` |
| `Participant` | `Class / Component` |

---

## 10. CHUYỂN TIẾP SANG THIẾT KẾ CHI TIẾT: METHOD DESIGN

### 10.1 Từ Messages đến Methods *(Slides 31–32)*
* `Message` giữa những Objects là kết quả quan trọng của `Sequence Diagram`.
* Trong thiết kế chi tiết, những `Message` này trở thành cơ sở để xác định các **Methods** hoặc **Operations** của các Class: mỗi thông điệp gửi đến một đối tượng thường tương ứng với một hành vi mà đối tượng đó cần cung cấp.
* *(Minh họa trên Slide 31: Chuỗi tương tác `Patient` – `Receptionist` – `Appointments` – `Database` gồm `Request Appointment` → `Check availability` → `Check()` → `offer availability` → `Select Appointment date` → `Schedule Appointment` → `Update Appointment` → `Update()` → `Notify`).*

| Sequence Message | Class nhận | Method dự kiến |
| :--- | :--- | :--- |
| `getOwnerPets()` | `Pet` | `getOwnerPets()` |
| `findAvailableDoctors()` | `Doctor` | `findAvailableDoctors()` |
| `getAvailableSlots()` | `Schedule` | `getAvailableSlots()` |
| `checkAvailability()` | `Schedule` | `checkAvailability()` |
| `createAppointment()` | `Appointment` | `createAppointment()` |
| `sendConfirmation()` | `Notification` | `sendConfirmation()` |

### 10.2 Các câu hỏi & 5 nội dung chính của Method Design *(Slides 33–34)*
* **5 Câu hỏi cần giải quyết (Slide 33):**
  1. Method thuộc về Class nào?
  2. Method nhận những Input Parameters nào?
  3. Method trả về kết quả gì?
  4. Method thực hiện trách nhiệm nghiệp vụ nào?
  5. Method cần tương tác với những Objects nào?
  * $\rightarrow$ **Kết quả:** Xác định **Operations** và **Responsibilities** cho từng Class trong **Design Class Diagram**.

* **5 Nội dung chính của Method Design kèm ví dụ `createAppointment()` (Slide 34):**

| Nội dung | Ý nghĩa | Ví dụ: `createAppointment(Pet pet, Doctor doctor, TimeSlot slot)` |
| :--- | :--- | :--- |
| **1. Method Responsibility** | Method chịu trách nhiệm làm gì? | Tạo và khởi tạo lịch hẹn mới |
| **2. Parameters** | Method cần dữ liệu đầu vào nào? | `Pet pet`, `Doctor doctor`, `TimeSlot slot` |
| **3. Return Value** | Method trả về kết quả gì? | Đối tượng `Appointment` / trạng thái tạo lịch |
| **4. Preconditions / Postconditions** | Điều kiện trước và sau khi thực hiện? | • **Preconditions:** Pet tồn tại và hợp lệ; Doctor có thể tiếp nhận lịch; TimeSlot còn khả dụng.<br>• **Postconditions:** Appointment được tạo thành công; Lịch hẹn được lưu lại. |
| **5. Algorithm / Logic** | Các bước xử lý bên trong như thế nào? | • **Processing Logic:** Kiểm tra dữ liệu → Kiểm tra xung đột lịch → Tạo Appointment → Thiết lập trạng thái ban đầu. |

### 10.3 Method Design in Detailed Design & Ví dụ xuyên suốt Pet Clinic *(Slides 35–37)*
`Method Design` là một phần trong quá trình chuyển đổi từ **Analysis Model** sang **Design Model**.
* **Các công việc tiếp theo trong Method Design (Slide 35):**
  1. Xác định Method, Parameters, Return Values và Processing Logic.
  2. **Algorithm Design:** Xây dựng thuật toán và các bước xử lý chi tiết.
  3. **Data Design:** Xác định cấu trúc dữ liệu, cách lưu trữ và truy xuất.
  4. **Interface Design:** Xác định giao diện giữa Components, Services và APIs.
  5. **Exception & Error Handling:** Thiết kế cách xử lý lỗi, ngoại lệ và các tình huống bất thường.
* **Áp dụng cho Pet Clinic (Slides 36–37):**
  * `Schedule.checkAvailability()` – Logic kiểm tra lịch.
  * `Appointment.createAppointment()` – Logic tạo lịch hẹn.
  * `Appointment.cancelAppointment()` – Logic hủy lịch.
  * `Notification.sendConfirmation()` – Logic gửi xác nhận.
  * **Kết quả cuối cùng:** `Design Class Diagram`, `Method Specifications`, `Algorithms` và các thiết kế chi tiết phục vụ `Implementation`.
  * *Câu hỏi dẫn dắt:* "Chúng ta đã biết `Appointment` cần được tạo ra như thế nào thông qua Sequence Diagram. Nhưng bên trong Method `createAppointment()`, cần thực hiện những bước xử lý nào, kiểm tra điều kiện gì và phối hợp với những đối tượng nào? — Đó chính là vấn đề của Method Design."

---

## 11. PHỤ LỤC: VÍ DỤ RÚT GỌN MINH HỌA THÊM (SLIDES 39–42)

Bộ slide cuối cung cấp phiên bản rút gọn để sinh viên đối chiếu nhanh:

### 11.1 Sequence Diagram rút gọn *(Slides 39–40)*
* **Mục tiêu:** Thể hiện ai gọi ai và thứ tự thời gian.
* **Participants:** `PetOwner`, `Booking System`, `Schedule Service`, `Notification System`.
* **Luồng chính:**
  1. `PetOwner` $\rightarrow$ `Booking System`: `request booking`
  2. `Booking System` $\rightarrow$ `Schedule Service`: `check availability`
  3. `Schedule Service` $\rightarrow$ `Booking System`: `available slots`
  4. `PetOwner` $\rightarrow$ `Booking System`: `select slot`
  5. `Booking System` $\rightarrow$ `Schedule Service`: `reserve slot`
  6. `Booking System` $\rightarrow$ `Notification System`: `send reminder`

### 11.2 State Machine rút gọn *(Slide 41)*
* **Mục tiêu:** Hiểu lifecycle của entity.
* **States:** `Created`, `Confirmed`, `Completed`, `Cancelled`.
* **Transitions:**
  * `create` $\rightarrow$ `Confirmed`
  * `confirm` $\rightarrow$ `Completed`
  * `cancel` $\rightarrow$ `Cancelled`

```mermaid
stateDiagram-v2
    [*] --> Created: create
    Created --> Confirmed
    Confirmed --> Completed: confirm
    Confirmed --> Cancelled: cancel
    Completed --> [*]
    Cancelled --> [*]
```

### 11.3 Activity Diagram rút gọn *(Slide 42)*
* **Mục tiêu:** Thể hiện Workflow và Decision.
* **Flow:**
  * `Start` $\rightarrow$ `Select Date` $\rightarrow$ `Check Availability` $\rightarrow$ `[Available?]`
    * `Yes` $\rightarrow$ `Book Appointment` $\rightarrow$ `Send Notification` $\rightarrow$ `End`
    * `No` $\rightarrow$ `Show Error` $\rightarrow$ `End`

```mermaid
flowchart LR
    Start([Start]) --> D[Select Date]
    D --> C[Check Availability]
    C --> Cond{Available?}
    Cond -- Yes --> B[Book Appointment] --> N[Send Notification] --> E1([End])
    Cond -- No --> Err[Show Error] --> E2([End])
```

# BÀI THỰC HÀNH 5: ARCHITECTURE DESIGN (THIẾT KẾ KIẾN TRÚC) & CASE STUDIES BỔ SUNG

> **Học phần:** Phân tích thiết kế hệ thống (IT3120)  
> **Đơn vị:** Đại học Bách Khoa Hà Nội – Trường Công nghệ Thông tin và Truyền thông (SoICT)

---

## MỤC LỤC
1. [Phần 1: Bài thực hành Architecture Design – Case Study Pet Clinic](#1-phần-1-bài-thực-hành-architecture-design--case-study-pet-clinic)
   - [1.1 Chuỗi đầu vào, Nhiệm vụ & Đầu ra](#11-chuỗi-đầu-vào-nhiệm-vụ--đầu-ra)
   - [1.2 Xác định yêu cầu ảnh hưởng đến kiến trúc (Quality Attributes)](#12-xác-định-yêu-cầu-ảnh-hưởng-đến-kiến-trúc)
   - [1.3 Lựa chọn kiến trúc tổng thể (Layered Architecture)](#13-lựa-chọn-kiến-trúc-tổng-thể)
   - [1.4 Góc nhìn Kiến trúc Doanh nghiệp (EA View) & Mapping](#14-góc-nhìn-kiến-trúc-doanh-nghiệp-ea-view--mapping)
   - [1.5 Non-functional Requirements](#15-non-functional-requirements)
   - [1.6 Xác định trách nhiệm của từng Layer](#16-xác-định-trách-nhiệm-của-từng-layer)
   - [1.7 Từ Layer đến Component](#17-từ-layer-đến-component)
   - [1.8 Xây dựng Architecture Diagram & Xác định Dependency](#18-xây-dựng-architecture-diagram--xác-định-dependency)
   - [1.9 Ánh xạ System Functions & Domain Concepts vào Kiến trúc](#19-ánh-xạ-system-functions--domain-concepts-vào-kiến-trúc)
   - [1.10 Kiểm tra kiến trúc theo Quality Attributes](#110-kiểm-tra-kiến-trúc-theo-quality-attributes)
   - [1.11 Tổng kết sản phẩm cuối cùng & Kịch bản thực nghiệm](#111-tổng-kết-sản-phẩm-cuối-cùng--kịch-bản-thực-nghiệm)
2. [Phần 2 (Phụ lục 1): Case Study – Hệ thống Thư viện (Class Diagram)](#2-phần-2-phụ-lục-1-case-study--hệ-thống-thư-viện)
   - [2.1 Mô tả bài toán & Nhiệm vụ](#21-mô-tả-bài-toán--nhiệm-vụ)
   - [2.2 Nhiệm vụ 1: Xác định các Lớp chính (Textual Analysis)](#22-nhiệm-vụ-1-xác-định-các-lớp-chính-textual-analysis)
   - [2.3 Nhiệm vụ 2: Xây dựng Sơ đồ Lớp (Class Diagram)](#23-nhiệm-vụ-2-xây-dựng-sơ-đồ-lớp-class-diagram)
   - [2.4 Diễn giải & Tổng kết Sơ đồ Lớp](#24-diễn-giải--tổng-kết-sơ-đồ-lớp)
3. [Phần 3 (Phụ lục 2): Ví dụ Hệ thống Đặt đồ ăn – Use Case & Mapping](#3-phần-3-phụ-lục-2-ví-dụ-hệ-thống-đặt-đồ-ăn--use-case--mapping)

---

## 1. PHẦN 1: BÀI THỰC HÀNH ARCHITECTURE DESIGN – CASE STUDY PET CLINIC

### 1.1 Chuỗi đầu vào, Nhiệm vụ & Đầu ra *(Slide 2)*

* **Chuỗi đầu vào:**
  * **Functional Modeling:** `System Function List F01–F06`.
  * **Structural Modeling:** `Domain Model` và `Analysis Class Diagram`.
  * **Requirement Modeling:** `System Requirements` và các `Quality Attributes`.
* **Nhiệm vụ Architecture Design:**
  1. Xác định cấu trúc tổng thể của hệ thống.
  2. Phân chia `subsystem`, `layer` hoặc `component`.
  3. Xác định trách nhiệm của từng phần.
  4. Xác định quan hệ phụ thuộc giữa các phần.
* **Đầu ra:**
  * `Architecture Diagram`
  * Bảng trách nhiệm (`Responsibility Matrix`)
  * Ma trận ánh xạ chức năng vào kiến trúc (`Mapping Matrix`)

---

### 1.2 Xác định yêu cầu ảnh hưởng đến kiến trúc *(Slide 3)*

* **Bối cảnh Pet Clinic cần hỗ trợ:**
  * Chủ vật nuôi gửi yêu cầu đặt lịch và xem trạng thái.
  * Nhân viên kiểm tra lịch, xác nhận hoặc từ chối.
  * Hệ thống lưu thông tin lịch hẹn và hạn chế trùng lịch.
* **Nhiệm vụ:**
  * Mỗi nhóm chọn **ít nhất ba Quality Attributes** trong danh sách sau:
    * `Maintainability`: Dễ bảo trì.
    * `Reliability`: Hoạt động đáng tin cậy.
    * `Performance`: Đáp ứng tra cứu lịch.
    * `Security`: Kiểm soát quyền truy cập.
    * `Scalability`: Có khả năng mở rộng.
  * Với mỗi thuộc tính, giải thích **tại sao nó quan trọng** và **có thể ảnh hưởng đến quyết định kiến trúc như thế nào**.
* **Sản phẩm:** Bảng `Quality Attribute – Rationale – Architectural Implication`.

| Quality Attribute | Rationale (Tại sao quan trọng?) | Architectural Implication (Ảnh hưởng đến quyết định kiến trúc) |
| :--- | :--- | :--- |
| *Ví dụ: Maintainability / Reliability / Performance / Security / Scalability* | *(Nhóm giải thích theo bối cảnh Pet Clinic)* | *(Nhóm nêu quyết định tách tầng, cache, kiểm soát giao dịch, phân quyền...)* |

---

### 1.3 Lựa chọn kiến trúc tổng thể *(Slide 4)*

* **Xem xét kiến trúc phân lớp (Layered Architecture):**
  * **Presentation Layer:** Tiếp nhận thao tác và hiển thị thông tin.
  * **Application/Business Layer:** Điều phối và xử lý nghiệp vụ đặt lịch.
  * **Data Access Layer:** Truy xuất và lưu dữ liệu.
  * **Data Store:** Lưu trữ thông tin hệ thống.
* **Nhiệm vụ:**
  1. Vẽ sơ đồ kiến trúc phân lớp.
  2. Giải thích trách nhiệm của từng layer.
  3. Giải thích vì sao chọn kiến trúc này cho bài toán.
  4. Nêu một hạn chế của phương án đã chọn.
* **Sản phẩm:** `Architecture Diagram` phiên bản đầu.
  * *Lưu ý:* Đây là phương án đề xuất để thực hành, **không phải** kiến trúc duy nhất đúng cho mọi Pet Clinic.

---

### 1.4 Góc nhìn Kiến trúc Doanh nghiệp (EA View) & Mapping *(Slides 5–8)*

#### A. Cấu trúc EA View *(Slide 5)*
* **Data Layer:**
  * `Pet Owner Data`
  * `Pet Data`
  * `Appointment Data`
  * `Veterinarian Data`
  * `Clinic Data`
  * `Time Slot Data`
  * `Notification Data`
* **Application Layer:**
  * `Booking Service`
  * `Availability Service`
  * `Notification Service`
* **Quan hệ chính:**
  * `Booking Service` **accesses** `Appointment Data`
  * `Notification Service` **accesses** `Notification Data`

#### B. Mapping sang Application Layer *(Slide 6)*
Application Service sử dụng Data Object tương ứng:

| Application Service | Data Object |
| :--- | :--- |
| `Booking Service` | `Appointment Data`, `Pet Data` |
| `Availability Service` | `Time Slot Data` |
| `Schedule Management` | `Appointment Data` |
| `Notification Service` | `Notification Data` |

#### C. Sơ đồ EA View 3 tầng: Business – Application – Data *(Tái hiện Slide 7)*
```mermaid
flowchart TD
    subgraph BL [Business Layer]
        PO["<b>Pet Owner</b><br/>Chủ nuôi thú cưng gặp khó khăn khi:<br/>• Không biết lịch trống của phòng khám<br/>• Phải gọi điện thủ công để đặt lịch<br/>• Không có nhắc lịch – dễ quên"]
        BG["<b>Business Goals</b><br/>• Tăng số lượng lịch hẹn<br/>• Giảm thời gian quản lý thủ công<br/>• Cải thiện trải nghiệm khách hàng"]
    end

    subgraph AL [Application Layer]
        BS["<b>Booking System</b><br/>Appointment Booking Service"]
        CMS["<b>Clinic Management System</b><br/>Schedule Management Service"]
        NS["<b>Notification System</b><br/>Reminder Service"]
        BS --> CMS --> NS
    end

    subgraph DL [Data Layer]
        D_PO1[(Pet Owner Data)]
        D_PET1[(Pet Data)]
        D_APP[(Appointment Data)]
        D_PO2[(Pet Owner Data)]
        D_PET2[(Pet Data)]
        D_TS[(Time Slot Data)]

        D_PO1 --> D_PET1 --> D_APP
        D_PO1 -. access .-> D_PO2
        D_PET1 -. access .-> D_PET2
        D_APP -. access .-> D_TS
    end

    BL -. uses .-> AL
    BS -. access .-> DL
    CMS -. access .-> DL
    NS -. access .-> DL
```

#### D. Sơ đồ chi tiết Application Layer – Data Layer *(Tái hiện Slide 8)*
* **Application Layer:** `Booking Service` *(ví dụ bản ghi khách hàng: `ownerId: PO001`, `name: Nam`, `phone: 0901234567`)*, `Availability Service`, `Notification Service`.
* **Data Layer & Quan hệ truy cập (`Access` / `books`):**
  * `Booking Service` $\leftrightarrow$ `Pet Owner Data`, `Pet Data`.
  * `Availability Service` $\leftrightarrow$ `Appointment Data` $\rightarrow$ `Time Slot Data`.
  * `Notification Service` $\leftrightarrow$ `Veterinarian Data` $\rightarrow$ `Notification Data`.

---

### 1.5 Non-functional Requirements *(Slide 9)*

* Thời gian đặt hàng **< 2 phút**.
* Thời gian load **< 3 giây**.
* Hệ thống uptime **≥ 99%**.
* UI thân thiện (**UX requirement**).

---

### 1.6 Xác định trách nhiệm của từng Layer *(Slide 10)*

Vẽ được các layer mới chỉ là bước đầu. Nếu không xác định rõ trách nhiệm, các layer có thể trùng lặp công việc hoặc phụ thuộc không hợp lý.

* **Nhiệm vụ:**
  1. Kiểm tra các trách nhiệm có bị trùng lặp không.
  2. Xác định công việc nào chưa có nơi đảm nhiệm.
  3. Điều chỉnh mô hình nếu cần.
* **Sản phẩm:** `Layer Responsibility Matrix`.

| Layer | Trách nhiệm |
| :--- | :--- |
| **Presentation** | Hiển thị khung giờ, nhận yêu cầu, hiển thị trạng thái |
| **Application / Business** | Điều phối đặt lịch, kiểm tra quy tắc nghiệp vụ, cập nhật trạng thái |
| **Data Access** | Cung cấp thao tác truy xuất và lưu dữ liệu |
| **Data Store** | Lưu thông tin chủ, vật nuôi, bác sĩ và lịch hẹn |

---

### 1.7 Từ Layer đến Component *(Slide 11)*

`Component` giúp chia nhỏ trách nhiệm thành các phần có vai trò rõ ràng hơn.

* **Ví dụ Pet Clinic:**
  * `Appointment UI`: Tiếp nhận thao tác liên quan đến lịch hẹn.
  * `Booking Management`: Điều phối xử lý yêu cầu đặt lịch.
  * `Schedule Management`: Kiểm tra lịch bác sĩ và khung giờ.
  * `Appointment Data Access`: Truy xuất và lưu lịch hẹn.
  * `Pet Clinic Database`: Lưu trữ dữ liệu.
* **Nhiệm vụ:**
  1. Xác định `component` cần thiết để hỗ trợ `F01–F06`.
  2. Gán mỗi `component` vào `layer` phù hợp.
  3. Mô tả trách nhiệm chính của từng `component`.
  4. Giải thích lý do tách hoặc gộp `component`.
* **Sản phẩm:** `Component List` gồm **tên**, **layer** và **trách nhiệm**.

---

### 1.8 Xây dựng Architecture Diagram & Xác định Dependency *(Slides 12–13)*

#### Xây dựng Architecture Diagram *(Slide 12)*
* **Mục đích:** Cho hiểu hệ thống được tổ chức như thế nào và các thành phần liên hệ ra sao.
* **Nhiệm vụ:** Vẽ `Architecture Diagram` thể hiện: các layer chính, các component thuộc từng layer, Data Store, và các quan hệ giao tiếp hoặc phụ thuộc quan trọng.
* **Gợi ý cấu trúc:**
  * `Presentation`: `Appointment UI`
  * `Application/Business`: `Booking Management`, `Schedule Management`
  * `Data Access`: `Appointment Data Access`
  * `Data Store`: `Pet Clinic Database`
* **Sản phẩm & Phạm vi:** `Architecture Diagram` có tên, ranh giới và trách nhiệm rõ ràng. **Không cần** biểu diễn chi tiết class, method, bảng dữ liệu hay công nghệ triển khai ở bài này.

#### Xác định Dependency giữa các Component *(Slide 13)*
`Dependency` giúp thể hiện mối quan hệ phụ thuộc và kiểm tra xem kiến trúc có hợp lý hay không.

* **Ví dụ dependency:**
  * `Appointment UI` phụ thuộc vào `Booking Management` để gửi yêu cầu đặt lịch.
  * `Booking Management` sử dụng `Schedule Management` để kiểm tra khả dụng.
  * `Booking Management` sử dụng `Appointment Data Access` để lưu hoặc cập nhật lịch hẹn.
  * `Appointment Data Access` truy xuất `Pet Clinic Database`.
* **Nhiệm vụ:**
  1. Vẽ các dependency chính.
  2. Xác định hướng phụ thuộc.
  3. Kiểm tra xem component có truy cập trực tiếp vào phần không thuộc trách nhiệm của mình không.
  4. Giải thích một dependency quan trọng trong sơ đồ.
* **Sản phẩm:** `Architecture Diagram` có dependency và bảng giải thích quan hệ. *(Lưu ý: Dependency không đồng nghĩa với việc phải mô tả toàn bộ luồng xử lý chi tiết).*

#### Sơ đồ tổng hợp Architecture & Dependency *(Slides 12–13)*
```mermaid
flowchart TD
    subgraph L1 [Presentation Layer]
        UI[Appointment UI]
    end

    subgraph L2 [Application / Business Layer]
        BM[Booking Management]
        SM[Schedule Management]
        BM -. kiểm tra khả dụng .-> SM
    end

    subgraph L3 [Data Access Layer]
        DA[Appointment Data Access]
    end

    subgraph L4 [Data Store]
        DB[(Pet Clinic Database)]
    end

    UI -. gửi yêu cầu đặt lịch .-> BM
    BM -. lưu / cập nhật lịch hẹn .-> DA
    DA -. truy xuất dữ liệu .-> DB
```

---

### 1.9 Ánh xạ System Functions & Domain Concepts vào Kiến trúc *(Slides 14–15)*

#### A. Ánh xạ System Functions vào kiến trúc *(Slide 14)*
Kiến trúc phải hỗ trợ những chức năng đã được xác định từ `Functional Modeling`. Nếu component không gắn với chức năng hoặc trách nhiệm rõ ràng, nhóm cần xem xét lại thiết kế.
* **Sản phẩm:** `Function–Component Mapping Matrix` *(các ánh xạ dưới đây là gợi ý; có thể điều chỉnh nếu giải thích được cách phân chia trách nhiệm)*.

| System Function | Component chính |
| :--- | :--- |
| **F01 — Xem khung giờ** | `Schedule Management` |
| **F02 — Tiếp nhận yêu cầu** | `Booking Management` |
| **F03 — Kiểm tra khả dụng** | `Schedule Management` |
| **F04 — Xử lý yêu cầu** | `Booking Management` |
| **F05 — Cập nhật trạng thái** | `Booking Management` |
| **F06 — Thông báo kết quả** | Component xử lý thông báo *(hoặc `Booking Management` trong phiên bản đơn giản)* |

#### B. Ánh xạ Domain Concepts vào kiến trúc *(Slide 15)*
* **Sản phẩm:** `Domain Concept–Component Mapping Matrix`.
* **Nhiệm vụ bổ sung:** Giải thích một trường hợp ánh xạ và **lý do không cần ánh xạ một–một** giữa Domain Concept với component.

| Domain Concept | Component xử lý | Component truy xuất / lưu trữ |
| :--- | :--- | :--- |
| `Owner` | Thành phần quản lý thông tin chủ vật nuôi | `Data Access` |
| `Pet` | Thành phần quản lý thông tin vật nuôi | `Data Access` |
| `Veterinarian` | `Schedule Management` hoặc thành phần quản lý bác sĩ | `Data Access` |
| `Appointment` | `Booking Management` | `Appointment Data Access` |
| `Schedule` | `Schedule Management` | `Data Access` |

---

### 1.10 Kiểm tra kiến trúc theo Quality Attributes *(Slide 16)*

Kiểm tra kiến trúc dựa trên các `Quality Attributes` đã chọn ở đầu bài.
* **Nhiệm vụ:** Với mỗi thuộc tính chất lượng, trả lời:
  1. Quyết định kiến trúc nào hỗ trợ thuộc tính đó?
  2. Có rủi ro hoặc hạn chế nào chưa giải quyết?
  3. Có cần điều chỉnh layer, component hoặc dependency không?
* **Ví dụ đánh giá:**
  * Tách `Booking Management` khỏi `Data Access` giúp thay đổi cách lưu dữ liệu mà ít ảnh hưởng đến xử lý nghiệp vụ, nếu ranh giới và hợp đồng giữa chúng được giữ ổn định.
  * Tuy nhiên, phân lớp tự nó **không** đảm bảo bảo mật, hiệu năng hay độ tin cậy.
* **Sản phẩm:** `Architecture Decision Notes` gồm **quyết định**, **lý do**, **lợi ích** và **hạn chế**.

---

### 1.11 Tổng kết sản phẩm cuối cùng & Kịch bản thực nghiệm *(Slides 17–18)*

#### Bộ 07 sản phẩm cuối cùng *(Slide 17)*
1. `Quality Attribute–Architecture Implication Matrix`.
2. `Architecture Diagram`.
3. `Layer/Component Responsibility Matrix`.
4. `Dependency Diagram` (hoặc các dependency thể hiện trong Architecture Diagram).
5. `Function–Component Mapping Matrix`.
6. `Domain Concept–Component Mapping Matrix`.
7. `Architecture Decision Notes`.

#### Kịch bản thực nghiệm kiểm chứng *(Slide 18)*
* **Thời gian:** Ngày `20/04/2036`, khung giờ `09:00–09:30`.
* **Diễn biến:** Anh Nam (`PetOwner`) đặt lịch khám cho mèo `Mimi` với bác sĩ `Dr. Lan` tại phòng khám `Happy Pet`. Hệ thống gửi `1` thông báo nhắc lịch trước giờ khám.

---

## 2. PHẦN 2 (PHỤ LỤC 1): CASE STUDY – HỆ THỐNG THƯ VIỆN

### 2.1 Mô tả bài toán & Nhiệm vụ *(Slides 19–20)*

Xây dựng **mô hình cấu trúc (Structural Model)** cho một hệ thống quản lý thư viện:
* `Borrower` (Người mượn) có thể: tìm kiếm (`Search Collection`), mượn (`Borrow Books`), và trả sách (`Return Books`).
* `Librarian` (Thủ thư) có thể: duy trì thông tin sách (`Maintain Book Collection`) và xử lý sách quá hạn (`Process Overdue Books`).
* Có nhiều loại `Borrower`: `Student`, `Faculty/Staff`, `Guest`.
* **Nhiệm vụ:**
  1. Xác định các Lớp chính.
  2. Xây dựng Sơ đồ Lớp đơn giản.

### 2.2 Nhiệm vụ 1: Xác định các Lớp chính (Textual Analysis) *(Slides 21–25)*

Áp dụng **Kỹ thuật Phân tích Văn bản (*Textual Analysis*)** bằng cách tìm các danh từ (*nouns*) quan trọng trong mô tả tình huống; các danh từ thường gợi ý về các lớp hoặc thuộc tính cần thiết cho hệ thống.

#### Bảng phân tích danh từ *(Slides 21–24)*

| Danh từ | Mô tả & Phân tích | Kết luận / Ghi chú |
| :--- | :--- | :--- |
| **`Borrower`** (Người mượn) | Là một vai trò quan trọng, một "Thứ" mà hệ thống cần lưu trữ thông tin. | `Borrower` là một lớp tiềm năng (Superclass trừu tượng). |
| **`Books`** (Sách) | Một "thing" cốt lõi mà hệ thống phải theo dõi; chứa thông tin chung về một đầu sách (tựa đề, tác giả, ISBN). | `Book` là một lớp quan trọng. |
| **`Student`, `Faculty/Staff`, `Guest`** | Là các loại `Borrower` cụ thể $\rightarrow$ gợi ý quan hệ kế thừa (*Generalization*). | Là các lớp con (*subclasses*) của lớp cha (*superclass*) `Borrower`. |
| **`Librarian`** (Thủ thư) | Một vai trò người dùng khác tương tác với hệ thống; hệ thống cần biết về thủ thư. | `Librarian` là một lớp tiềm năng. |
| **`Book Collection`** | Bộ sưu tập sách: gợi ý rằng hệ thống quản lý một tập hợp các cuốn sách. | Lớp quản lý tập hợp sách (hoặc trừu tượng hóa ở mức sơ đồ đơn giản). |
| **`Loan`** (Lần mượn) | Khi một người mượn sách, một "giao dịch" hoặc "sự kiện" (*incident*) xảy ra; hệ thống cần theo dõi ngày mượn, ngày trả (`dueDate`). | `Loan` là một lớp cần thiết để ghi lại thông tin về một lần mượn cụ thể. |
| **`BookCopy`** (Bản sao sách) | Một thư viện thường có nhiều bản sao của cùng một đầu sách; mỗi bản sao có mã vạch riêng (`copyID`) và trạng thái riêng (`đang có sẵn`, `đang được mượn`, `đã mất`). | Cần có lớp `BookCopy` để phân biệt giữa đầu sách chung (`Book`) và các bản sao vật lý của nó. |

* **Tổng kết các lớp chính đã xác định (Slide 25):**
  * `Borrower` *(và các lớp con: `Student`, `Faculty`, `Guest`)*
  * `Librarian`
  * `Book`
  * `BookCopy`
  * `Loan`

### 2.3 Nhiệm vụ 2: Xây dựng Sơ đồ Lớp (Class Diagram) *(Slides 26–29)*

1. **Đặt các lớp lên sơ đồ:** Vẽ các hình chữ nhật cho mỗi lớp đã xác định.
2. **Xác định các mối quan hệ (Relationships):**
   * **Generalization (Tổng quát hóa / Kế thừa):** `Student`, `Faculty`, và `Guest` đều "là một loại" (*is a kind of*) `Borrower` $\rightarrow$ vẽ quan hệ kế thừa từ ba lớp con đến lớp cha `Borrower`.
   * **Association (Kết hợp) & Bội số (Multiplicity):**
     * `Borrower` `1` $\longleftrightarrow$ `0..*` `Loan`: Một người mượn có thể có `0` hoặc nhiều lần mượn; mỗi `Loan` chỉ thuộc về `1` `Borrower`.
     * `Book` `1` $\longleftrightarrow$ `1..*` `BookCopy`: Một đầu sách có `1` hoặc nhiều bản sao; mỗi `BookCopy` chỉ thuộc về `1` đầu sách (một đầu sách phải có ít nhất một bản sao).
     * `Loan` `1` $\longleftrightarrow$ `1` `BookCopy`: Một `Loan` liên quan đến `1` và chỉ `1` `BookCopy`. Một `BookCopy` có thể được mượn nhiều lần theo thời gian, nhưng tại một thời điểm chỉ nằm trong một lần mượn chưa trả.
3. **Về quan hệ của `Librarian` *(Slide 28)*:** Mặc dù `Librarian` tương tác với các ca sử dụng như *Maintain Book Collection*, trong sơ đồ lớp đơn giản tập trung vào cấu trúc dữ liệu chính, mối quan hệ trực tiếp giữa `Librarian` và các lớp dữ liệu khác (như `Book` hay `Loan`) thường **không** được thể hiện dưới dạng association tĩnh, trừ khi có yêu cầu cụ thể (ví dụ: *"ai đã xử lý lần mượn này"*). Với mục tiêu là một sơ đồ đơn giản, có thể bỏ qua các mối quan hệ này.

#### Sơ đồ Lớp Hệ thống Thư viện *(Tái hiện Slides 25 & 29)*
```mermaid
classDiagram
    class Borrower {
        <<Abstract>>
        +name
        +address
    }
    class Student
    class Faculty
    class Guest

    class Loan {
        +dueDate
        +isOverdue()
    }

    class BookCopy {
        +copyID
        +status
    }

    class Book {
        +title
        +author
        +ISBN
    }

    Borrower <|-- Student
    Borrower <|-- Faculty
    Borrower <|-- Guest

    Borrower "1" -- "0..*" Loan : has
    Loan "1" -- "1" BookCopy : includes
    Book "1" -- "1..*" BookCopy : has
```

### 2.4 Diễn giải & Tổng kết Sơ đồ Lớp *(Slides 30–31)*

* **Các lớp chính:** `Borrower`, `Book`, `BookCopy`, `Loan`, `Librarian`.
* **Mối quan hệ kế thừa:** `Student`, `Faculty`, `Guest` là các lớp con của `Borrower` (*generalization*).
* **Mối quan hệ kết hợp:**
  * Một `Borrower` có thể có nhiều `Loan` (`0..*`).
  * Một `Loan` liên quan đến một `Borrower` (`1`) và một `BookCopy` (`1`).
  * Một `Book` có thể có nhiều `BookCopy` (`1..*`).
* **Thuộc tính / Thao tác ví dụ:** Lớp `Loan` có thuộc tính `dueDate` và thao tác `isOverdue()`.

---

## 3. PHẦN 3 (PHỤ LỤC 2): VÍ DỤ HỆ THỐNG ĐẶT ĐỒ ĂN – USE CASE & MAPPING

### 3.1 Sơ đồ Use Case – Hệ thống Đặt đồ ăn *(Tái hiện Slide 32)*

* **Actors:** `Customer`, `Restaurant`, `Delivery`, `Payment System`.
* **Use Cases & Quan hệ:**
  * `Customer` tương tác với `Browse Menu`, `Place Order`, `Track Order`.
  * `Restaurant` tương tác với `Update Menu`, `Confirm Order`.
  * `Delivery` tương tác với `Make Payment` và `Online Payment` *(trên slide vẽ 2 biểu tượng actor `Delivery` nối vào 2 Use Case này)*.
  * `Payment System` tương tác với `Online Payment`.
  * **Quan hệ phụ thuộc:** `<<include>>` giữa `Make Payment` và `Place Order`; `<<extend>>` từ `COD Payment` và `Online Payment` tới `Make Payment`. *(Lưu ý: Slide 32 vẽ mũi tên nét đứt `<<include>>` hướng từ `Make Payment` lên `Place Order`; theo chuẩn UML đặt hàng cần thanh toán thì `Place Order` `<<include>>` `Make Payment`).*

```mermaid
flowchart LR
    C([Customer])
    R([Restaurant])
    D([Delivery])
    PS([Payment System])

    UC1((Browse Menu))
    UC2((Place Order))
    UC3((Track Order))
    UC4((Make Payment))
    UC5((COD Payment))
    UC6((Online Payment))
    UC7((Update Menu))
    UC8((Confirm Order))

    C --- UC1
    C --- UC2
    C --- UC3

    UC7 --- R
    UC8 --- R
    UC4 --- D
    UC6 --- D
    UC6 --- PS

    UC4 -. "<<include>>" .-> UC2
    UC5 -. "<<extend>>" .-> UC4
    UC6 -. "<<extend>>" .-> UC4
```

### 3.2 Bảng Mapping: User Need → System Requirement → Use Case *(Slide 33 – Quan trọng)*

| User Need | System Requirement | Use Case |
| :--- | :--- | :--- |
| Đặt món nhanh | Giỏ hàng + đặt hàng | `Place Order` |
| Xem menu | Hiển thị menu | `Browse Menu` |
| Biết giá | Tính tổng tiền | `Checkout` |
| Theo dõi | Tracking | `Track Order` |
| Thanh toán | Payment integration | `Make Payment` |

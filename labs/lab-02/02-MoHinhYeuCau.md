# Lab 02 — Phần 2: Mô hình hóa Yêu cầu (Requirement Modeling)

* **Đề tài:** Hệ thống Đăng ký Tín chỉ Trực tuyến (*Online Credit Registration System*).
* **Chuẩn tham chiếu:** [Bối cảnh & Phạm vi](../../docs/boi-canh-va-pham-vi.md) · [Đề bài Lab 02](../../docs/specs/Lab02_OOAD.md#3-phần-2-requirement-modeling) · [Phần 1: Mô hình Nghiệp vụ](01-MoHinhNghiepVu.md)
* **Ánh xạ báo cáo:** Nguồn trực tiếp cho **Mục 2.2. Phân tích Yêu cầu** và **Mục 2.3. Use Case** (Chương 2 Báo cáo).

---

## 1. Phạm vi và Ranh giới Hệ thống

* **Trong phạm vi (In-Scope — 2 tầng):**
  * *Tầng tổng quan toàn hệ thống:* Hỗ trợ 3 tác nhân chính (`Sinh viên`, `Cán bộ Phòng Đào tạo`, `Giảng viên`) bao phủ trọn vòng đời từ cấu hình đợt đăng ký, công bố lớp mở, tra cứu, đăng ký/hủy/đổi lớp, xem thời khóa biểu đến theo dõi sĩ số và chốt danh sách lớp chính thức.
  * *Tầng trọng tâm thiết kế chi tiết:* **Phân hệ Sinh viên** kết hợp các luồng quản lý lớp mở và chốt danh sách của `Cán bộ Phòng Đào tạo` (`UC02`, `UC04`, `UC07`, `UC09`).
  * *Giả định đầu vào:* Hồ sơ sinh viên, tài khoản xác thực và lịch sử học phần đã đạt (dùng kiểm tra tiên quyết `QT02`) được đồng bộ sẵn trong cơ sở dữ liệu nội bộ của hệ thống trước khi mở đợt.
* **Ngoài phạm vi (Out-of-Scope):** Xây dựng chương trình đào tạo, nhập điểm và xét cảnh báo học vụ, thu học phí/cổng thanh toán trực tuyến, xếp thời khóa biểu và phòng học tự động, ứng dụng di động gốc.

---

## 2. Yêu cầu Nghiệp vụ (`BR01`–`BR05`)

| Mã | Yêu cầu nghiệp vụ | Chỉ tiêu đánh giá (KPI) | Pain Point & UN gốc | Process |
| :---: | :--- | :--- | :--- | :---: |
| **`BR01`** | Chuyển đổi quy trình đăng ký và điều chỉnh học phần sang trực tuyến, loại bỏ khâu nộp phiếu giấy và nhập tay Excel. | $\ge 90\%$ sinh viên tự hoàn tất đăng ký trực tuyến trong hạn; thời gian hoàn tất trung bình **$\le 5$ phút/lượt** (giảm từ 20–30 phút). | `PP01`, `PP03` · `UN01`, `UN02` | `P02`, `P03`, `P04` |
| **`BR02`** | Tự động hóa kiểm tra quy chế đào tạo (`QT01`–`QT06`) và kiểm soát sĩ số nguyên tử ngay tại thời điểm đăng ký/điều chỉnh. | **100%** yêu cầu được kiểm tra tự động trước khi lưu; tỷ lệ lỗi quy chế giảm từ 15–20% xuống **$< 1\%$**; **0%** vượt sĩ số tối đa. | `PP02` · `UN03`, `UN06`, `UN08` | `P03`, `P04` |
| **`BR03`** | Minh bạch hóa danh mục lớp mở, số chỗ còn trống và Thời khóa biểu cá nhân theo thời gian thực. | Phản hồi tra cứu lớp mở **$\le 2$ giây**; sĩ số trống và Thời khóa biểu cập nhật tức thời ngay sau mỗi thao tác thành công. | `PP01`, `PP04` · `UN01`, `UN05`, `UN07` | `P02`, `P05` |
| **`BR04`** | Tập trung hóa cấu hình đợt/lớp mở cho Phòng Đào tạo và cho phép Sinh viên tự hủy/đổi lớp an toàn trong hạn (`QT07`). | Mọi thay đổi lớp mở/sĩ số có hiệu lực tức thời; đổi lớp lỗi luôn giữ nguyên lớp cũ (không phát sinh phiếu điều chỉnh giấy). | `PP05` · `UN04`, `UN06`, `UN07` | `P01`, `P04` |
| **`BR05`** | Hỗ trợ theo dõi sĩ số, xử lý lớp thiếu sĩ số tối thiểu, chốt kết quả chỉ đọc (`QT08`) và bàn giao danh sách chính thức. | Rút thời gian chốt danh sách lớp từ 3–5 ngày xuống **$< 1$ ngày**; Giảng viên nhận lịch dạy và danh sách chính xác ngay sau chốt đợt. | `PP03`, `PP04` · `UN08`, `UN09`, `UN10` | `P06` |

---

## 3. Yêu cầu Hệ thống (`FR01`–`FR12` & `NFR01`–`NFR07`)

### 3.1. Yêu cầu Chức năng (`FR01`–`FR12`)

| Mã | Tên chức năng | Mô tả hành vi hệ thống | Tác nhân | Ưu tiên |
| :---: | :--- | :--- | :--- | :---: |
| **`FR01`** | Tra cứu và lọc danh sách lớp học phần | Tìm kiếm lớp học phần mở theo mã học phần, tên học phần hoặc mã lớp; lọc theo trạng thái còn chỗ và khung thời gian học. | Sinh viên | Must |
| **`FR02`** | Xem chi tiết lớp học phần | Hiển thị thông tin chi tiết từng lớp gồm lịch học (thứ, kíp, tuần), phòng học, giảng viên, số tín chỉ và số chỗ còn trống thời gian thực. | Sinh viên | Must |
| **`FR03`** | Đăng ký lớp học phần | Cho phép sinh viên chọn mã lớp mong muốn, gửi yêu cầu đăng ký, ghi nhận bản ghi nếu hợp lệ và tự động giảm 1 chỗ trống của lớp. | Sinh viên | Must |
| **`FR04`** | Kiểm tra điều kiện học vụ và sĩ số | Tự động kiểm tra trước khi lưu: thời hạn mở cổng (`QT01`), học phần tiên quyết (`QT02`), giới hạn tín chỉ (`QT03`), không trùng học phần (`QT06`) và sĩ số tối đa (`QT05`). | Hệ thống | Must |
| **`FR05`** | Kiểm tra trùng lịch học tự động | Đối chiếu khung giờ học (thứ, kíp, tuần) của lớp dự kiến với các lớp đã đăng ký thành công (`QT04`); từ chối và chỉ rõ lớp bị trùng nếu xung đột. | Hệ thống | Must |
| **`FR06`** | Hủy / Đổi lớp học phần đã đăng ký | Cho phép sinh viên hủy lớp hoặc đổi sang lớp khác cùng học phần trong hạn (`QT01`, `QT07`); hoàn trả ngay 1 chỗ lớp cũ và giữ lớp cũ nếu lớp mới lỗi/hết chỗ. | Sinh viên | Must |
| **`FR07`** | Xem kết quả đăng ký và Thời khóa biểu | Hiển thị danh sách lớp đã đăng ký thành công, tổng số tín chỉ trong kỳ và lưới Thời khóa biểu cá nhân trực quan theo tuần. | Sinh viên | Must |
| **`FR08`** | Cấu hình đợt đăng ký | Thiết lập học kỳ, khung thời gian mở/đóng cổng (đợt chính, đợt điều chỉnh) và quy định hạn mức tín chỉ tối thiểu/tối đa (`QT01`, `QT03`). | Cán bộ Phòng Đào tạo | Must |
| **`FR09`** | Quản lý danh mục lớp học phần mở | Thêm, sửa, nhập hàng loạt hoặc cập nhật thông tin lớp mở (mã lớp, lịch học, phòng học, giảng viên, sĩ số tối thiểu/tối đa) đồng bộ tức thời. | Cán bộ Phòng Đào tạo | Must |
| **`FR10`** | Theo dõi tình hình sĩ số đăng ký | Xem thống kê số lượng đã đăng ký so với sĩ số tối thiểu/tối đa của từng lớp theo thời gian thực để phát hiện lớp đầy hoặc lớp vắng. | Cán bộ Phòng Đào tạo | Should |
| **`FR11`** | Chốt danh sách và hủy lớp không đủ sĩ số | Đóng cổng đăng ký, lọc và hủy lớp không đạt sĩ số tối thiểu (gỡ khỏi lịch sinh viên liên quan), khóa kết quả chỉ đọc (`QT08`) và xuất danh sách chính thức. | Cán bộ Phòng Đào tạo | Must |
| **`FR12`** | Xem lịch giảng dạy và danh sách sinh viên lớp | Cho phép Giảng viên xem lịch giảng dạy cá nhân và danh sách sinh viên chính thức của các lớp học phần được phân công sau khi chốt đợt. | Giảng viên | Should |

### 3.2. Ánh xạ Business Requirements $\leftrightarrow$ Functional Requirements

| BR | FR liên quan | Giải thích liên kết |
| :---: | :--- | :--- |
| **`BR01`** | `FR01`, `FR03`, `FR06` | Toàn bộ luồng sinh viên tự tra cứu, đăng ký mới và hủy/đổi lớp trực tuyến thay thế phiếu giấy và nhập liệu thủ công. |
| **`BR02`** | `FR03`, `FR04`, `FR05`, `FR06` | Hệ thống tự động kiểm tra đầy đủ `QT01`–`QT07` và giữ chỗ nguyên tử trước khi lưu hoặc chuyển đổi bản ghi đăng ký. |
| **`BR03`** | `FR01`, `FR02`, `FR07` | Hiển thị tức thời danh mục lớp mở, chỗ trống thực tế, kết quả đăng ký và lưới Thời khóa biểu tuần. |
| **`BR04`** | `FR06`, `FR08`, `FR09` | Cán bộ Phòng Đào tạo cấu hình tập trung đợt/lớp mở đồng bộ ngay; Sinh viên tự hủy/đổi lớp an toàn trong hạn. |
| **`BR05`** | `FR10`, `FR11`, `FR12` | Hỗ trợ theo dõi sĩ số, hủy lớp thiếu sĩ số, khóa chốt danh sách chỉ đọc trong $< 1$ ngày và cung cấp danh sách chính thức cho Giảng viên. |

### 3.3. Yêu cầu Phi chức năng (`NFR01`–`NFR07`)

| Mã | Nhóm | Yêu cầu | Cách kiểm chứng |
| :---: | :--- | :--- | :--- |
| **`NFR01`** | Hiệu năng | Phản hồi tra cứu/lọc lớp mở **$\le 2$ giây**; phản hồi kiểm tra quy chế và xác nhận đăng ký/hủy **$\le 3$ giây**; đáp ứng **1.500–2.000 sinh viên** truy cập đồng thời giờ cao điểm. | Kiểm thử tải với 1.500–2.000 người dùng ảo đồng thời; đo thời gian phản hồi trung bình và p95. |
| **`NFR02`** | Toàn vẹn & Đồng thời | Giao dịch đăng ký/hủy/đổi lớp bảo đảm tính nguyên tử (atomic): **0% vượt sĩ số tối đa** khi tranh chấp chỗ cuối (`QT05`), giữ nguyên lớp cũ nếu đổi lớp thất bại (`QT07`), chống gửi trùng lặp. | Kiểm thử đồng thời gửi 50 yêu cầu vào lớp chỉ còn 1 chỗ trống; xác nhận chỉ đúng 1 yêu cầu thành công. |
| **`NFR03`** | Khả dụng | Duy trì thời gian hoạt động **$\ge 99\%$** trong suốt khung giờ mở đợt đăng ký/điều chỉnh; có cơ chế giới hạn lưu lượng tránh sập hệ thống khi tải tăng đột biến. | Giám sát uptime và kiểm thử tải đột biến (spike test) kèm cơ chế phục hồi dịch vụ. |
| **`NFR04`** | Dễ sử dụng | Sinh viên hoàn tất một lượt đăng ký hợp lệ trong **$\le 5$ phút**; thông báo lỗi nêu rõ nguyên nhân (mã môn thiếu, kíp trùng, hết chỗ); Thời khóa biểu hiển thị trực quan theo tuần. | Thử nghiệm thực tế với 20 sinh viên (theo kế hoạch MVP Lab 01); đo thời gian và mức hiểu lỗi. |
| **`NFR05`** | Bảo mật & Phân quyền | Truyền tải dữ liệu qua HTTPS/TLS; phân quyền chặt theo 3 vai trò (`Sinh viên`, `Cán bộ Phòng Đào tạo`, `Giảng viên`); khóa chỉnh sửa ở tầng máy chủ sau khi chốt đợt (`QT08`). | Kiểm tra cấu hình HTTPS và kiểm thử truy cập trái phép chức năng quản trị hoặc dữ liệu sinh viên khác. |
| **`NFR06`** | Bảo trì & Mở rộng | Kiến trúc phân lớp rõ ràng, tách riêng khối kiểm tra quy chế học vụ khỏi giao diện và tầng dữ liệu để dễ cập nhật khi quy chế thay đổi. | Thử bổ sung hoặc sửa một quy tắc kiểm tra học vụ mà không phải sửa giao diện hay tầng lưu trữ. |
| **`NFR07`** | Sao lưu & Truy vết | Sao lưu dữ liệu hằng ngày và tự động trước/sau khi chốt danh sách (`QT08`); ghi nhật ký (audit log) đầy đủ mọi thao tác đăng ký, hủy/đổi lớp và sửa sĩ số. | Kiểm tra lịch sao lưu, thử khôi phục dữ liệu và đối soát nhật ký thao tác mẫu. |

---

## 4. Stakeholders, Actors & Business Use Cases (`BUC01`–`BUC06`)

### 4.1. Phân loại Stakeholders & Actors

| Bên liên quan | Phân loại | Actor hệ thống | Vai trò và trách nhiệm |
| :--- | :--- | :--- | :--- |
| **Sinh viên** | Primary | `Sinh viên` | Trực tiếp tra cứu lớp mở, đăng ký, hủy/đổi lớp và theo dõi kết quả cùng Thời khóa biểu cá nhân. |
| **Cán bộ Phòng Đào tạo** | Primary | `Cán bộ Phòng Đào tạo` | Cấu hình đợt đăng ký, quản lý danh mục lớp mở, theo dõi sĩ số, hủy lớp thiếu sĩ số và chốt danh sách chính thức. |
| **Giảng viên** | Primary | `Giảng viên` | Tra cứu lịch giảng dạy và xem/tải danh sách sinh viên chính thức của các lớp được phân công sau khi chốt đợt. |
| **Ban Giám hiệu / Khoa chuyên môn** | Secondary | *(Không tương tác trực tiếp)* | Phê duyệt kế hoạch mở đợt, điều phối mở thêm lớp/hủy lớp đặc thù và giám sát chất lượng vận hành. |
| **Hệ thống Hồ sơ & Kết quả học tập ngoài** | External | *(Không tích hợp trực tiếp ở phiên bản này)* | Dữ liệu tài khoản và bảng điểm tiên quyết được đồng bộ sẵn vào CSDL nội bộ trước khi mở đợt. |

### 4.2. Danh sách Business Use Cases (`BUC01`–`BUC06`) & Quan hệ

| Mã | Business Use Case | Tác nhân | Mục tiêu / Kết quả | Process |
| :---: | :--- | :--- | :--- | :---: |
| **`BUC01`** | Chuẩn bị dữ liệu đợt đăng ký | Cán bộ Phòng Đào tạo | Khung thời gian đợt, hạn mức tín chỉ và ~500 lớp mở sẵn sàng phục vụ đăng ký. | `P01` |
| **`BUC02`** | Tra cứu lớp học phần mở | Sinh viên | Sinh viên nắm được lịch học và số chỗ trống thực tế để chọn lớp phù hợp. | `P02` |
| **`BUC03`** | Đăng ký học phần hợp lệ | Sinh viên | Lớp học phần hợp lệ quy chế (`QT01`–`QT06`) được ghi nhận vào lịch học và trừ 1 chỗ. | `P03` |
| **`BUC04`** | Điều chỉnh và hủy học phần | Sinh viên | Lớp hủy được hoàn chỗ ngay; đổi lớp hợp lệ giữ an toàn lớp cũ nếu lớp mới lỗi (`QT07`). | `P04` |
| **`BUC05`** | Theo dõi kết quả và Thời khóa biểu | Sinh viên | Sinh viên nắm rõ danh sách lớp đã đăng ký, tổng tín chỉ và lịch học tuần. | `P05` |
| **`BUC06`** | Điều tiết sĩ số và chốt danh sách lớp | Cán bộ Phòng Đào tạo, Giảng viên | Lớp thiếu sĩ số được xử lý; kết quả khóa chỉ đọc (`QT08`) và bàn giao cho Giảng viên. | `P06` |

**Quan hệ giữa các Business Use Case:** `BUC01` cung cấp dữ liệu lớp mở & quy chế cho `BUC02`, `BUC03`, `BUC04`; `BUC02` cung cấp thông tin chọn lớp cho `BUC03`; `BUC04` có thể xảy ra sau `BUC03`; `BUC03`, `BUC04` cập nhật dữ liệu cho `BUC05`; `BUC06` tổng hợp từ `BUC03`, `BUC04` để chốt và cố định trạng thái hiển thị của `BUC05`.

---

## 5. Mô hình Use Case Hệ thống (`UC01`–`UC10`)

### 5.1. Sơ đồ Use Case Tổng quan

* **Mã nguồn PlantUML:** [use-case-tong-quan.puml](../../diagrams/lab-02/use-case-tong-quan.puml) *(ảnh kết xuất: `renders/lab-02/use-case-tong-quan.png`)*.
* **Quan hệ cấu trúc UML:**
  * `UC02` **`<<include>>`** `UC03`: Mọi thao tác đăng ký lớp học phần đều bắt buộc chạy qua bước kiểm tra quy chế (`QT01`–`QT06`).
  * `UC04` **`<<include>>`** `UC03`: Khi sinh viên chọn nhánh Đổi lớp trong `UC04`, hệ thống bắt buộc kiểm tra điều kiện học vụ và chỗ trống của lớp mới qua `UC03`.
  * `UC04` **`<<extend>>`** `UC05`: Từ màn hình xem kết quả & Thời khóa biểu (`UC05`), sinh viên có thể tùy chọn thực hiện hủy hoặc đổi lớp đã đăng ký (`UC04`) khi đợt còn mở.

### 5.2. Danh mục 10 System Use Cases (`UC01`–`UC10`)

| Mã UC | Tên Use Case | Tác nhân chính | FR liên quan | Ưu tiên | Mô tả tóm tắt |
| :---: | :--- | :--- | :---: | :---: | :--- |
| **`UC01`** | Tra cứu lớp học phần mở | Sinh viên | `FR01`, `FR02` | Must | Tìm kiếm, lọc lớp mở và xem lịch học, phòng học, giảng viên, chỗ trống thực tế. |
| **`UC02`** | Đăng ký lớp học phần | Sinh viên | `FR03` | Must | Chọn mã lớp và gửi yêu cầu đăng ký; bao gồm kiểm tra điều kiện (`UC03`) và giữ chỗ. |
| **`UC03`** | Kiểm tra điều kiện đăng ký *(Included)* | Sinh viên *(gián tiếp)* | `FR04`, `FR05` | Must | Kiểm tra tự động `QT01`–`QT06` và trả về kết quả hợp lệ hoặc lý do từ chối cụ thể. |
| **`UC04`** | Hủy / Đổi lớp đã đăng ký | Sinh viên | `FR06` | Must | Rút lớp giải phóng chỗ hoặc đổi sang lớp mới cùng học phần an toàn (`QT07`). |
| **`UC05`** | Xem kết quả & Thời khóa biểu | Sinh viên | `FR07` | Must | Xem danh sách lớp đã đăng ký, tổng tín chỉ và lưới Thời khóa biểu tuần. |
| **`UC06`** | Cấu hình đợt đăng ký | Cán bộ Phòng Đào tạo | `FR08` | Must | Thiết lập học kỳ, thời gian mở/đóng cổng và hạn mức tín chỉ tối thiểu/tối đa. |
| **`UC07`** | Quản lý danh mục lớp học phần mở | Cán bộ Phòng Đào tạo | `FR09` | Must | Thêm, sửa, nhập hàng loạt lớp mở và điều chỉnh sĩ số tối đa đồng bộ tức thời. |
| **`UC08`** | Theo dõi tình hình sĩ số đăng ký | Cán bộ Phòng Đào tạo | `FR10` | Should | Xem thống kê tỷ lệ lấp đầy từng lớp theo thời gian thực để điều tiết mở/tăng chỗ. |
| **`UC09`** | Chốt danh sách & hủy lớp thiếu sĩ số | Cán bộ Phòng Đào tạo | `FR11` | Must | Đóng cổng, lọc và hủy lớp thiếu sĩ số tối thiểu, khóa chỉ đọc (`QT08`) và xuất danh sách. |
| **`UC10`** | Xem lịch giảng dạy & danh sách lớp chính thức | Giảng viên | `FR12` | Should | Xem lịch giảng dạy và tải danh sách sinh viên chính thức sau khi đợt được chốt. |

### 5.3. Đặc tả chi tiết 4 Use Case cốt lõi (`UC02`, `UC04`, `UC07`, `UC09`)

#### 1. Đặc tả `UC02`: Đăng ký lớp học phần

| Mục | Nội dung đặc tả chi tiết |
| :--- | :--- |
| **Mã & Tên Use Case** | `UC02` — Đăng ký lớp học phần (*Register Class Section*) |
| **Tác nhân chính** | Sinh viên |
| **Tiền điều kiện** | Sinh viên đã đăng nhập; đợt đăng ký đang ở trạng thái mở (`OPEN`); sinh viên đã tìm thấy lớp mở tại `UC01`. |
| **Hậu điều kiện** | Bản ghi đăng ký mới được lưu trạng thái `REGISTERED`; sĩ số đã đăng ký của lớp tăng `+1` (chỗ trống giảm `1`); tổng tín chỉ và Thời khóa biểu cá nhân cập nhật tức thời. |
| **Sự kiện kích hoạt** | Sinh viên chọn một lớp học phần trên danh sách lớp mở và bấm nút `"Đăng ký"`. |
| **Quy tắc liên quan** | `QT01` (Hạn mở cổng), `QT02` (Tiên quyết), `QT03` (Giới hạn tín chỉ), `QT04` (Không trùng lịch), `QT05` (Sĩ số tối đa nguyên tử), `QT06` (Không trùng học phần). |

**Luồng sự kiện chính (Basic Flow):**

| Bước | Thực hiện | Mô tả hành động |
| :---: | :--- | :--- |
| **1** | Sinh viên | Chọn mã lớp học phần từ danh sách lớp mở và bấm nút `"Đăng ký"`. |
| **2** | Hệ thống | Kiểm tra đợt đăng ký hiện tại đang mở và nằm trong khung thời gian cho phép (`QT01`). |
| **3** | Hệ thống | Thực thi `UC03` kiểm tra điều kiện học vụ: chưa đăng ký học phần này trong kỳ (`QT06`), đã đạt các môn tiên quyết (`QT02`), tổng tín chỉ dự kiến không vượt trần (`QT03`) và không trùng lịch học (`QT04`). |
| **4** | Hệ thống | Thực hiện khóa giao dịch nguyên tử kiểm tra lớp còn chỗ trống (`enrolledCount < maxSlots`) và tăng sĩ số đã đăng ký lên `1` (`QT05`). |
| **5** | Hệ thống | Lưu bản ghi đăng ký mới (`REGISTERED`) kèm mốc thời gian và nhật ký thao tác (`NFR07`). |
| **6** | Hệ thống | Cập nhật tổng số tín chỉ, bổ sung lớp vào Thời khóa biểu tuần và hiển thị thông báo `"Đăng ký lớp học phần thành công!"`. |

**Luồng mở rộng / Ngoại lệ (Alternative & Exception Flows):**

| Nhánh | Mô tả tình huống & cách xử lý |
| :---: | :--- |
| **`2a`** | **Ngoài thời hạn mở cổng (`QT01`) hoặc đợt đã chốt (`QT08`):** Hệ thống từ chối yêu cầu, vô hiệu hóa thao tác đăng ký và hiển thị thời gian mở/đóng hợp lệ của đợt. |
| **`3a`** | **Vi phạm quy chế (`QT02`, `QT03`, `QT04`, `QT06`):** Hệ thống từ chối ghi nhận và hiển thị thông báo lỗi chỉ rõ nguyên nhân (mã môn tiên quyết còn thiếu, kíp & mã lớp bị trùng lịch, hoặc mức tín chỉ vượt trần) để Sinh viên chọn lớp khác. |
| **`4a`** | **Lớp vừa hết chỗ lúc xác nhận (`QT05`):** Giao dịch không trừ sĩ số, hệ thống thông báo `"Lớp đã đủ sĩ số tối đa"` và cập nhật trạng thái lớp thành `"Đã đầy"`. |
| **`4b`** | **Lỗi kết nối / quá thời gian giữa chừng:** Hệ thống hoàn tác (rollback) giao dịch để không trừ nhầm chỗ trống và báo Sinh viên thử lại mà không tạo bản ghi trùng (`NFR02`). |

*Dữ liệu đầu vào/hiển thị chính:* `studentId` (Mã sinh viên), `semesterId` (Học kỳ), `sectionId` (Mã lớp học phần), `enrolledCount / maxSlots` (Sĩ số), `totalCredits` (Tổng tín chỉ). *Yêu cầu đặc thù:* Thời gian phản hồi $\le 3$ giây (`NFR01`); bảo đảm **0% vượt sĩ số** khi tranh chấp chỗ cuối (`NFR02`).

---

#### 2. Đặc tả `UC04`: Hủy / Đổi lớp đã đăng ký

| Mục | Nội dung đặc tả chi tiết |
| :--- | :--- |
| **Mã & Tên Use Case** | `UC04` — Hủy / Đổi lớp đã đăng ký (*Cancel or Swap Class Section*) |
| **Tác nhân chính** | Sinh viên |
| **Tiền điều kiện** | Đợt đăng ký (hoặc điều chỉnh) đang mở (`OPEN`); Sinh viên có ít nhất 1 lớp học phần đang ở trạng thái `REGISTERED` trong học kỳ hiện tại. |
| **Hậu điều kiện** | *Nếu Hủy:* bản ghi lớp cũ chuyển `CANCELLED`, chỗ trống lớp cũ tăng `+1`. *Nếu Đổi:* lớp cũ chuyển `CANCELLED` (`+1` chỗ), lớp mới lưu `REGISTERED` (`-1` chỗ); tổng tín chỉ và Thời khóa biểu cập nhật tức thời. |
| **Sự kiện kích hoạt** | Sinh viên bấm `"Hủy lớp"` hoặc `"Đổi lớp"` tại một lớp đã đăng ký trên màn hình `UC05`. |
| **Quy tắc liên quan** | `QT01` (Hạn mở cổng), `QT02`–`QT05` (khi Đổi lớp qua `UC03`), `QT07` (Hoàn chỗ tức thời & giữ lớp cũ nếu đổi lỗi), `QT08` (Chặn sau chốt đợt). |

**Luồng sự kiện chính (Basic Flow — Hủy lớp học phần):**

| Bước | Thực hiện | Mô tả hành động |
| :---: | :--- | :--- |
| **1** | Sinh viên | Mở màn hình kết quả đăng ký (`UC05`) và bấm nút `"Hủy lớp"` tại lớp muốn rút. |
| **2** | Hệ thống | Hiển thị hộp thoại xác nhận gồm mã lớp, tên học phần và số tín chỉ sẽ giảm. |
| **3** | Sinh viên | Bấm nút `"Xác nhận hủy"`. |
| **4** | Hệ thống | Kiểm tra đợt vẫn đang mở (`QT01`, chưa bị khóa bởi `QT08`) và tổng tín chỉ còn lại sau khi hủy vẫn hợp lệ quy chế (`QT03`). |
| **5** | Hệ thống | Thực hiện giao dịch nguyên tử: chuyển trạng thái bản ghi đăng ký sang `CANCELLED`, giảm `enrolledCount` đi `1` để hoàn trả chỗ trống (`QT07`) và ghi nhật ký. |
| **6** | Hệ thống | Cập nhật tổng tín chỉ, gỡ lớp khỏi lưới Thời khóa biểu và thông báo `"Hủy lớp học phần thành công!"`. |

**Luồng mở rộng / Ngoại lệ (Alternative & Exception Flows):**

| Nhánh | Mô tả tình huống & cách xử lý |
| :---: | :--- |
| **`1a`** | **Nhánh Đổi lớp (`Swap`) theo `QT07`:** Sinh viên bấm `"Đổi lớp"` ở lớp cũ `A` $\rightarrow$ Hệ thống liệt kê các lớp khác cùng mã học phần còn chỗ $\rightarrow$ Sinh viên chọn lớp mới `B` và xác nhận $\rightarrow$ Hệ thống chạy `UC03` kiểm tra `B` (bỏ qua `QT06` và lịch của chính lớp `A`). Nếu `B` hợp lệ và còn chỗ: trong 1 giao dịch nguyên tử, giữ chỗ `B` (`-1` chỗ) và hủy `A` (`+1` chỗ). Nếu `B` lỗi hoặc hết chỗ: hoàn tác giữ nguyên lớp `A` và báo rõ lý do. |
| **`3a`** | **Sinh viên bấm `"Hủy bỏ / Đóng"` hộp thoại:** Hệ thống đóng hộp thoại và giữ nguyên kết quả hiện tại. |
| **`4a`** | **Cổng đã đóng (`QT01`) hoặc đã chốt danh sách (`QT08`):** Hệ thống từ chối thao tác và thông báo hết thời hạn điều chỉnh. |
| **`4b`** | **Tổng tín chỉ còn lại thấp hơn mức tối thiểu (`QT03`):** Hệ thống từ chối hủy và gợi ý dùng `"Đổi lớp"` hoặc đăng ký bù học phần khác trước khi rút. |

*Yêu cầu đặc thù:* Thời gian phản hồi $\le 3$ giây (`NFR01`); chỗ trống hoàn trả phải hiển thị tức thời trên `UC01`; ghi đầy đủ nhật ký thao tác (`NFR07`).

---

#### 3. Đặc tả `UC07`: Quản lý danh mục lớp học phần mở

| Mục | Nội dung đặc tả chi tiết |
| :--- | :--- |
| **Mã & Tên Use Case** | `UC07` — Quản lý danh mục lớp học phần mở (*Manage Open Class Sections*) |
| **Tác nhân chính** | Cán bộ Phòng Đào tạo |
| **Tiền điều kiện** | Đã đăng nhập quyền `Cán bộ Phòng Đào tạo`; học kỳ và đợt đăng ký đã được cấu hình (`UC06`). |
| **Hậu điều kiện** | Lớp học phần mới hoặc thông tin cập nhật (lịch học, phòng học, giảng viên, `minSlots`, `maxSlots`) được lưu và đồng bộ ngay lên cổng tra cứu `UC01`. |
| **Sự kiện kích hoạt** | Cán bộ chọn học kỳ và bấm `"Thêm lớp mới"`, `"Chỉnh sửa"` hoặc `"Nhập danh sách"`. |
| **Quy tắc liên quan** | `QT05` (Thiết lập `maxSlots`), `QT08` (Không sửa lớp sau khi đợt đã `FINALIZED`). |

**Luồng sự kiện chính (Basic Flow):**

| Bước | Thực hiện | Mô tả hành động |
| :---: | :--- | :--- |
| **1** | Cán bộ Phòng Đào tạo | Chọn học kỳ hiện hành và bấm `"Thêm lớp mới"` (hoặc chọn lớp hiện có và bấm `"Chỉnh sửa"`). |
| **2** | Hệ thống | Hiển thị biểu mẫu thông tin lớp (mã lớp, mã học phần, lịch học, phòng học, giảng viên, `minSlots`, `maxSlots`). |
| **3** | Cán bộ Phòng Đào tạo | Nhập hoặc cập nhật thông tin (ví dụ: tăng `maxSlots` cho lớp đang quá tải) và bấm `"Lưu"`. |
| **4** | Hệ thống | Kiểm tra dữ liệu: đủ trường bắt buộc, không trùng mã lớp trong kỳ, không trùng lịch phòng học, `minSlots <= maxSlots` và `maxSlots >= enrolledCount`. |
| **5** | Hệ thống | Lưu dữ liệu, ghi nhật ký chỉnh sửa (`NFR07`) và đồng bộ ngay sang danh sách lớp mở. |
| **6** | Hệ thống | Hiển thị thông báo `"Lưu thông tin lớp học phần thành công!"`. |

**Luồng mở rộng / Ngoại lệ (Alternative & Exception Flows):**

| Nhánh | Mô tả tình huống & cách xử lý |
| :---: | :--- |
| **`1a`** | **Nhập hàng loạt từ tệp CSV/Excel:** Hệ thống kiểm tra định dạng và tính hợp lệ từng dòng; lưu hàng loạt nếu toàn bộ đạt hoặc xuất báo cáo chi tiết từng dòng lỗi để sửa lại. |
| **`4a`** | **Dữ liệu không hợp lệ (trùng mã lớp, trùng phòng/lịch, `minSlots > maxSlots`):** Hệ thống đánh dấu trường lỗi, hiển thị thông báo chi tiết và giữ nguyên biểu mẫu để sửa. |
| **`4b`** | **Đặt `maxSlots < enrolledCount`:** Hệ thống từ chối lưu và thông báo không thể hạ sĩ số tối đa thấp hơn số sinh viên đã đăng ký hiện tại. |

*Yêu cầu đặc thù:* Thay đổi `maxSlots` hoặc lớp mở có hiệu lực tức thời tại `UC01` (`BR04`); chỉ quyền `Cán bộ Phòng Đào tạo` được thực thi (`NFR05`).

---

#### 4. Đặc tả `UC09`: Chốt danh sách và hủy lớp không đủ sĩ số

| Mục | Nội dung đặc tả chi tiết |
| :--- | :--- |
| **Mã & Tên Use Case** | `UC09` — Chốt danh sách và hủy lớp không đủ sĩ số (*Finalize Registration & Cancel Under-enrolled Sections*) |
| **Tác nhân chính** | Cán bộ Phòng Đào tạo *(Giảng viên nhận kết quả qua `UC10`)* |
| **Tiền điều kiện** | Đợt đăng ký đã kết thúc thời hạn hoặc sẵn sàng đóng cổng; hệ thống đã ghi nhận dữ liệu đăng ký của sinh viên. |
| **Hậu điều kiện** | Đợt chuyển trạng thái `FINALIZED` (chỉ đọc theo `QT08`); các lớp bị hủy chuyển `CANCELLED` và gỡ khỏi Thời khóa biểu sinh viên liên quan; danh sách lớp chính thức được kết xuất. |
| **Sự kiện kích hoạt** | Cán bộ mở màn hình quản lý đợt và bắt đầu quy trình đóng cổng, rà soát chốt danh sách. |
| **Quy tắc liên quan** | `QT01` (Đóng cổng), `QT08` (Khóa chỉ đọc sau chốt đợt). |

**Luồng sự kiện chính (Basic Flow):**

| Bước | Thực hiện | Mô tả hành động |
| :---: | :--- | :--- |
| **1** | Cán bộ Phòng Đào tạo | Mở màn hình quản lý đợt đăng ký và bấm nút `"Đóng cổng đăng ký"`. |
| **2** | Hệ thống | Chuyển trạng thái đợt sang `CLOSED`, chặn các thao tác đăng ký/hủy mới từ Sinh viên. |
| **3** | Cán bộ Phòng Đào tạo | Bấm nút `"Lọc lớp không đủ sĩ số tối thiểu"`. |
| **4** | Hệ thống | Truy vấn và hiển thị danh sách các lớp có `enrolledCount < minSlots` kèm số sinh viên bị ảnh hưởng. |
| **5** | Cán bộ Phòng Đào tạo | Rà soát, tích chọn các lớp cần hủy và bấm `"Xác nhận hủy lớp"`. |
| **6** | Hệ thống | Chuyển trạng thái các lớp được chọn sang `CANCELLED`, gỡ lớp khỏi danh sách đăng ký của sinh viên liên quan, tính lại tổng tín chỉ và ghi nhật ký. |
| **7** | Cán bộ Phòng Đào tạo | Bấm nút `"Chốt và xuất danh sách lớp chính thức"`. |
| **8** | Hệ thống | Sao lưu dữ liệu (`NFR07`), chuyển trạng thái đợt sang `FINALIZED` (khóa chỉ đọc theo `QT08`), kết xuất danh sách chính thức và mở quyền xem cho `Giảng viên` (`UC10`). |

**Luồng mở rộng / Ngoại lệ (Alternative & Exception Flows):**

| Nhánh | Mô tả tình huống & cách xử lý |
| :---: | :--- |
| **`4a`** | **Không có lớp nào thiếu sĩ số tối thiểu:** Hệ thống thông báo `"Tất cả lớp mở đều đạt sĩ số tối thiểu"`; Cán bộ chuyển thẳng sang bước 7 để chốt danh sách. |
| **`5a`** | **Giữ lại lớp đặc thù dù `enrolledCount < minSlots`:** Cán bộ bỏ tích chọn lớp đó trước khi bấm `"Xác nhận hủy lớp"`; hệ thống giữ nguyên trạng thái hoạt động của lớp được bỏ chọn. |
| **`8a`** | **Lỗi khi tải/kết xuất tệp danh sách:** Hệ thống vẫn bảo toàn trạng thái `FINALIZED` đã chốt và hiển thị nút `"Tải lại danh sách"` để xuất lại tệp. |

*Yêu cầu đặc thù:* Sao lưu tự động trước và sau khi chuyển `FINALIZED` (`NFR07`); mọi yêu cầu thay đổi kết quả đăng ký từ Sinh viên bị chặn tuyệt đối ở tầng máy chủ sau khi chốt (`QT08`, `NFR05`).

---

## 6. Ma trận Truy vết (`BR` $\rightarrow$ `FR/NFR` $\rightarrow$ `UC`)

| BR | FR liên quan | NFR liên quan | System Use Case | Độ bao phủ & Mục tiêu đáp ứng |
| :---: | :--- | :--- | :--- | :--- |
| **`BR01`** | `FR01`, `FR03`, `FR06` | `NFR01`, `NFR03`, `NFR04` | `UC01`, `UC02`, `UC04` | Số hóa toàn bộ luồng chọn, đăng ký và điều chỉnh trực tuyến ($\le 5$ phút/lượt). |
| **`BR02`** | `FR03`, `FR04`, `FR05`, `FR06` | `NFR01`, `NFR02`, `NFR06` | `UC02`, `UC03`, `UC04` | Kiểm tra tự động `QT01`–`QT07`, khóa chỗ nguyên tử (lỗi $< 1\%$, 0% vượt sĩ số). |
| **`BR03`** | `FR01`, `FR02`, `FR07` | `NFR01`, `NFR04` | `UC01`, `UC05` | Hiển thị tức thời lớp mở, chỗ trống ($\le 2$ giây), kết quả đăng ký và Thời khóa biểu tuần. |
| **`BR04`** | `FR06`, `FR08`, `FR09` | `NFR02`, `NFR05`, `NFR07` | `UC04`, `UC06`, `UC07` | Cấu hình tập trung đợt/lớp mở đồng bộ ngay; Sinh viên hủy/đổi lớp bảo toàn lớp cũ (`QT07`). |
| **`BR05`** | `FR10`, `FR11`, `FR12` | `NFR05`, `NFR07` | `UC08`, `UC09`, `UC10` | Theo dõi sĩ số, hủy lớp thiếu sĩ số, khóa chốt chỉ đọc (`QT08`) trong $< 1$ ngày và giao Giảng viên. |

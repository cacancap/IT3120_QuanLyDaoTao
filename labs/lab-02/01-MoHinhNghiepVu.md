# Lab 02 — Phần 1: Mô hình hóa Nghiệp vụ (Business Modeling)

* **Đề tài:** Hệ thống Đăng ký Tín chỉ Trực tuyến (*Online Credit Registration System*).
* **Chuẩn tham chiếu:** [Bối cảnh & Phạm vi](../../docs/boi-canh-va-pham-vi.md) · [Đề bài Lab 02](../../docs/specs/Lab02_OOAD.md#2-phần-1-business-modeling) · [Lab 01](../lab-01/01-KhamPhaVanDe-va-Canvas.md)
* **Ánh xạ báo cáo:** Nguồn trực tiếp cho **Mục 2.1** (Chương 2 Báo cáo).
* *Ghi chú phương pháp:* Mọi số liệu dưới đây là **số liệu giả định minh họa phương pháp**, khớp với [Bối cảnh & Phạm vi](../../docs/boi-canh-va-pham-vi.md#2-bộ-số-liệu-giả-định-nhất-quán).

---

## 1. Phạm vi nghiệp vụ, JTBD & Danh sách 6 Process chính

### 1.1. Phạm vi & JTBD

Quy trình bắt đầu khi `Cán bộ Phòng Đào tạo` mở đợt đăng ký (~10.000 sinh viên, ~500 lớp/kỳ chính) hoặc `Sinh viên` tra cứu lớp mở, và kết thúc khi `Sinh viên` chốt kết quả hợp lệ còn `Cán bộ Phòng Đào tạo` chốt và xuất danh sách lớp chính thức bàn giao ngoại tuyến cho giảng viên. Phạm vi gồm 2 vai trò tương tác chuẩn (`Sinh viên`, `Cán bộ Phòng Đào tạo`); phân hệ riêng cho Giảng viên, lập chương trình đào tạo, nhập điểm, xét học vụ, thu học phí và xếp phòng tự động nằm ngoài phạm vi.

| Vai trò | Phát biểu JTBD (`Khi <bối cảnh>, tôi muốn <hành động>, để <kết quả>`) | Liên kết UN |
| :--- | :--- | :---: |
| **Sinh viên** | Khi đến đợt đăng ký hoặc điều chỉnh, tôi muốn biết chỗ trống, được kiểm tra ngay điều kiện học vụ và tự đăng ký hoặc hủy/đổi lớp an toàn, để chốt thời khóa biểu hợp lệ trong $\le 5$ phút. | `UN01`–`UN05` |
| **Cán bộ Phòng Đào tạo** | Khi tổ chức đợt cho ~10.000 sinh viên, tôi muốn cấu hình quy chế tập trung, cập nhật lớp một đầu mối và tự động tiếp nhận – kiểm tra – tổng hợp sĩ số, để bỏ nhập Excel và chốt/xuất danh sách lớp trong $< 1$ ngày. | `UN06`–`UN08` |

### 1.2. Danh sách 6 Process (`P01`–`P06`)

| Mã | Process | Tác nhân chính | Sự kiện kích hoạt | Kết quả |
| :---: | :--- | :--- | :--- | :--- |
| `P01` | Chuẩn bị và mở đợt đăng ký học phần | Cán bộ Phòng Đào tạo | Đến kỳ lập kế hoạch đăng ký | Công bố ~500 lớp mở, sĩ số tối đa, hạn mức tín chỉ và thời hạn đợt. |
| `P02` | Tra cứu danh sách lớp học phần mở | Sinh viên | Truy cập tìm học phần/lớp học | Hiển thị lớp mở kèm lịch, phòng, giảng viên và chỗ trống thực tế. |
| `P03` | Đăng ký lớp học phần và kiểm tra quy chế tự động | Sinh viên | Chọn mã lớp và xác nhận đăng ký | Kiểm tra đủ quy chế (`QT01`–`QT06`), lưu đăng ký và giảm 1 chỗ trống. |
| `P04` | Hủy / Đổi lớp học phần đã đăng ký | Sinh viên | Muốn rút lớp hoặc đổi lớp cùng học phần | Hủy giải phóng 1 chỗ; đổi sang lớp mới và giữ lớp cũ nếu lỗi (`QT07`). |
| `P05` | Theo dõi kết quả đăng ký và Thời khóa biểu cá nhân | Sinh viên | Cần rà soát lớp đã đăng ký hoặc lịch tuần | Hiển thị lớp đã đăng ký, tổng tín chỉ và Thời khóa biểu tuần. |
| `P06` | Theo dõi sĩ số và chốt danh sách lớp chính thức | Cán bộ Phòng Đào tạo | Trong đợt (điều tiết chỗ) hoặc hết hạn đợt | Mở thêm chỗ/hủy lớp vắng; đóng đợt, chốt và xuất danh sách chính thức bàn giao cho giảng viên. |

---

## 2. Quy trình hiện tại (AS-IS) & Phân tích Điểm nghẽn (`PP01`–`PP05`)

### 2.1. Sơ đồ AS-IS

![Sơ đồ quy trình AS-IS — Phiếu giấy và Excel thủ công](../../renders/lab-02/as-is-phieu-giay-swimlane.png)

*Hình 2.1. Sơ đồ Swimlane quy trình hiện tại (AS-IS) gắn điểm nghẽn `PP01`–`PP05` (mã nguồn PlantUML: [as-is-phieu-giay-swimlane.puml](../../diagrams/lab-02/as-is-phieu-giay-swimlane.puml)).*

* **Tóm tắt 5 yếu tố:** Kích hoạt đầu kỳ qua 6 bước thủ công (`AS-01`–`AS-06`) giữa `Cán bộ Phòng Đào tạo` và `Sinh viên`, rẽ nhánh theo tính hợp lệ của phiếu giấy (80–85% đạt vs 15–20% lỗi/hết chỗ lặp điều chỉnh 2–3 vòng), dẫn tới chốt và bàn giao danh sách chậm 3–5 ngày.

| Bước | Vai trò | Hoạt động chính | Điểm nghẽn |
| :---: | :--- | :--- | :---: |
| `AS-01` | Cán bộ Phòng Đào tạo | Công bố danh mục ~500 lớp mở dạng bảng tin giấy hoặc PDF/Excel tĩnh. | `PP01` |
| `AS-02` | Sinh viên | Tự dò danh mục tĩnh, đối chiếu lịch, tiên quyết và cộng tín chỉ bằng tay (20–30 phút/lượt). | `PP01`, `PP02` |
| `AS-03` | Sinh viên | Điền mã lớp vào **Phiếu đăng ký (bản giấy)** và nộp tại Khoa hoặc Phòng Đào tạo. | `PP02` |
| `AS-04` | Cán bộ Phòng Đào tạo | Thu ~10.000 phiếu giấy, nhập tay vào Excel và lọc thủ công 4 ràng buộc (sĩ số, lịch, tiên quyết, tín chỉ). | `PP03` |
| `AS-05` | Cán bộ Phòng Đào tạo | Công bố kết quả tạm sau 3–5 ngày; gạch tên 15–20% phiếu lỗi hoặc hết chỗ. | `PP04` |
| `AS-06` | Sinh viên & Cán bộ Phòng Đào tạo | Sinh viên bị loại nộp **Phiếu điều chỉnh (bản giấy)** vòng 2–3; cán bộ sửa Excel trước khi chốt và bàn giao danh sách chính thức. | `PP04`, `PP05` |

### 2.2. Phân tích Pain Points (`PP01`–`PP05`)

| Mã & Bước AS-IS | Triệu chứng | Nguyên nhân cốt lõi | Tác động *(Giả định)* |
| :--- | :--- | :--- | :--- |
| **`PP01`** (`AS-01`, `AS-02`) | Dò tìm lớp lâu và hay chọn nhầm lớp hết chỗ. | Danh mục tĩnh, thiếu số chỗ trống theo thời gian thực. | Tốn **20–30 phút/lượt**; dễ chọn trùng lớp đầy. |
| **`PP02`** (`AS-02`, `AS-03`) | Phiếu giấy trùng lịch, thiếu tiên quyết, vượt tín chỉ hoặc sai mã. | Đối chiếu tay, không kiểm tra quy chế tức thì lúc chọn. | **15–20% phiếu lỗi/hết chỗ** (~1.500–2.000 phiếu) phải làm lại. |
| **`PP03`** (`AS-04`) | Cán bộ Phòng Đào tạo quá tải nhập tay và lọc Excel đầu kỳ. | Phiếu giấy rời rạc; dữ liệu bảng điểm, lịch, sĩ số tách rời. | 10 cán bộ tốn **~18.600 phút công** ($\approx 3,88$ ngày), dễ gõ nhầm. |
| **`PP04`** (`AS-05`, `AS-06`) | Sinh viên biết kết quả muộn nên lỡ lớp thay thế; chậm chốt và bàn giao danh sách lớp. | Chờ gom đủ phiếu và lọc xong toàn bộ Excel mới công bố kết quả. | Chốt danh sách chậm **3–5 ngày**; khó điều tiết mở/hủy lớp kịp. |
| **`PP05`** (`AS-06`) | Hủy/đổi lớp mất nhiều vòng nộp phiếu, dễ mất chỗ lớp cũ. | Quy trình giấy không giữ lớp cũ tới khi lớp mới được xác nhận. | Sinh viên sửa **2–3 lần**, ngại điều chỉnh thời khóa biểu. |

> *Biện pháp phi phần mềm:* Trước mỗi đợt, Phòng Đào tạo rà sạch dữ liệu tiên quyết, khảo sát nhu cầu để mở đủ lớp dự kiến và phân khung giờ đăng ký theo khóa nhằm giảm dồn ứ đầu đợt.

---

## 3. Quy trình tương lai (TO-BE) – Luồng chính (`P02`–`P03`) & Phân tích GAP

### 3.1. Sơ đồ TO-BE (`P02`–`P03`)

![Sơ đồ quy trình TO-BE — Tra cứu và Đăng ký trực tuyến P02–P03](../../renders/lab-02/to-be-dang-ky-swimlane.png)

*Hình 2.2. Sơ đồ Swimlane quy trình tương lai (TO-BE) cho luồng lõi `P02`–`P03` (mã nguồn PlantUML: [to-be-dang-ky-swimlane.puml](../../diagrams/lab-02/to-be-dang-ky-swimlane.puml)).*

| STT | Bước | Làn thực hiện | Mô tả |
| :---: | :--- | :--- | :--- |
| **1** | Tìm kiếm & lọc lớp mở | Sinh viên | Truy cập cổng, nhập từ khóa hoặc lọc lớp mở theo học kỳ (`P02`). |
| **2** | Hiển thị lớp mở & chỗ trống | Hệ thống Đăng ký Tín chỉ | Hiển thị danh sách lớp mở kèm lịch học, phòng học, giảng viên và chỗ trống thực tế. |
| **3** | Chọn lớp & xác nhận đăng ký | Sinh viên | Chọn mã lớp phù hợp với kế hoạch học tập và gửi yêu cầu đăng ký (`P03`). |
| **4** | Kiểm tra điều kiện quy chế | Hệ thống Đăng ký Tín chỉ | Kiểm tra hạn đợt (`QT01`) và 5 quy tắc học vụ (`QT02` tiên quyết, `QT06` trùng học phần, `QT03` giới hạn tín chỉ, `QT04` trùng lịch). |
| **5** | Kiểm tra & giữ chỗ sĩ số | Hệ thống Đăng ký Tín chỉ | Nếu vi phạm bước 4 (`5a`): từ chối và báo rõ lý do để chọn lại. Nếu hợp lệ: kiểm tra và giữ chỗ (`QT05`). |
| **6** | Ghi nhận đăng ký & trừ chỗ | Hệ thống Đăng ký Tín chỉ | Nếu hết chỗ (`6a`): từ chối và báo lớp đã đủ sĩ số. Nếu còn chỗ: lưu đăng ký và giảm 1 chỗ trống. |
| **7** | Cập nhật TKB & tín chỉ | Hệ thống Đăng ký Tín chỉ | Cập nhật ngay danh sách lớp đã đăng ký, tổng tín chỉ và Thời khóa biểu tuần. |
| **8** | Nhận kết quả xác nhận | Sinh viên | Nhận xác nhận đăng ký thành công và xem ngay Thời khóa biểu cá nhân. |

### 3.2. Phân tích GAP (`AS-IS` vs `TO-BE`)

| Khâu nghiệp vụ | AS-IS (Phiếu giấy + Excel) | TO-BE (Trực tuyến) | Thay đổi & Mục tiêu nghiệp vụ |
| :--- | :--- | :--- | :--- |
| **Công bố & tra cứu** (`AS-01`, `AS-02`) | Danh mục PDF/bảng tin tĩnh; dò mất 20–30 phút, không thấy chỗ trống. | Cổng tra cứu hiển thị lịch và chỗ trống thực tế. | Số hóa danh mục tập trung (`PP01`); giảm lượt xuống **$\le 5$ phút**. |
| **Tiếp nhận đăng ký** (`AS-03`) | Điền phiếu giấy và xếp hàng nộp tại Khoa hoặc Phòng Đào tạo. | Sinh viên tự chọn lớp và gửi đăng ký trực tuyến. | Tự phục vụ, bỏ phiếu giấy (`PP02`); giảm đi lại và sai mã lớp. |
| **Kiểm tra quy chế** (`AS-04`) | Nhập tay ~10.000 phiếu vào Excel và lọc thủ công 4 ràng buộc. | Kiểm tra tự động `QT01`–`QT06` và giữ chỗ tức thời. | Bỏ nhập Excel (`PP03`); giảm lỗi **15–20% $\rightarrow < 1\%$**, **0% vượt sĩ số**. |
| **Phản hồi & chốt lớp** (`AS-05`) | Chờ 3–5 ngày mới có kết quả tạm và danh sách chính thức. | Xác nhận tức thời trên TKB; thống kê sĩ số liên tục. | Phản hồi tức thời (`PP04`); rút chốt lớp **3–5 ngày $\rightarrow < 1$ ngày**. |
| **Hủy & Đổi lớp** (`AS-06`) | Nộp phiếu điều chỉnh giấy vòng 2–3, dễ mất chỗ lớp cũ. | Tự hủy giải phóng chỗ; đổi lớp giữ lớp cũ nếu lỗi (`QT07`). | Điều chỉnh an toàn (`PP05`), giảm rà soát điều chỉnh lặp lại. |

---

## 4. Tổng quan Luồng `TO-BE` (`P01`–`P06`) & Mô tả các Process còn lại

```mermaid
flowchart LR
    P01["P01: Mở đợt & công bố lớp mở<br/>(Cán bộ PĐT)"] --> P02["P02: Tra cứu lớp mở & chỗ trống<br/>(Sinh viên)"]
    P02 --> P03["P03: Đăng ký & kiểm tra QT01–QT06<br/>(Sinh viên)"]
    P03 <-->|"Trong hạn (QT01, QT07)"| P04["P04: Hủy / Đổi lớp an toàn<br/>(Sinh viên)"]
    P03 --> P05["P05: Xem kết quả & TKB tuần<br/>(Sinh viên)"]
    P04 --> P05
    P05 -->|"Hết đợt (QT08)"| P06["P06: Theo dõi sĩ số, hủy lớp thiếu &<br/>chốt xuất danh sách (Cán bộ PĐT)"]
```

*Hình 2.3. Sơ đồ tổng quan dòng chảy quy trình `TO-BE` qua 6 quy trình nghiệp vụ (`P01`–`P06`).*

| Mã | Process | Các bước chính | Kết quả |
| :---: | :--- | :--- | :--- |
| **`P01`** | Chuẩn bị và mở đợt đăng ký học phần | `Cán bộ Phòng Đào tạo` tạo đợt $\rightarrow$ cấu hình thời gian mở/đóng, hạn mức tín chỉ $\rightarrow$ công bố ~500 lớp mở (lịch, sĩ số tối đa) $\rightarrow$ mở đợt. | Danh mục lớp mở và quy chế sẵn sàng phục vụ Sinh viên. |
| **`P04`** | Hủy / Đổi lớp học phần đã đăng ký | **Hủy:** `Sinh viên` chọn lớp đã đăng ký $\rightarrow$ kiểm tra hạn đợt (`QT01`) $\rightarrow$ hủy và nhả 1 chỗ.<br>**Đổi:** Chọn lớp mới cùng học phần $\rightarrow$ kiểm tra điều kiện & chỗ trống lớp mới (không tính trùng lớp cũ) $\rightarrow$ chuyển lớp và nhả chỗ cũ; nếu lỗi/hết chỗ thì giữ nguyên lớp cũ (`QT07`). | Sĩ số và Thời khóa biểu cập nhật đúng; không mất lớp cũ khi đổi lỗi. |
| **`P05`** | Theo dõi kết quả đăng ký và Thời khóa biểu cá nhân | `Sinh viên` mở mục kết quả $\rightarrow$ tổng hợp lớp đã đăng ký trong kỳ, tính tổng tín chỉ và dựng lưới Thời khóa biểu tuần. | Sinh viên theo dõi chính xác môn học, tín chỉ và lịch tuần. |
| **`P06`** | Theo dõi sĩ số và chốt danh sách lớp chính thức | Trong đợt: `Cán bộ Phòng Đào tạo` xem tỷ lệ lấp đầy để tăng chỗ hoặc mở thêm lớp.<br>Hết đợt: đóng cổng, hủy lớp thiếu sĩ số tối thiểu, chốt và kết xuất danh sách chính thức bàn giao ngoại tuyến phục vụ giảng dạy. | Chốt danh sách trong **$< 1$ ngày**; danh sách lớp chính xác sẵn sàng bàn giao. |

---

## 5. Luồng ngoại lệ

| Tình huống | Cách xử lý | Kết quả |
| :--- | :--- | :--- |
| Thao tác ngoài khung thời gian mở đợt (`QT01`) | Từ chối ngay yêu cầu và hiển thị thời gian mở/đóng hợp lệ của đợt. | Không thay đổi dữ liệu đăng ký. |
| Chưa đạt học phần tiên quyết (`QT02`) | Dừng đăng ký và thông báo rõ mã/tên học phần tiên quyết còn thiếu. | Ngăn đăng ký sai quy chế; giữ nguyên danh sách hiện tại. |
| Tổng tín chỉ vượt giới hạn tối đa (`QT03`) | Từ chối đăng ký và hiển thị tổng tín chỉ hiện tại so với hạn mức tối đa. | Bảo đảm khối lượng học tập đúng quy chế. |
| Lớp chọn trùng lịch với lớp đã đăng ký (`QT04`) | Từ chối và chỉ rõ mã lớp cùng khung giờ đang bị trùng. | Sinh viên biết điểm xung đột để chọn lớp khác. |
| Lớp vừa hết chỗ đúng lúc xác nhận (`QT05`) | Không ghi nhận đăng ký, giữ nguyên sĩ số và báo lớp đã đủ chỗ. | Bảo đảm **0% vượt sĩ số tối đa**; chọn lớp khác còn chỗ. |
| Đăng ký thêm lớp khác cùng mã học phần (`QT06`) | Từ chối trùng học phần và gợi ý dùng chức năng Đổi lớp. | Tránh trùng học phần trong Thời khóa biểu. |
| Đổi lớp nhưng lớp mới hết chỗ hoặc sai quy chế (`QT07`) | Hủy chuyển lớp, thông báo lý do không thể đổi và giữ nguyên lớp cũ. | Sinh viên không bị mất chỗ ở lớp cũ. |
| Lớp không đủ sĩ số tối thiểu cuối đợt hoặc yêu cầu sửa sau khi đã chốt đợt (`QT08`) | Cán bộ Phòng Đào tạo hủy lớp thiếu sĩ số trước khi chốt; sau khi chốt chính thức, hệ thống khóa toàn bộ kết quả ở chế độ chỉ đọc và kết xuất danh sách. | Không mở lớp thiếu sĩ số; danh sách xuất ra được cố định hoàn toàn. |

---

## 6. Quy tắc nghiệp vụ (`QT01`–`QT08`)

| Mã | Quy tắc | Liên quan |
| :---: | :--- | :---: |
| **`QT01`** | Chỉ cho phép đăng ký, hủy hoặc đổi lớp trong khoảng thời gian mở cổng do Phòng Đào tạo quy định. | `P01`, `P03`, `P04` |
| **`QT02`** | Sinh viên chỉ được đăng ký học phần khi đã đạt toàn bộ học phần tiên quyết trong lịch sử học tập. | `P03`, `P04` |
| **`QT03`** | Tổng số tín chỉ đăng ký hợp lệ trong học kỳ phải nằm trong giới hạn tối thiểu và tối đa theo quy chế. | `P01`, `P03`, `P04` |
| **`QT04`** | Không cho phép đăng ký hai lớp học phần có khung giờ học (`Thứ`, `Kíp`, `Tuần học`) trùng nhau. | `P03`, `P04` |
| **`QT05`** | Số sinh viên đăng ký thành công không được vượt quá sĩ số tối đa; giữ chỗ phải nhất quán khi tranh chấp chỗ cuối. | `P03`, `P04`, `P06` |
| **`QT06`** | Không được đăng ký đồng thời hai lớp khác nhau của cùng một mã học phần trong cùng học kỳ. | `P03` |
| **`QT07`** | Hủy lớp thành công phải giải phóng ngay 1 chỗ trống; khi đổi lớp, nếu lớp mới vi phạm quy chế hoặc hết chỗ thì giữ nguyên lớp cũ. | `P04` |
| **`QT08`** | Sau khi Cán bộ Phòng Đào tạo xử lý lớp thiếu sĩ số và xác nhận chốt danh sách chính thức, toàn bộ kết quả đăng ký của đợt bị khóa chỉ đọc. | `P05`, `P06` |

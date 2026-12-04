# Lab 02 — Phần 3: Mô hình hóa Chức năng (`Functional Modeling`)

* **Đề tài:** Hệ thống Đăng ký Tín chỉ Trực tuyến (*Online Credit Registration System*).
* **Chuẩn tham chiếu:** [Bối cảnh & Phạm vi](../../docs/boi-canh-va-pham-vi.md) · [Đề bài Lab 02](../../docs/specs/Lab02_OOAD.md#4-phần-3-functional-modeling) · [Phần 1: Mô hình Nghiệp vụ](01-MoHinhNghiepVu.md) · [Phần 2: Mô hình Yêu cầu](02-MoHinhYeuCau.md)
* **Ánh xạ báo cáo:** Nguồn trực tiếp cho **Mục 2.3 (Cây phân rã chức năng & Ma trận truy vết)** của Chương 2 Báo cáo, đồng thời làm đầu vào cho Phân tích cấu trúc (Lab 03) và Ánh xạ Chức năng – Thành phần (Lab 05).

---

## 1. Cây phân rã Chức năng (`Functional Decomposition` — `F01`–`F13`)

* **Mã nguồn PlantUML:** [functional-decomposition-wbs.puml](../../diagrams/lab-02/functional-decomposition-wbs.puml) *(ảnh kết xuất: `renders/lab-02/functional-decomposition-wbs.png`)*.

```text
Hệ thống Đăng ký Tín chỉ Trực tuyến
├── 1. Quản lý Đợt, Lớp mở & Chốt danh sách
│   ├── F01: Cấu hình đợt đăng ký & hạn mức tín chỉ
│   ├── F02: Quản lý danh mục lớp học phần mở & chỉ tiêu sĩ số
│   ├── F03: Theo dõi tỷ lệ lấp đầy & cảnh báo lớp quá tải/thiếu sĩ số
│   ├── F04: Đóng cổng, lọc & hủy lớp thiếu sĩ số tối thiểu
│   └── F05: Chốt kết quả chỉ đọc & kết xuất danh sách lớp chính thức
├── 2. Tra cứu & Theo dõi Kết quả
│   ├── F06: Tìm kiếm & lọc danh mục lớp học phần mở
│   ├── F07: Hiển thị chi tiết lớp mở & số chỗ trống thời gian thực
│   ├── F08: Tổng hợp kết quả đăng ký & dựng lưới Thời khóa biểu tuần
│   └── F09: Truy xuất lịch giảng dạy & danh sách sinh viên chính thức
└── 3. Xử lý Đăng ký & Kiểm tra Quy chế (Luồng lõi)
    ├── F10: Kiểm tra thời hạn mở cổng & điều kiện học vụ (QT01–QT04, QT06)
    ├── F11: Khóa & cập nhật sĩ số nguyên tử, lưu bản ghi đăng ký (QT05)
    ├── F12: Xử lý hủy lớp & hoàn trả chỗ trống tức thời (QT07)
    └── F13: Xử lý đổi lớp nguyên tử bảo toàn lớp cũ (QT07)
```

**Tuân thủ 5 nguyên tắc phân rã (`Lab02_OOAD.md`):**
1. **Có căn cứ:** Mỗi chức năng `F01`–`F13` đều truy vết trực tiếp từ ít nhất một `FR` (`FR01`–`FR12`) và `UC` (`UC01`–`UC10`); các ràng buộc chéo như thông báo lỗi rõ ràng (`NFR04`) và ghi nhật ký thao tác (`NFR07`) được xử lý ở đúng tầng `NFR` thay vì tách thành chức năng dư thừa.
2. **Nhất quán:** 13 chức năng được gom gọn vào 3 phân hệ cân đối (`5 – 4 – 4`) theo đúng ranh giới mục đích nghiệp vụ (vận hành đợt/lớp mở, tra cứu/theo dõi kết quả, giao dịch đăng ký lõi).
3. **Hạn chế trùng lặp:** Toàn bộ logic kiểm tra quy chế (`QT01`–`QT04`, `QT06`) gom về `F10` để dùng chung cho cả đăng ký mới (`F11`) và đổi lớp (`F13`).
4. **Đúng mức độ chi tiết:** Dừng ở mức năng lực xử lý logic của hệ thống (không sa vào chi tiết nút bấm giao diện hay cấu trúc lớp/bảng ở Lab 03).
5. **Đủ phạm vi:** Bao phủ trọn vẹn 12 yêu cầu chức năng `FR01`–`FR12` và toàn bộ bước hệ thống trong quy trình `TO-BE`.

---

## 2. Danh mục Chức năng Hệ thống (`System Function List`) & Mô tả Chi tiết

### 2.1. Bảng `System Function List` (`F01`–`F13`)

| Mã | Tên chức năng | Phân hệ | Mô tả tóm tắt năng lực hệ thống |
| :---: | :--- | :--- | :--- |
| **`F01`** | Cấu hình đợt đăng ký & hạn mức tín chỉ | Quản lý Đợt, Lớp mở & Chốt danh sách | Thiết lập học kỳ, khung thời gian mở/đóng cổng, trạng thái đợt và ngưỡng tín chỉ tối thiểu/tối đa (`QT01`, `QT03`). |
| **`F02`** | Quản lý danh mục lớp học phần mở & chỉ tiêu sĩ số | Quản lý Đợt, Lớp mở & Chốt danh sách | Tạo mới, chỉnh sửa, nhập hàng loạt danh sách lớp mở (lịch học, phòng, giảng viên, sĩ số tối thiểu/tối đa) và đồng bộ tức thời lên cổng tra cứu. |
| **`F03`** | Theo dõi tỷ lệ lấp đầy & cảnh báo lớp quá tải/thiếu sĩ số | Quản lý Đợt, Lớp mở & Chốt danh sách | Tổng hợp tỷ lệ sĩ số hiện tại trên sĩ số tối đa theo thời gian thực để `Cán bộ Phòng Đào tạo` phát hiện lớp đầy hoặc lớp vắng cần điều tiết. |
| **`F04`** | Đóng cổng, lọc & hủy lớp thiếu sĩ số tối thiểu | Quản lý Đợt, Lớp mở & Chốt danh sách | Đóng cổng đăng ký, lọc các lớp chưa đạt ngưỡng sĩ số tối thiểu và chuyển trạng thái hủy kèm gỡ khỏi kết quả của sinh viên liên quan. |
| **`F05`** | Chốt kết quả chỉ đọc & kết xuất danh sách lớp chính thức | Quản lý Đợt, Lớp mở & Chốt danh sách | Khóa toàn bộ dữ liệu đăng ký sang chế độ chỉ đọc (`QT08`), kích hoạt sao lưu định mốc (`NFR07`) và xuất danh sách sinh viên chính thức từng lớp. |
| **`F06`** | Tìm kiếm & lọc danh mục lớp học phần mở | Tra cứu & Theo dõi Kết quả | Truy vấn nhanh danh mục lớp mở theo mã học phần, tên học phần, mã lớp, khung giờ học hoặc trạng thái còn chỗ trong thời gian $\le 2$ giây (`NFR01`). |
| **`F07`** | Hiển thị chi tiết lớp mở & số chỗ trống thời gian thực | Tra cứu & Theo dõi Kết quả | Cung cấp thông tin chi tiết của lớp học phần (thứ, kíp, tuần, phòng học, giảng viên, tín chỉ) và hiệu số chỗ còn trống theo thời gian thực. |
| **`F08`** | Tổng hợp kết quả đăng ký & dựng lưới Thời khóa biểu tuần | Tra cứu & Theo dõi Kết quả | Tổng hợp danh sách lớp đã đăng ký hợp lệ của sinh viên, tính tổng số tín chỉ trong kỳ và ánh xạ lịch học lên lưới Thời khóa biểu theo tuần. |
| **`F09`** | Truy xuất lịch giảng dạy & danh sách sinh viên chính thức | Tra cứu & Theo dõi Kết quả | Cung cấp lịch giảng dạy cá nhân và danh sách sinh viên chính thức của các lớp được phân công cho `Giảng viên` sau khi chốt đợt (`QT08`). |
| **`F10`** | Kiểm tra thời hạn mở cổng & điều kiện học vụ | Xử lý Đăng ký & Kiểm tra Quy chế | Đối soát tập trung thời hạn đợt (`QT01`, `QT08`), học phần tiên quyết (`QT02`), giới hạn tín chỉ (`QT03`), trùng lịch học (`QT04`) và trùng học phần (`QT06`); trả rõ lý do nếu không hợp lệ (`NFR04`). |
| **`F11`** | Khóa & cập nhật sĩ số nguyên tử, lưu bản ghi đăng ký | Xử lý Đăng ký & Kiểm tra Quy chế | Thực hiện khóa giữ chỗ nguyên tử (`QT05`), kiểm tra còn chỗ trống, tăng sĩ số đã đăng ký lên `1` và lưu bản ghi đăng ký mới ở trạng thái hiệu lực. |
| **`F12`** | Xử lý hủy lớp & hoàn trả chỗ trống tức thời | Xử lý Đăng ký & Kiểm tra Quy chế | Kiểm tra điều kiện rút lớp trong hạn (`QT01`, `QT03`), hủy bản ghi đăng ký cũ và giảm sĩ số đã đăng ký đi `1` để hoàn trả chỗ trống ngay (`QT07`). |
| **`F13`** | Xử lý đổi lớp nguyên tử bảo toàn lớp cũ | Xử lý Đăng ký & Kiểm tra Quy chế | Kiểm tra lớp mới (bỏ qua trùng học phần và khung giờ lớp cũ), giữ chỗ lớp mới và hủy lớp cũ trong cùng một giao dịch nguyên tử; hoàn tác giữ lớp cũ nếu thất bại (`QT07`). |

### 2.2. Mô tả chi tiết ở mức phân tích cho 4 chức năng lõi (`F10`–`F13`)

* **Function ID:** `F10`
  * **Tên chức năng:** Kiểm tra thời hạn mở cổng & điều kiện học vụ (*Validate Registration Rules*)
  * **Mục đích:** Ngăn chặn kịp thời các yêu cầu đăng ký hoặc điều chỉnh vi phạm quy chế học vụ, đảm bảo tỷ lệ lỗi quy chế $< 1\%$ (`BR02`) và thông báo rõ nguyên nhân cho sinh viên (`NFR04`).
  * **Mô tả:** Hệ thống tiếp nhận thông tin sinh viên và lớp học phần dự kiến, lần lượt đối chiếu trạng thái mở/chốt đợt (`QT01`, `QT08`), lịch sử học phần đã đạt (`QT02`), tổng tín chỉ dự kiến (`QT03`), mã học phần đã đăng ký trong kỳ (`QT06`) và giao cắt khung giờ học (`QT04`). Nếu đổi lớp (`F13`), bỏ qua kiểm tra trùng mã học phần và khung giờ của chính lớp cũ đang giữ. Khi vi phạm, trả về thông báo cụ thể (môn tiên quyết còn thiếu, mã lớp/kíp bị trùng hoặc vượt trần tín chỉ).
  * **Yêu cầu liên quan:** `FR04`, `FR05`, `NFR01` ($\le 3$ giây), `NFR04`, `NFR06` (tách riêng khối quy tắc).
  * **Use Case liên quan:** `UC02`, `UC03`, `UC04`.

* **Function ID:** `F11`
  * **Tên chức năng:** Khóa & cập nhật sĩ số nguyên tử, lưu bản ghi đăng ký (*Reserve Slot & Persist Registration*)
  * **Mục đích:** Bảo đảm **0% vượt sĩ số tối đa** (`QT05`) khi có 1.500–2.000 sinh viên truy cập và tranh chấp chỗ cuối đồng thời (`NFR01`, `NFR02`).
  * **Mô tả:** Ngay sau khi `F10` xác nhận hợp lệ, hệ thống mở giao dịch nguyên tử, kiểm tra và tăng sĩ số đã đăng ký thêm `1` chỉ khi lớp vẫn còn chỗ trống dưới ngưỡng tối đa, đồng thời ghi nhận bản ghi đăng ký mới kèm phản hồi kết quả thành công/hết chỗ và ghi nhật ký (`NFR07`). Nếu lớp vừa đầy hoặc phát sinh lỗi kết nối, toàn bộ thao tác được hoàn tác để không tạo bản ghi trùng hay lệch sĩ số.
  * **Yêu cầu liên quan:** `FR03`, `FR04`, `NFR01`, `NFR02`, `NFR07`.
  * **Use Case liên quan:** `UC02`, `UC03`.

* **Function ID:** `F12`
  * **Tên chức năng:** Xử lý hủy lớp & hoàn trả chỗ trống tức thời (*Cancel Registration & Release Slot*)
  * **Mục đích:** Cho phép sinh viên chủ động rút lớp hợp lệ trong thời hạn mở cổng (`QT01`, `QT07`) và giải phóng ngay chỗ trống cho sinh viên khác.
  * **Mô tả:** Hệ thống kiểm tra đợt chưa chốt và còn trong khung thời gian điều chỉnh (`QT01`, `QT08`), kiểm tra số tín chỉ còn lại sau khi rút (`QT03`), sau đó trong một giao dịch nguyên tử chuyển bản ghi đăng ký sang trạng thái hủy, giảm sĩ số lớp đi `1` để cập nhật tức thời lên cổng tra cứu (`F07`) và Thời khóa biểu (`F08`), đồng thời lưu nhật ký thao tác (`NFR07`).
  * **Yêu cầu liên quan:** `FR06`, `NFR01`, `NFR02`, `NFR07`.
  * **Use Case liên quan:** `UC04`.

* **Function ID:** `F13`
  * **Tên chức năng:** Xử lý đổi lớp nguyên tử bảo toàn lớp cũ (*Atomic Class Section Swap*)
  * **Mục đích:** Cho phép sinh viên chuyển sang lớp mới cùng học phần mà không lo mất chỗ ở lớp cũ nếu lớp mới hết chỗ hoặc vi phạm lịch (`QT07`).
  * **Mô tả:** Hệ thống gọi `F10` kiểm tra điều kiện lớp mới (loại trừ lớp cũ khỏi xung đột lịch và trùng học phần), sau đó thực hiện giữ chỗ ở lớp mới (`-1` chỗ trống) và hủy đăng ký ở lớp cũ (`+1` chỗ trống) trong cùng một giao dịch nguyên tử. Nếu bước giữ chỗ lớp mới thất bại, toàn bộ giao dịch được hoàn tác để giữ nguyên trạng thái lớp cũ và thông báo rõ lý do (`NFR04`).
  * **Yêu cầu liên quan:** `FR06`, `NFR01`, `NFR02`, `NFR04`, `NFR07`.
  * **Use Case liên quan:** `UC04`.

---

## 3. Ánh xạ Yêu cầu – Chức năng (`Requirements – Functions Mapping`)

### 3.1. Ánh xạ `FR01`–`FR12` $\rightarrow$ `System Functions`

| System Requirement (`FR`) | System Function tương ứng | Giải thích ánh xạ |
| :--- | :--- | :--- |
| **`FR01`** Tra cứu và lọc danh sách lớp học phần | `F06` | Thực thi tìm kiếm theo mã/tên môn, mã lớp và bộ lọc trạng thái còn chỗ/khung giờ. |
| **`FR02`** Xem chi tiết lớp học phần | `F07` | Truy xuất lịch học chi tiết, phòng học, giảng viên, tín chỉ và số chỗ trống thực tế. |
| **`FR03`** Đăng ký lớp học phần | `F11` | Khóa/cập nhật sĩ số nguyên tử, lưu bản ghi đăng ký mới và trả kết quả cho sinh viên. |
| **`FR04`** Kiểm tra điều kiện học vụ và sĩ số | `F10`, `F11` | Kiểm tra hạn đợt, tiên quyết, tín chỉ, trùng học phần (`F10`) và điều kiện còn chỗ (`F11`). |
| **`FR05`** Kiểm tra trùng lịch học tự động | `F10` | Đối chiếu xung đột thứ/kíp/tuần học với các lớp đã đăng ký và chỉ rõ lớp bị trùng nếu lỗi. |
| **`FR06`** Hủy / Đổi lớp học phần đã đăng ký | `F10`, `F12`, `F13` | Thực thi luồng hủy lớp hoàn chỗ (`F12`) hoặc đổi lớp kiểm tra lại quy chế bảo toàn lớp cũ (`F10`, `F13`). |
| **`FR07`** Xem kết quả đăng ký và Thời khóa biểu | `F08` | Tổng hợp môn đã đăng ký, tổng tín chỉ và dựng lưới Thời khóa biểu tuần. |
| **`FR08`** Cấu hình đợt đăng ký | `F01` | Lưu khung thời gian đợt, trạng thái mở/đóng cổng và hạn mức tín chỉ tối thiểu/tối đa. |
| **`FR09`** Quản lý danh mục lớp học phần mở | `F02` | Tạo, sửa, nhập hàng loạt danh mục lớp mở và cập nhật chỉ tiêu sĩ số đồng bộ tức thời. |
| **`FR10`** Theo dõi tình hình sĩ số đăng ký | `F03` | Thống kê tỷ lệ lấp đầy lớp theo thời gian thực để cảnh báo lớp đầy hoặc lớp vắng. |
| **`FR11`** Chốt danh sách và hủy lớp không đủ sĩ số | `F04`, `F05` | Đóng cổng, lọc và hủy lớp thiếu sĩ số (`F04`); khóa kết quả chỉ đọc và xuất danh sách chính thức (`F05`). |
| **`FR12`** Xem lịch giảng dạy và danh sách sinh viên lớp | `F09` | Cung cấp lịch dạy và danh sách sinh viên chính thức cho Giảng viên sau khi chốt đợt. |

### 3.2. Ánh xạ Ràng buộc Phi chức năng (`NFR01`–`NFR07`) $\rightarrow$ Nhóm Chức năng chịu tác động

| NFR | Trọng tâm chất lượng | Chức năng chịu tác động trực tiếp | Cơ chế đáp ứng ở mức chức năng & ràng buộc chéo |
| :---: | :--- | :--- | :--- |
| **`NFR01`** | Hiệu năng ($\le 2\text{s}$ tra cứu, $\le 3\text{s}$ đăng ký, 1.500–2.000 CCU) | `F06`, `F07`, `F10`–`F13` | Tách đường đọc danh mục lớp mở (`F06`, `F07`) khỏi giao dịch ghi lõi (`F10`–`F13`) để tránh nghẽn giờ cao điểm. |
| **`NFR02`** | Toàn vẹn & Đồng thời (0% vượt sĩ số) | `F11`, `F12`, `F13` | Thực thi giao dịch nguyên tử khi tăng/giảm sĩ số và hoàn tác toàn phần nếu lỗi đổi lớp hoặc quá thời gian. |
| **`NFR03`** | Khả dụng ($\ge 99\%$ uptime) | `F06`–`F13` | Bảo đảm toàn bộ nhóm chức năng tra cứu và giao dịch Phân hệ Sinh viên duy trì phục vụ ổn định trong đợt cao điểm. |
| **`NFR04`** | Dễ sử dụng ($\le 5$ phút/lượt) | `F08`, `F10`–`F13` | Dựng Thời khóa biểu tuần trực quan (`F08`) và chuẩn hóa thông báo lỗi/xác nhận rõ nguyên nhân ngay tại các chức năng kiểm tra và giao dịch (`F10`–`F13`). |
| **`NFR05`** | Bảo mật & Phân quyền | `F01`–`F05`, `F09` | Giới hạn các chức năng cấu hình/chốt đợt (`F01`–`F05`) cho `Cán bộ Phòng Đào tạo` và chỉ đọc lớp được giao cho `Giảng viên` (`F09`). |
| **`NFR06`** | Bảo trì & Mở rộng quy chế | `F10` | Tập trung toàn bộ kiểm tra quy chế học vụ vào một chức năng kiểm soát độc lập (`F10`) để dễ thêm/sửa quy tắc. |
| **`NFR07`** | Sao lưu & Truy vết | `F01`, `F02`, `F04`, `F05`, `F11`–`F13` | Gắn sao lưu định mốc với bước chốt danh sách (`F05`) và áp dụng cơ chế ghi nhật ký thao tác (Audit Log) xuyên suốt lên mọi chức năng làm thay đổi dữ liệu đăng ký, lớp mở và sĩ số (`F01`, `F02`, `F04`, `F05`, `F11`–`F13`). |

---

## 4. Ma trận Truy vết Tổng hợp 4 tầng (`BR` $\rightarrow$ `FR/NFR` $\rightarrow$ `UC` $\rightarrow$ `System Functions`)

### 4.1. Bảng Ma trận Truy vết Toàn diện

| BR | Yêu cầu Chức năng (`FR`) | Yêu cầu Phi chức năng (`NFR`) | Use Case (`UC`) | System Functions (`F01`–`F13`) |
| :---: | :--- | :--- | :--- | :--- |
| **`BR01`** | `FR01`, `FR03`, `FR06` | `NFR01`, `NFR03`, `NFR04` | `UC01`, `UC02`, `UC04` | `F06`, `F10`, `F11`, `F12`, `F13` |
| **`BR02`** | `FR03`, `FR04`, `FR05`, `FR06` | `NFR01`, `NFR02`, `NFR06` | `UC02`, `UC03`, `UC04` | `F10`, `F11`, `F12`, `F13` |
| **`BR03`** | `FR01`, `FR02`, `FR07` | `NFR01`, `NFR04` | `UC01`, `UC05` | `F06`, `F07`, `F08` |
| **`BR04`** | `FR08`, `FR09` | `NFR05`, `NFR07` | `UC06`, `UC07` | `F01`, `F02` |
| **`BR05`** | `FR10`, `FR11`, `FR12` | `NFR05`, `NFR07` | `UC08`, `UC09`, `UC10` | `F03`, `F04`, `F05`, `F09` |

### 4.2. Kiểm tra Tính đầy đủ và Nhất quán 3 chiều

| Chiều kiểm tra | Kết quả rà soát | Bằng chứng đối chiếu |
| :--- | :---: | :--- |
| **1. Yêu cầu $\rightarrow$ Chức năng (`FR01`–`FR12`)** | **Đạt (12/12)** | Mọi `FR` đều có ít nhất 1 chức năng trong `F01`–`F13` hiện thực hóa trực tiếp (Bảng 3.1). |
| **2. Chức năng $\rightarrow$ Yêu cầu & UC (`F01`–`F13`)** | **Đạt (13/13)** | Không có "tính năng ma": `F01`–`F13` đều gắn trực tiếp với `FR01`–`FR12`, `UC01`–`UC10` và một `BR` cụ thể (Bảng 3.1 & 4.1). |
| **3. Đối chiếu quy trình `TO-BE` (`01-MoHinhNghiepVu.md`)** | **Đạt (100%)** | Các bước hệ thống trong luồng `P02`–`P03` (bước 2, 4, 5, 6, 7) khớp lần lượt với `F06`/`F07`, `F10`, `F11` và `F08`; các quy trình `P01`, `P04`, `P05`, `P06` được phủ trọn bởi `F01`–`F05`, `F08`, `F09`, `F12`, `F13`. |

---

## 5. Giả định Kỹ thuật & Các điểm cần làm rõ với Bên liên quan

| Mã | Giả định / Câu hỏi cần làm rõ | Bên liên quan | Tác động đến phân tích & thiết kế nếu thay đổi |
| :---: | :--- | :--- | :--- |
| **`GD01`** | Dữ liệu sinh viên, tài khoản đăng nhập và bảng điểm các học phần đã đạt (để kiểm tra `QT02`) được đồng bộ sẵn vào CSDL nội bộ trước khi mở đợt, chưa tích hợp gọi API thời gian thực sang hệ thống Đào tạo ngoài. | Ban Giám hiệu, Cán bộ Phòng Đào tạo | Nếu bắt buộc kiểm tra trực tiếp sang hệ thống ngoài khi đăng ký, cần bổ sung External Actor và cơ chế dự phòng độ trễ cho `F10` và `NFR01`. |
| **`GD02`** | Để đạt mục tiêu chịu tải **1.500–2.000 người dùng đồng thời** (`NFR01`), Phòng Đào tạo áp dụng biện pháp nghiệp vụ phân khung giờ mở cổng theo khóa học trước đợt cao điểm. | Cán bộ Phòng Đào tạo | Nếu mở đồng loạt toàn bộ ~10.000 sinh viên tại cùng một giây, cần bổ sung hàng đợi chờ (waiting room) ở tầng kiến trúc Lab 05. |
| **`GD03`** | Khi lọc lớp không đạt sĩ số tối thiểu (`F04`), `Cán bộ Phòng Đào tạo` được phép bỏ chọn để giữ lại các lớp đặc thù (đồ án, lớp chuyên ngành ít sinh viên) trước khi bấm hủy hàng loạt. | Cán bộ Phòng Đào tạo, Khoa chuyên môn | Cần thuộc tính cờ đánh dấu lớp đặc thù miễn kiểm tra sĩ số tối thiểu ở tầng dữ liệu (Lab 03). |
| **`GD04`** | Ở trạng thái hiện tại, hệ thống chặn thao tác `Hủy lớp` (`F12`) nếu tổng tín chỉ còn lại tụt xuống dưới ngưỡng tối thiểu (`QT03`) và gợi ý sinh viên dùng `Đổi lớp` (`F13`) hoặc đăng ký bù học phần khác trước khi rút. | Cán bộ Phòng Đào tạo | Nếu cho phép rút tạm thời xuống dưới ngưỡng tối thiểu trong thời gian mở cổng và chỉ kiểm tra ngưỡng tối thiểu lúc đóng đợt, cần nới lỏng `QT03` tại `F12` và bổ sung cảnh báo cuối đợt. |
| **`GD05`** | Danh sách lớp học phần mở nhập hàng loạt (`F02`) và danh sách sinh viên chính thức xuất ra (`F05`) sử dụng định dạng tệp bảng tính/CSV theo mẫu chuẩn của Phòng Đào tạo. | Cán bộ Phòng Đào tạo, Giảng viên | Nếu yêu cầu định dạng PDF ký số hoặc tích hợp trực tiếp sổ điểm điện tử, cần bổ sung thư viện kết xuất và luồng xác nhận tại Lab 05. |
| **`GD06`** | Nhật ký thao tác (Audit Log theo `NFR07`) áp dụng cho các chức năng ghi dữ liệu (`F01`, `F02`, `F04`, `F05`, `F11`–`F13`), lưu tối thiểu mã sinh viên, mã lớp, loại thao tác, trạng thái kết quả, mã lỗi (nếu có) và mốc thời gian trong suốt kỳ học để phục vụ đối soát khiếu nại. | Cán bộ Phòng Đào tạo | Nếu yêu cầu lưu trữ lâu dài nhiều năm cho thanh tra đào tạo, cần bổ sung chính sách lưu trữ lạnh định kỳ ở tầng hạ tầng (Lab 05). |

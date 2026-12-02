# Bối cảnh, Phạm vi và Quy ước Chuẩn — Hệ thống Đăng ký Tín chỉ Trực tuyến

Tài liệu này là **nguồn chuẩn duy nhất (Single Source of Truth)** cho toàn bộ 5 bài thực hành (`Lab 01`–`Lab 05`) và báo cáo tổng hợp môn Phân tích và Thiết kế Hệ thống (`IT3120`). Mọi định nghĩa, bộ số liệu giả định, quy tắc nghiệp vụ và mã truy vết trong các Lab đều kế thừa trực tiếp từ tài liệu này.

---

## 1. Bối cảnh và Tên đề tài

* **Tên đề tài:** Phân tích và Thiết kế **Hệ thống Đăng ký Tín chỉ Trực tuyến** (*Online Credit Registration System*).
* **Bối cảnh tổ chức (giả định minh họa phương pháp):** Một trường đại học đào tạo theo học chế tín chỉ với quy mô khoảng **10.000 sinh viên**, tổ chức **2 học kỳ chính và 1 học kỳ hè/năm**, mỗi học kỳ chính mở khoảng **450 lớp học phần**. Trong các đợt mở cổng đăng ký cao điểm (đăng ký đầu kỳ và đợt điều chỉnh), hệ thống cần đáp ứng khoảng **1.500–2.000 sinh viên truy cập đồng thời**.
* **Hiện trạng bài toán (AS-IS):** Quy trình đăng ký hiện tại vẫn phụ thuộc vào việc sinh viên tự tra cứu danh mục lớp rời rạc, đối chiếu lịch học và điền phiếu đăng ký thủ công hoặc gửi qua kênh thiếu đồng bộ thời gian thực. Do thiếu kiểm tra ràng buộc quy chế tự động và thiếu cập nhật sĩ số tức thời, sinh viên dễ chọn nhầm lớp đã đầy, trùng lịch học, thiếu học phần tiên quyết hoặc vượt giới hạn tín chỉ; còn Phòng Đào tạo bị quá tải khi nhập liệu, rà soát và chốt danh sách lớp.
* **Định hướng giải pháp (TO-BE):** Xây dựng cổng đăng ký tín chỉ trực tuyến giúp sinh viên tự tra cứu lớp mở theo thời gian thực, đăng ký và hủy/đổi lớp học phần trực tuyến với cơ chế kiểm tra ràng buộc tự động tức thì, đồng thời hỗ trợ Phòng Đào tạo quản lý đợt đăng ký, theo dõi sĩ số và chốt danh sách lớp chính xác.

---

## 2. Bộ số liệu giả định nhất quán

> **Lưu ý phương pháp:** Các số liệu dưới đây là **số liệu giả định phục vụ minh họa phương pháp luận** (tương tự cách trình bày ở báo cáo mẫu). Mọi bài Lab (`Lab 01` $\rightarrow$ `Lab 05`) phải sử dụng **cùng một bộ con số** này để bảo đảm tính nhất quán từ xác định vấn đề đến thiết kế kiến trúc và kiểm thử.

### 2.1. Thông số hiện trạng (AS-IS — Giả định)

| Chỉ số | Giá trị giả định | Ý nghĩa sử dụng |
| --- | --- | --- |
| Quy mô trường & đợt đăng ký | ~10.000 sinh viên; ~450 lớp mở/kỳ; 1.500–2.000 người truy cập đồng thời giờ cao điểm | Đầu vào cho `NFR` về tải và quyết định kiến trúc (Lab 02, Lab 05) |
| Thời gian sinh viên tra cứu & lập phương án đăng ký | Trung bình **20–30 phút/lượt** (thường phải chỉnh sửa lại 2–3 lần) | Đầu vào cho `User Problem Canvas`, `Lean UX Canvas` (Lab 01) |
| Tỷ lệ yêu cầu/phiếu đăng ký vi phạm quy chế hoặc lỗi slot | **15–20%** (trùng lịch học, hết chỗ, thiếu tiên quyết, vượt trần tín chỉ) | Đầu vào cho `Business Problem`, `BR02` (Lab 01, Lab 02) |
| Thời gian Phòng Đào tạo nhập liệu, rà soát & chốt danh sách lớp | **3–5 ngày** sau khi đóng đợt | Đầu vào cho `Business Problem`, `BR01` (Lab 01, Lab 02) |

### 2.2. Chỉ tiêu mục tiêu xuyên suốt (KPI — Lean UX $\rightarrow$ BR $\rightarrow$ NFR $\rightarrow$ Lab 05)

| Nhóm chỉ tiêu | Mục tiêu đề xuất | Truy vết sử dụng |
| --- | --- | --- |
| Thời gian hoàn tất một lượt đăng ký (trên cổng mới) | **$\le 5$ phút** (giảm từ 20–30 phút) | `Lean UX Canvas`, `BR03`, `NFR` Dễ sử dụng |
| Tỷ lệ lỗi quy chế sau kiểm tra tự động | **$< 1\%$** (giảm từ 15–20%) | `Lean UX Canvas`, `BR02` |
| Toàn vẹn sĩ số lớp học phần | **0%** ca vượt quá sĩ số tối đa (`maxSlots`) khi tranh chấp chỗ cuối | `BR02`, `QT05`, `NFR` Toàn vẹn dữ liệu, Lab 05 |
| Thời gian phản hồi hệ thống | Tra cứu danh sách lớp **$\le 2$ giây**; kiểm tra quy chế & xác nhận đăng ký **$\le 3$ giây** | `NFR` Hiệu năng, Lab 05 |
| Thời gian chốt danh sách lớp chính thức | **$< 1$ ngày** sau khi đóng cổng (giảm từ 3–5 ngày) | `BR01`, `Business Outcomes` |
| Độ sẵn sàng trong khung giờ mở cổng cao điểm | **$\ge 99\%$** uptime | `NFR` Khả dụng, Lab 05 |

---

## 3. Phạm vi 2 tầng (In-Scope & Out-of-Scope)

Để vừa đảm bảo mô hình nghiệp vụ đầy đủ, cân đối như báo cáo mẫu, vừa giữ khối lượng đặc tả thiết kế vừa sức nhóm, phạm vi đề tài được chia thành **2 tầng rõ ràng**:

### 3.1. Tầng tổng quan toàn hệ thống (Dùng cho Lab 01, tổng quan Lab 02, Domain Model Lab 03)
* **3 Tác nhân chính (tên chuẩn thống nhất trên mọi tài liệu):**
  1. **Sinh viên** *(Primary Actor trọng tâm)*: Tra cứu lớp học phần mở, đăng ký, hủy/đổi lớp và theo dõi thời khóa biểu cá nhân.
  2. **Cán bộ Phòng Đào tạo** *(Primary Actor quản trị nghiệp vụ)*: Khởi tạo đợt đăng ký, công bố/điều chỉnh danh sách lớp học phần mở, theo dõi tình hình sĩ số và chốt danh sách lớp chính thức.
  3. **Giảng viên** *(Actor thụ hưởng / tra cứu)*: Xem lịch giảng dạy và danh sách sinh viên chính thức của các lớp học phần được phân công sau khi chốt đợt.
* **6 Quy trình nghiệp vụ tổng quan (`P01`–`P06`):**
  * `P01`: Chuẩn bị và mở đợt đăng ký học phần (`Cán bộ Phòng Đào tạo`)
  * `P02`: Tra cứu danh sách lớp học phần mở (`Sinh viên`)
  * `P03`: Đăng ký lớp học phần và kiểm tra quy chế tự động (`Sinh viên`)
  * `P04`: Hủy / Đổi lớp học phần đã đăng ký (`Sinh viên`)
  * `P05`: Theo dõi kết quả đăng ký và Thời khóa biểu cá nhân (`Sinh viên`)
  * `P06`: Theo dõi sĩ số và chốt danh sách lớp chính thức (`Cán bộ Phòng Đào tạo` / `Giảng viên` nhận danh sách)

### 3.2. Tầng trọng tâm thiết kế chi tiết (Dùng cho đặc tả UC, Lab 03 Phần B, Lab 04, API Lab 05)
* **Trọng tâm:** **Phân hệ Sinh viên** với **4 Use Case cốt lõi**:
  1. Tra cứu danh sách lớp học phần mở và số chỗ còn trống theo thời gian thực.
  2. Đăng ký lớp học phần *(kiểm tra tự động và đồng bộ thời gian thực các quy tắc `QT01`–`QT06`)*.
  3. Hủy hoặc đổi lớp học phần trong thời gian mở cổng *(`QT01`, `QT07`)*.
  4. Xem kết quả đăng ký và Thời khóa biểu cá nhân theo tuần.

### 3.3. Ngoài phạm vi (Out-of-Scope)
* Quản lý chương trình đào tạo và xây dựng cây học phần.
* Nhập điểm, tính GPA/CPA và xử lý cảnh báo học vụ.
* Thu học phí, tích hợp cổng thanh toán trực tuyến và hạch toán kế toán.
* Thuật toán xếp thời khóa biểu và phân phòng học tự động.
* Ứng dụng di động gốc (iOS/Android) và hạ tầng triển khai phân tán đa vùng (multi-region).

---

## 4. Bảy Quy tắc Nghiệp vụ Cốt lõi (`QT01`–`QT07`)

Các quy tắc sau được neo từ Lab 02 sang toàn bộ các mô hình thiết kế, hành vi và kiến trúc ở Lab 03–Lab 05:

| Mã | Tên quy tắc | Nội dung ràng buộc chuẩn |
| --- | --- | --- |
| `QT01` | Thời hạn mở cổng | Chỉ cho phép sinh viên đăng ký, hủy hoặc đổi lớp trong khoảng thời gian mở cổng của đợt đăng ký do Phòng Đào tạo thiết lập. |
| `QT02` | Điều kiện tiên quyết | Sinh viên chỉ được đăng ký lớp học phần khi đã đạt toàn bộ các học phần tiên quyết của học phần đó trong lịch sử học tập. |
| `QT03` | Giới hạn tín chỉ | Tổng số tín chỉ đăng ký hợp lệ của sinh viên trong học kỳ phải nằm trong khoảng `[minCredits, maxCredits]` theo quy chế. |
| `QT04` | Không trùng lịch học | Không cho phép sinh viên đăng ký hai lớp học phần có khung giờ học (`Thứ`, `Tiết/Kíp`, `Tuần học`) giao nhau. |
| `QT05` | Giới hạn sĩ số lớp | Sĩ số đã đăng ký của lớp học phần không được vượt quá sĩ số tối đa (`maxSlots`); thao tác kiểm tra và giữ chỗ phải thực hiện nguyên tử (atomic) để chống tranh chấp chỗ cuối. |
| `QT06` | Không trùng học phần | Trong cùng một học kỳ, sinh viên không được đăng ký đồng thời hai lớp học phần khác nhau của cùng một mã học phần. |
| `QT07` | Giải phóng chỗ & an toàn đổi lớp | Khi hủy đăng ký lớp thành công, hệ thống giải phóng ngay 1 chỗ trống về sĩ số khả dụng. Khi thực hiện đổi lớp (từ lớp A sang lớp B cùng học phần), nếu lớp B vi phạm điều kiện hoặc hết chỗ thì phải giữ nguyên đăng ký lớp A (rollback toàn vẹn). |

---

## 5. Quy ước Mã Truy vết Xuyên suốt

| Tầng mô hình | Ký hiệu mã | Phạm vi & Ghi chú |
| --- | --- | --- |
| Nhu cầu người dùng (User Needs) | `UN01`–`UN10` | `UN01–UN05`: Sinh viên; `UN06–UN08`: Cán bộ Phòng Đào tạo; `UN09–UN10`: Giảng viên / Tổng hợp |
| Nhóm vấn đề (Affinity Groups) | `G1`–`G4` | Nhóm các `UN` thành 4 cụm vấn đề chính ở Lab 01 |
| Quy trình nghiệp vụ (Business Process) | `P01`–`P06` | 6 quy trình nghiệp vụ mức tổ chức |
| Điểm nghẽn hiện trạng (Pain Points) | `PP01`–`PP05` | Gắn trực tiếp vào từng bước trong quy trình AS-IS ở Lab 02 |
| Quy tắc nghiệp vụ (Business Rules) | `QT01`–`QT07` | 7 quy tắc bất biến kiểm soát đăng ký tín chỉ |
| Yêu cầu nghiệp vụ (Business Req.) | `BR01`–`BR05` | Kết quả tổ chức cần đạt, gắn chỉ tiêu KPI ở mục 2.2 |
| Yêu cầu chức năng (Functional Req.) | `FR01`–`FR10` | Hành vi hệ thống phải đáp ứng (gắn mức ưu tiên MoSCoW) |
| Yêu cầu phi chức năng (NFR) | `NFR01`–`NFR06` | Hiệu năng, toàn vẹn đồng thời, khả dụng, dễ sử dụng, bảo mật, bảo trì |
| Business Use Case | `BUC01`–`BUC06` | Ánh xạ từ `P01`–`P06` |
| System Use Case | `UC01`–`UC10` | Tổng quan toàn hệ thống; trọng tâm đặc tả sâu 4 UC Phân hệ Sinh viên |
| Chức năng hệ thống (System Functions) | `F01`–`F14` | Cây phân rã chức năng cấp lá ($\ge 10$ chức năng) ở Lab 02 |

---

## 6. Ánh xạ giữa 5 Bài Lab và Báo cáo Cuối kỳ (Google Docs)

| Bài thực hành trong repo | Đề bài chuẩn (`docs/specs/`) | Chương tương ứng trên Báo cáo Google Docs |
| --- | --- | --- |
| [labs/lab-01/](../labs/lab-01/README.md) | [Lab01_OOAD.md](specs/Lab01_OOAD.md) | **Chương 1:** Đặt vấn đề và Xác định bài toán (BT1) |
| [labs/lab-02/](../labs/lab-02/README.md) | [Lab02_OOAD.md](specs/Lab02_OOAD.md) | **Chương 2:** Phân tích Business, Yêu cầu & Chức năng (BT2) |
| [labs/lab-03/](../labs/lab-03/README.md) | [Lab03_OOAD.md](specs/Lab03_OOAD.md) | **Chương 3:** Phân tích và Thiết kế Cấu trúc (BT3) |
| [labs/lab-04/](../labs/lab-04/README.md) | [Lab04_Behaviour_Analysis.md](specs/Lab04_Behaviour_Analysis.md) | **Chương 4:** Phân tích và Thiết kế Hành vi (BT4) |
| [labs/lab-05/](../labs/lab-05/README.md) | [Lab05_Architecture_Design.md](specs/Lab05_Architecture_Design.md) | **Chương 5:** Thiết kế Kiến trúc và Giao diện API (BT5) |

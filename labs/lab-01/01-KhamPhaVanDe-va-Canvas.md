# Lab 01 — Phần 1: Khám phá Vấn đề, Phân tích Canvas & Kế hoạch MVP

* **Đề tài:** Phân tích và Thiết kế **Hệ thống Đăng ký Tín chỉ Trực tuyến** (*Online Credit Registration System*).
* **Tài liệu chuẩn tham chiếu:** [Bối cảnh, Phạm vi và Quy ước Chuẩn](../../docs/boi-canh-va-pham-vi.md) · [Đề bài Lab 01](../../docs/specs/Lab01_OOAD.md)
* **Vai trò trong Báo cáo cuối kỳ:** Nguồn nội dung chính để biên tập thành **Chương 1. Đặt vấn đề và Xác định bài toán**.

---

## 1. Giới thiệu Hệ thống, Bối cảnh và Phạm vi Sơ bộ

Trong mô hình đào tạo theo học chế tín chỉ tại các trường đại học, sinh viên được chủ động xây dựng kế hoạch học tập và sắp xếp thời khóa biểu theo năng lực ở từng học kỳ. Tại một trường đại học quy mô khá lớn khoảng **10.000 sinh viên**, tổ chức **2 học kỳ chính và 1 học kỳ hè/năm** với khoảng **500 lớp học phần mở mỗi học kỳ chính**, quá trình chuyển đổi từ đào tạo niên chế sang học chế tín chỉ đòi hỏi sự phối hợp chặt chẽ về sĩ số lớp, lịch học, giới hạn tín chỉ và điều kiện học phần tiên quyết.

Tuy nhiên, quy trình đăng ký hiện tại vẫn xoay quanh **Phiếu đăng ký học phần (bản giấy)** kết hợp **nhập liệu và rà soát thủ công trên Excel** tại Khoa và Phòng Đào tạo. Việc công bố danh mục lớp ở dạng bảng tin hoặc file PDF/Excel tĩnh khiến sinh viên không biết số chỗ còn trống theo thời gian thực và phải tự đối chiếu lịch học, tiên quyết, tín chỉ bằng tay; còn Phòng Đào tạo mất nhiều ngày nhập hàng nghìn phiếu giấy, lọc lỗi thủ công và tổ chức thu phiếu điều chỉnh nhiều vòng.

Hướng giải quyết được xem xét là xây dựng **Hệ thống Đăng ký Tín chỉ Trực tuyến**, cho phép sinh viên tự tra cứu lớp mở theo thời gian thực, đăng ký và hủy/đổi lớp với cơ chế kiểm tra ràng buộc quy chế tự động tức thì, đồng thời giúp Phòng Đào tạo quản lý đợt đăng ký và chốt danh sách lớp chính xác.

### Bảng tóm tắt phạm vi 2 tầng *(kế thừa từ [Bối cảnh & Phạm vi](../../docs/boi-canh-va-pham-vi.md#3-phạm-vi-2-tầng-in-scope--out-of-scope))*

| Tầng phạm vi | Đối tượng & Nội dung bao phủ | Mục đích sử dụng |
| :--- | :--- | :--- |
| **Tầng 1 — Tổng quan toàn hệ thống** | **3 Tác nhân:** `Sinh viên`, `Cán bộ Phòng Đào tạo`, `Giảng viên`.<br>**6 Quy trình (`P01`–`P06`):** Mở đợt $\rightarrow$ Tra cứu lớp $\rightarrow$ Đăng ký & kiểm tra quy chế $\rightarrow$ Hủy/Đổi lớp $\rightarrow$ Theo dõi kết quả & TKB $\rightarrow$ Theo dõi sĩ số & Chốt danh sách. | Dùng cho `User Needs`, `Business Modeling`, `Use Case tổng quan`, `Domain Model`. |
| **Tầng 2 — Trọng tâm thiết kế chi tiết** | **Phân hệ Sinh viên** với **4 Use Case lõi:** Tra cứu lớp mở; Đăng ký lớp học phần (`QT01`–`QT06`); Hủy/Đổi lớp học phần (`QT01`, `QT07`); Xem kết quả & Thời khóa biểu cá nhân. | Dùng cho đặc tả UC chi tiết, Design Class & Collaboration (Lab 03), Behavioral Models (Lab 04), REST API (Lab 05). |
| **Ngoài phạm vi (Out-of-Scope)** | Xây dựng chương trình đào tạo; nhập điểm & xét cảnh báo học vụ; thu học phí & kế toán; xếp TKB/phòng tự động; ứng dụng mobile gốc; triển khai đa vùng. | Giới hạn ranh giới để mô hình thiết kế tập trung và khả thi. |

---

## 2. Các bên liên quan & 10 Nhu cầu Người dùng (`UN01`–`UN10`)

> **Khái niệm môn học:** **Nhu cầu người dùng (*User Need*)** mô tả kỳ vọng, mục tiêu và lý do mà người dùng muốn đạt được ở góc nhìn nghiệp vụ (*tập trung vào hành động/mục tiêu*), chưa phải danh sách tính năng kỹ thuật của phần mềm. Tài liệu dùng làm đầu vào trực tiếp để xác định `User Problem Statement` ở Mục 4 và `Business Requirements` ở Lab 02.

### 2.1. Các bên liên quan chính (Stakeholders)

| STT | Bên liên quan | Vai trò | Lợi ích kỳ vọng |
| :---: | :--- | :--- | :--- |
| 1 | **Sinh viên** | Người sử dụng trực tiếp chính trong các đợt đăng ký đầu kỳ và điều chỉnh. | Nắm được chỗ trống lớp mở, đăng ký/điều chỉnh lớp nhanh, nhận cảnh báo quy chế tức thì và theo dõi TKB cá nhân. |
| 2 | **Cán bộ Phòng Đào tạo** | Đơn vị tổ chức, vận hành quy chế tín chỉ và quản lý kế hoạch lớp học phần toàn trường. | Thiết lập đợt và quy tắc tập trung, cập nhật lớp mở đồng bộ, giảm tải nhập liệu Excel và chốt danh sách lớp đúng hạn. |
| 3 | **Giảng viên** | Người trực tiếp giảng dạy các lớp học phần trong học kỳ. | Nhận lịch giảng dạy và danh sách sinh viên chính thức của lớp phụ trách nhanh chóng, chính xác sau khi chốt đợt. |

### 2.2. Danh sách 10 User Needs (`UN01`–`UN10`)

Mỗi nhu cầu được phát biểu theo mẫu chuẩn POV (*Point of View*): *"Là `<người dùng>`, tôi cần `<mục tiêu>` để `<lý do>`"*:

| Mã | Người dùng | Nhu cầu (User Need) | Bối cảnh / Trở ngại hiện tại (AS-IS) |
| :---: | :--- | :--- | :--- |
| **UN01** | Sinh viên | Tôi cần tra cứu nhanh danh sách lớp học phần mở kèm lịch học, phòng học và số chỗ còn trống, để dễ dàng lên kế hoạch học tập cho học kỳ. | Danh mục lớp công bố dạng bảng tin/PDF tĩnh, không có số chỗ trống theo thời gian thực. |
| **UN02** | Sinh viên | Tôi cần tự đăng ký lớp học phần nhanh gọn mà không phải điền và xếp hàng nộp phiếu giấy, để tiết kiệm thời gian và tránh đi lại nhiều lần. | Phải ghi mã lớp vào phiếu giấy và mang nộp trực tiếp tại Khoa/Phòng Đào tạo (20–30 phút/lượt). |
| **UN03** | Sinh viên | Tôi cần biết ngay khi chọn lớp nếu lớp đã đầy, trùng lịch học, vượt giới hạn tín chỉ hoặc chưa đạt học phần tiên quyết, để kịp thời đổi sang lớp phù hợp thay vì chờ nhiều ngày mới biết bị loại. | Tự đối chiếu bằng tay dễ sai; sau 3–5 ngày lọc Excel mới biết phiếu lỗi hoặc hết chỗ (15–20% ca lỗi). |
| **UN04** | Sinh viên | Tôi cần chủ động hủy hoặc đổi lớp học phần trong thời hạn đợt đăng ký mà không làm mất lớp cũ nếu đổi không thành công, để linh hoạt sắp xếp thời khóa biểu. | Muốn điều chỉnh phải nộp phiếu bổ sung giấy vòng 2–3, mất thời gian và dễ mất chỗ lớp cũ. |
| **UN05** | Sinh viên | Tôi cần xem ngay danh sách các lớp đã đăng ký thành công, tổng số tín chỉ và thời khóa biểu dự kiến, để đối chiếu và theo dõi lịch học chính xác. | Phải chờ 3–5 ngày mới có danh sách tạm và dễ phát sinh sai lệch khi nhập tay từ phiếu giấy. |
| **UN06** | Cán bộ Phòng Đào tạo | Tôi cần thiết lập khung thời gian mở/đóng đợt, giới hạn tín chỉ và quy tắc học phần tiên quyết tập trung, để đảm bảo sinh viên đăng ký đúng quy chế đào tạo. | Quy tắc kiểm tra nằm rời rạc, cán bộ phải đối chiếu thủ công từng điều kiện trên nhiều file Excel. |
| **UN07** | Cán bộ Phòng Đào tạo | Tôi cần cập nhật danh sách lớp mở, lịch học, phòng học hoặc điều chỉnh sĩ số tối đa tại một nơi duy nhất, để thông tin được đồng bộ ngay tới toàn bộ sinh viên. | Sửa file PDF/bảng tin thủ công dễ gây lệch phiên bản giữa thông báo cũ và mới. |
| **UN08** | Cán bộ Phòng Đào tạo | Tôi cần giảm tối đa việc nhập tay từ phiếu giấy vào Excel và kiểm tra ràng buộc quy chế thủ công, để rút ngắn thời gian chốt danh sách và hạn chế sai sót dữ liệu. | Nhập và lọc thủ công ~10.000 phiếu kéo dài 3–5 ngày, gây quá tải nhân sự đầu kỳ. |
| **UN09** | Giảng viên | Tôi cần nhận lịch giảng dạy và danh sách sinh viên chính thức của các lớp phụ trách nhanh chóng, chính xác sau khi chốt đăng ký, để chủ động chuẩn bị giảng dạy. | Danh sách lớp bàn giao chậm do chờ Phòng Đào tạo xử lý xong các vòng phiếu điều chỉnh. |
| **UN10** | Cán bộ Phòng Đào tạo | Tôi cần theo dõi tình trạng lớp đầy hoặc lớp chưa đủ sĩ số tối thiểu kịp thời trong đợt đăng ký, để chủ động mở thêm chỗ, gộp/hủy lớp và chốt danh sách chính thức đúng hạn. | Chỉ biết chính xác sĩ số từng lớp sau khi thu và nhập xong toàn bộ phiếu giấy cuối đợt. |

### 2.3. Nhóm nhu cầu Affinity (`G1`–`G4`)

| Nhóm vấn đề | User Needs | Vấn đề cốt lõi |
| :--- | :---: | :--- |
| **G1. Minh bạch thông tin lớp mở & sĩ số** | `UN01`, `UN07` | Danh mục lớp phát hành dạng bảng tin/PDF tĩnh khiến sinh viên không biết chỗ trống theo thời gian thực và cán bộ khó cập nhật đồng bộ khi lịch hoặc sĩ số thay đổi. |
| **G2. Đăng ký, điều chỉnh lớp & kiểm tra quy chế** | `UN02`, `UN03`, `UN04` | Đăng ký bằng phiếu giấy và tự đối chiếu thủ công tốn thời gian, thiếu kiểm tra tức thì 4 ràng buộc (`QT02`–`QT06`), gây 15–20% phiếu lỗi/hết chỗ và phải điều chỉnh nhiều vòng. |
| **G3. Xác nhận kết quả & theo dõi lịch học/dạy** | `UN05`, `UN09` | Độ trễ 3–5 ngày nhập liệu và tổng hợp thủ công khiến sinh viên không biết sớm thời khóa biểu chắc chắn, còn giảng viên nhận danh sách lớp chính thức muộn. |
| **G4. Vận hành đợt, kiểm soát dữ liệu & chốt lớp** | `UN06`, `UN08`, `UN10` | Cán bộ Phòng Đào tạo quá tải khi nhập tay ~10.000 phiếu giấy vào Excel, rà soát điều kiện rời rạc và thiếu dữ liệu sĩ số kịp thời để điều tiết lớp. |

---

## 3. Chứng minh Nhu cầu Trọng tâm (`UN03`) — Minh họa Phương pháp

Trong 10 nhu cầu trên, nhóm chọn **`UN03`** (*biết ngay lỗi hết chỗ, trùng lịch, vượt tín chỉ, thiếu tiên quyết khi chọn lớp*) làm **nhu cầu trọng tâm ưu tiên số 1**, vì đây là nút thắt trực tiếp tạo ra tỷ lệ sai sót đầu vào (15–20%), làm phát sinh các vòng phiếu điều chỉnh và kéo dài thời gian chốt lớp của toàn trường.

> **Ghi chú minh bạch:** Toàn bộ số liệu dưới đây là **số liệu giả định minh họa phương pháp** theo [Bối cảnh & Phạm vi](../../docs/boi-canh-va-pham-vi.md#2-bộ-số-liệu-giả-định-nhất-quán) để làm cơ sở định lượng cho Canvas, Business Requirements và NFR ở các Lab sau.

### 3.1. Số liệu quan sát giả định tại một đợt đăng ký đầu kỳ (Phiếu giấy + Excel)

| Chỉ số quan sát giả định | Giá trị | Ý nghĩa phân tích |
| :--- | :--- | :--- |
| Quy mô đợt đăng ký | **~10.000 sinh viên**, **~500 lớp học phần** | Khối lượng phiếu giấy và bản ghi Excel cần đối soát mỗi học kỳ chính. |
| Thời gian sinh viên tra cứu & nộp phiếu | **20–30 phút/lượt** (thường sửa **2–3 lần**) | Thời gian dò file tĩnh, cộng tín chỉ, đối chiếu lịch và xếp hàng nộp phiếu. |
| Tỷ lệ phiếu lỗi quy chế hoặc rơi vào lớp đầy | **15–20%** (~**1.500–2.000 phiếu/đợt**) | Bao gồm trùng giờ học, lớp hết chỗ khi nhập sau, thiếu tiên quyết, vượt trần tín chỉ, ghi sai mã lớp. |
| Thời gian công bố kết quả tạm & chốt lớp | **3–5 ngày** sau khi đóng đợt | Sinh viên bị loại lớp biết kết quả muộn, nhiều lớp thay thế lúc đó cũng đã đầy. |

### 3.2. Kết quả khảo sát giả định trên 50 sinh viên

| Câu hỏi khảo sát | Kết quả giả định | Nhận xét |
| :--- | :--- | :--- |
| Anh/chị có từng bị gạch tên khỏi lớp vì hết chỗ hoặc trùng lịch/thiếu tiên quyết sau khi đã nộp phiếu giấy không? | **38/50 (76%)** trả lời *"Có"* | Khẳng định trở ngại ở `UN03` diễn ra phổ biến, không phải lỗi cá biệt. |
| Khi biết bị loại lớp sau 3–5 ngày, anh/chị có gặp khó khăn khi tìm lớp thay thế phù hợp không? | **41/50 (82%)** trả lời *"Có"* | Độ trễ phản hồi làm thu hẹp lựa chọn lớp còn chỗ ở vòng điều chỉnh. |
| Thời gian kỳ vọng để hoàn tất một lượt đăng ký hợp lệ và biết ngay kết quả là bao lâu? | **44/50 (88%)** chọn **$\le 5$ phút** | Cơ sở đặt ngưỡng KPI hoàn tất đăng ký $\le 5$ phút. |

### 3.3. Mô hình tính toán định lượng công suất xử lý của Phòng Đào tạo

Giả sử Phòng Đào tạo huy động **10 cán bộ** xử lý toàn thời gian **8 giờ/ngày** ($10 \times 480 = 4.800$ phút công/ngày) cho một đợt **10.000 phiếu giấy**, với tỷ lệ phiếu lỗi trung bình là **18%** ($1.800$ phiếu phải xử lý điều chỉnh vòng 2):

$$\text{Tổng công xử lý} = (10.000 \text{ phiếu gốc} \times 1{,}5 \text{ phút/phiếu}) + (1.800 \text{ phiếu điều chỉnh} \times 2{,}0 \text{ phút/phiếu}) = 15.000 + 3.600 = 18.600 \text{ phút công}$$

$$\text{Số ngày làm việc tối thiểu} = \frac{18.600}{4.800} \approx \mathbf{3{,}88 \text{ ngày}} \quad (\text{nằm gọn trong ngưỡng } \mathbf{3\text{–}5 \text{ ngày}})$$

**Kết luận:** Nhu cầu `UN03` có tính cấp thiết rõ ràng cả về trải nghiệm sinh viên lẫn chi phí vận hành của nhà trường; nếu loại bỏ được lỗi đầu vào xuống **$< 1\%$** nhờ kiểm tra tự động ngay tại thời điểm đăng ký, công sức chốt danh sách sẽ giảm về **$< 1$ ngày**.

---

## 4. User Problem Statement & User Problem Statement Canvas (TH1 & TH2)

> **Khái niệm môn học:** **User Problem Statement** là bản phát biểu cô đọng khoảng cách giữa trạng thái hiện tại và kết quả mong muốn của người dùng (*không chứa giải pháp*). **User Problem Statement Canvas** mở rộng phát biểu đó thành các ô có cấu trúc để kiểm chứng nguyên nhân, cách thay thế hiện tại và tác động đo được.

### 4.1. User Problem Statement *(theo công thức Slide 11 `Lab01_OOAD.md`)*

> **Sinh viên học theo học chế tín chỉ** gặp khó khăn khi **chọn và đăng ký đúng các lớp học phần phù hợp với kế hoạch học tập** trong **các đợt đăng ký đầu kỳ và điều chỉnh**, vì **phải tự tra cứu danh mục lớp tĩnh và điền phiếu giấy thủ công mà không biết số chỗ còn trống theo thời gian thực cũng như không được kiểm tra ngay các ràng buộc quy chế (trùng lịch, tiên quyết, giới hạn tín chỉ)**; điều này dẫn đến **tốn 20–30 phút mỗi lượt, có 15–20% phiếu bị lỗi hoặc rơi vào lớp hết chỗ và phải chờ 3–5 ngày mới biết để nộp lại phiếu điều chỉnh, ảnh hưởng tiến độ học tập.**

**Kiểm tra chất lượng theo Slide 21:** Xác định đúng nhóm người dùng (`Sinh viên`), nêu rõ mục tiêu & bối cảnh, mô tả trở ngại thay vì đòi hỏi tính năng (*không viết "vì chưa có web"*), có bộ số liệu giả định rõ ràng và mở đường cho nhiều phương án giải pháp.

### 4.2. User Problem Statement Canvas *(8 ô)*

| Ô Canvas | Nội dung chi tiết |
| :--- | :--- |
| **1. Who** *(Ai gặp vấn đề?)* | Sinh viên chính quy (~10.000 sinh viên) tại trường đại học mới chuyển đổi sang học chế tín chỉ, trực tiếp lập thời khóa biểu từng học kỳ. |
| **2. Context** *(Khi nào / Ở đâu?)* | Các đợt đăng ký học phần đầu kỳ và đợt điều chỉnh (2 học kỳ chính, 1 học kỳ hè; ~500 lớp mở/kỳ chính) tại văn phòng Khoa và Phòng Đào tạo. |
| **3. Goal & Problem** *(Mục tiêu & Vấn đề)* | • **Mục tiêu (`UN03`):** Chọn đúng lớp hợp lệ về lịch học, học phần tiên quyết, giới hạn tín chỉ và còn chỗ ngay khi đăng ký.<br>• **Vấn đề:** Không biết sĩ số còn trống thực tế và không được kiểm tra ràng buộc quy chế tức thì tại thời điểm chọn lớp. |
| **4. Root Cause** *(Nguyên nhân gốc)* | Danh mục lớp công bố dạng bảng tin/PDF tĩnh; thiếu dữ liệu sĩ số theo thời gian thực và thiếu cơ chế đối chiếu tự động 4 ràng buộc (`QT02`–`QT06`) trước khi tiếp nhận đăng ký. |
| **5. Current Alternatives & Shortcomings** *(Giải pháp hiện tại & Nhược điểm)* | • **Cách hiện tại:** Tự dò danh mục tĩnh, tự đối chiếu lịch/tiên quyết/tín chỉ bằng tay, điền **Phiếu đăng ký bản giấy** nộp tại Khoa/PĐT; sau 3–5 ngày xem kết quả tạm rồi nộp **Phiếu điều chỉnh giấy** vòng 2–3.<br>• **Nhược điểm:** Tốn thời gian đi lại, dễ ghi nhầm mã lớp hoặc chọn lớp đã đầy; biết kết quả muộn làm mất cơ hội chọn lớp thay thế. |
| **6. Emotional Impact** *(Tác động cảm xúc)* | Lo lắng không đăng ký đủ tín chỉ hoặc chậm tiến độ môn tiên quyết; mệt mỏi, bức xúc vì xếp hàng nộp phiếu và chờ đợi 3–5 ngày trong trạng thái không chắc chắn. |
| **7. Quantifiable Impact** *(Tác động định lượng — giả định)* | • Mất trung bình **20–30 phút/lượt** tra cứu, điền và nộp phiếu (thường sửa **2–3 lần** nếu lỗi/hết chỗ).<br>• **15–20%** phiếu bị lỗi quy chế hoặc rơi vào lớp hết chỗ (~**1.500–2.000 phiếu/đợt**).<br>• Chờ **3–5 ngày** mới có danh sách kết quả tạm. |
| **8. Assumptions & Success Criteria** *(Cơ sở giả định & Tiêu chí thành công)* | • **Cơ sở giả định:** Đợt 10.000 phiếu với ~18% lỗi phát sinh ~18.600 phút công xử lý ($\approx 3,9$ ngày với 10 cán bộ).<br>• **Tiêu chí thành công:** Hoàn tất đăng ký **$\le 5$ phút**; tỷ lệ lỗi quy chế **$< 1\%$**; **0%** vượt sĩ số tối đa; biết kết quả tức thời. |

---

## 5. Business Problem, Chuỗi Nhân quả 4 cấp & `5 Whys` (TH3)

> **Khái niệm môn học:** **Business Problem** nhìn vấn đề từ phía **tổ chức/nhà trường** (năng suất, sai sót vận hành, thời gian chốt lớp), khác với *User Problem* (trải nghiệm sinh viên). Không được viết Business Problem dưới dạng thiếu công cụ (*"chưa có phần mềm"*) hay nhầm lẫn với *Business Outcome* (kết quả mong muốn).

### 5.1. Phát biểu Business Problem theo 5 thành phần chuẩn (Slide 30–31)

| Thành phần | Nội dung |
| :--- | :--- |
| **1. Context** *(Bối cảnh)* | Trường đại học quy mô ~10.000 sinh viên mới chuyển từ đào tạo niên chế sang học chế tín chỉ, mở ~500 lớp học phần mỗi học kỳ chính. Phòng Đào tạo chịu trách nhiệm tổ chức đăng ký, kiểm soát quy chế học vụ và chốt danh sách lớp gửi Giảng viên. |
| **2. Current State** *(Hiện trạng — giả định)* | Cán bộ Phòng Đào tạo thu ~10.000 phiếu đăng ký bản giấy mỗi đợt, nhập tay vào Excel và lọc thủ công từng điều kiện (sĩ số, trùng lịch, tiên quyết, tín chỉ). Tỷ lệ phiếu sai quy chế hoặc rơi vào lớp hết chỗ chiếm **15–20%** (~1.500–2.000 phiếu), kéo theo 1–2 vòng nộp phiếu điều chỉnh; tổng công sức xử lý ~18.600 phút công ($\approx 3,9$ ngày với 10 cán bộ), đẩy thời gian chốt danh sách lên **3–5 ngày**. |
| **3. Problem** *(Vấn đề chính)* | Quy trình tiếp nhận phiếu giấy và đối soát Excel thủ công có năng suất thấp và không kiểm soát được ràng buộc học vụ ngay từ đầu vào, gây tắc nghẽn xử lý dữ liệu đầu kỳ, tỷ lệ sai sót quy chế cao và độ trễ lớn khi chốt sĩ số lớp. |
| **4. Impact** *(Tác động)* | • Quá tải nhân lực Phòng Đào tạo và văn phòng Khoa vào mỗi đầu kỳ do nhập liệu và rà soát lặp lại.<br>• Chậm bàn giao danh sách lớp chính thức cho Giảng viên (3–5 ngày), dễ phát sinh lớp vượt sĩ số hoặc thiếu sĩ số tối thiểu phải gộp/hủy sát ngày khai giảng.<br>• Giảm mức độ hài lòng của sinh viên và ảnh hưởng hiệu quả vận hành học chế tín chỉ. |
| **5. Desired State** *(Trạng thái mong muốn)* | Rút ngắn thời gian tổng hợp và chốt danh sách lớp chính thức xuống **$< 1$ ngày**, giảm tỷ lệ đăng ký vi phạm quy chế xuống **$< 1\%$**, bảo đảm **0% vượt sĩ số tối đa** và giảm tải công sức nhập liệu/rà soát lặp lại cho cán bộ Phòng Đào tạo. |

### 5.2. Chuỗi lập luận nhân quả 4 cấp (Slide 25)

```mermaid
flowchart LR
    UP["<b>1. User Problem</b><br/>SV tự tra danh mục tĩnh & nộp phiếu giấy,<br/>15–20% phiếu lỗi/hết chỗ, sửa 2–3 vòng"] --> OI["<b>2. Operational Impact</b><br/>Cán bộ PĐT nhập tay ~10.000 phiếu vào Excel<br/>& lọc lại ~1.800 phiếu (~18.600 phút ≈ 3,9 ngày)"]
    OI --> BP["<b>3. Business Problem</b><br/>Quá tải vận hành đầu kỳ, sai sót cao,<br/>chậm chốt danh sách lớp (3–5 ngày)"]
    BP --> DO["<b>4. Desired Outcome</b><br/>Lỗi quy chế < 1%, 0% vượt sĩ số,<br/>hoàn tất đăng ký ≤ 5 phút, chốt lớp < 1 ngày"]
```

### 5.3. Phân rã 3 Business Problems cụ thể & Root Cause Analysis (`5 Whys` — Slide 35)

| Mã | Current Situation | Root Cause | Business Impact |
| :--- | :--- | :--- | :--- |
| **BP1** | Chốt danh sách lớp mất 3–5 ngày sau mỗi đợt đăng ký. | Nhập tay ~10.000 phiếu giấy vào Excel và rà soát thủ công nhiều vòng. | Chậm lịch dạy cho Giảng viên; dồn ứ việc xử lý điều chỉnh sát ngày khai giảng. |
| **BP2** | 15–20% phiếu đăng ký (~1.500–2.000 phiếu) vi phạm quy chế hoặc chọn lớp đã đầy. | Không có kiểm tra tự động và không có sĩ số thời gian thực lúc sinh viên chọn lớp. | Phát sinh 2–3 vòng phiếu điều chỉnh; tăng công sức rà soát lặp lại của cán bộ. |
| **BP3** | Khó nắm chính xác số đăng ký thực tế của từng lớp trong lúc đợt đang mở. | Dữ liệu phiếu giấy nằm phân tán chờ nhập liệu tập trung sau khi đóng đợt. | Chậm quyết định mở thêm chỗ cho lớp quá tải hoặc gộp/hủy lớp thiếu sĩ số tối thiểu. |

**Phân tích `5 Whys` cho `BP1` & `BP2`:**
1. *Tại sao mất 3–5 ngày mới chốt xong danh sách lớp?* $\rightarrow$ Vì cán bộ phải nhập tay ~10.000 phiếu giấy vào Excel và xử lý lại ~1.800 phiếu lỗi/hết chỗ.
2. *Tại sao tỷ lệ phiếu lỗi cao tới 15–20%?* $\rightarrow$ Vì sinh viên ghi nhầm lớp đã hết chỗ, trùng lịch học, thiếu môn tiên quyết hoặc vượt trần tín chỉ.
3. *Tại sao sinh viên chọn các lớp không hợp lệ đó?* $\rightarrow$ Vì tại thời điểm điền phiếu họ không thấy số chỗ trống thực tế và không nhận được cảnh báo vi phạm quy chế.
4. *Tại sao không có cảnh báo và sĩ số thực tế ngay lúc đăng ký?* $\rightarrow$ Vì danh mục lớp phát hành ở dạng bảng tin/PDF tĩnh còn dữ liệu lịch học, lịch sử môn tiên quyết và sĩ số nằm rời rạc trên nhiều tệp Excel.
5. **Nguyên nhân gốc (Root Cause):** *Thiếu hệ thống dữ liệu tập trung, đồng bộ theo thời gian thực và thiếu cơ chế tự động kiểm tra ràng buộc quy chế ngay tại bước sinh viên chọn và gửi đăng ký.*

### 5.4. Chuyển tiếp sơ bộ sang Business Requirements (Slide 34 — Đầu vào cho Lab 02)

| Business Problem | Business Requirements sơ bộ (định hướng sang Lab 02) |
| :--- | :--- |
| **BP1, BP2:** Tỷ lệ lỗi cao (15–20%) và chốt lớp chậm (3–5 ngày) | • Cho phép sinh viên tự đăng ký và điều chỉnh trực tuyến để loại bỏ khâu nhập tay phiếu giấy, rút thời gian chốt lớp xuống $< 1$ ngày.<br>• Tự động kiểm tra ràng buộc quy chế (`QT01`–`QT06`) và khóa sĩ số nguyên tử để đưa lỗi quy chế xuống $< 1\%$, 0% vượt sĩ số. |
| **BP3:** Thiếu số liệu sĩ số kịp thời | • Cập nhật và hiển thị số chỗ còn trống theo thời gian thực cho cả sinh viên tra cứu lẫn cán bộ Phòng Đào tạo theo dõi điều tiết lớp. |

---

## 6. Lean UX Canvas (8 ô) & Giả thuyết Kiểm chứng (TH4)

### 6.1. Bảng Lean UX Canvas (Slide 37–39)

| Ô Canvas | Nội dung |
| :--- | :--- |
| **1. Business Problem** | Quy trình tiếp nhận phiếu giấy và rà soát Excel thủ công ở quy mô ~10.000 SV (~500 lớp/kỳ) gây tỷ lệ lỗi quy chế/hết chỗ 15–20%, quá tải cán bộ nhập liệu và kéo dài thời gian chốt danh sách lớp lên 3–5 ngày. |
| **2. Business Outcomes** *(Chỉ số đo lường)* | • Rút ngắn thời gian chốt danh sách lớp từ **3–5 ngày xuống $< 1$ ngày**.<br>• Giảm tỷ lệ đăng ký vi phạm quy chế từ **15–20% xuống $< 1\%$** và giữ **0% vượt sĩ số tối đa**.<br>• Thời gian hoàn tất đăng ký của sinh viên **$\le 5$ phút**; đạt $\ge 90\%$ sinh viên tự chốt lịch hợp lệ mà không cần nộp phiếu điều chỉnh thủ công. |
| **3. Users and Customers** | • **Sinh viên** *(người dùng chính)*: Tra cứu, đăng ký, hủy/đổi lớp và xem TKB.<br>• **Cán bộ Phòng Đào tạo** *(người vận hành / khách hàng nội bộ)*: Mở đợt, cập nhật lớp mở, theo dõi sĩ số và chốt danh sách.<br>• **Giảng viên** *(người thụ hưởng)*: Xem lịch dạy và danh sách lớp chính thức. |
| **4. User Outcomes & Benefits** | • **Sinh viên:** Thấy ngay số chỗ còn trống, nhận cảnh báo lỗi quy chế cụ thể để chọn lớp thay thế kịp thời, chủ động hủy/đổi lớp an toàn và xem ngay TKB dự kiến.<br>• **Cán bộ Phòng Đào tạo:** Không còn nhập tay phiếu giấy và lọc Excel lặp lại; chủ động điều tiết sĩ số.<br>• **Giảng viên:** Nhận danh sách lớp chính thức sớm và chính xác. |
| **5. Solution Ideas** | • Cổng web đăng ký tín chỉ hiển thị danh sách lớp mở, lịch học và số chỗ trống theo thời gian thực.<br>• Bộ kiểm tra quy chế tự động (`QT01`–`QT06`) báo lỗi cụ thể từng ràng buộc và khóa sĩ số nguyên tử khi xác nhận.<br>• Chức năng hủy/đổi lớp bảo toàn lớp cũ (`QT07`) và lưới TKB tuần cá nhân.<br>• Phân hệ quản lý đợt, cập nhật lớp mở và chốt danh sách cho Cán bộ Phòng Đào tạo. |
| **6. Hypotheses** *(Đúng mẫu Slide 37/39)* | • **H1 (Trọng tâm — kiểm chứng `UN03`):** *"Chúng tôi tin rằng **tỷ lệ đăng ký lỗi quy chế giảm xuống $< 1\%$ và thời gian chốt danh sách lớp rút xuống $< 1$ ngày** sẽ đạt được nếu **Sinh viên** đạt được **khả năng tự chốt thời khóa biểu hợp lệ trong $\le 5$ phút mà không phải chờ rà soát nhiều vòng** với **tính năng tra cứu sĩ số thời gian thực, tự động kiểm tra ràng buộc và thông báo lỗi chi tiết ngay khi chọn lớp**."*<br>• **H2 (Bổ trợ `UN04`):** *"Chúng tôi tin rằng **số lượt nộp phiếu điều chỉnh thủ công tại Phòng Đào tạo sẽ giảm mạnh** nếu **Sinh viên** đạt được **sự chủ động hủy hoặc đổi lớp an toàn trong thời gian mở cổng** với **chức năng đổi lớp giữ nguyên lớp cũ khi lớp mới lỗi/hết chỗ và hiển thị trực quan TKB tuần**."* |
| **7. What We Need to Learn First?** *(Giả định rủi ro nhất)* | • Sinh viên có hiểu rõ thông báo lỗi quy chế (trùng kíp nào, thiếu môn tiên quyết nào, vượt trần tín chỉ hay vừa hết chỗ) để tự đổi sang lớp hợp lệ trong $\le 5$ phút không?<br>• Khi xảy ra tranh chấp chỗ cuối (lúc xem còn 1 chỗ nhưng lúc bấm xác nhận đã hết), sinh viên có phân biệt rõ trạng thái thất bại với các lớp đã đăng ký thành công trong TKB hay không? |
| **8. MVP & Experiment** | Xây dựng nguyên mẫu tương tác bấm thử (clickable prototype) cho 4 luồng Phân hệ Sinh viên có cài sẵn các kịch bản trùng lịch, thiếu tiên quyết và hết chỗ phút chót; thử nghiệm với 20 sinh viên để đo tỷ lệ hoàn tất, thời gian ($\le 5$ phút), số lỗi và mức hiểu thông báo trước khi xây dựng chính thức. |

### 6.2. Phân biệt Solution – Hypothesis – MVP (Slide 43) & 6 Câu hỏi Giả định (Slide 41)

* **Solution:** Ý tưởng giải pháp (*hiển thị chỗ trống thực tế, kiểm tra ràng buộc tự động, hủy/đổi lớp an toàn*).
* **Hypothesis:** Dự đoán có thể kiểm chứng (*`H1`, `H2` ở ô 6*).
* **MVP / Experiment:** Phiên bản nguyên mẫu tối thiểu giúp kiểm chứng nhanh giả định rủi ro nhất ở ô 7 với chi phí thấp nhất.

---

## 7. Kế hoạch MVP & Thử nghiệm — Experiment Plan (TH5 — Slide 44 & 62)

### 7.1. Mục tiêu thử nghiệm & Giả định kiểm chứng
* **Mục tiêu:** Kiểm chứng giả thuyết rủi ro nhất **`H1`** — xác minh liệu sinh viên có thể tự tra cứu lớp, đọc hiểu cảnh báo vi phạm quy chế/hết chỗ và hoàn tất đăng ký thời khóa biểu hợp lệ trong $\le 5$ phút trên nguyên mẫu hay không.
* **Giới hạn kiểm chứng:** Nguyên mẫu kiểm chứng trực tiếp **khả năng sử dụng và tự xử lý lỗi** của Sinh viên; các chỉ số vận hành toàn trường (`< 1 ngày chốt lớp`, `1.500–2.000 tải đồng thời`) sẽ được kiểm chứng tiếp bằng thiết kế kiến trúc ở Lab 05 và giai đoạn thí điểm.

### 7.2. Phạm vi Nguyên mẫu MVP (Clickable Prototype)
Nguyên mẫu mô phỏng trọn vẹn **4 luồng cốt lõi của Phân hệ Sinh viên**:
1. **Tra cứu lớp học phần mở:** Lọc theo mã/tên học phần, hiển thị lịch học (`Thứ, Kíp, Tuần, Phòng`), tín chỉ và cột `Đã ĐK / Sĩ số tối đa`.
2. **Đăng ký lớp học phần kèm kiểm tra tự động:** Khi bấm `Đăng ký`, hệ thống giả lập kiểm tra `QT01`–`QT06` và trả thông báo chi tiết theo từng lỗi (VD: *"Trùng lịch Thứ 3 Kíp 1 với lớp IT3080"*, *"Chưa đạt học phần tiên quyết IT3011"*, *"Lớp đã đủ 60/60 sinh viên"*).
3. **Hủy / Đổi lớp an toàn (`QT07`):** Cho phép chọn đổi từ lớp đang giữ sang lớp mới cùng học phần; nếu lớp mới hết chỗ hoặc trùng lịch, hiển thị thông báo và giữ nguyên lớp cũ.
4. **Xem kết quả & Thời khóa biểu tuần:** Phân tách rõ bảng các lớp đã đăng ký thành công, tổng số tín chỉ hiện tại và lưới lịch theo thứ/kíp.

### 7.3. Thiết kế Kịch bản Thử nghiệm

| Thành phần | Cách thức thực hiện |
| :--- | :--- |
| **Người tham gia** | **20 sinh viên** đại học đang học theo học chế tín chỉ (chia đều sinh viên năm 1–2 và năm 3–4). |
| **Nhiệm vụ mô phỏng** | Mỗi sinh viên bắt đầu với 1 lịch sử học phần đã đạt và yêu cầu đăng ký hoàn chỉnh **5 học phần (15 tín chỉ)** trong giới hạn `[12, 24]` tín chỉ, sau đó đổi 1 lớp sang kíp học khác. |
| **Các tình huống cài sẵn** | • **Tình huống 1 (Trùng lịch `QT04`):** Lớp ưu tiên đầu tiên trùng lịch với môn bắt buộc đã đăng ký.<br>• **Tình huống 2 (Thiếu tiên quyết `QT02`):** Chọn 1 học phần tự chọn mà sinh viên chưa đạt môn tiên quyết.<br>• **Tình huống 3 (Tranh chấp slot cuối `QT05`):** Lớp hiển thị `59/60` khi tra cứu nhưng chuyển thành `60/60 (Hết chỗ)` đúng lúc bấm xác nhận, buộc sinh viên chọn lớp khác cùng học phần.<br>• **Tình huống 4 (Đổi lớp an toàn `QT07`):** Thử đổi sang 1 lớp trùng giờ (hệ thống từ chối và giữ nguyên lớp cũ), sau đó đổi sang lớp hợp lệ. |
| **Nhóm đối chiếu** | So sánh với nhóm thử nghiệm mô phỏng **phiếu giấy + file PDF danh mục tĩnh** trên cùng bộ dữ liệu môn học để đối chiếu thời gian lập phương án và tỷ lệ lỗi phát sinh. |

### 7.4. Chỉ số Đo lường & Tiêu chí Đánh giá

| Chỉ số đo | Cách đo | Ngưỡng đạt đề xuất |
| :--- | :--- | :--- |
| **Tỷ lệ hoàn tất nhiệm vụ** | Số sinh viên chốt đủ 5 học phần (15 tín chỉ) hợp lệ và thực hiện đúng thao tác đổi lớp. | **$\ge 18/20$ người ($\ge 90\%$)** |
| **Thời gian hoàn thành** | Bấm giờ từ lúc mở màn hình tra cứu đến khi chốt xong thời khóa biểu 15 tín chỉ. | **Trung bình $\le 5$ phút** |
| **Độ chính xác quy chế** | Số ca chốt nhầm lớp trùng lịch, thiếu tiên quyết hoặc vượt sĩ số trên nguyên mẫu. | **0 ca xác nhận sai** (so với tỷ lệ lỗi ở nhóm mô phỏng phiếu giấy) |
| **Mức độ hiểu thông báo lỗi & trạng thái** | Phỏng vấn nhanh sau thử nghiệm: sinh viên chỉ đúng lý do bị từ chối ở 3 tình huống và giải thích đúng lớp nào đang được giữ sau thao tác đổi lớp lỗi. | **$\ge 18/20$ người ($\ge 90\%$)** trả lời đúng hoàn toàn |

### 7.5. Kế hoạch Điều chỉnh sau Thử nghiệm

* **Nếu đạt cả 4 ngưỡng tiêu chí:** Giữ nguyên cấu trúc luồng tương tác và câu thông báo lỗi làm chuẩn đặc tả yêu cầu (`FR`, `NFR`, `Use Case`) ở Lab 02 và thiết kế giao diện ở Lab 05.
* **Nếu chưa đạt ở bước nào:** Phân loại theo 3 nhóm vướng mắc — *(a)* khó lọc/so sánh lịch khi tra cứu; *(b)* thông báo lỗi quy chế chưa chỉ rõ mã lớp/mã môn vi phạm; *(c)* nhầm lẫn trạng thái giữa lớp đang giữ và lớp mới khi đổi lớp — để chỉnh sửa lại nguyên mẫu và thử nghiệm vòng 2 trước khi đặc tả chi tiết.

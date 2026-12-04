# Lab 01 — Phần 2: System Request & Problem Discovery Report

* **Đề tài:** Phân tích và Thiết kế **Hệ thống Đăng ký Tín chỉ Trực tuyến** (*Online Credit Registration System*).
* **Tài liệu chuẩn tham chiếu:** [Bối cảnh, Phạm vi và Quy ước Chuẩn](../../docs/boi-canh-va-pham-vi.md) · [Đề bài Lab 01](../../docs/specs/Lab01_OOAD.md) · [Phần 1: Khám phá Vấn đề & Canvas](01-KhamPhaVanDe-va-Canvas.md)

---

## Phần I — System Request (Đề xuất Khởi động Hệ thống — 11 mục chuẩn)

> **Khái niệm môn học:** **System Request** (*Slide 46–51*) là văn bản chính thức đề xuất khởi động dự án phần mềm ở giai đoạn lập kế hoạch (*Planning Phase*), làm rõ nhà tài trợ, bài toán nghiệp vụ, mục tiêu, giá trị kỳ vọng, yêu cầu cấp cao, ràng buộc, tính khả thi và rủi ro để ban lãnh đạo quyết định phê duyệt triển khai.

### 1. Project Title
**Hệ thống Đăng ký Tín chỉ Trực tuyến** (*Online Credit Registration System*) — trọng tâm thiết kế chi tiết cho **Phân hệ Sinh viên**.

### 2. Project Sponsor / Requestor
**Phòng Đào tạo Đại học** (đại diện cho Ban Giám hiệu trong công tác tổ chức kế hoạch học tập, quản lý quy chế tín chỉ và điều phối danh sách lớp học phần toàn trường).

### 3. Business Need / Problem Statement
Tại trường đại học quy mô ~10.000 sinh viên mới chuyển đổi từ đào tạo niên chế sang học chế tín chỉ (~500 lớp học phần mở mỗi học kỳ chính), quy trình đăng ký hiện tại vẫn sử dụng **Phiếu đăng ký học phần (bản giấy)** kết hợp **nhập liệu và rà soát thủ công trên Excel**. Việc thiếu thông tin số chỗ còn trống theo thời gian thực và thiếu kiểm tra tự động các ràng buộc quy chế (trùng lịch học, học phần tiên quyết, giới hạn tín chỉ, sĩ số tối đa) khiến sinh viên mất 20–30 phút/lượt và phát sinh **15–20% phiếu lỗi/hết chỗ** (~1.500–2.000 phiếu/đợt). Hậu quả là cán bộ Phòng Đào tạo phải xử lý nhiều vòng phiếu điều chỉnh (~18.600 phút công với 10 cán bộ) và kéo dài thời gian chốt danh sách lớp lên **3–5 ngày**, làm chậm lịch giảng dạy của Giảng viên. *(Số liệu giả định minh họa phương pháp).*

### 4. Project Vision / Goals
Xây dựng cổng đăng ký tín chỉ trực tuyến đồng bộ thời gian thực nhằm đạt các mục tiêu định lượng sau:
* Giảm thời gian sinh viên hoàn tất một lượt đăng ký hợp lệ từ **20–30 phút xuống $\le 5$ phút**.
* Giảm tỷ lệ đăng ký vi phạm quy chế từ **15–20% xuống $< 1\%$**, đồng thời đạt **0% ca vượt quá sĩ số tối đa** (`maxSlots`) khi có tranh chấp chỗ cuối.
* Rút ngắn thời gian tổng hợp và chốt danh sách lớp chính thức từ **3–5 ngày xuống $< 1$ ngày** sau khi đóng đợt.
* Đảm bảo hệ thống phản hồi tra cứu **$\le 2$ giây**, kiểm tra quy chế & xác nhận đăng ký **$\le 3$ giây** và đạt độ sẵn sàng **$\ge 99\%$** trong các khung giờ mở cổng cao điểm (1.500–2.000 người dùng đồng thời).

### 5. Business Benefits
* **Lợi ích vận hành:** Loại bỏ khâu nhập tay ~10.000 phiếu giấy vào Excel và rà soát lặp lại; tiết kiệm hàng trăm giờ công lao động của cán bộ Phòng Đào tạo và văn phòng Khoa mỗi học kỳ; rút thời gian chốt lớp xuống $< 1$ ngày.
* **Lợi ích chất lượng & trải nghiệm:** Sinh viên chủ động xem sĩ số thực tế, nhận cảnh báo lỗi quy chế tức thì và hủy/đổi lớp an toàn; Phòng Đào tạo xuất và bàn giao danh sách lớp chính thức ngoại tuyến cho giảng viên sớm và chính xác; chấm dứt tình trạng lớp vượt sĩ số tối đa.
* **Lợi ích chiến lược:** Chuẩn hóa dữ liệu đào tạo tín chỉ tập trung, giúp Phòng Đào tạo nắm bắt nhu cầu học phần theo thời gian thực để điều tiết mở thêm lớp hoặc gộp/hủy lớp vắng kịp thời.

### 6. High-level Requirements
* **Tầng tổng quan toàn hệ thống:**
  * Hỗ trợ 2 tác nhân tương tác chính: `Sinh viên`, `Cán bộ Phòng Đào tạo` (phân hệ đăng nhập/tra cứu trực tuyến riêng cho giảng viên nằm ngoài phạm vi; danh sách lớp chính thức được kết xuất ngoại tuyến sau khi chốt đợt).
  * Hỗ trợ `Cán bộ Phòng Đào tạo` thiết lập đợt đăng ký (thời gian mở/đóng, giới hạn tín chỉ), cập nhật danh sách lớp học phần mở, theo dõi sĩ số, chốt danh sách chỉ đọc và xuất tệp danh sách bàn giao cho giảng viên (`P01`, `P06`).
* **Tầng thiết kế trọng tâm — Phân hệ Sinh viên:**
  * Cho phép tra cứu và lọc danh sách lớp học phần mở kèm lịch học, giảng viên, phòng học và số chỗ trống thời gian thực (`P02`).
  * Cho phép đăng ký lớp học phần kèm kiểm tra tự động tức thì 6 quy tắc `QT01`–`QT06` và giữ chỗ nguyên tử (`P03`).
  * Cho phép hủy hoặc đổi lớp học phần trong thời gian mở cổng theo quy tắc `QT07` (giải phóng ngay chỗ trống khi hủy; giữ nguyên lớp cũ nếu đổi lớp thất bại) (`P04`).
  * Hiển thị kết quả đăng ký, tổng số tín chỉ và Thời khóa biểu cá nhân theo lưới tuần (`P05`).

### 7. Constraints / Assumptions
* **Phạm vi giới hạn:** Thiết kế chuyên sâu tập trung vào **Phân hệ Sinh viên** trên nền tảng **Web**; các phân hệ đăng nhập riêng cho Giảng viên, xây dựng CTĐT, nhập điểm/xét học vụ, thanh toán học phí, xếp TKB tự động và ứng dụng mobile nằm ngoài phạm vi giai đoạn này.
* **Ràng buộc tải & kỹ thuật:** Hệ thống phải chịu tải cao điểm giả định **1.500–2.000 sinh viên truy cập đồng thời** trên tổng quy mô ~10.000 sinh viên và ~500 lớp mở/kỳ.
* **Giả định đầu vào:** Dữ liệu danh mục học phần, quy tắc tiên quyết, lịch sử học tập đã đạt và khung thời khóa biểu các lớp mở đã được chuẩn hóa ở dạng điện tử trước khi mở đợt đăng ký.
* **Thời hạn & Nguồn lực học thuật:** Hoàn thành bộ hồ sơ phân tích, thiết kế (Lab 01–Lab 05, sơ đồ UML và đặc tả REST API) trong khuôn khổ học kỳ môn `IT3120` (14–16 tuần) bởi nhóm sinh viên thực hiện.

### 8. Feasibility Assessment (Đánh giá tính khả thi)

| Chiều đánh giá | Mức độ & Luận giải tóm tắt |
| :--- | :--- |
| **Technical Feasibility** *(Kỹ thuật)* | **Khả thi cao.** Kiến trúc Web phân lớp kết hợp cơ sở dữ liệu quan hệ có giao dịch ACID (khóa dòng `SELECT ... FOR UPDATE` hoặc điều kiện cập nhật nguyên tử cho `QT05`) và bộ nhớ đệm (cache) danh mục lớp mở là công nghệ trưởng thành, xử lý tốt mức tải 1.500–2.000 người dùng đồng thời. |
| **Economic Feasibility** *(Kinh tế)* | **Khả thi cao.** Dự án cắt giảm trực tiếp chi phí in ấn hàng chục nghìn phiếu giấy, chi phí tăng ca nhập liệu và rà soát Excel cho ~10 cán bộ trong 3–5 ngày mỗi kỳ, mang lại hiệu quả dài hạn vượt chi phí đầu tư xây dựng phần mềm web. |
| **Operational Feasibility** *(Vận hành)* | **Khả thi.** Sinh viên đại học đã quen thao tác trình duyệt web; Phòng Đào tạo giảm mạnh áp lực xử lý thủ công và giữ nguyên thẩm quyền cấu hình đợt, điều tiết sĩ số và chốt lớp nên mức độ đồng thuận cao. |
| **Schedule Feasibility** *(Tiến độ)* | **Khả thi.** Chia phạm vi 2 tầng (tổng quan toàn hệ thống, đặc tả sâu Phân hệ Sinh viên) cho phép hoàn thiện trọn vẹn hồ sơ phân tích – thiết kế đúng tiến độ 5 bài Lab trong học kỳ. |

### 9. Expected Deliverables
1. Hồ sơ Khám phá Vấn đề (`Lab 01`): `User Needs`, `Problem Statement & Canvas`, `Business Problem`, `Lean UX Canvas`, `MVP Experiment Plan`, `System Request`, `Problem Discovery Report`.
2. Hồ sơ Nghiệp vụ, Yêu cầu & Chức năng (`Lab 02`): `AS-IS / Pain Points / TO-BE`, `BPMN`, `QT01–QT08`, `BR/FR/NFR`, `Use Case Model`, `Functional Decomposition`, `Traceability Matrix`.
3. Hồ sơ Phân tích & Thiết kế Cấu trúc (`Lab 03`): `Domain Model`, `Analysis Class & Object Diagram`, `Design Class Diagram (BCE)`, `CRC`, `Collaboration & Self-Review`.
4. Hồ sơ Phân tích Hành vi (`Lab 04`): `Use Case Scenario`, `Sequence`, `Communication`, `Activity`, `State Machine` & `Method Design`.
5. Hồ sơ Thiết kế Kiến trúc & Giao diện API (`Lab 05`) cùng Báo cáo tổng hợp cuối kỳ.

### 10. Risks & Mitigation Strategies

| Rủi ro chính | Mức độ | Biện pháp giảm thiểu |
| :--- | :---: | :--- |
| **Tranh chấp chỗ cuối (`Race Condition`):** Nhiều sinh viên bấm đăng ký vào 1 lớp chỉ còn 1 chỗ cùng lúc dẫn đến vượt `maxSlots`. | **Cao** | Áp dụng khóa giao dịch nguyên tử ở tầng dữ liệu (`QT05`), kiểm tra `current_enrolled < max_slots` ngay trong transaction và trả thông báo rõ ràng cho người chậm hơn. |
| **Nghẽn cổ chai giờ mở cổng:** 1.500–2.000 sinh viên truy cập đồng thời gây chậm truy vấn danh sách lớp. | **Cao** | Tách luồng đọc danh mục lớp mở (sử dụng cache/index tối ưu để đạt $\le 2$ giây) khỏi luồng ghi đăng ký; xem xét chia khung giờ mở cổng theo khóa nếu cần. |
| **Dữ liệu tiên quyết hoặc lịch học đầu vào chưa đồng bộ:** Lỗi dữ liệu nguồn khiến hệ thống chặn nhầm sinh viên đủ điều kiện. | **Trung bình** | Rà soát, chuẩn hóa dữ liệu danh mục và bảng điểm trước khi mở cổng (`P01`); cung cấp cơ chế kiểm thử kịch bản trước đợt chính. |
| **Sinh viên chưa quen thao tác khi mới chuyển từ phiếu giấy:** Dễ lúng túng khi gặp thông báo từ chối hoặc đổi lớp. | **Thấp** | Kiểm chứng giao diện và câu thông báo lỗi qua nguyên mẫu MVP (20 sinh viên) trước khi triển khai; hiển thị hướng dẫn trực quan ngay trên màn hình. |

### 11. Approval / Signature
* **Trạng thái tài liệu:** Bản đề xuất học thuật phục vụ đồ án môn `IT3120`.
* **Đơn vị đề xuất:** Nhóm thực hiện đề tài IT3120.
* **Phê duyệt (Sponsor):** *[Chờ xác nhận của Đại diện Phòng Đào tạo / Giảng viên hướng dẫn]* — **Ngày:** `2026-12-02`.

---

## Phần II — Problem Discovery Report (Báo cáo Khám phá Vấn đề — 5 phần & Slide 54)

### 1. Executive Summary *(The Big Takeaway)*
Tại trường đại học giả định quy mô ~10.000 sinh viên (~500 lớp mở/kỳ) mới chuyển đổi sang học chế tín chỉ, quy trình đăng ký bằng **Phiếu giấy kết hợp nhập liệu và rà soát Excel thủ công** đang tạo ra điểm nghẽn nghiêm trọng ở cả hai phía: sinh viên tốn 20–30 phút/lượt nhưng vẫn đối mặt tỷ lệ **15–20% phiếu lỗi quy chế hoặc rơi vào lớp hết chỗ**, còn Phòng Đào tạo mất **3–5 ngày** để nhập tay và đối soát nhiều vòng. Nhu cầu trọng tâm **`UN03`** (*biết ngay lỗi hết chỗ, trùng lịch, thiếu tiên quyết, vượt tín chỉ khi chọn lớp*) cho thấy gốc rễ vấn đề nằm ở **thiếu thông tin sĩ số thời gian thực và thiếu cơ chế kiểm tra quy chế tự động tại thời điểm đăng ký**. Nhóm đề xuất kiểm chứng giải pháp qua nguyên mẫu web **Hệ thống Đăng ký Tín chỉ Trực tuyến** (trọng tâm Phân hệ Sinh viên) với mục tiêu đưa thời gian đăng ký về **$\le 5$ phút**, lỗi quy chế **$< 1\%$**, **0% vượt sĩ số** và thời gian chốt lớp **$< 1$ ngày**.

### 2. Problem Statement *(User-Centric Anchor)*
> **Sinh viên học theo học chế tín chỉ** gặp khó khăn khi **chọn và đăng ký đúng các lớp học phần phù hợp với kế hoạch học tập** trong **các đợt đăng ký đầu kỳ và điều chỉnh**, vì **phải tự tra cứu danh mục lớp tĩnh và điền phiếu giấy thủ công mà không biết số chỗ còn trống theo thời gian thực cũng như không được kiểm tra ngay các ràng buộc quy chế (trùng lịch, tiên quyết, giới hạn tín chỉ)**; điều này dẫn đến **tốn 20–30 phút mỗi lượt, có 15–20% phiếu bị lỗi hoặc rơi vào lớp hết chỗ và phải chờ 3–5 ngày mới biết để nộp lại phiếu điều chỉnh, ảnh hưởng tiến độ học tập.**

*(Chi tiết cấu trúc 8 ô xem tại [User Problem Statement Canvas](01-KhamPhaVanDe-va-Canvas.md#42-user-problem-statement-canvas-8-ô)).*

### 3. Background & Context *(The Business "Why")*
Việc chuyển đổi từ đào tạo niên chế (đăng ký cố định theo lớp hành chính) sang học chế tín chỉ trao quyền tự chủ thời khóa biểu cho ~10.000 sinh viên trên ~500 lớp học phần mở mỗi học kỳ chính. Khi khối lượng tổ hợp lựa chọn tăng mạnh nhưng hạ tầng quản lý vẫn dựa vào **6 bước thủ công** (công bố PDF tĩnh $\rightarrow$ SV tự dò & nộp phiếu giấy $\rightarrow$ cán bộ nhập Excel & rà 4 điều kiện $\rightarrow$ trả kết quả tạm sau 3–5 ngày $\rightarrow$ thu phiếu điều chỉnh vòng 2–3), Phòng Đào tạo phải gánh ~18.600 phút công xử lý mỗi đợt ($\approx 3,9$ ngày làm việc với 10 cán bộ). Không chỉ tốn nhân lực đầu kỳ và làm chậm danh sách lớp của Giảng viên, quy trình thủ công còn khiến nhà trường thiếu dữ liệu sĩ số kịp thời để mở thêm lớp hoặc hủy lớp không đủ sĩ số tối thiểu.

### 4. Research Methodology & Inputs *(Data Origins)*
Để bảo đảm tính nhất quán và minh bạch phương pháp học thuật OOAD, tài liệu kết hợp ba nguồn đầu vào:
1. **Quy trình nghiệp vụ tham chiếu học chế tín chỉ đại học:** Chuẩn hóa 8 quy tắc bất biến `QT01`–`QT08` (thời hạn cổng, tiên quyết, giới hạn tín chỉ, trùng lịch, sĩ số tối đa, trùng học phần, an toàn hủy/đổi lớp, khóa chỉ đọc sau khi chốt danh sách).
2. **Bộ dữ liệu giả định minh họa phương pháp** *(đã khóa chuẩn tại [Bối cảnh & Phạm vi](../../docs/boi-canh-va-pham-vi.md))*: Số liệu quan sát đợt đăng ký phiếu giấy (10.000 phiếu, 20–30 phút/lượt, 15–20% lỗi, 3–5 ngày chốt), khảo sát giả định 50 sinh viên và mô hình tính công suất xử lý 10 cán bộ Phòng Đào tạo (18.600 phút công).
3. **Kế hoạch kiểm chứng thực nghiệm (`Experiment Plan`):** Thử nghiệm nguyên mẫu tương tác với 20 sinh viên qua 4 kịch bản thực tế (trùng lịch, thiếu tiên quyết, hết slot cuối, đổi lớp an toàn) để đo thời gian hoàn tất, tỷ lệ thành công và mức độ hiểu lỗi trước khi bước vào thiết kế chi tiết.

### 5. Key Insights & User Friction Points
Tổng hợp từ 4 nhóm Affinity `G1`–`G4` và phân tích `5 Whys`:
1. **Độ trễ thông tin là nguyên nhân kích hoạt lỗi dây chuyền (`G1`, `G2`):** Việc thiếu số chỗ trống thực tế tại thời điểm chọn lớp làm sinh viên chọn vào lớp sắp đầy rồi bị gạch tên sau 3–5 ngày, biến vòng điều chỉnh thành cuộc đua bị động.
2. **Sinh viên không tự kiểm soát được ma trận 4 ràng buộc quy chế (`G2`):** Khi số lượng môn tiên quyết và khung giờ kíp học tăng, việc kiểm tra bằng mắt trên file PDF tĩnh dễ sai sót (15–20% phiếu lỗi), dẫn tới lãng phí công sức cho cả sinh viên lẫn cán bộ nhập liệu.
3. **Nút thắt nhập tay Excel khuếch đại chi phí vận hành (`G4`):** Mọi lỗi ở khâu nộp phiếu giấy của sinh viên đều dồn thành khối lượng nhập lại và lọc thủ công ở Phòng Đào tạo, tạo độ trễ 3–5 ngày trước khi có Thời khóa biểu chính thức (`G3`) và chốt danh sách lớp.
4. **Rủi ro mất chỗ khi đổi lớp cần được thiết kế bảo vệ (`UN04`, `QT07`):** Sinh viên rất ngại đổi lớp nếu việc hủy lớp cũ trước khi giữ được lớp mới có thể khiến họ mất cả hai chỗ.

---

### Trả lời 4 Câu hỏi Phản biện (Slide 54 — `Lab01_OOAD.md`)

1. **Nhu cầu nào là quan trọng nhất đối với người dùng mục tiêu?**
   * Với **Sinh viên**, **`UN03`** (*biết ngay lỗi hết chỗ, trùng lịch, vượt tín chỉ, thiếu tiên quyết khi chọn lớp*) là nhu cầu quan trọng nhất vì nó quyết định trực tiếp tính hợp lệ của kết quả đăng ký; nếu không giải quyết `UN03`, việc làm giao diện đẹp hay bỏ phiếu giấy vẫn sẽ tạo ra 15–20% lượt đăng ký lỗi phải làm lại.
2. **Nhóm có bằng chứng về nguyên nhân hay chỉ đang suy đoán?**
   * Trong phạm vi bài tập môn học, nhóm sử dụng **bộ số liệu giả định có cấu trúc minh họa phương pháp** (ghi chú minh bạch và khóa nhất quán ở [boi-canh-va-pham-vi.md](../../docs/boi-canh-va-pham-vi.md)) kết hợp tính toán định lượng công suất xử lý (18.600 phút công $\approx 3,9$ ngày). Khi áp dụng vào môi trường triển khai thật của một trường cụ thể, nhóm đã thiết kế sẵn phương pháp thu thập bằng chứng kiểm chứng gồm đo nhật ký phiếu lỗi theo từng nguyên nhân (`QT02`–`QT06`), bấm giờ xử lý của cán bộ và thử nghiệm nguyên mẫu MVP với 20 sinh viên.
3. **Vấn đề có thể xảy ra ngay cả khi đã có hệ thống đăng ký trực tuyến không?**
   * **Có thể xảy ra** nếu hệ thống trực tuyến thiết kế kém ở 3 điểm: *(i)* không khóa giao dịch nguyên tử khi nhiều sinh viên cùng bấm chốt slot cuối (`QT05`) dẫn tới vượt sĩ số hoặc báo lỗi mơ hồ; *(ii)* hệ thống chỉ kiểm tra quy chế ở bước chốt cuối hoặc xử lý theo lô cuối ngày thay vì cảnh báo tức thì; *(iii)* tổng số chỗ mở của một học phần bắt buộc ít hơn nhu cầu thực tế của sinh viên (vấn đề năng lực mở lớp của Phòng Đào tạo, không chỉ là phần mềm).
4. **Có cách nào giải quyết vấn đề mà không cần phát triển phần mềm mới không?**
   * Ở cấp quy trình, nhà trường có thể giảm phần nào nghẽn cổ chai bằng cách: *khảo sát nhu cầu trước để mở đủ lớp*, *phân chia lịch nộp phiếu theo từng khóa/khoa* để giảm ùn tắc quầy tiếp nhận, hoặc *dùng Google Form kết hợp công thức/macro Excel* để lọc trùng giờ nhanh hơn nhập tay hoàn toàn. Tuy nhiên, các biện pháp thủ công/bán thủ công đó **không thể cập nhật số chỗ còn trống theo thời gian thực** cho hàng nghìn sinh viên cùng lúc, **không thể chặn tranh chấp chỗ cuối nguyên tử** và **không thể phản hồi lỗi tiên quyết/tín chỉ ngay trong $\le 3$ giây**, nên xây dựng hệ thống trực tuyến vẫn là giải pháp căn cơ cần thiết.

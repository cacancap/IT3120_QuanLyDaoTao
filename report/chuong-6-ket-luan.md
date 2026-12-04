# Chương 6 — Kết luận và Hướng phát triển

* **Thành viên phụ trách:** **TV2** *(Nhánh GitHub: `feat/tv2-lab04-activity-state`)*
* **Nguồn đối chiếu KPI:** [Bối cảnh, Phạm vi & Quy ước Chuẩn](../docs/boi-canh-va-pham-vi.md#22-chỉ-tiêu-mục-tiêu-xuyên-suốt-kpi--lean-ux--br--nfr--lab-05) · [Khung Báo cáo Cuối kỳ](report-outline.md)
* **Ánh xạ Báo cáo:** Nguồn trực tiếp cho **Chương 6** trong Báo cáo Cuối kỳ.

---

## 6.1. Kết quả đạt được đối chiếu KPI Chương 1

> **Hướng dẫn điền (TV2):** Tổng hợp mức độ đáp ứng của bản thiết kế qua 5 bài Lab (`Lab 01`–`Lab 05`) đối chiếu trực tiếp với bộ số liệu giả định nhất quán từ Chương 1.

| Nhóm chỉ tiêu | Hiện trạng AS-IS *(giả định)* | Mục tiêu KPI (Chương 1) | Cơ chế thiết kế đáp ứng (Lab 02 – Lab 05) |
| :--- | :--- | :--- | :--- |
| **Thời gian hoàn tất một lượt đăng ký** | Trung bình **20–30 phút/lượt** (phiếu giấy, chỉnh 2–3 vòng) | **$\le 5$ phút** | *(TODO: Tra cứu lớp mở thời gian thực `UC01`, đăng ký & xem TKB tức thì `UC02`, `UC05`.)* |
| **Tỷ lệ lỗi quy chế** | **15–20%** phiếu vi phạm | **$< 1\%$** | *(TODO: Bộ lọc tự động `RuleValidationService` + 6 `IRegistrationRule` cho `QT01`–`QT06`.)* |
| **Toàn vẹn sĩ số lớp học phần** | Hay vượt sĩ số do chốt chậm trên Excel | **0%** vượt `maxSlots` | *(TODO: Cập nhật nguyên tử `atomicIncrementEnrollment()` `WHERE enrolled_count < max_slots` & giao dịch ACID `QT05`, `QT07`.)* |
| **Thời gian phản hồi hệ thống** | Không hỗ trợ trực tuyến | Tra cứu **$\le 2$ giây**; Xác nhận **$\le 3$ giây** | *(TODO: Chỉ mục CSDL, truy vấn thống kê qua Read Replica, Connection Pool ở Lab 05.)* |
| **Thời gian chốt danh sách lớp chính thức** | **3–5 ngày** sau đóng đợt | **$< 1$ ngày** | *(TODO: Tự động tổng hợp lớp thiếu sĩ số và khóa `FINALIZED` xuất danh sách qua `RosterAndReportService` `UC08`–`UC09`.)* |
| **Độ sẵn sàng giờ cao điểm** | Quá tải thủ công giờ nộp phiếu | **$\ge 99\%$** uptime (1.500–2.000 CCU) | *(TODO: Nginx Reverse Proxy, App Server Connection Pool & tách luồng đọc/báo cáo trong Kiến trúc triển khai Lab 05.)* |

---

## 6.2. Hạn chế và Hướng phát triển

> **Hướng dẫn điền (TV2):** Liên hệ trực tiếp với mục **Ngoài phạm vi (`Out-of-Scope`)** trong `docs/boi-canh-va-pham-vi.md` để nêu hạn chế có chủ đích và lộ trình mở rộng tiếp theo.

### Hạn chế hiện tại (thuộc phạm vi môn học OOAD)
* *(TODO: Chưa xây dựng phân hệ đăng nhập và thao tác trực tiếp cho `Giảng viên` — hiện mới dừng ở xuất danh sách lớp bàn giao ngoại tuyến sau `P06`/`QT08`.)*
* *(TODO: Chưa tích hợp tính học phí tự động, cổng thanh toán trực tuyến và xếp phòng/TKB tự động.)*
* *(TODO: Triển khai ở mức Modular Monolith một vùng, chưa thiết kế hàng đợi chờ lớp tự động (Waitlist) hay cụm đa vùng.)*

### Hướng mở rộng trong tương lai
1. *(TODO: Bổ sung phân hệ dành cho Giảng viên và Cố vấn học tập bằng cách kế thừa `User`, tận dụng tính đa hình đã thiết kế ở Lab 03.)*
2. *(TODO: Tích hợp cơ chế Hàng đợi đăng ký (Waitlist / Queue) khi lớp đầy ở giờ cao điểm 1.500–2.000 CCU.)*
3. *(TODO: Tích hợp phân hệ Học phí & Kế hoạch đào tạo thông qua Event Bus / API Gateway nhờ cấu trúc Modular Monolith và Strategy Pattern `NFR06`.)*

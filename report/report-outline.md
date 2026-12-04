# Khung Tổng hợp & Ánh xạ Báo cáo Cuối kỳ — IT3120

Tài liệu này dùng để đồng bộ nội dung đã hoàn thiện từ `labs/lab-01/` … `labs/lab-05/` và `renders/` sang **Báo cáo cuối kỳ trên Google Docs**.

* **Tài liệu Google Docs chính thức của nhóm:** [báo cáo - Google Docs](https://docs.google.com/document/d/1ujy_xP0gYEthWZowK3cPXdjXhvWOyJdSzGeAK5ViKpM/edit?tab=t.eaq0qd5i4vu9)
* **Document ID:** `1ujy_xP0gYEthWZowK3cPXdjXhvWOyJdSzGeAK5ViKpM`
* **Tài liệu nguồn chuẩn:** [docs/boi-canh-va-pham-vi.md](../docs/boi-canh-va-pham-vi.md)

---

## 1. Bảng ánh xạ 5 Bài Lab $\leftrightarrow$ Các Chương Báo cáo

| Chương trên Google Docs | Nguồn nội dung từ Repo | Đầu ra trọng tâm đưa vào Báo cáo |
| :--- | :--- | :--- |
| **Chương 1. Đặt vấn đề và Xác định bài toán** *(BT1)* | [labs/lab-01/](../labs/lab-01/README.md) | 1.1 Giới thiệu hệ thống (3 đoạn + hình minh họa); 1.2 Stakeholders & `UN01–UN08` + Affinity `G1–G4`; 1.3 Minh họa chứng minh 1 UN trọng tâm + `User Problem Canvas` + `User Problem Statement`; 1.4 `Business Problem` & `Lean UX Canvas`; 1.5 Mục tiêu, Phạm vi 2 tầng & Môi trường vận hành. |
| **Chương 2. Phân tích Business, Yêu cầu và Chức năng** *(BT2)* | [labs/lab-02/](../labs/lab-02/README.md) & `renders/lab-02/` | 2.1 Process `P01–P06` + `AS-IS` (2 làn) / `Pain Points` / `TO-BE` + BPMN Swimlane + Luồng ngoại lệ + `QT01–QT08`; 2.2 `BR01–BR05`, `FR01–FR11` (MoSCoW), Mapping `BR–FR`, `NFR01–NFR07`; 2.3 Cây phân rã chức năng (`F01–F12`), Biểu đồ Use Case tổng quan (2 Primary Actors), Danh sách `UC01–UC09` & Đặc tả chi tiết 4 UC đại diện (`UC02`, `UC04`, `UC07`, `UC09`), Ma trận truy vết. |
| **Chương 3. Phân tích và Thiết kế Cấu trúc** *(BT3)* | [labs/lab-03/](../labs/lab-03/README.md) & `renders/lab-03/` | 3.1 Noun/Verb Extraction, Domain Model, Data Dictionary & Multiplicity; 3.2 Analysis Class Diagram & Object Diagram; 3.3 Design Class Diagram (BCE + Repository), Bảng CRC, Đặc tả thuộc tính/phương thức, Bảng cộng tác lớp & Tự đánh giá thiết kế *(có thể bổ sung ERD ở bước hoàn thiện báo cáo nếu giảng viên yêu cầu)*. |
| **Chương 4. Phân tích và Thiết kế Hành vi** *(BT4)* | [labs/lab-04/](../labs/lab-04/README.md) & `renders/lab-04/` | 4.1 Use Case Scenario; 4.2 Activity Diagram (Swimlanes); 4.3 Sequence Diagram & Communication Diagram (kèm bảng đối chiếu Message–Operation); 4.4 State Machine Diagram (`ClassSection` / `Registration`) & State Transition Table; 4.5 Method Design. |
| **Chương 5. Thiết kế Kiến trúc và Giao diện API** *(BT5)* | [labs/lab-05/](../labs/lab-05/README.md) & `renders/lab-05/` | 5.1 Quality Attributes & Architectural Implications; 5.2 Kiến trúc phân lớp, EA View, Components, Dependency & Mapping Matrices; 5.3 Package & Deployment Diagram; 5.4 Thiết kế REST API (quy ước, danh sách endpoint, đặc tả JSON, mã lỗi HTTP) cho 4 UC Phân hệ Sinh viên. |
| **Chương 6. Kết luận và Hướng phát triển** | [report/chuong-6-ket-luan.md](chuong-6-ket-luan.md) & Tổng hợp từ Ch.1–Ch.5 | 6.1 Kết quả đạt được đối chiếu KPI ở Chương 1; 6.2 Hạn chế & Hướng mở rộng (phân hệ Đào tạo/Giảng viên đầy đủ, học phí, cân bằng tải hàng đợi). |

---

## 2. Danh sách điểm cần đồng bộ khi cập nhật Google Docs

*(Ghi nhận từ lần đối chiếu Google Docs trước khi tái cấu trúc repo — sẽ xử lý khi nhóm bắt đầu đồng bộ nội dung lên Docs)*:

1. **Thống nhất số lượng `UN`:** Khớp giữa `Road map` / `c1-Road map` và bảng thực tế trong tab `Đặt vấn đề và Xác định bài toán` theo chuẩn `UN01`–`UN08`.
2. **Thống nhất tên vai trò:** Dùng nhất quán 2 Primary Actors **Sinh viên**, **Cán bộ Phòng Đào tạo** (thống nhất đổi *Cán bộ ban đào tạo* $\rightarrow$ *Cán bộ Phòng Đào tạo*; *Giảng viên* chỉ giữ vai trò bên thụ hưởng nhận danh sách xuất ngoại tuyến).
3. **Đồng bộ phạm vi 2 tầng giữa 5 tab:** Mức tổng quan giữ đủ `P01`–`P06` và 2 tác nhân tương tác; mức đặc tả sâu, Sequence/Activity/API tập trung 4 UC cốt lõi của **Phân hệ Sinh viên**.
4. **Khắc phục số liệu bị khuyết và chỉnh chuẩn `Business Problem`:** Điền đủ giá trị số bị mất ở `NFR01` trong `c2-road map` (`<= 2 giây`, `<= 3 giây`), hoàn thiện hai ô `User Problem Canvas` và `Lean UX Canvas` đang trống, và bỏ lối viết nhảy thẳng vào giải pháp trong phát biểu vấn đề.
5. **Bổ sung phần còn thiếu của rubric Lab 02 trong Chương 2:** Giữ đủ `AS-IS -> Pain Points -> TO-BE + GAP` và cây phân rã chức năng ($\ge 10$ System Functions) + Ma trận truy vết `BR -> FR/NFR -> UC -> Functions`.
6. **Đổi tiêu đề Mục `2.3` trên Google Docs:** Đổi từ *"Business use case"* sang **"2.3. Mô hình Ca sử dụng (Use Case Model)"** (lược bỏ mục cũ do không bắt buộc theo rubric Lab 02) và đồng bộ quan hệ Use Case chỉ giữ `UC02 <<include>> UC03` và `UC04 <<extend>> UC05`.

---

## 3. Phân công Song song 4 Thành viên trên GitHub (Lab 04 – Lab 05 – Chương 6)

* **Hợp đồng Thiết kế & Quy ước Pha 0:** Xem chi tiết tại [docs/hop-dong-thiet-ke-lab04-lab05.md](../docs/hop-dong-thiet-ke-lab04-lab05.md).
* **Nguyên tắc chống xung đột GitHub:** Mỗi thành viên tách nhánh từ `main`, chỉ chỉnh sửa đúng các file được giao dưới đây và **không sửa** các file dùng chung (`labs/lab-04/README.md`, `labs/lab-05/README.md`, `report/report-outline.md`, `docs/*`, `AGENTS.md`) cho tới bước tổng hợp Pha 2.

| Thành viên | Nhánh GitHub | File `.md` phụ trách | File `.puml` & `.png` phụ trách | Mục Báo cáo |
| :---: | :--- | :--- | :--- | :--- |
| **TV1** | `feat/tv1-lab04-interaction` | [01-KichBan-Sequence-Communication.md](../labs/lab-04/01-KichBan-Sequence-Communication.md) | `diagrams/lab-04/uc02-dang-ky-sequence.puml`, `uc02-dang-ky-communication.puml` $\rightarrow$ `renders/lab-04/*.png` | Chương 4 (`4.1`, `4.3`) |
| **TV2** | `feat/tv2-lab04-activity-state` | [02-Activity-State-MethodDesign.md](../labs/lab-04/02-Activity-State-MethodDesign.md), [chuong-6-ket-luan.md](chuong-6-ket-luan.md) | `diagrams/lab-04/uc02-dang-ky-activity.puml`, `state-lop-hoc-phan.puml`, `state-phieu-dang-ky.puml` $\rightarrow$ `renders/lab-04/*.png` | Chương 4 (`4.2`, `4.4`, `4.5`) & Chương 6 |
| **TV3** | `feat/tv3-lab05-architecture` | [01-ThietKeKienTruc.md](../labs/lab-05/01-ThietKeKienTruc.md) | `diagrams/lab-05/layered-architecture.puml`, `ea-view-3-tang.puml`, `component-dependency.puml` $\rightarrow$ `renders/lab-05/*.png` | Chương 5 (`5.1`, `5.2`) |
| **TV4** | `feat/tv4-lab05-deployment-api` | [02-TrienKhai-va-REST-API.md](../labs/lab-05/02-TrienKhai-va-REST-API.md) | `diagrams/lab-05/deployment-diagram.puml` $\rightarrow$ `renders/lab-05/*.png` | Chương 5 (`5.3`, `5.4`) |

* **Quy trình Pha 2 (Sau khi hoàn thành):** Review Pull Request chéo theo cặp (`TV1` $\leftrightarrow$ `TV2`, `TV3` $\leftrightarrow$ `TV4`), merge 4 PR vào `main`, sau đó mở 1 nhánh tổng hợp `chore/finalize-lab04-lab05` để cập nhật checklist README, soát định dạng và đồng bộ Google Docs.

---
name: google-docs-sync
description: >-
  Workflows and instructions for collaborating on and syncing the IT3120 academic report
  between local Markdown files and Google Docs using the gdocs CLI plugin.
---

# Google Docs Sync Skill for IT3120 Academic Report

Skill này hướng dẫn quy trình đồng bộ nội dung báo cáo học thuật giữa GitHub repository và tài liệu làm việc chính thức của nhóm trên **Google Docs** thông qua CLI `gdocs` (plugin `gdocs`).

---

## 1. Thông tin Tài liệu Làm việc Chính thức

* **Đường dẫn Google Docs của Nhóm:**  
  `https://docs.google.com/document/d/1ujy_xP0gYEthWZowK3cPXdjXhvWOyJdSzGeAK5ViKpM/edit`
* **Document ID trích xuất:**  
  `1ujy_xP0gYEthWZowK3cPXdjXhvWOyJdSzGeAK5ViKpM`

---

## 2. Quy trình Làm việc Khuyến nghị (Hybrid Workflow)

```text
        [ GitHub Repo ]                                   [ Google Docs ]
labs/, report/, diagrams/  ──(Biên soạn & Review)──>  Tài liệu Báo cáo Nhóm
  • Quản lý nội dung Lab 01–05                          • Trình bày format cuối
  • Quản lý mã nguồn .puml & .png                       • Nhúng hình ảnh sơ đồ
  • Rà soát logic, số liệu & mã truy vết                • Nộp bài giảng viên
```

1. **Biên soạn cục bộ (Local First):**
   * Bám sát bối cảnh chuẩn tại [`docs/boi-canh-va-pham-vi.md`](file:///d:/SourceCodes/Java_SourceCodes/IT3120_QuanLyDaoTao/docs/boi-canh-va-pham-vi.md).
   * Nội dung chi tiết từng bài thực hành được soạn và kiểm tra trong `labs/lab-01/` … `labs/lab-05/`.
   * Toàn bộ sơ đồ PlantUML đặt trong `diagrams/lab-02/` … `diagrams/lab-05/` và kết xuất sang ảnh `.png` trong thư mục `renders/`.
2. **Đồng bộ hóa lên Google Docs (chỉ khi người dùng yêu cầu):**
   * Đọc danh sách tab hiện có bằng `gdocs readonly list-tabs 1ujy_xP0gYEthWZowK3cPXdjXhvWOyJdSzGeAK5ViKpM`.
   * Đọc nội dung từng tab bằng `gdocs readonly read 1ujy_xP0gYEthWZowK3cPXdjXhvWOyJdSzGeAK5ViKpM --tab <TAB_ID>`.
   * Đối chiếu ánh xạ chương mục theo [`report/report-outline.md`](file:///d:/SourceCodes/Java_SourceCodes/IT3120_QuanLyDaoTao/report/report-outline.md) trước khi cập nhật bằng `gdocs mutate ...`.

---

## 3. Tiêu chuẩn Định dạng Báo cáo Học thuật SOICT

Khi chuyển tải nội dung lên Google Docs:
* **Tiêu đề phân cấp:** Tuân thủ đúng phân cấp Heading 1 (Chương), Heading 2 (Mục lớn), Heading 3 (Tiểu mục) như quy định trong `report/report-outline.md`.
* **Bảng biểu:** Có số thứ tự và tiêu đề đặt **phía trên** bảng (VD: *Bảng 2.1: Danh mục 7 quy tắc nghiệp vụ*).
* **Hình vẽ/Biểu đồ:** Có số thứ tự và tiêu đề đặt **phía dưới** hình (VD: *Hình 3.4: Biểu đồ trình tự UC02 Đăng ký lớp học phần*).
* **Công thức & chỉ số:** Giữ nhất quán bộ số liệu giả định và đơn vị tính xuyên suốt Chương 1 đến Chương 5.

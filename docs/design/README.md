# Thiết kế hiện tại

Nguồn: [08 Redesign · Green Learning](https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=172-47), gồm 132 màn thuộc 14 nhóm tính năng. Các page Figma cũ đã được xóa; 22 nhóm component cần thiết đã chuyển vào page redesign.

Ứng dụng dùng nền trắng, màu chủ đạo xanh, bo góc 12dp và 5 tab: Hôm nay, Học tập, Ôn tập, Tra cứu, Cá nhân. Các màn được triển khai trực tiếp bằng Kotlin Compose, không phụ thuộc JSON hoặc Figma API khi chạy.

## Font và tài nguyên

- Android dùng Quicksand theo yêu cầu thay font; bản Figma vẫn dùng Nunito.
- `app/src/main/res/font/quicksand.ttf`: từ [Google Fonts](https://github.com/google/fonts/tree/main/ofl/quicksand), giấy phép tại `app/src/main/assets/fonts/Quicksand-OFL.txt`.
- Noto Sans và fallback Android hỗ trợ chữ Hán; giữ giấy phép tại `app/src/main/assets/fonts/OFL.txt`.
- Icon vector, logo và tài nguyên trong `app/src/main` được giữ để ứng dụng tiếp tục hoạt động.

## Bàn giao

- [Cấu trúc và danh mục màn Compose](../compose-ui.md).
- [Kết quả kiểm chứng](verification.md).
- [Ảnh Home với font Quicksand](screenshots/redesign/quicksand-home.png).

Bản tối là ánh xạ màu semantic trong code. Chưa xác nhận pixel-perfect toàn bộ 132 màn. Dữ liệu và các kết quả nghiệp vụ hiện vẫn là mẫu thiết kế.

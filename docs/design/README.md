# Nguồn thiết kế và giới hạn đối chiếu

Nguồn: [Study Chinese — Mobile Design, 07 Design QA](https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=110-9091).

Đã đọc trang Light Screens `2:5`: **132 màn / 14 nhóm**. Snapshot nội dung, auto-layout và liên kết prototype nằm trong [screen-content.json](screen-content.json). Các component được chuyển thành layout Compose co giãn thay vì giữ tọa độ tuyệt đối.

Đã lấy design context của **59 màn gốc**, cùng Home Android `35:4575`; 4 màn tab còn lại có screenshot tham chiếu. Sau đó Figma MCP báo hết hạn mức Education. Các màn còn lại dùng cấu trúc, text, typography và màu đã đọc trước đó qua Plugin API, kết hợp component tham chiếu đã lấy. Vì vậy chưa xác nhận pixel-perfect cho tất cả 132 màn.

Bản tối là ánh xạ semantic được bổ sung trong code, chưa xác nhận khớp toàn bộ trang Dark Screens. Font chữ Hán dùng fallback Android nếu Noto Sans Latin không có glyph; có thể khác nhẹ Noto Sans SC trên Figma.

## Tài sản

- `app/src/main/assets/icons/*.svg`: byte SVG gốc từ Figma.
- `app/src/main/res/drawable/ic_{home,course,review,lookup,profile,play}.xml`: chuyển nguyên path/stroke từ SVG sang VectorDrawable, không vẽ lại.
- `app/src/main/res/drawable-nodpi/google_g.png`: logo gốc được Figma xuất.
- `app/src/main/res/font/noto_sans.ttf`: Noto Sans variable từ [Google Fonts](https://github.com/google/fonts/tree/main/ofl/notosans), kèm giấy phép `app/src/main/assets/fonts/OFL.txt`.
- Dùng [FontVariation](https://developer.android.com/develop/ui/compose/text/fonts) để đặt trục weight 400/500/600/700 tương ứng typography Figma.
- Ứng dụng không tải asset từ URL Figma lúc chạy nên không phụ thuộc thời hạn link.

## Kiểm chứng

Kết quả build, test và ảnh thực tế được ghi tại [verification.md](verification.md).

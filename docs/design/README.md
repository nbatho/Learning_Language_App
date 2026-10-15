# Bàn giao V2 hiện tại

Xem [bản cập nhật Android V2 ngày 15/10/2026](v2-update.md) và [danh mục frame đã chuyển](v2-manifest.json). Phần còn lại của tài liệu này ghi nhận nguồn và kiểm chứng của phiên bản trước.

# Thiết kế hiện tại

## Gỡ community — 03/10/2026

Đã xóa 12 route, 9 file màn hình và tài nguyên community khỏi Android. Build debug, 9/9 unit test, lint và biên dịch mã kiểm thử Android đều đạt; chưa chạy lại instrumentation trên thiết bị. Các ghi nhận Figma bên dưới là lịch sử đối chiếu; lần gỡ này chỉ thay đổi mã nguồn và tài liệu trong repository.

## Cập nhật báo cáo 1.6 — 29/09/2026

[Figma](https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=208-2552) hiện có bốn dạng luyện viết mobile: Anh/Trung × sắp xếp câu/chọn từ còn thiếu, cùng màn đã chọn, đúng/sai, kết quả, luyện lại, bật/tắt pinyin, thử lại khi mất mạng và tiếp tục lượt đang làm. Lối vào Writing đã đổi trong PRACTICE-07 và PRACTICE-01. Mục Cộng đồng và AI hội thoại được chuyển sang khu vực “Phát triển sau” và không còn lối vào trong các màn bản đầu. Lộ trình EN-W01/EN-W02 đã đổi nhãn theo dạng luyện câu.

Android Compose dùng cùng bốn tuyến PRACTICE-08/20/21/22. Bản hiện tại cung cấp ba câu mẫu mỗi tuyến, chọn/gỡ từ, chấm đáp án mẫu, lời giải, luyện lại và giữ lượt mẫu trên máy. Đây là bản trình diễn giao diện: chưa có API để nạp bài công bố, tạo PracticeSession hay gửi PracticeAnswer lên Supabase. Điểm hiển thị vì vậy chỉ là kết quả trên thiết bị và không cập nhật tiến độ tài khoản.

Kiểm chứng mã: `:app:assembleDebug`, `:app:testDebugUnitTest` (9/9) và `:app:lintDebug` thành công. Đã viết thêm bốn kịch bản kiểm thử thao tác Android cho chọn/gỡ từ, phản hồi, luyện lại, pinyin và tiếp tục lượt dang dở; lần chạy trên Pixel_10a chưa hoàn tất vì ADB báo máy ảo `unauthorized`. Chưa có ảnh chụp Android mới được xác minh từ máy ảo. APK debug nằm ở `app/build/outputs/apk/debug/app-debug.apk`.

Các màn bài nghe/bài học cũ là bản trình diễn độc lập và chưa dùng luồng chấm từng câu mới; kiểm tra cuối mô-đun bốn kỹ năng vẫn được giữ riêng. [Biên bản đối chiếu trước sửa](figma-report-audit-2026-09-29.md) ghi các lệch ban đầu.

Nguồn: [08 Redesign · Green Learning](https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=172-47). Trước cập nhật 1.6, trang gồm 132 màn thuộc 14 nhóm tính năng; nay đã bổ sung nhóm màn luyện viết và chuyển hai nhóm ngoài phạm vi bản đầu sang khu phát triển sau. Các page Figma cũ đã được xóa; 22 nhóm component cần thiết đã chuyển vào page redesign.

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

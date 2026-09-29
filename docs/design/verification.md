# Kiểm chứng Android — Green Learning

Các kết quả bên dưới là kiểm chứng lịch sử ngày 23/09/2026. Sau cập nhật báo cáo 1.6 ngày 29/09/2026, Android đã build thành công và chạy unit test/lint; kết quả kiểm thử giao diện mới được ghi riêng trong [thiết kế hiện tại](README.md#cập-nhật-báo-cáo-16--29092026). Các câu về lối vào chatbot/Cộng đồng dưới đây không còn mô tả bản đầu hiện tại.

## Cập nhật font theo yêu cầu

Đã thay Nunito bằng Quicksand (Google Fonts, SIL OFL 1.1), hỗ trợ tiếng Việt, dùng miễn phí trong ứng dụng thương mại nhưng vẫn giữ thông báo bản quyền/giấy phép. Nguồn: https://github.com/google/fonts/tree/main/ofl/quicksand. Xóa tài nguyên Nunito, thêm Quicksand-OFL.txt. Quicksand có weight tối đa 700; vai trò ExtraBold hiện ánh xạ về 700. Giữ Noto Sans/fallback CJK. Figma vẫn là Nunito; thay đổi này áp dụng cho mã Android theo yêu cầu mới.

`assembleDebug` thành công sau thay font. Ảnh hiện tại: [Home Quicksand](screenshots/redesign/quicksand-home.png). Kết quả test bên dưới là lần kiểm chứng trước khi thay font; ảnh cũ đã được dọn khỏi dự án.

Ngày 23/09/2026. Tham chiếu: [redesign Figma](https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=172-47).

## Phạm vi triển khai

- Đồng bộ bảng màu, Nunito, bo góc 12dp, nút và khoảng cách qua component chung trên 132 màn.
- Bố trí lại Home HSK/IELTS, không gian học tập, ôn tập, tra cứu và cá nhân; đưa nút tìm kiếm sát ô nhập.
- Thanh tab: Hôm nay, Học tập, Ôn tập, Tra cứu, Cá nhân. Giữ khóa HSK/IELTS khi chuyển tab, thêm lối vào chatbot, kiểm tra, kế hoạch và cộng đồng.
- Giữ thao tác nghiệp vụ chưa triển khai ở trạng thái TODO. Nội dung học, số liệu và kết quả vẫn là dữ liệu mẫu.

## Kiểm tra tự động

Chạy thành công:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:connectedDebugAndroidTest
```

- Unit test ánh xạ khóa/tab: 3/3 đạt.
- Android instrumentation: 6/6 đạt trên Pixel_10a, Android 17.
- Smoke test dựng 132 màn ở 320×568dp: sáng/fontScale 1.0 và tối/fontScale 1.3.
- Kiểm thử điều hướng 5 tab, giữ khóa IELTS rồi chuyển HSK, Home → chatbot, Cá nhân → kế hoạch; đăng nhập vẫn chưa thực hiện nghiệp vụ.
- Lint: 0 lỗi, 78 cảnh báo. Không đồng nghĩa toàn bộ cảnh báo đã được xử lý.
- `git diff --check`: không có lỗi whitespace.

## Đối chiếu trực quan

Đã cài APK và xem bảy ảnh chụp máy ảo 1080×2424, density 420. Không thấy chữ bị cắt hay footer/tab chồng nhau trong các ảnh này. Nội dung dài có thể cuộn; system bars dùng Android thật.

Ảnh các màn dùng font Nunito đã được xóa sau khi chuyển sang Quicksand. Chỉ giữ ảnh Home hiện tại được liên kết phía trên.

Smoke test không chứng minh pixel-perfect hay nghiệp vụ hoạt động. Chưa đối chiếu trực quan từng màn trong 132 màn. Dark mode là ánh xạ semantic trong code; Figma redesign chưa có bản tối. Font CJK có thể khác nhẹ theo thiết bị.

APK: `app/build/outputs/apk/debug/app-debug.apk`.

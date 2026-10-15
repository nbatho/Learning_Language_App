# Android · Figma V2 · 15/10/2026

Đã triển khai **161/161 frame** của [Study Chinese · Green Learning V2](https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=181-2406), thuộc 15 nhóm thiết kế. Registry Android có **162 route**, gồm AUTH-09 đặt mật khẩu mới hiện có. Không còn frame chờ triển khai trong [manifest](v2-manifest.json).

## Nội dung đã cập nhật

- Năm tab chính và toàn bộ màn xác thực, khóa học, bài học, flashcard, tra cứu/OCR, luyện tập, trò chơi, kiểm tra, kế hoạch, tiến độ, cá nhân, chữ Hán và các trạng thái kết quả/lỗi.
- 160 hàm layout Kotlin có kiểu, dùng Compose Row/Column/FlowRow và lưới native. PROFILE-01 dùng Composable riêng để gắn state tài khoản. Nội dung thiết kế nằm trong 2.181 chuỗi Android ở strings_v2.xml.
- Nunito 400–800 và Noto Sans SC offline; màu, typography, khoảng cách, góc bo, viền đáy nút, chip, field, thẻ, progress và biểu đồ theo nguồn V2.
- 145 tài nguyên được sử dụng ở 647 vị trí sau tối ưu (144 SVG và một PNG). Đã bỏ 12 tệp không dùng, gộp 12 SVG trùng và rút gọn metadata: 157.524 → 135.350 byte, giảm 14,08%. SVG do AndroidSVG vẽ trực tiếp, giữ nguyên path, màu và kích thước; PNG Google giữ tỉ lệ. Không dùng ảnh chụp màn hình, JSON layout, WebView hay URL Figma tạm trong đường render lúc chạy.
- Giữ callback thật của đăng ký/OTP/đăng nhập/Google/reset và cá nhân: đổi tên, liên kết Google, theme, nhắc học, quyền thông báo, dữ liệu thiết bị, xác nhận xóa và đăng xuất.
- Luyện câu dùng bố cục V2, giữ chọn/gỡ từ, kiểm tra đáp án mẫu, bật/tắt pinyin, phản hồi đúng/sai, điểm lượt đầu, luyện lại và khôi phục nháp.
- Chữ Hán có vùng vẽ native trên lưới gốc, hoàn tác, xóa và ẩn mẫu; các màn thứ tự nét, bộ thủ, nét cơ bản, dấu thanh và kết quả đều có route.
- Chọn nhiều ngày rảnh hoạt động độc lập; các lựa chọn đơn dùng trạng thái lựa chọn rõ ràng. Composer AI nhập được nội dung và giữ bản soạn khi dịch vụ chưa kết nối.

## Phạm vi dữ liệu

Auth và Cá nhân tiếp tục dùng API/state thật. Số liệu tệp/nháp trong quản lý thiết bị lấy từ dữ liệu thực thay cho số mẫu Figma. Nút liên kết Google được giữ trong hồ sơ. Nhắc hằng ngày và giờ yên lặng dùng bộ lập lịch Android hiện có; lựa chọn nhắc trước buổi học thông báo cần lịch đã đồng bộ.

Các phần học, chấm bài, OCR, ghi âm, trò chơi, kế hoạch và AI vẫn là giao diện với dữ liệu/liên kết mẫu; đợt này chưa bổ sung backend cho các phần đó. Sáu màn AI thuộc nhóm phát triển sau của Figma được đưa vào registry và catalog để đủ phạm vi giao diện. Không tạo phản hồi AI hoặc điểm từ máy chủ giả.

Bản sáng là đối tượng đối chiếu Figma V2. Bản tối tiếp tục dùng ánh xạ màu semantic; nguồn V2 chưa có bộ màn tối tương ứng để đối chiếu pixel.

## Kiểm chứng

- assembleDebug, testDebugUnitTest và lintDebug thành công; **22 unit test đạt**, lint có 0 lỗi. Các cảnh báo vẫn có trong báo cáo Gradle.
- **23/23 instrumentation test đạt** trên Pixel_10a / Android 17: tài khoản/hồ sơ với API giả lập, giữ khóa học qua tab, flashcard, luyện câu, giờ yên lặng, vùng viết/hoàn tác/xóa, chọn nhiều ngày và giữ bản soạn chat.
- Smoke test duyệt toàn bộ **162 route** ở 320dp, chữ thường và chữ lớn 1,3× trong theme tối; vòng xuất ảnh riêng render toàn bộ danh mục ở 390dp.
- FigmaV2CoverageTest xác nhận đủ route, nội dung native và mọi đích điều hướng prototype. Kiểm tra tài nguyên xác nhận file không rỗng và kích thước root của 144 SVG: [v2-asset-audit.json](v2-asset-audit.json).
- Khi tối ưu SVG, đã so sánh ảnh trước/sau cho cả 168 SVG ở tỉ lệ 1× và 3×: 336 phép so sánh có pixel trùng khớp. Không gộp các biến thể khác màu, kích thước hoặc độ dày nét. [Báo cáo tối ưu](v2-asset-optimization.json) ghi các tệp đã gộp/xóa và ánh xạ tên.
- Sau tối ưu tài nguyên: build debug và 22 unit test thành công; chạy lại smoke test toàn bộ 162 route ở hai cỡ chữ trên Android đạt. Phần tài nguyên Figma đã nén trong APK giảm từ 93.994 xuống 82.511 byte.
- Đã rà ảnh theo từng nhóm và sửa lưới xuống hàng do làm tròn pixel, vùng trạng thái căn giữa, góc bo bong bóng chat và composer. Ảnh Android: [chữ Hán](screenshots/v2/all/07B.png), [kiểm tra](screenshots/v2/all/08.png), [kế hoạch](screenshots/v2/all/09.png), [luyện câu](screenshots/v2/all/15.png), [cá nhân](screenshots/v2/all/12.png). Thư mục all có ảnh tổng hợp của cả 15 nhóm.

Ảnh danh mục dùng dữ liệu mẫu; một số form Cá nhân hiển thị giá trị mặc định thật của state thay cho ví dụ thiết kế. Ảnh tổng hợp render nội dung của từng route, không vẽ giả status bar hoặc thanh điều hướng hệ thống. Thanh tab và system insets do app shell quản lý.

## Bảo trì và xem thử

- core/ui/v2/V2Layout.kt: mô hình handoff có kiểu; V2Screen.kt: bố trí native, nhập liệu, lựa chọn, footer và điều hướng; V2Bindings nối state/callback/slot tương tác.
- core/ui/v2/generated: một hàm cho mỗi frame, kèm URL node Figma. Các màn theo tính năng gọi bố cục này; WritingPresentation và HanziScreen bổ sung tương tác native.
- app/navigation/FigmaV2Screens.kt đăng ký các trạng thái V2 bổ sung; registry chính chứa mọi route. Catalog chỉ đóng gói trong bản debug.
- app/src/main/assets/figma_v2 chứa tài nguyên Figma đã dọn metadata và chia sẻ các bản trùng; hình học giữ nguyên. Cache .figma-v2 đã xóa theo yêu cầu, nên muốn sinh lại mã từ thiết kế cần lấy lại dữ liệu bàn giao. Mã Kotlin, chuỗi và tài nguyên đã sinh đủ để build checkout mới.
- Chạy node scripts/audit-figma-v2.mjs để kiểm tra tài nguyên; manifest ghi chính xác từng node và file triển khai.
- Chạy node scripts/optimize-figma-assets.mjs để xem đề xuất dọn; thêm --apply để áp dụng. Generator tự gọi bước này sau khi sinh mã để tránh tái tạo SVG trùng. Script chỉ gộp nội dung đồng nhất sau khi bỏ metadata an toàn, không làm tròn hoặc sửa path.
- Mở catalog bằng Android Studio hoặc adb shell am start -n com.example.languagelearning/.debug.UiCatalogActivity. Có thể thêm --es route HANZI-01 để mở trực tiếp một màn.
- APK debug: app/build/outputs/apk/debug/app-debug.apk.

# Auth và Cá nhân — Android

Phần 01/12 dùng API `/api/v2` của `Learning_Language_Backend`. Khóa học và bài học cũng đã nối API, xem [course-lessons.md](course-lessons.md). Cá nhân đã bổ sung tùy chọn học và thống kê tuần/tháng, xem [personal-module.md](personal-module.md); kế hoạch học còn chờ backend triển khai. Catalog debug chỉ xem giao diện, không gọi API.

## Chạy với backend

Gradle tự đọc file `.env` ở thư mục gốc project Android. Sao chép `.env.example` thành `.env` rồi điền `API_BASE_URL` và `GOOGLE_SERVER_CLIENT_ID`. Thứ tự ưu tiên: `-P` → biến môi trường → `.env` → giá trị mặc định. Giá trị trong `.env` có thể để nguyên hoặc bọc bằng dấu nháy đơn/đôi; không hỗ trợ nội suy biến. Chỉ hai cấu hình trên được đưa vào `BuildConfig`. Sau khi đổi cấu hình, cần build và cài lại app.

Ví dụ cấu hình `.env`:

```dotenv
API_BASE_URL=http://10.0.2.2:3000/api/v2/
GOOGLE_SERVER_CLIENT_ID=<Web OAuth client ID>
```

Hoặc ghi đè cấu hình cho một lần build bằng biến môi trường:

```powershell
$env:API_BASE_URL = 'http://10.0.2.2:3000/api/v2/'
$env:GOOGLE_SERVER_CLIENT_ID = '<Web OAuth client ID>'
.\gradlew.bat :app:assembleDebug
```

`10.0.2.2` trỏ về máy chủ của Android emulator. Với điện thoại thật, dùng địa chỉ LAN của máy chạy backend và cấu hình backend lắng nghe trên interface LAN. URL phải kết thúc bằng `/`. Release yêu cầu HTTPS; debug mới cho phép HTTP. Không đưa JWT secret, Google client secret, Resend key hoặc thông tin database vào APK.

Backend cần JWT, migration auth/user đã áp dụng và Resend sender đã xác minh. Cấu hình:

```text
PASSWORD_RESET_URL=learninglanguage://auth/reset-password
```

Email được thêm `?token=...`. Android nhận deep link khi app đóng hoặc đang mở; token chỉ ở bộ nhớ. Nếu trình đọc email không cho mở custom scheme trực tiếp, sao chép và mở liên kết bằng ứng dụng hỗ trợ hoặc dùng HTTPS App Links trong đợt sau. Kiểm tra routing local với token giả:

```powershell
adb shell am start -a android.intent.action.VIEW -d 'learninglanguage://auth/reset-password?token=test-token'
```

## Google

Tạo Android OAuth client cho package `com.example.languagelearning` và SHA-1/SHA-256 của bản ký. Lấy fingerprint debug bằng `gradlew.bat :app:signingReport`. Dùng **Web/server client ID** cho `GOOGLE_SERVER_CLIENT_ID`, đồng thời thêm ID này vào `GOOGLE_CLIENT_IDS` của backend. Không cần Firebase Auth hoặc luồng authorize/callback trình duyệt.

Google trùng email với tài khoản chưa liên kết: đăng nhập email trước, mở Cá nhân → Thông tin cá nhân → Liên kết Google. Backend hiện không trả danh sách provider đã liên kết, nên nút luôn cho phép thử liên kết và thông báo kết quả thật.

## Cấu trúc và bảo trì

- Screen nhận state/callback; `AuthViewModel` và `ProfileViewModel` xử lý form.
- Repository gọi `AuthApi`/`UserApi` (`core/network`); `AppContainer` nối dependency. Không có use case chuyển tiếp, DI framework, Room hoặc hệ thống form chung.
- `SessionManager` là nơi duy nhất cấp/làm mới/dọn phiên; access token ở bộ nhớ, refresh token mã hóa AES-GCM với Android Keystore.
- Ghi dấu refresh đang gửi trước khi gọi server. Nếu timeout hoặc app chết giữa lần xoay token, không dùng lại token cũ: người dùng đăng nhập lại. HTTP lỗi xác định như 503 cho thử lại; token bị thu hồi thì dọn phiên.
- Khi logout, dọn phiên ngay để bỏ kết quả request cũ, gọi thu hồi trên server nếu có thể. Offline báo rõ chưa xác nhận thu hồi server; không lưu token để retry ngầm.
- SharedPreferences lưu theme chung cho thiết bị và cài đặt nhắc riêng theo user. `writing_ui_<userId>` lưu lượt luyện viết; `files/users/<userId>` và `cache/users/<userId>` là vùng dữ liệu riêng.
- Xóa dữ liệu học giữ token/theme/nhắc học. Logout hoặc phiên bị thu hồi dọn dữ liệu và nhắc học của tài khoản. Dữ liệu catalog `writing_ui_demo_v1` tách riêng.

Nhắc học mặc định tắt, giờ 19:00, yên lặng 22:00–07:00 theo múi giờ thiết bị. Khoảng có cùng giờ bắt đầu/kết thúc được coi là không có giờ yên lặng. WorkManager lên lịch lần nhắc tiếp theo, có thể bị Android trì hoãn; thông báo không cần Internet. Đổi giờ/múi giờ, cài đặt hoặc quyền sẽ tính lại lịch. Giờ nhắc trong khoảng yên lặng chuyển đến cuối khoảng đó; worker cũng kiểm tra lại trước khi phát và không phát trùng trong ngày.

## Kiểm chứng

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

Unit test dùng MockWebServer cho refresh đồng thời, lỗi server, timeout và race logout. UI test dùng API giả cho đăng ký/OTP/login/hồ sơ/logout, khách và reset. Android storage test dùng Keystore thật trên emulator. Google account picker, email Resend thật và việc mở link từ ứng dụng email cần kiểm tra riêng với cấu hình thật.

Kết quả ngày 03/10/2026: build debug và lint thành công (0 lỗi, còn warning dependency/style); 21/21 unit test, 17/17 instrumentation test trên Pixel_10a Android 17 và 57/57 test backend đạt. Đã mở deep link thật bằng Android Intent ở trạng thái đóng/đang mở, đối chiếu màn login sáng/reset tối. Ảnh QA tạm nằm trong `app/build/auth-ui-qa/`. Chưa xác nhận Google/Resend với credential thật.

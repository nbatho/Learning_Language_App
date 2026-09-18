# Language Learning App

Ứng dụng Android hỗ trợ người Việt học **tiếng Trung theo định hướng HSK 3.0** và **tiếng Anh theo định hướng IELTS Academic**. Dự án hướng tới kết hợp bài học, tra cứu từ vựng, ôn tập có lịch, luyện kỹ năng và theo dõi tiến độ trên điện thoại.

Đây là mã nguồn bài tập lớn mobile (`BTL_Mobile`), sử dụng **Kotlin + Android Views/XML**, phát triển từ nền tảng Empty Views Activity. Phạm vi nghiệp vụ được mô tả trong [báo cáo phân tích và thiết kế hệ thống](docs/bao-cao-phan-tich-thiet-ke-he-thong.html).

> **Trạng thái hiện tại:** đã có khung ứng dụng và các màn placeholder/TODO; chưa có chức năng học tập hoặc kết nối backend hoàn chỉnh. Các chức năng trong lộ trình là phạm vi dự kiến triển khai.

## Phần đã triển khai

- Một module `:app`, `MainActivity` chứa Navigation Host và 5 tab: **Trang chủ, Khóa học, Ôn tập, Tra cứu, Cá nhân**.
- 12 bộ **Fragment – ViewModel – UiState – XML layout**, đăng ký trong navigation graph.
- View Binding, `StateFlow`, thu thập state theo vòng đời view; theme sáng/tối theo hệ thống và xử lý window insets.
- Khung `AppContainer`, 11 interface repository và các package data/core/domain có TODO.
- Gradle Wrapper, version catalog, launcher icon, quy tắc backup và test mẫu.

Ứng dụng hiện mở ở Home. Năm tab hiển thị nội dung giữ chỗ; bảy màn còn lại mới được đăng ký trong graph, chưa có luồng thao tác dẫn đến. Repository chưa có implementation; chưa tích hợp đăng nhập thật, học liệu, API, database, camera, OCR hoặc ghi âm.

## Phạm vi chức năng dự kiến

| Nhóm | Package | Nội dung |
|---|---|---|
| Tài khoản | `auth`, `profile` | Đăng ký, OTP, đăng nhập, quên mật khẩu, hồ sơ và cài đặt. |
| Khóa học và bài học | `home`, `course`, `lesson` | Chọn khóa, học từ/ngữ pháp/nghe/đọc, làm bài tập và xem kết quả. |
| Tra cứu và ôn tập | `lookup`, `review` | Từ điển Trung–Anh, OCR, flashcard và lặp lại ngắt quãng (SRS). |
| Luyện kỹ năng | `practice` | Chủ đề, ngữ pháp, phát âm, Writing, Speaking và trò chơi từ vựng. |
| Kiểm tra | `assessment` | Kiểm tra định kỳ/cuối mô-đun, lưu nháp, upload, nộp bài và chờ chấm. |
| Tiến độ và kế hoạch | `progress`, `planner` | Theo dõi kết quả, đặt mục tiêu, lập lịch và nhắc học. |
| Cộng đồng | `community` | Nhóm học, bài viết, bình luận và báo cáo nội dung. |

Backend chịu trách nhiệm xác thực, chấm điểm và lưu kết quả chính thức. Công cụ quản trị/import học liệu nằm ngoài ứng dụng Android. Bộ học liệu mẫu dự kiến không bao phủ toàn bộ chương trình HSK hoặc IELTS.

## Công nghệ và cấu hình build

| Thành phần | Cấu hình trong repository |
|---|---|
| Ngôn ngữ | Kotlin tích hợp trong Android Gradle Plugin |
| Giao diện | XML, AppCompat, Material Components, View Binding |
| Điều hướng | Navigation Fragment/UI |
| State | Lifecycle ViewModel, Coroutines/StateFlow |
| Build | Android Gradle Plugin **9.0.1**, Gradle Wrapper **9.5.0** |
| JVM cho Gradle daemon | **JetBrains JDK 25**, theo `gradle/gradle-daemon-jvm.properties` |
| Bytecode ứng dụng | Java/Kotlin **17** |
| Android SDK | `minSdk = 26`, `compileSdk = 35`, `targetSdk = 35` |
| Kiểm thử | JUnit, AndroidX Test, Espresso |

Dependency được quản lý tại [gradle/libs.versions.toml](gradle/libs.versions.toml). Cấu hình module nằm trong [app/build.gradle.kts](app/build.gradle.kts). Retrofit, Room, DataStore, CameraX, ML Kit và WorkManager chưa được tích hợp.

## Cấu trúc dự án

```text
Learning_Language_App/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/example/languagelearning/
│       │   │   ├── LearningApplication.kt
│       │   │   ├── MainActivity.kt
│       │   │   ├── app/di/       # Khởi tạo và truyền dependency
│       │   │   ├── core/         # Hạ tầng dùng chung, hiện có TODO
│       │   │   ├── data/         # Nguồn dữ liệu theo miền nghiệp vụ
│       │   │   ├── domain/       # Model, repository contract, use case
│       │   │   └── feature/      # 12 nhóm giao diện
│       │   └── res/              # Layout, navigation, menu, icon, theme
│       ├── test/                 # Unit test
│       └── androidTest/          # Test trên emulator/thiết bị
├── docs/
├── gradle/
│   ├── libs.versions.toml
│   ├── gradle-daemon-jvm.properties
│   └── wrapper/
├── settings.gradle.kts
├── build.gradle.kts
├── gradle.properties
├── gradlew / gradlew.bat
├── .gitignore
├── .env.example
└── README.md
```

Mở thư mục gốc repository trong Android Studio để Sync và Run module `app`. Cấu hình Gradle nằm ở gốc, version catalog ở `gradle/libs.versions.toml`, mã nguồn module ở `app/`.

## Cài đặt và chạy

1. Clone repository hoặc tải mã nguồn về máy.
2. Trong Android Studio, chọn **File → Open**, mở thư mục chứa `settings.gradle.kts` và `gradlew.bat`.
3. Kiểm tra JVM của Gradle. Repository khai báo JetBrains JDK 25 cho daemon; nếu dùng JDK có sẵn, cấu hình đường dẫn phù hợp với máy. Toolchain được quản lý trong `gradle/gradle-daemon-jvm.properties`.
4. Cài **Android SDK Platform 35** và **Build Tools 36.0.0** nếu được yêu cầu, rồi chọn **Sync Project with Gradle Files**. Lần đầu cần mạng để tải Gradle, toolchain và dependency.
5. Chọn module **app**, chọn emulator hoặc thiết bị Android API 26 trở lên, nhấn **Run**.

Android Studio tạo `local.properties` để lưu đường dẫn SDK riêng máy. Nếu gặp lỗi JDK hoặc Gradle root, xem [hướng dẫn Android Studio](docs/huong-dan-android-studio.md).

### Cấu hình môi trường

File `.env` là cấu hình riêng máy và được Git bỏ qua; [.env.example](.env.example) là mẫu dùng chung. Khi clone dự án, tạo file nếu chưa có:

```powershell
if (-not (Test-Path -LiteralPath .env)) {
    Copy-Item -LiteralPath .env.example -Destination .env
}
```

`API_BASE_URL` đang để trống, dành cho endpoint backend được xác nhận sau. Hiện Gradle và ứng dụng **chưa đọc `.env`**; không cần điền biến này để build khung. Khi tích hợp API cần bổ sung cơ chế đọc và kiểm tra cấu hình. Đường dẫn SDK/JDK vẫn cấu hình bằng `local.properties` và Android Studio.

`.gitignore` bỏ qua cache/build, cấu hình IDE riêng máy, file môi trường và khóa ký ứng dụng. Giữ `.env.example`, Gradle Wrapper, version catalog và cấu hình build trong Git. Không đưa bí mật server vào cấu hình được đóng gói trong APK.

## Build và kiểm tra

Chạy tại thư mục gốc. Trên Windows/PowerShell:

```powershell
# Nếu terminal chưa có JAVA_HOME, đặt theo đường dẫn JDK thực tế trên máy:
# $env:JAVA_HOME = 'D:\AndroidStudio\jbr'

# Build APK debug, chạy unit test và lint
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug

# Build APK kiểm thử
.\gradlew.bat :app:assembleDebugAndroidTest

# Chạy instrumented test; cần emulator hoặc thiết bị kết nối
.\gradlew.bat :app:connectedDebugAndroidTest
```

Trên macOS/Linux, dùng `bash ./gradlew` thay cho `.\gradlew.bat`. JVM khởi chạy từ terminal và JVM daemon có thể khác nhau; tiêu chí trong `gradle/gradle-daemon-jvm.properties` quyết định JVM của daemon.

Các output sau khi chạy task tương ứng:

| Output | Đường dẫn |
|---|---|
| APK debug | `app/build/outputs/apk/debug/app-debug.apk` |
| Báo cáo unit test | `app/build/reports/tests/testDebugUnitTest/index.html` |
| Báo cáo lint | `app/build/reports/lint-results-debug.html` |

Build APK và unit test mẫu đã chạy thành công sau khi chuyển module về `app/`. Test hiện có là test mẫu cộng số và kiểm tra package ứng dụng; chưa xác nhận nghiệp vụ. Chưa chạy instrumented test trên thiết bị trong quá trình dựng khung.

## Quy ước triển khai

Luồng xử lý dự kiến:

```text
Fragment → ViewModel → UseCase (khi cần) → Repository → API / dữ liệu cục bộ
    ↑          │
    └─ UiState ┘
```

- **Fragment/XML:** hiển thị state và nhận thao tác; collect theo `viewLifecycleOwner`, giải phóng binding trong `onDestroyView()`.
- **ViewModel/UiState:** xử lý thao tác, cung cấp state bất biến; không giữ Activity, View hoặc NavController.
- **Domain:** định nghĩa model và repository contract; use case cho nghiệp vụ cần phối hợp hoặc tái sử dụng. Không phụ thuộc Android/Retrofit/Room.
- **Data:** triển khai repository, ánh xạ DTO/entity và quản lý nguồn dữ liệu; UI không gọi API/DAO trực tiếp.
- **AppContainer:** nối dependency khi có implementation; bổ sung ViewModel factory khi ViewModel cần tham số.

Khi làm một màn mới, bắt đầu từ bộ Fragment–ViewModel–UiState–XML trong `feature/`, chốt contract dữ liệu, thêm điều hướng rồi xử lý loading/empty/error/retry. Dùng comment `TODO` để ghi phần còn thiếu; tránh gọi `TODO()` trên luồng người dùng vì sẽ ném exception. Chỉ thêm dependency khi bắt đầu triển khai phần cần dùng.

## Lộ trình triển khai

1. **Nền tảng và tài khoản:** hoàn thiện theme, trạng thái giao diện, Auth → chọn khóa → Home; dùng dữ liệu giả trước khi nối API v2 đã xác nhận.
2. **Học và ôn tập:** nội dung bài học, nộp đáp án, kết quả; từ điển, flashcard và SRS.
3. **Luyện kỹ năng:** OCR, Writing/Speaking cục bộ, chủ đề, ngữ pháp, phát âm và trò chơi.
4. **Kiểm tra và hỗ trợ học:** lưu nháp, upload/nộp bài, chờ chấm; kế hoạch, nhắc học, tiến độ và cộng đồng.
5. **Hoàn thiện và phát hành:** kiểm thử API, quyền thiết bị, vòng đời, offline, chữ lớn/TalkBack; cấu hình ký release và quy trình phân phối.

Hiện repository chưa có backend, CI/CD hay cấu hình ký release để phát hành. APK debug phục vụ phát triển và kiểm tra nội bộ. Trước phát hành cần hoàn thiện nghiệp vụ, chốt application ID, quản lý khóa ký riêng và kiểm tra trên thiết bị thật.

## Tài liệu

- [Báo cáo phân tích và thiết kế hệ thống](docs/bao-cao-phan-tich-thiet-ke-he-thong.html) — mở bằng trình duyệt để xem yêu cầu và nghiệp vụ.
- [Hướng dẫn Android Studio](docs/huong-dan-android-studio.md) — cấu hình JDK/SDK, đồng bộ và chạy dự án.
- [Mẫu biến môi trường](.env.example).

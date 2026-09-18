# Android — Empty Views Activity

Khung Kotlin + XML + View Binding với 12 màn placeholder/TODO. Xem [cấu trúc đầy đủ](../docs/cau-truc-du-an-android-views.md).

## Mở trong Android Studio

1. Chọn **File → Open**, mở `D:\Project\Learning_Language_App`. Đây là Gradle root duy nhất; module `:app` nằm ở `android/app`. Không mở riêng thư mục `android/`.
2. Vào **Settings → Build, Execution, Deployment → Build Tools → Gradle**. Gradle JDK chọn **GRADLE_LOCAL_JAVA_HOME**, hoặc chọn **Embedded JDK** tại `D:\AndroidStudio\jbr`.
3. Sync Project with Gradle Files. Cài Android SDK Platform 35 và Build Tools 36.0.0 nếu Studio yêu cầu; chọn module `app` và thiết bị để Run.

Đã thêm `.idea/gradle.xml` và Gradle Wrapper. Trên máy hiện tại, `.gradle/config.properties` chứa `java.home=D\:/AndroidStudio/jbr`; `local.properties` chứa `sdk.dir=C\:/Users/Admin/AppData/Local/Android/Sdk`. Hai file này không commit vì phụ thuộc máy. Máy khác chọn lại Embedded JDK và SDK trong Studio.

Cấu hình IDE ở thư mục repository liên kết build gốc; `settings.gradle.kts` tại gốc ánh xạ `:app` tới `android/app`. Gradle tự đọc version catalog ở `gradle/libs.versions.toml`. Nếu cửa sổ đang mở vẫn giữ cấu hình cũ, đóng và mở lại thư mục ở bước 1 rồi Sync.

JDK và SDK riêng máy được cấu hình tại gốc. Android Studio có thể quản lý JVM của Gradle bằng `gradle/gradle-daemon-jvm.properties`; giữ cấu hình toolchain do IDE tạo. Gradle Wrapper chỉ còn ở gốc; phiên bản được chốt trong `gradle/wrapper/gradle-wrapper.properties`.

## Build từ PowerShell

Chạy trong thư mục gốc `D:\Project\Learning_Language_App`:

```powershell
$env:JAVA_HOME = 'D:\AndroidStudio\jbr'
.\gradlew.bat :app:assembleDebug :app:lintDebug
```

`JAVA_HOME` chỉ áp dụng cho phiên terminal này; nếu có tiêu chí JVM trong `gradle/gradle-daemon-jvm.properties`, Gradle dùng tiêu chí đó cho daemon. AGP dùng Kotlin tích hợp, không cần plugin `org.jetbrains.kotlin.android`. Mã ứng dụng vẫn biên dịch về Java/Kotlin 17.

## Phần đã có và TODO

- MainActivity, View Binding, theme DayNight, xử lý window insets và navigation 5 tab.
- 12 bộ Fragment–ViewModel–UiState–XML, cùng graph đăng ký màn.
- 11 repository interface giữ chỗ; README TODO cho data, domain model/use case và core.
- Launcher icon adaptive, palette sáng/tối, quy tắc backup, cấu hình chạy `app` và hai test mẫu tương tự template Android Studio.
- Chưa có API, đăng nhập thật, dữ liệu học, màn chi tiết, database hay quyền camera/micro.
- Dùng comment TODO để giữ chỗ; không gọi `TODO()` làm ứng dụng crash.

Màn mở đầu là Home để xem khung; 7 màn ngoài 5 tab chưa có luồng truy cập trên UI. Thay icon dùng chung và từng layout khi triển khai. Gradle tạo các class `*Binding` khi build.

Để chạy test mẫu và đóng gói APK kiểm thử:

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebugAndroidTest
```

Chạy kiểm thử instrumented trên emulator/thiết bị bằng `:app:connectedDebugAndroidTest`. Test cộng số của template chỉ xác nhận hệ thống test hoạt động, không xác nhận nghiệp vụ.

# Language Learning · Study Chinese

Ứng dụng Android học tiếng Trung HSK 3.0 và tiếng Anh IELTS Academic, dùng **Kotlin + Jetpack Compose + Material 3**.

## Trạng thái giao diện

Đã chuyển khung Fragment/XML sang **132 màn Compose**, chia theo **14 nhóm tính năng**, dựa trên [Study Chinese — Mobile Design](https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=172-47).

- Có 5 tab: Hôm nay, Học tập, Ôn tập, Tra cứu, Cá nhân.
- Các màn cùng tác vụ dùng chung file và tham số trạng thái; mỗi biến thể có Preview và đường dẫn frame Figma. Xem bảng các màn đã gộp trong `docs/compose-ui.md`.
- Sau khi gộp các trạng thái tương tự, còn **110 file màn hình** (giảm từ 132); mã route của các biến thể được giữ nguyên.
- Nội dung trong các màn là **dữ liệu mẫu của thiết kế**, gồm cả trạng thái đã gửi/đã lưu/kết quả. Không phải dữ liệu thật.
- Chuyển màn, chuyển tab, quay lại và nhập văn bản là thao tác giao diện. Đăng nhập, gửi, lưu, xóa, API, chấm bài, OCR, ghi âm và chatbot chưa được triển khai; xem comment `// TO-DO:`.
- Chữ và bố cục có thể co giãn; màn cuộn, hỗ trợ bàn phím, system insets và sáng/tối.
- Bản sáng dùng màu và nội dung đã đọc từ Figma. Bản tối là ánh xạ màu tương ứng, **chưa đối chiếu trực tiếp đầy đủ với trang Dark Screens** ; trang redesign hiện chỉ có bản sáng.
- Icon được xuất từ Figma và chuyển nguyên path sang Android VectorDrawable; Quicksand và Noto Sans đóng gói offline kèm OFL. Chữ Hán dùng font fallback của Android khi cần.

Xem [danh mục màn và hướng dẫn bảo trì](docs/compose-ui.md), [nguồn thiết kế](docs/design/README.md).

Đã đồng bộ bản Green Learning ngày 23/09/2026: nền trắng, Quicksand, nút xanh bo 12dp; bố trí lại 5 tab, giữ khóa HSK/IELTS khi chuyển tab. Xem [kết quả kiểm chứng](docs/design/verification.md).

## Cấu trúc

```text
app/src/main/java/com/example/languagelearning/
├── MainActivity.kt
├── app/
│   ├── navigation/       # NavHost, 5 tab, danh sách route
│   └── di/               # AppContainer cho tích hợp nghiệp vụ sau
├── core/ui/
│   ├── theme/            # Màu semantic, Quicksand/CJK, sáng/tối
│   ├── components/       # Screen, Panel, Text, Button, Field, Audio, Progress
│   └── navigation/       # ScreenEntry, ScreenActions
├── feature/
│   ├── auth/             # 8 màn tài khoản
│   ├── course/           # 7 màn khóa học
│   ├── home/             # 2 màn trang chủ
│   ├── lesson/           # 10 màn bài học
│   ├── review/           # 9 màn ôn tập
│   ├── lookup/           # 15 màn tra cứu/OCR/lịch sử
│   ├── practice/         # 19 màn luyện tập
│   ├── assessment/       # 17 màn kiểm tra
│   ├── planner/          # 9 màn kế hoạch
│   ├── progress/         # 2 màn tiến độ
│   ├── community/        # 12 màn cộng đồng
│   ├── profile/          # 9 màn cá nhân
│   ├── state/            # 7 màn trạng thái hệ thống
│   └── chat/             # 6 màn chatbot
│       ├── screens/      # Composable theo tác vụ, dùng chung cho các trạng thái
│       ├── navigation/   # Đăng ký các route của tính năng
│       └── components/   # Thành phần riêng nếu có
├── domain/               # Model / repository contract / use case tương lai
└── data/                 # Repository implementation tương lai
```

Chuỗi hiển thị nằm trong `res/values/strings_<feature>.xml`. Không dùng JSON hay Figma API để render lúc chạy; mọi màn đều là Composable Kotlin.

## Mở và chạy

Mở thư mục chứa `settings.gradle.kts` trong Android Studio, Sync Gradle rồi Run `app`.

- AGP 9.0.1, Kotlin/Compose compiler 2.2.10, Gradle 9.5.0.
- Compose UI/Foundation 1.8.0, Material 3 1.3.2, Navigation Compose 2.8.9.
- compileSdk/targetSdk 35, minSdk 26; bytecode JVM 17.
- Gradle daemon theo `gradle/gradle-daemon-jvm.properties` (JetBrains JDK 25).
- SDK riêng máy nằm trong `local.properties`. Không cần API key/backend để xem giao diện.

```powershell
$env:JAVA_HOME = 'D:\AndroidStudio\jbr' # sửa theo máy của bạn
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest
```

APK: `app/build/outputs/apk/debug/app-debug.apk`. Báo cáo test/lint: `app/build/reports/`.

## Xem mọi màn mẫu

Mỗi file màn hình có `@Preview` để xem trong Android Studio. Bản debug có thêm `UiCatalogActivity`, không có trong release:

```powershell
adb shell am start -n com.example.languagelearning/.debug.UiCatalogActivity
# Mở thẳng một màn theo mã Figma:
adb shell am start -n com.example.languagelearning/.debug.UiCatalogActivity --es route AUTH-05
```

Catalog cho phép xem cả màn kết quả/lỗi đang chưa có nghiệp vụ dẫn tới. Ứng dụng chính luôn mở Home.

## Tích hợp nghiệp vụ sau

1. Thêm `<Feature>UiState`, ViewModel và callback có kiểu trong tính năng tương ứng.
2. Thay nội dung mẫu bằng tham số state của Composable; giữ Preview với dữ liệu mẫu.
3. Nối callback `ScreenActions.perform` vào ViewModel/use case; chỉ chuyển sang màn thành công sau khi có kết quả thật.
4. Repository/use case đi qua `AppContainer`; UI không gọi API, database hoặc dịch vụ thiết bị trực tiếp.
5. Thêm kiểm thử cho hành vi thực tế khi bắt đầu triển khai nghiệp vụ.

Không gọi `TODO()` trên luồng người dùng vì hàm đó ném exception. Sử dụng comment `// TO-DO: ...`.

## Tài liệu khác

- [Báo cáo phân tích và thiết kế hệ thống](docs/bao-cao-phan-tich-thiet-ke-he-thong.html)
- [Thiết kế database: ERD, PostgreSQL và Android Room](docs/database/README.md)
- [Hướng dẫn Android Studio](docs/huong-dan-android-studio.md)
- [.env.example](.env.example) — chưa được Gradle/ứng dụng đọc; backend còn để trống.

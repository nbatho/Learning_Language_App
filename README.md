# Language Learning · Study Chinese

Ứng dụng Android học tiếng Trung HSK 3.0 và tiếng Anh IELTS Academic, dùng **Kotlin + Jetpack Compose + Material 3**.

## Trạng thái giao diện

**Cập nhật 17/10/2026 · Figma V2:** đã triển khai đủ **161/161 frame** trong [Study Chinese — Mobile Design](https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=181-2406). Ứng dụng có **165 route** gồm màn đặt mật khẩu mới AUTH-09, tùy chọn học PROFILE-10, bảo mật PROFILE-11 (đổi mật khẩu, đăng xuất mọi thiết bị, xóa tài khoản) và tự luyện Viết/Nói PRACTICE-23. Xem phạm vi và kiểm chứng V2 và [danh mục từng frame](docs/design/v2-manifest.json).

- Năm tab: Hôm nay, Học tập, Ôn tập, Tra cứu, Cá nhân; dùng ngôn ngữ học đã lưu trong **Cá nhân → Cài đặt → Tùy chọn học**. Chọn Tiếng Anh hoặc Tiếng Trung rồi lưu để chuyển ngôn ngữ; tài khoản chưa chọn mặc định học tiếng Trung.
- Trang chủ và danh mục khóa học chỉ hiển thị ngôn ngữ đang học. Khi đổi ngôn ngữ, ứng dụng bỏ lựa chọn bài/khóa học và lịch sử điều hướng cũ để tránh hiển thị lẫn nội dung.
- Toàn bộ màn học, ôn tập, tra cứu, luyện tập, kiểm tra, kế hoạch, tiến độ, tài khoản, chữ Hán và các trạng thái đều có giao diện V2. Sáu màn AI thuộc nhóm phát triển sau cũng có trong catalog.
- Compose native dùng Nunito và Noto Sans SC offline, tài nguyên SVG/PNG gốc từ Figma, màn cuộn, bàn phím và Android system insets.
- Tài khoản, hồ sơ và cài đặt nhắc học đồng bộ qua API. Giao diện và dữ liệu thiết bị được quản lý trên Android.
- Trang chủ hiển thị tiến độ khóa học, thẻ ôn đến hạn, lịch hôm nay và thống kê tuần. Trong Cá nhân, người học có thể đặt mục tiêu, xếp lịch theo giờ rảnh và quản lý từng buổi học.
- Luyện câu giữ chọn/gỡ từ, kiểm tra, pinyin, điểm lượt đầu, luyện lại và khôi phục nháp. Chữ Hán có vùng viết, hoàn tác, xóa và ẩn mẫu.
- Khóa học và bài học đã nối API: danh mục, ghi danh, mô-đun, nội dung và tiến độ bài; màn chính không dùng dữ liệu khóa/bài mẫu. Xem luồng và kiểm chứng.
- Bài tập trắc nghiệm/sắp xếp đã nối API: phiên luyện, nộp đáp án, feedback, kết quả, luyện lại và khôi phục request khi mất mạng. Xem bài tập.
- Trò chơi từ vựng đã nối API cho ghép cặp và trắc nghiệm: tạo/khôi phục phiên, gửi đáp án, kết thúc và xem điểm từ máy chủ. Khi mất phản hồi, app giữ nguyên đáp án và `clientRequestId` để thử lại; phiên 404/409 hoặc hết hạn cho phép bắt đầu lượt mới. ID phiên và thao tác chưa xác nhận được giữ qua cơ chế khôi phục task của Android, tách theo tài khoản/ngôn ngữ/khóa học.
- Luồng phát âm và câu nói trong bài kiểm tra dùng bộ ghi âm WAV và tải bản ghi qua WorkManager. Catalog giữ các khung thiết kế AI trong khi backend chưa có API.
- Giao diện tối dùng các màu chung của bộ 161 frame tối trong Figma.

## Tầng dữ liệu và API

Backend có 106 route nghiệp vụ thuộc 17 nhóm và 2 route health (snapshot 26/11/2026, nhánh `dev` commit `4e1b477`). App khai báo Retrofit cho 106/108 route, DTO khớp schema snapshot. Hai route Google OAuth cho trình duyệt (`GET auth/google/authorize`, `auth/google/callback`) cố ý không khai báo vì Android đăng nhập qua `POST auth/google`. Tùy chọn học được lưu qua `PATCH users/me`; `PATCH users/me/preferences` chỉ còn khai báo cho tới khi backend gỡ. route có body dùng `DELETE` (`users/me`, `planner/plans/{courseId}`) khai báo qua `@HTTP(hasBody = true)`. Các API kế hoạch, thông báo, health và tiến độ khóa học đã được tích hợp. Hàng đợi WorkManager giữ `clientRequestId` của lượt ôn, tự luyện, đáp án trò chơi và câu trả lời kiểm tra khi gửi lại. API quản trị và chấm bài có quyền riêng.

Model đặt trực tiếp trong `domain/model/`, mỗi tính năng một file `<Feature>Models.kt`. Trong `data/<feature>/`, API, DTO, mapper, repository và storage/session nằm trực tiếp cùng cấp; không giữ các folder trung gian chỉ chứa một file.

Tài liệu Markdown trong `docs` chỉ lưu local và được Git ignore. HTML, ảnh, JSON và các tài nguyên khác vẫn được theo dõi. Snapshot contract dùng để kiểm thử nằm trong `app/src/test/resources/backend-contracts.json`; cập nhật bằng `node scripts/export-backend-contracts.mjs <thư mục backend>` (mặc định `../Learning_Language_Backend`). Backend cần chạy `npm ci` trước vì contract import `zod`. Test đối chiếu hai chiều theo verb và path và không giữ số route, nên chỉ cần cập nhật snapshot. Ngoại lệ duy nhất là `notForAndroid`: các route app không bao giờ gọi, kèm lý do; test fail khi backend đã gỡ một route trong đó, để danh sách không bị cũ.

## Cấu trúc

```text
app/src/main/java/com/example/languagelearning/
├── MainActivity.kt
├── app/
│   ├── navigation/       # NavHost, 5 tab, danh sách route
│   └── di/               # AppContainer nối API, session và storage
├── core/ui/
│   ├── theme/            # Màu semantic, Nunito/Noto Sans SC, sáng/tối
│   ├── components/       # Screen, Panel, Text, Button, Field, Audio, Progress
│   └── navigation/       # ScreenDefinition, ScreenArguments, ScreenActions
├── feature/
│   ├── auth/             # 9 route tài khoản, AuthViewModel
│   ├── course/           # 7 màn khóa học
│   ├── home/             # 2 màn trang chủ
│   ├── lesson/           # 10 màn bài học
│   ├── review/           # 11 màn ôn tập
│   ├── lookup/           # 15 màn tra cứu/OCR/lịch sử
│   ├── practice/         # Nhóm writing, speaking, games và danh mục luyện tập
│   ├── assessment/       # 17 màn kiểm tra
│   ├── planner/          # 9 màn kế hoạch
│   ├── progress/         # UI chung tuần/tháng, chia sẻ thống kê với Profile
│   ├── profile/          # 9 màn cá nhân
│   ├── state/            # 7 màn trạng thái hệ thống
│   ├── hanzi/            # 13 màn chữ Hán và vùng viết native
│   └── chat/             # 6 màn chatbot
│       ├── screens/      # Composable theo tác vụ, dùng chung cho các trạng thái
│       ├── navigation/   # Đăng ký các route của tính năng
│       └── components/   # Thành phần riêng nếu có
├── domain/               # Model theo tính năng, repository interface và validation Kotlin thuần
└── data/                 # API, DTO, mapper và repository; đủ khung contract backend
```

Navigation của từng feature nằm trong `navigation/*Navigation.kt`, gồm route constants, metadata catalog và hàm nối destination với Route composable. App chỉ tổng hợp đăng ký; Route của feature nối ViewModel với Screen. Wrapper nhỏ được nhóm theo luồng, component chỉ dùng một màn đặt `private` cùng file. Xem [cấu trúc sau refactor](docs/architecture/feature-refactor.md).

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

## Cấu hình backend và thông báo

Sao chép `.env.example` thành `.env` rồi chọn cấu hình cho bản cần build.

| Bản build | Thuộc tính | Giá trị |
|---|---|---|
| `debug` | `API_BASE_URL_LOCAL` | Mặc định `http://10.0.2.2:3000/api/v2/` trên emulator |
| `staging` | `API_BASE_URL_STAGING` | URL HTTPS của staging, kết thúc bằng `/api/v2/` |
| `release` | `API_BASE_URL_PRODUCTION` | URL HTTPS của production, kết thúc bằng `/api/v2/` |

Khai báo bốn giá trị công khai `FIREBASE_APP_ID`, `FIREBASE_PROJECT_ID`, `FIREBASE_API_KEY`, `FIREBASE_SENDER_ID` từ ứng dụng Android trong Firebase. Worker thông báo backend dùng cùng dự án Firebase. Bản build để trống các giá trị này vẫn có màn cài đặt và lịch sử nhắc học qua API. [Tài liệu Firebase Messaging cho Android](https://firebase.google.com/docs/cloud-messaging/android/get-started)

## Xem mọi màn mẫu

Mỗi file màn hình có `@Preview` để xem trong Android Studio. Bản debug có thêm `UiCatalogActivity`, không có trong release:

```powershell
adb shell am start -n com.example.languagelearning/.debug.UiCatalogActivity
# Mở thẳng một màn theo mã Figma:
adb shell am start -n com.example.languagelearning/.debug.UiCatalogActivity --es route AUTH-05
```

Catalog cho phép xem màn mẫu mà không gọi API. Ứng dụng chính mở Trang chủ khi có phiên và mở Đăng nhập khi không khôi phục được phiên. Reset deep link mở màn đặt mật khẩu mới.

## Tích hợp nghiệp vụ sau

1. Thêm `<Feature>UiState`, ViewModel và callback có kiểu trong tính năng tương ứng.
2. Thay nội dung mẫu bằng tham số state của Composable; giữ Preview với dữ liệu mẫu.
3. Nối callback `ScreenActions.perform` vào ViewModel/use case; chỉ chuyển sang màn thành công sau khi có kết quả thật.
4. Repository/use case đi qua `AppContainer`; UI không gọi API, database hoặc dịch vụ thiết bị trực tiếp.
5. Thêm kiểm thử cho hành vi thực tế khi bắt đầu triển khai nghiệp vụ.

Không gọi `TODO()` trên luồng người dùng vì hàm đó ném exception. Sử dụng comment `// TO-DO: ...`.

## Kiểm thử nhắc học qua FCM

Có thể kiểm chứng FE-23 trên máy với API, cơ sở dữ liệu thử nghiệm và worker thông báo cục bộ. Trong `.env` của Android, đặt bốn biến `FIREBASE_*` theo ứng dụng `com.example.languagelearning` trên Firebase và trỏ bản debug tới API thử nghiệm. Trong môi trường backend, đặt `PUSH_PROVIDER=fcm` cùng `FCM_PROJECT_ID`, `FCM_CLIENT_EMAIL` và `FCM_PRIVATE_KEY` từ service account của cùng dự án Firebase. Dùng cùng cơ sở dữ liệu cho API và worker, rồi chạy `npm run worker:notifications` từ repo backend.

Ngày 26/11/2026, API và worker dùng dữ liệu thử nghiệm trên máy. Emulator Pixel 10a đăng ký thiết bị qua API. Worker gửi một lượt nhắc qua FCM HTTP v1, Android hiện một thông báo khi app ở nền, chạm vào mở đúng buổi ôn và lịch sử báo “Đã chuyển tới Firebase”. Khi đăng xuất trước giờ nhắc tiếp theo, backend thu hồi thiết bị và worker bỏ qua lượt gửi. Khi xóa tài khoản thử nghiệm riêng, API thu hồi thiết bị trước khi xóa tài khoản.

## Tài liệu khác

- [Báo cáo phân tích và thiết kế hệ thống](docs/bao-cao-phan-tich-thiet-ke-he-thong.html)
- Thiết kế database: ERD, PostgreSQL và Android Room
- Hướng dẫn Android Studio
- [.env.example](.env.example) — sao chép thành `.env` để Gradle tự nạp; ưu tiên `-P`, rồi biến môi trường, rồi `.env`.
- Quy tắc tích hợp API — các bước từ contract backend đến màn hình, theo từng folder.
- Auth và Cá nhân — cấu hình API/Google/reset và quản lý phiên/cài đặt.

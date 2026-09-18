# BTL_Mobile

- [Dự án Android và hướng dẫn mở Android Studio](android/README.md).
- [Cấu trúc Empty Views Activity — Kotlin/XML](docs/cau-truc-du-an-android-views.md).
- [Phương án kiến trúc Compose](docs/cau-truc-du-an-android-compose.md).

Mở thư mục gốc repository trong Android Studio để Sync và Run module `app`. Cấu hình Gradle nằm ở gốc, version catalog ở `gradle/libs.versions.toml`, mã nguồn module ở `android/app`. Thư mục `android/` không còn là một Gradle build độc lập.

## Cấu hình môi trường

File `.env` là cấu hình riêng máy và được Git bỏ qua; [.env.example](.env.example) là mẫu dùng chung. Khi clone dự án, tạo file nếu chưa có:

```powershell
if (-not (Test-Path -LiteralPath .env)) {
    Copy-Item -LiteralPath .env.example -Destination .env
}
```

`API_BASE_URL` đang để trống, dành cho endpoint backend được xác nhận sau. Hiện Gradle và ứng dụng **chưa đọc `.env`**; không cần điền biến này để build khung. Khi tích hợp API cần bổ sung cơ chế đọc và kiểm tra cấu hình. Đường dẫn SDK/JDK vẫn cấu hình bằng `local.properties` và Android Studio.

`.gitignore` bỏ qua cache/build, cấu hình IDE riêng máy, file môi trường và khóa ký ứng dụng. Giữ `.env.example`, Gradle Wrapper, version catalog và cấu hình build trong Git. Không đưa bí mật server vào cấu hình được đóng gói trong APK.

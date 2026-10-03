# Data: profile

`ApiProfileRepository` triển khai contract `ProfileRepository`, lấy/sửa tên và liên kết Google qua `SessionManager.authorized`. Dùng chung model `User` cho API và UI; không cần DAO/mapper. Theme/nhắc học/dữ liệu thiết bị do các lớp lưu trữ nhỏ trong `core` xử lý.

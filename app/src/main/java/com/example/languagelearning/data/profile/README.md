# Data: profile

`ApiProfileRepository` triển khai `ProfileRepository`: lấy/sửa tên, lưu tùy chọn học và liên kết Google qua `SessionManager.authorized`. `ApiProgressRepository` gọi thống kê tuần/tháng của tài khoản; giữ nguyên số đếm và độ chính xác nullable từ server. Dùng chung model `User` cho API và UI; không cần DAO/mapper. Theme/nhắc học/dữ liệu thiết bị do các lớp lưu trữ nhỏ trong `core` xử lý. Xem [module Cá nhân](../../../../../../../../../docs/personal-module.md).

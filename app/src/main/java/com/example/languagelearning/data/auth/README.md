# Data: auth

`ApiAuthRepository` triển khai contract `AuthRepository`, mỗi hàm gọi một endpoint của `AuthApi` cho email/OTP/Google/reset, kèm thông báo lỗi theo HTTP status, và chuyển session thành công cho `SessionManager`. Không thêm mapper, DAO hoặc tầng use case chuyển tiếp. Xem `docs/auth-profile.md`.

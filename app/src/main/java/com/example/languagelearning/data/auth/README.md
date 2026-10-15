# Data: auth

`ApiAuthRepository` triển khai contract `AuthRepository`, gọi `LearningApi` cho email/OTP/Google/reset và chuyển session thành công cho `SessionManager`. Không thêm mapper, DAO hoặc tầng use case chuyển tiếp. Xem `docs/auth-profile.md`.

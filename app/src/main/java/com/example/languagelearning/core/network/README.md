# Core: network
`LearningApi` khai báo endpoint auth/user bằng Retrofit. `apiCall` ánh xạ lỗi backend sang thông báo tiếng Việt; `SessionManager.authorized` thêm Bearer và refresh dùng chung. HTTP client được tạo trong `DefaultAppContainer`, không log body/token.

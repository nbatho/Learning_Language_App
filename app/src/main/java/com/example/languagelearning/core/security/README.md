# Core: security
`SessionManager` quản lý access token trong bộ nhớ và refresh dùng chung qua mutex. `SecureTokenStore` mã hóa refresh token bằng AES-GCM/Android Keystore. `GoogleAccount` dùng Credential Manager. Xem `docs/auth-profile.md`.

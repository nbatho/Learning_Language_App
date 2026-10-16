# Core: network
- `ApiClient.kt`: `createRetrofit(baseUrl)` tạo Retrofit dùng chung (timeout, Gson, tự thêm `/` cuối URL). `DefaultAppContainer` tạo một instance rồi `create()` từng interface API; không log body/token.
- `AuthApi.kt` (`/auth`) và `UserApi.kt` (`/users`): mỗi endpoint là một hàm, tên theo handler trong `*.contract.js` của backend, body là data class `*Request` thay cho `Map`. Hai interface nằm ở `core` vì `SessionManager` cần refresh/logout/hồ sơ.
- `ApiResponse.kt`: envelope `{ data, requestId }`; dùng `requireData()` để báo lỗi rõ khi thiếu `data`.
- `ApiError.kt`: `apiCall(status to message) { }` đổi `HttpException` thành `ApiError`. Backend chỉ có một `error.code` cho mỗi HTTP status, nên thông báo riêng của từng endpoint được truyền theo status.
- `SessionManager.authorized` thêm Bearer và refresh dùng chung.
- API của tính năng mới (course, lesson...) đặt trong `data/<feature>/remote/` và tạo từ cùng Retrofit instance. Các bước đầy đủ: [docs/api-integration-rules.md](../../../../../../../../../docs/api-integration-rules.md).

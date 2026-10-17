# Tích hợp courses

`remote/CourseApi.kt` khớp sáu endpoint trong backend `courses.contract.js`. `DefaultCourseRepository` dùng Retrofit chung, `SessionManager.authorized`, `apiCall` và `requireData`; danh sách đọc đầy đủ phân trang. JSON response khớp model domain nên không thêm DTO/mapper chuyển tiếp. Xem `docs/course-lessons.md`.

# Tích hợp lessons

`remote/LessonApi.kt` khớp ba endpoint học viên trong backend `lessons.contract.js`. `DefaultLessonRepository` xử lý Bearer/refresh, phân trang, lỗi truy cập bài và tiến độ. `content`, `stimuli`, `text`, `mediaUrl`, điểm và ngày hoàn thành giữ nullable theo contract; không thay bằng học liệu mẫu. API publish thuộc quản trị, không nằm trong app học viên. Xem `docs/course-lessons.md`.

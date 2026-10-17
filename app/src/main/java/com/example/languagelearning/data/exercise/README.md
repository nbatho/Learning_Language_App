# Bài tập qua API

`remote/ExerciseApi.kt` khớp năm endpoint trong backend `exercises.contract.js`. `DefaultExerciseRepository` dùng Retrofit chung, Bearer qua `SessionManager.authorized`, `apiCall` và `requireData`. Model response khớp domain; chỉ request cần chuyển `ExerciseAnswer.optionIds` thành chuỗi ID cho multiple_choice hoặc mảng ID cho ordering. Không gửi userId, khóa đáp án hoặc điểm từ client.

`FileExerciseDraftStore` lưu atomic theo `files/users/<userId>/exercises/<lessonId>.json` trên IO dispatcher. Chứa request ID, phiên, ID phương án và phản hồi đã xác nhận; không chứa token. Account guard chặn ghi muộn sau logout; `DefaultAppContainer` vô hiệu hóa guard trước khi `LocalUserData` xóa thư mục. Dữ liệu không vào Android backup. Xem `docs/exercises.md`.

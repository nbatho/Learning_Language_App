# Phiên bài tập qua API

`remote/PracticeApi.kt` và `DefaultPracticeRepository` nối ba endpoint mở/khôi phục, đọc và hủy phiên trong `practice.contract.js`. POST mở phiên có thể replay receipt cũ, nên ViewModel luôn GET phiên sau đó để lấy trạng thái hiện tại. Hủy phiên thành công mới mở lượt mới; timeout khi hủy giữ phiên cũ để kiểm tra/gửi lại.

API đề Writing/Speaking và ghi nhận tự luyện chưa nằm trong phạm vi này. Bài tập khách quan dùng `ExerciseRepository`; không gọi nộp batch khi hoàn thành phiên mobile vì backend đã ghi nhận phiên đó vào tiến độ. Xem `docs/exercises.md`.

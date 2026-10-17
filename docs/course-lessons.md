# Khóa học và bài học dùng API

Luồng chính dùng `/api/v2` theo `Learning_Language_Backend/docs/api-guide.md`, contract `courses.contract.js` và `lessons.contract.js`, cùng quy tắc `api-integration-rules.md` trong app.

## API học viên

- `GET courses/languages`, `GET courses`, `GET courses/:courseId`, `GET courses/:courseId/units`.
- `GET courses/me/enrollments`, `POST courses/:courseId/enrollments`.
- `GET lessons?courseId=...&unitId=...`, `GET lessons/:lessonId`, `GET lessons/:lessonId/progress`.

Tất cả yêu cầu đăng nhập, đi qua `SessionManager.authorized`; không truyền userId từ client. Danh sách khóa/bài đọc đến `nextCursor=null`, mỗi trang tối đa 100 mục, giữ thứ tự backend. Mô-đun sắp theo `order`. App không gọi API publish dành cho quản trị viên.

## Luồng app

Tham chiếu giao diện chính là `docs/design/screenshots/v2/study.png` và các component V2 đã có: giữ Nunito, nền Surface, heading xanh đậm, badge học tập xanh nhạt, card bo góc 16 và CTA Primary. Danh mục dùng card điều hướng, chi tiết dùng tiêu đề/mô-đun/CTA, nội dung dùng panel tự giãn theo chữ thực. Không vẽ thanh tiến độ hoặc số liệu khi API chưa cung cấp; trạng thái rỗng/lỗi dùng cùng typography và nút hiện có.

Học tập → Khám phá khóa học → chọn khóa → Tham gia → danh sách bài → nội dung. Khóa đã ghi danh mở thẳng danh sách bài; có lọc ngôn ngữ và mô-đun. Điều hướng chứa `courseId`, `lessonId`, `unitId`; không suy đoán ID từ nhãn HSK/IELTS. Sau khi đăng xuất/đổi tài khoản, ViewModel hủy yêu cầu và xóa dữ liệu đang giữ.

Các route COURSE và LESSON trong ứng dụng chính đọc state API, không dùng danh sách khóa/bài, câu hỏi, lời giải, số bài, điểm, phần trăm hoặc thời lượng mẫu của Figma. Thẻ khóa/bài trên Home cũng dùng khóa thật. Backend chưa có học liệu thì hiển thị trạng thái rỗng; lỗi có nút thử lại. Lỗi tải tiến độ không che nội dung bài đã tải thành công. Hình/âm thanh mở URL học liệu thực bằng ứng dụng hỗ trợ HTTP/HTTPS trên thiết bị.

Nội dung bài có nút Làm bài tập để mở phiên khách quan qua exercises/practice, xem [exercises.md](exercises.md). Các màn câu hỏi/kết quả LESSON dùng phiên API; đọc nội dung không tự đánh dấu hoàn thành bài. Tiến độ chỉ đến từ server.

Preview và catalog debug vẫn giữ tài nguyên giao diện mẫu để đối chiếu thiết kế; chúng không phải nguồn học liệu của app chính. JSON trong thư mục `data/` là nguồn biên soạn/import riêng, không được Android đọc khi chạy, nên không xóa học liệu nguồn. Các chức năng ngoài course/lesson vẫn giữ phạm vi hiện tại.

## Kiểm tra

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
.\gradlew.bat :app:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=com.example.languagelearning.AccountUiTest'
```

MockWebServer kiểm tra chín endpoint học viên, Bearer token, phân trang, trường tùy chọn/null, lỗi quyền/không tồn tại và response thiếu data. ViewModel test kiểm tra ghi danh thất bại, hủy yêu cầu khi chuyển khóa/đăng xuất và lỗi tiến độ. UI test kiểm tra ghi danh → mở bài đúng ID, lỗi → thử lại → rỗng, khách cần đăng nhập. Ảnh kiểm chứng lưu trong external files `learning-api-qa/` của app trên emulator. Các test dùng API giả có kiểm soát, không xác nhận học liệu/quyền trên database thật.

Kết quả 17/10/2026: assembleDebug và lintDebug thành công (0 lỗi lint, còn warning); 31/31 unit test, 6/6 AccountUiTest trên Pixel_10a Android 17 đạt. Đã xem ảnh màn chi tiết khóa và nội dung bài trong `app/build/learning-api-qa/`. Backend local trả 200 cho `/health` và `/health/ready`; `/api/v2/courses` trả 401 khi không có token, đúng contract. Luồng học liệu thật cần tài khoản đã đăng nhập và nội dung được phát hành.

# Bài tập trong app

Theo `api-integration-rules.md`, backend `docs/api-guide.md`, `exercises.contract.js` và phần phiên trong `practice.contract.js`. Không đổi API/database/backend trong lần tích hợp này.

## Phạm vi

- `GET exercises/lessons/:lessonId`, `GET exercises/:exerciseId`.
- `POST exercises/:exerciseId/attempts`.
- `POST exercises/lessons/:lessonId/attempts`, `GET exercises/attempts/:attemptId` có service/repository và test; luồng mobile không nộp batch để tránh đếm đôi.
- `POST practice/sessions`, `GET practice/sessions/:sessionId`, `POST practice/sessions/:sessionId/abandon`.

Tất cả đường dẫn nằm dưới `/api/v2` và yêu cầu JWT. `AppContainer` dùng cùng Retrofit/session với course/lesson. Composable chỉ nhận state/callback; ViewModel nhận interface domain.

## Luồng người học

Học tập → khóa đã ghi danh → bài học → **Làm bài tập**. Server quyết định danh sách câu bắt buộc và chấm đáp án. App hỗ trợ multiple_choice và ordering cho cả en/zh, pinyin tùy chọn, gỡ ô đã chọn, phản hồi/lời giải, câu tiếp theo, luyện lại câu, kết quả lượt đầu và mở lượt mới. Dạng `other` báo chưa hỗ trợ; không chấm hoặc bỏ qua giả để hoàn thành bài.

Các route bài tập LESSON-03/04/05/10 và PRACTICE-08/20/21/22, WRITING-* trong app chính dùng phiên API. Nếu chưa chọn bài, app đưa về khóa/danh sách bài thật. Catalog/Preview vẫn giữ mẫu để đối chiếu thiết kế. Những phần tự luyện Writing/Speaking, trò chơi và chấm phát âm giữ phạm vi riêng.

Giao diện dựa trên `feature/practice/screens/WritingPresentation.kt`, `core/ui/v2/generated/WritingLayouts.kt` và component V2 đang có: giữ typography Nunito/Noto Sans, card bo 16, badge/tô màu lựa chọn, vùng đáp án + ngân hàng từ, feedback và CTA cuối màn. Không hiển thị thời lượng hay điểm mẫu. Từ tiếng Trung không bị tách theo dấu cách; lựa chọn dựa trên ID ngay cả khi hai phương án có cùng chữ.

## Khôi phục và chống ghi trùng

- Lưu request mở phiên trước khi POST. Sau POST luôn GET vì response idempotency có thể là snapshot cũ.
- Lưu toàn bộ payload nộp đáp án trước HTTP. Mất phản hồi thì khóa chỉnh lựa chọn, gửi lại cùng ID/payload, kể cả khi app bị khởi động lại. Lỗi lưu file chặn gửi HTTP.
- Luyện lại do người học chủ động dùng request ID mới và `retryOfAnswerId` từ phản hồi trước. Điểm lượt đầu lấy từ `correctCount`/`totalCount` của GET phiên; không cộng điểm luyện lại ở client.
- GET phiên quyết định câu chưa trả lời. Với phiên khôi phục từ thiết bị khác, app bỏ qua câu đã trả lời và không tự tạo phản hồi chưa nhận được.
- Lỗi đọc phiên sau khi nộp thành công giữ feedback đã xác nhận; nút tiếp theo thử đọc lại, không nộp đáp án lần nữa.
- Khi 409/version thay đổi, app chặn nộp và cho đồng bộ/mở lượt mới. Phiên đang mở chỉ bị thay thế sau khi hủy thành công. Thao tác mở lượt mới có xác nhận trong UI.
- Draft riêng theo user/bài, không lưu token, không sao lưu. Logout chặn ghi muộn và dọn dữ liệu. Thoát bài giữ draft/phiên để tiếp tục; quay lại nội dung bài sẽ tải lại tiến độ server.

## Kiểm chứng

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest
.\gradlew.bat :app:connectedDebugAndroidTest '-Pandroid.testInstrumentationRunnerArguments.class=com.example.languagelearning.AccountUiTest,com.example.languagelearning.ExerciseStorageTest'
```

MockWebServer kiểm tra tám endpoint, shape value chuỗi/mảng, Bearer, request ID/payload, nullable/optional, status và response thiếu data. ViewModel kiểm tra mất phản hồi + tạo lại ViewModel, khôi phục lựa chọn, retry và điểm đầu, phiên có câu đã trả lời, lỗi đọc phiên/lưu file/hủy phiên, version đổi, logout và danh sách rỗng. UI test đi từ khóa/bài đến chọn đáp án, replay, luyện lại, ordering và kết quả. Storage test dùng AtomicFile thật, tạo lại store và chặn ghi sau logout. Các fixture/chấm đáp án giả chỉ nằm trong test; chưa xác nhận học liệu của tài khoản thật trên backend.

Kết quả 17/10/2026: build debug, APK test và lintDebug thành công (0 lỗi lint, còn warning); 44/44 unit test, 8/8 test AccountUiTest + ExerciseStorageTest trên Pixel_10a Android 17 đạt. Đã kiểm tra ảnh ordering và kết quả tại `app/build/outputs/connected_android_test_additional_output/debugAndroidTest/connected/Pixel_10a(AVD) - 17/learning-api-qa/`. Màn mới đặt lại vị trí cuộn khi chuyển câu/kết quả để thanh quay lại luôn hiển thị.

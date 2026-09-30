# Giao diện Compose — cấu trúc và bảo trì

## Quy ước

- `feature/<tính năng>/screens/<TênMàn>Screen.kt`: một màn theo tác vụ; trạng thái gần nhau dùng chung bố cục và tham số enum `state`. Mỗi trạng thái vẫn có Preview và link frame Figma.
- `feature/<tính năng>/navigation/*Screens.kt`: khai báo route, nhãn, trạng thái thanh tab.
- `feature/<tính năng>/components/`: thành phần chỉ dùng trong tính năng đó.
- `core/ui/components/`: component dùng lại giữa các tính năng. Không gọi repository tại đây.
- `core/ui/theme/`: vai trò màu, cỡ chữ, font, sáng/tối.
- `res/values/strings_<tính năng>.xml`: chuỗi mẫu từ thiết kế, độc lập bố cục.
- `app/navigation/`: điều hướng và 5 tab. Route giữ mã Figma để dễ đối chiếu.
- `src/debug/`: catalog dùng để duyệt màn mẫu; không đóng gói vào bản release.

Các màn là mã Kotlin Compose trực tiếp, không dùng engine dựng UI từ JSON. Nguồn thiết kế hiện tại và kết quả kiểm chứng nằm trong `docs/design/README.md`.

## Redesign Green Learning

Quicksand cho tiếng Việt/Latin; Noto Sans và fallback CJK cho chữ Hán. Token tập trung trong StudyColors/StudyTypography. TodayOverview và StudyHub dùng chung bố cục HSK/IELTS; StudyHeader và StudyNavigationRow giữ nhịp chữ/khoảng cách. StudyNavigation ánh xạ tab theo khóa đang chọn, các route dùng chung giữ nguyên ngữ cảnh khóa.

## Phạm vi hành vi

`ScreenActions.navigate` và `back` chỉ đổi màn. `ScreenActions.perform` để trống với `// TO-DO`; chưa gọi API, xác thực, lưu/xóa dữ liệu, SRS, chấm bài, nhận dạng chữ, ghi âm hay mô hình AI.

Ô nhập giữ văn bản bằng `rememberSaveable` để kiểm tra bàn phím và xoay màn. Đây không phải lưu bản nháp xuống database. Các màn kết quả/đã gửi/đã lưu là **mẫu thiết kế tĩnh**, truy cập riêng qua Preview/catalog. Không dùng nội dung mẫu này làm thông báo thành công của một thao tác thật.

Khi nối nghiệp vụ, thêm state bất biến và callback có kiểu ở tính năng, truyền vào màn; giữ dữ liệu giả trong Preview. Các repository contract và AppContainer cũ vẫn được giữ nguyên. Những ViewModel/UiState cũ chỉ chứa placeholder đã được bỏ để tránh hiểu nhầm chúng đang điều khiển UI mới.

## Cách xem và kiểm tra

```powershell
adb shell am start -n com.example.languagelearning/.debug.UiCatalogActivity
adb shell am start -n com.example.languagelearning/.debug.UiCatalogActivity --es route REVIEW-03
```

Màn chính dùng system bars Android thật, không vẽ lại đồng hồ/thanh pin từ Figma iOS. Nội dung giới hạn 600dp ở thiết bị rộng; dùng auto-height và cuộn. Footer ghim dưới ở chế độ dọc, chuyển vào nội dung cuộn khi chiều cao khả dụng dưới 420dp để tránh bàn phím hoặc landscape che nội dung.

`ComposeScreenSmokeTest` render từng màn ở 320×568dp với fontScale 1.0 (sáng) và 1.3 (tối), kiểm tra 5 tab, giữ ngữ cảnh IELTS/HSK, lối vào chatbot/kế hoạch và nút đăng nhập chưa triển khai. Smoke test phát hiện lỗi khởi tạo/bố cục, **không phải kiểm thử pixel-perfect hay nghiệp vụ**.

## Danh mục 132 màn

| Route | Màn | File |
|---|---|---|
| AUTH-01 | Học mỗi ngày. Tiến xa hơn. | [WelcomeScreen.kt](../app/src/main/java/com/example/languagelearning/feature/auth/screens/WelcomeScreen.kt) |
| AUTH-02 | Khám phá khóa học | [ExploreCoursesScreen.kt](../app/src/main/java/com/example/languagelearning/feature/auth/screens/ExploreCoursesScreen.kt) |
| AUTH-03 | Tạo tài khoản | [RegisterScreen.kt](../app/src/main/java/com/example/languagelearning/feature/auth/screens/RegisterScreen.kt) |
| AUTH-04 | Xác minh email | [VerifyEmailScreen.kt](../app/src/main/java/com/example/languagelearning/feature/auth/screens/VerifyEmailScreen.kt) |
| AUTH-05 | Chào mừng trở lại | [LoginScreen.kt](../app/src/main/java/com/example/languagelearning/feature/auth/screens/LoginScreen.kt) |
| AUTH-06 | Khôi phục mật khẩu | [ResetPasswordScreen.kt](../app/src/main/java/com/example/languagelearning/feature/auth/screens/ResetPasswordScreen.kt) |
| AUTH-07 | Mã chưa hợp lệ | [VerifyEmailScreen.kt](../app/src/main/java/com/example/languagelearning/feature/auth/screens/VerifyEmailScreen.kt) |
| AUTH-08 | Kiểm tra email | [ResetEmailSentScreen.kt](../app/src/main/java/com/example/languagelearning/feature/auth/screens/ResetEmailSentScreen.kt) |
| COURSE-01 | Bạn muốn học gì? | [ChooseCourseScreen.kt](../app/src/main/java/com/example/languagelearning/feature/course/screens/ChooseCourseScreen.kt) |
| COURSE-02 | HSK 3.0 Nền tảng cấp 1 | [HskCourseDetailScreen.kt](../app/src/main/java/com/example/languagelearning/feature/course/screens/HskCourseDetailScreen.kt) |
| COURSE-03 | IELTS Academic | [IeltsCourseDetailScreen.kt](../app/src/main/java/com/example/languagelearning/feature/course/screens/IeltsCourseDetailScreen.kt) |
| COURSE-04 | Khóa học của bạn | [MyCoursesScreen.kt](../app/src/main/java/com/example/languagelearning/feature/course/screens/MyCoursesScreen.kt) |
| COURSE-05 | Chuyển khóa học | [SwitchCourseScreen.kt](../app/src/main/java/com/example/languagelearning/feature/course/screens/SwitchCourseScreen.kt) |
| COURSE-06 | Khóa học của bạn | [MyCoursesScreen.kt](../app/src/main/java/com/example/languagelearning/feature/course/screens/MyCoursesScreen.kt) |
| COURSE-07 | Lộ trình IELTS | [IeltsRoadmapScreen.kt](../app/src/main/java/com/example/languagelearning/feature/course/screens/IeltsRoadmapScreen.kt) |
| HOME-01 | Chào buổi sáng, An | [HomeScreen.kt](../app/src/main/java/com/example/languagelearning/feature/home/screens/HomeScreen.kt) |
| HOME-02 | Một bước gần hơn | [HomeScreen.kt](../app/src/main/java/com/example/languagelearning/feature/home/screens/HomeScreen.kt) |
| LESSON-01 | Lộ trình của bạn | [LessonRoadmapScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lesson/screens/LessonRoadmapScreen.kt) |
| LESSON-02 | Chào hỏi mỗi ngày | [LessonOverviewScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lesson/screens/LessonOverviewScreen.kt) |
| LESSON-03 | Nghe và chọn nghĩa | [ListeningQuestionScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lesson/screens/ListeningQuestionScreen.kt) |
| LESSON-04 | Câu trả lời đã chọn | [ListeningQuestionScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lesson/screens/ListeningQuestionScreen.kt) |
| LESSON-05 | Bạn đã làm tốt! | [LessonResultScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lesson/screens/LessonResultScreen.kt) |
| LESSON-06 | Hiểu thêm một chút | [GrammarExplanationScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lesson/screens/GrammarExplanationScreen.kt) |
| LESSON-07 | Everyday conversations | [EnglishLessonScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lesson/screens/EnglishLessonScreen.kt) |
| LESSON-08 | Học tiếp mỗi ngày | [NextLessonsScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lesson/screens/NextLessonsScreen.kt) |
| LESSON-09 | Tạm rời bài học? | [LeaveLessonScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lesson/screens/LeaveLessonScreen.kt) |
| LESSON-10 | Complete the notes | [NoteCompletionScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lesson/screens/NoteCompletionScreen.kt) |
| REVIEW-01 | Đến lúc ôn lại | [ReviewHomeScreen.kt](../app/src/main/java/com/example/languagelearning/feature/review/screens/ReviewHomeScreen.kt) |
| REVIEW-02 | Bạn còn nhớ chứ? | [FlashcardScreen.kt](../app/src/main/java/com/example/languagelearning/feature/review/screens/FlashcardScreen.kt) |
| REVIEW-03 | Bạn nhớ đến đâu? | [FlashcardScreen.kt](../app/src/main/java/com/example/languagelearning/feature/review/screens/FlashcardScreen.kt) |
| REVIEW-04 | Thêm một bước tiến | [ReviewResultScreen.kt](../app/src/main/java/com/example/languagelearning/feature/review/screens/ReviewResultScreen.kt) |
| REVIEW-05 | Lọc thẻ ôn | [ReviewFiltersScreen.kt](../app/src/main/java/com/example/languagelearning/feature/review/screens/ReviewFiltersScreen.kt) |
| REVIEW-06 | Ready to remember? | [EnglishFlashcardScreen.kt](../app/src/main/java/com/example/languagelearning/feature/review/screens/EnglishFlashcardScreen.kt) |
| REVIEW-07 | Thẻ của bạn | [ManageCardsScreen.kt](../app/src/main/java/com/example/languagelearning/feature/review/screens/ManageCardsScreen.kt) |
| REVIEW-08 | How well did you remember? | [EnglishFlashcardScreen.kt](../app/src/main/java/com/example/languagelearning/feature/review/screens/EnglishFlashcardScreen.kt) |
| REVIEW-09 | Ôn từ học thuật | [AcademicReviewScreen.kt](../app/src/main/java/com/example/languagelearning/feature/review/screens/AcademicReviewScreen.kt) |
| LOOKUP-01 | Một từ mới, một khám phá. | [LookupHomeScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lookup/screens/LookupHomeScreen.kt) |
| LOOKUP-02 | Kết quả tra cứu | [LookupResultsScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lookup/screens/LookupResultsScreen.kt) |
| LOOKUP-03 | Từ mới của bạn | [ChineseWordScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lookup/screens/ChineseWordScreen.kt) |
| LOOKUP-04 | Đưa chữ vào khung | [CameraScanScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lookup/screens/CameraScanScreen.kt) |
| LOOKUP-05 | Chọn ảnh có chữ | [ChooseImageScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lookup/screens/ChooseImageScreen.kt) |
| LOOKUP-06 | Kiểm tra chữ nhận dạng | [OcrConfirmationScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lookup/screens/OcrConfirmationScreen.kt) |
| LOOKUP-07 | Camera chưa được cho phép | [CameraPermissionScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lookup/screens/CameraPermissionScreen.kt) |
| LOOKUP-08 | Lịch sử tra cứu | [SearchHistoryScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lookup/screens/SearchHistoryScreen.kt) |
| LOOKUP-09 | Đã thêm thẻ | [CardAddedScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lookup/screens/CardAddedScreen.kt) |
| LOOKUP-10 | Chưa có từ này | [WordNotFoundScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lookup/screens/WordNotFoundScreen.kt) |
| LOOKUP-11 | Khám phá từ mới | [LookupHomeScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lookup/screens/LookupHomeScreen.kt) |
| LOOKUP-12 | library | [EnglishWordScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lookup/screens/EnglishWordScreen.kt) |
| LOOKUP-13 | Đã thêm thẻ tiếng Anh | [CardAddedScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lookup/screens/CardAddedScreen.kt) |
| LOOKUP-HISTORY-EMPTY | empty | [SearchHistoryScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lookup/screens/SearchHistoryScreen.kt) |
| LOOKUP-HISTORY-RESULTS | xuéxí | [HistoryResultsScreen.kt](../app/src/main/java/com/example/languagelearning/feature/lookup/screens/HistoryResultsScreen.kt) |
| PRACTICE-01 | Luyện theo cách bạn thích | [PracticeHomeScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/PracticeHomeScreen.kt) |
| PRACTICE-02 | Từ vựng · Chào hỏi | [TopicVocabularyScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/TopicVocabularyScreen.kt) |
| PRACTICE-03 | Ngữ pháp theo mức | [GrammarLevelsScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/GrammarLevelsScreen.kt) |
| PRACTICE-04 | Nói lời chào đầu tiên | [PronunciationScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/PronunciationScreen.kt) |
| PRACTICE-05 | Đang lắng nghe… | [RecordingScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/RecordingScreen.kt) |
| PRACTICE-06 | Nghe lại trước khi gửi | [RecordingPreviewScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/RecordingPreviewScreen.kt) |
| PRACTICE-07 | Tự luyện IELTS | [IeltsPracticeScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/IeltsPracticeScreen.kt) |
| PRACTICE-08 | Write your ideas | [WritingPracticeScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/WritingPracticeScreen.kt) |
| PRACTICE-09 | Talk about your day | [SpeakingPracticeScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/SpeakingPracticeScreen.kt) |
| PRACTICE-10 | Chơi cùng từ vựng | [VocabularyGamesScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/VocabularyGamesScreen.kt) |
| PRACTICE-11 | Tìm cặp phù hợp | [MatchingGameScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/MatchingGameScreen.kt) |
| PRACTICE-12 | Chọn thật nhanh | [QuickChoiceGameScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/QuickChoiceGameScreen.kt) |
| PRACTICE-13 | Micro chưa được cho phép | [MicrophonePermissionScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/MicrophonePermissionScreen.kt) |
| PRACTICE-14 | Bản ghi bị gián đoạn | [RecordingScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/RecordingScreen.kt) |
| PRACTICE-15 | Luyện thêm, nói rõ hơn | [PronunciationResultScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/PronunciationResultScreen.kt) |
| PRACTICE-16 | Chưa phân tích được | [AnalysisErrorScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/AnalysisErrorScreen.kt) |
| PRACTICE-17 | Tự nhìn lại bài luyện | [SelfAssessmentScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/SelfAssessmentScreen.kt) |
| PRACTICE-18 | Chơi vui, nhớ lâu | [GameResultScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/GameResultScreen.kt) |
| PRACTICE-19 | Đã tự luyện | [PracticeSavedScreen.kt](../app/src/main/java/com/example/languagelearning/feature/practice/screens/PracticeSavedScreen.kt) |
| TEST-01 | Kiểm tra & lịch sử | [AssessmentHomeScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/AssessmentHomeScreen.kt) |
| TEST-02 | Kiểm tra mô-đun 1 | [ModuleTestOverviewScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/ModuleTestOverviewScreen.kt) |
| TEST-03 | Nghe · Câu 1 | [TestListeningScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/TestListeningScreen.kt) |
| TEST-04 | Đọc · Câu 1 | [TestReadingScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/TestReadingScreen.kt) |
| TEST-05 | Viết · Giới thiệu bản thân | [TestWritingScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/TestWritingScreen.kt) |
| TEST-06 | Nói · Chào và giới thiệu | [TestSpeakingScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/TestSpeakingScreen.kt) |
| TEST-07 | Đang tải bản ghi | [RecordingUploadScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/RecordingUploadScreen.kt) |
| TEST-08 | Sẵn sàng nộp bài | [SubmitTestScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/SubmitTestScreen.kt) |
| TEST-09 | Kết quả tạm thời | [TestResultScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/TestResultScreen.kt) |
| TEST-10 | Tiêu chí chấm | [ScoringCriteriaScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/ScoringCriteriaScreen.kt) |
| TEST-11 | Mất kết nối | [TestOfflineScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/TestOfflineScreen.kt) |
| TEST-12 | Audio chưa tải xong | [RecordingUploadScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/RecordingUploadScreen.kt) |
| TEST-13 | Kết quả đầy đủ | [TestResultScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/TestResultScreen.kt) |
| TEST-14 | Yêu cầu xem lại | [RequestReviewScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/RequestReviewScreen.kt) |
| TEST-15 | Đã gửi yêu cầu | [ReviewRequestedScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/ReviewRequestedScreen.kt) |
| TEST-16 | Kiểm tra định kỳ | [WeeklyTestScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/WeeklyTestScreen.kt) |
| TEST-17 | Kết quả kiểm tra tuần | [WeeklyTestResultScreen.kt](../app/src/main/java/com/example/languagelearning/feature/assessment/screens/WeeklyTestResultScreen.kt) |
| PLAN-01 | Học theo nhịp của bạn | [PlannerHomeScreen.kt](../app/src/main/java/com/example/languagelearning/feature/planner/screens/PlannerHomeScreen.kt) |
| PLAN-02 | Mục tiêu học tập | [LearningGoalScreen.kt](../app/src/main/java/com/example/languagelearning/feature/planner/screens/LearningGoalScreen.kt) |
| PLAN-03 | Khi nào bạn rảnh? | [AvailabilityScreen.kt](../app/src/main/java/com/example/languagelearning/feature/planner/screens/AvailabilityScreen.kt) |
| PLAN-04 | Lịch dành cho bạn | [SuggestedScheduleScreen.kt](../app/src/main/java/com/example/languagelearning/feature/planner/screens/SuggestedScheduleScreen.kt) |
| PLAN-05 | Kế hoạch của bạn | [CurrentPlanScreen.kt](../app/src/main/java/com/example/languagelearning/feature/planner/screens/CurrentPlanScreen.kt) |
| PLAN-06 | Lịch hiện tại chưa đủ | [InsufficientTimeScreen.kt](../app/src/main/java/com/example/languagelearning/feature/planner/screens/InsufficientTimeScreen.kt) |
| PLAN-07 | Dời buổi đã bỏ lỡ | [RescheduleScreen.kt](../app/src/main/java/com/example/languagelearning/feature/planner/screens/RescheduleScreen.kt) |
| PLAN-08 | Tạm dừng kế hoạch? | [PausePlanScreen.kt](../app/src/main/java/com/example/languagelearning/feature/planner/screens/PausePlanScreen.kt) |
| PLAN-09 | Kế hoạch đã tạm dừng | [PausePlanScreen.kt](../app/src/main/java/com/example/languagelearning/feature/planner/screens/PausePlanScreen.kt) |
| PROGRESS-01 | Nhìn lại một tuần | [WeeklyProgressScreen.kt](../app/src/main/java/com/example/languagelearning/feature/progress/screens/WeeklyProgressScreen.kt) |
| PROGRESS-02 | Nhìn lại tháng này | [MonthlyProgressScreen.kt](../app/src/main/java/com/example/languagelearning/feature/progress/screens/MonthlyProgressScreen.kt) |
| COMMUNITY-01 | Học cùng nhau | [CommunityHomeScreen.kt](../app/src/main/java/com/example/languagelearning/feature/community/screens/CommunityHomeScreen.kt) |
| COMMUNITY-02 | HSK · Những bước đầu | [GroupScreen.kt](../app/src/main/java/com/example/languagelearning/feature/community/screens/GroupScreen.kt) |
| COMMUNITY-03 | Chào mừng bạn vào nhóm | [JoinedGroupScreen.kt](../app/src/main/java/com/example/languagelearning/feature/community/screens/JoinedGroupScreen.kt) |
| COMMUNITY-04 | Chia sẻ với nhóm | [CreatePostScreen.kt](../app/src/main/java/com/example/languagelearning/feature/community/screens/CreatePostScreen.kt) |
| COMMUNITY-05 | Cùng trao đổi | [DiscussionScreen.kt](../app/src/main/java/com/example/languagelearning/feature/community/screens/DiscussionScreen.kt) |
| COMMUNITY-06 | Bài viết của bạn | [MyPostScreen.kt](../app/src/main/java/com/example/languagelearning/feature/community/screens/MyPostScreen.kt) |
| COMMUNITY-07 | Xóa bài viết này? | [DeleteContentScreen.kt](../app/src/main/java/com/example/languagelearning/feature/community/screens/DeleteContentScreen.kt) |
| COMMUNITY-08 | Báo cáo nội dung | [ReportContentScreen.kt](../app/src/main/java/com/example/languagelearning/feature/community/screens/ReportContentScreen.kt) |
| COMMUNITY-09 | Bình luận đã gửi | [SubmissionResultScreen.kt](../app/src/main/java/com/example/languagelearning/feature/community/screens/SubmissionResultScreen.kt) |
| COMMUNITY-10 | Đã nhận báo cáo | [SubmissionResultScreen.kt](../app/src/main/java/com/example/languagelearning/feature/community/screens/SubmissionResultScreen.kt) |
| COMMUNITY-11 | IELTS · Study together | [GroupScreen.kt](../app/src/main/java/com/example/languagelearning/feature/community/screens/GroupScreen.kt) |
| COMMUNITY-12 | Xóa bình luận này? | [DeleteContentScreen.kt](../app/src/main/java/com/example/languagelearning/feature/community/screens/DeleteContentScreen.kt) |
| PROFILE-01 | Góc học tập của An | [ProfileHomeScreen.kt](../app/src/main/java/com/example/languagelearning/feature/profile/screens/ProfileHomeScreen.kt) |
| PROFILE-02 | Thông tin cá nhân | [EditProfileScreen.kt](../app/src/main/java/com/example/languagelearning/feature/profile/screens/EditProfileScreen.kt) |
| PROFILE-03 | Nhắc học vừa đủ | [NotificationsScreen.kt](../app/src/main/java/com/example/languagelearning/feature/profile/screens/NotificationsScreen.kt) |
| PROFILE-04 | Quyền chưa bật | [NotificationPermissionScreen.kt](../app/src/main/java/com/example/languagelearning/feature/profile/screens/NotificationPermissionScreen.kt) |
| PROFILE-05 | Dữ liệu trên thiết bị | [DeviceDataScreen.kt](../app/src/main/java/com/example/languagelearning/feature/profile/screens/DeviceDataScreen.kt) |
| PROFILE-06 | Giao diện của bạn | [AppearanceScreen.kt](../app/src/main/java/com/example/languagelearning/feature/profile/screens/AppearanceScreen.kt) |
| PROFILE-07 | Đăng xuất tài khoản? | [SignOutScreen.kt](../app/src/main/java/com/example/languagelearning/feature/profile/screens/SignOutScreen.kt) |
| PROFILE-08 | Xóa dữ liệu cục bộ? | [ClearLocalDataScreen.kt](../app/src/main/java/com/example/languagelearning/feature/profile/screens/ClearLocalDataScreen.kt) |
| PROFILE-09 | Đã xóa dữ liệu cục bộ | [ClearLocalDataScreen.kt](../app/src/main/java/com/example/languagelearning/feature/profile/screens/ClearLocalDataScreen.kt) |
| STATE-01 | Đang tải khóa học | [LoadingCoursesScreen.kt](../app/src/main/java/com/example/languagelearning/feature/state/screens/LoadingCoursesScreen.kt) |
| STATE-02 | Chưa có thẻ ôn | [EmptyReviewScreen.kt](../app/src/main/java/com/example/languagelearning/feature/state/screens/EmptyReviewScreen.kt) |
| STATE-03 | Không tải được dữ liệu | [RequestErrorScreen.kt](../app/src/main/java/com/example/languagelearning/feature/state/screens/RequestErrorScreen.kt) |
| STATE-04 | Bạn đang ngoại tuyến | [OfflineScreen.kt](../app/src/main/java/com/example/languagelearning/feature/state/screens/OfflineScreen.kt) |
| STATE-05 | Chưa gửi được | [RequestErrorScreen.kt](../app/src/main/java/com/example/languagelearning/feature/state/screens/RequestErrorScreen.kt) |
| STATE-06 | Thẻ đã thay đổi | [ConflictScreen.kt](../app/src/main/java/com/example/languagelearning/feature/state/screens/ConflictScreen.kt) |
| STATE-07 | Kế hoạch đã được sửa | [ConflictScreen.kt](../app/src/main/java/com/example/languagelearning/feature/state/screens/ConflictScreen.kt) |
| CHAT-01 | Chatbot học tập | [ChatHomeScreen.kt](../app/src/main/java/com/example/languagelearning/feature/chat/screens/ChatHomeScreen.kt) |
| CHAT-02 | Luyện chào hỏi | [ConversationScreen.kt](../app/src/main/java/com/example/languagelearning/feature/chat/screens/ConversationScreen.kt) |
| CHAT-03 | Everyday English | [ConversationScreen.kt](../app/src/main/java/com/example/languagelearning/feature/chat/screens/ConversationScreen.kt) |
| CHAT-04 | Luyện chào hỏi | [ConversationScreen.kt](../app/src/main/java/com/example/languagelearning/feature/chat/screens/ConversationScreen.kt) |
| CHAT-05 | Luyện chào hỏi | [ConversationScreen.kt](../app/src/main/java/com/example/languagelearning/feature/chat/screens/ConversationScreen.kt) |
| CHAT-06 | Lịch sử trò chuyện | [ChatHistoryScreen.kt](../app/src/main/java/com/example/languagelearning/feature/chat/screens/ChatHistoryScreen.kt) |

## Các màn đã gộp theo trạng thái

Route cũ được giữ để điều hướng và catalog tiếp tục mở đúng biến thể. Số route mẫu không còn bằng số file màn hình. Các enum hiện chọn trạng thái demo, chưa phải kết quả API.

Đã giảm từ 132 xuống 110 file màn hình. Chat và cộng đồng vẫn đang ẩn khỏi registry của app chính; các biến thể này được xem qua Preview và kiểm thử trực tiếp registry của tính năng.

Ví dụ: `VerifyEmailScreen(state = EmailVerificationState.InvalidCode)` dùng chung bố cục xác minh email và hiển thị trạng thái mã sai. Khi nối API, truyền trạng thái từ ViewModel thay vì tạo thêm file màn hình cho từng lỗi. Những tác vụ khác nhau như đăng nhập và đăng ký vẫn tách riêng.

| Nhóm | File chung | Trạng thái |
|---|---|---|
| auth | VerifyEmailScreen.kt | AwaitingCode, InvalidCode |
| review | FlashcardScreen.kt | Front, Back |
| review | EnglishFlashcardScreen.kt | Front, Back |
| chat | ConversationScreen.kt | Chinese, English, Responding, SendError |
| community | DeleteContentScreen.kt | Post, Comment |
| community | GroupScreen.kt | Chinese, English |
| community | SubmissionResultScreen.kt | Comment, Report |
| lookup | CardAddedScreen.kt | Chinese, English |
| lookup | LookupHomeScreen.kt | Chinese, English |
| lookup | SearchHistoryScreen.kt | Available, Empty |
| lesson | ListeningQuestionScreen.kt | Unselected, Selected |
| assessment | TestResultScreen.kt | Pending, Complete |
| assessment | RecordingUploadScreen.kt | Uploading, Incomplete |
| practice | RecordingScreen.kt | Recording, Interrupted |
| state | ConflictScreen.kt | Card, Plan |
| state | RequestErrorScreen.kt | Load, Send |
| profile | ClearLocalDataScreen.kt | Confirmation, Complete |
| planner | PausePlanScreen.kt | Confirmation, Paused |
| home | HomeScreen.kt | HSK / IELTS qua `ielts` |
| course | MyCoursesScreen.kt | HSK / IELTS qua `ielts` |

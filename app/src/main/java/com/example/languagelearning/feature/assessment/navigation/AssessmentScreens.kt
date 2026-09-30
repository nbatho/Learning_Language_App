package com.example.languagelearning.feature.assessment.navigation

import com.example.languagelearning.core.ui.navigation.ScreenEntry
import com.example.languagelearning.feature.assessment.screens.*

val assessmentScreens = listOf(
    ScreenEntry("TEST-01", "Kiểm tra & lịch sử", "assessment", true) { AssessmentHomeScreen(it) },
    ScreenEntry("TEST-02", "Kiểm tra mô-đun 1", "assessment", false) { ModuleTestOverviewScreen(it) },
    ScreenEntry("TEST-03", "Nghe · Câu 1", "assessment", false) { TestListeningScreen(it) },
    ScreenEntry("TEST-04", "Đọc · Câu 1", "assessment", false) { TestReadingScreen(it) },
    ScreenEntry("TEST-05", "Viết · Giới thiệu bản thân", "assessment", false) { TestWritingScreen(it) },
    ScreenEntry("TEST-06", "Nói · Chào và giới thiệu", "assessment", false) { TestSpeakingScreen(it) },
    ScreenEntry("TEST-07", "Đang tải bản ghi", "assessment", false) { RecordingUploadScreen(it, state = RecordingUploadState.Uploading) },
    ScreenEntry("TEST-08", "Sẵn sàng nộp bài", "assessment", false) { SubmitTestScreen(it) },
    ScreenEntry("TEST-09", "Kết quả tạm thời", "assessment", false) { TestResultScreen(it, state = TestResultState.Pending) },
    ScreenEntry("TEST-10", "Tiêu chí chấm", "assessment", false) { ScoringCriteriaScreen(it) },
    ScreenEntry("TEST-11", "Mất kết nối", "assessment", false) { TestOfflineScreen(it) },
    ScreenEntry("TEST-12", "Audio chưa tải xong", "assessment", false) { RecordingUploadScreen(it, state = RecordingUploadState.Incomplete) },
    ScreenEntry("TEST-13", "Kết quả đầy đủ", "assessment", false) { TestResultScreen(it, state = TestResultState.Complete) },
    ScreenEntry("TEST-14", "Yêu cầu xem lại", "assessment", false) { RequestReviewScreen(it) },
    ScreenEntry("TEST-15", "Đã gửi yêu cầu", "assessment", false) { ReviewRequestedScreen(it) },
    ScreenEntry("TEST-16", "Kiểm tra định kỳ", "assessment", false) { WeeklyTestScreen(it) },
    ScreenEntry("TEST-17", "Kết quả kiểm tra tuần", "assessment", false) { WeeklyTestResultScreen(it) },
)

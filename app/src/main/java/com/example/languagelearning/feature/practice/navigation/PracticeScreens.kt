package com.example.languagelearning.feature.practice.navigation

import com.example.languagelearning.core.ui.navigation.ScreenEntry
import com.example.languagelearning.feature.practice.screens.*
import com.example.languagelearning.feature.practice.model.WritingLanguage
import com.example.languagelearning.feature.practice.model.WritingMode

val practiceScreens = listOf(
    ScreenEntry("PRACTICE-01", "Luyện theo cách bạn thích", "practice", true) { PracticeHomeScreen(it) },
    ScreenEntry("PRACTICE-02", "Từ vựng · Chào hỏi", "practice", false) { TopicVocabularyScreen(it) },
    ScreenEntry("PRACTICE-03", "Ngữ pháp theo mức", "practice", false) { GrammarLevelsScreen(it) },
    ScreenEntry("PRACTICE-04", "Nói lời chào đầu tiên", "practice", false) { PronunciationScreen(it) },
    ScreenEntry("PRACTICE-05", "Đang lắng nghe…", "practice", false) { RecordingScreen(it, state = RecordingState.Recording) },
    ScreenEntry("PRACTICE-06", "Nghe lại trước khi gửi", "practice", false) { RecordingPreviewScreen(it) },
    ScreenEntry("PRACTICE-07", "Tự luyện IELTS", "practice", false) { IeltsPracticeScreen(it) },
    ScreenEntry("PRACTICE-08", "Sắp xếp câu tiếng Anh", "practice", false) { WritingPracticeScreen(it) },
    ScreenEntry("PRACTICE-20", "Chọn từ tiếng Anh", "practice", false) { WritingPracticeScreen(it, mode = WritingMode.GAP) },
    ScreenEntry("PRACTICE-21", "Sắp xếp câu tiếng Trung", "practice", false) { WritingPracticeScreen(it, WritingLanguage.ZH) },
    ScreenEntry("PRACTICE-22", "Chọn từ tiếng Trung", "practice", false) { WritingPracticeScreen(it, WritingLanguage.ZH, WritingMode.GAP) },
    ScreenEntry("PRACTICE-09", "Talk about your day", "practice", false) { SpeakingPracticeScreen(it) },
    ScreenEntry("PRACTICE-10", "Chơi cùng từ vựng", "practice", false) { VocabularyGamesScreen(it) },
    ScreenEntry("PRACTICE-11", "Tìm cặp phù hợp", "practice", false) { MatchingGameScreen(it) },
    ScreenEntry("PRACTICE-12", "Chọn thật nhanh", "practice", false) { QuickChoiceGameScreen(it) },
    ScreenEntry("PRACTICE-13", "Micro chưa được cho phép", "practice", false) { MicrophonePermissionScreen(it) },
    ScreenEntry("PRACTICE-14", "Bản ghi bị gián đoạn", "practice", false) { RecordingScreen(it, state = RecordingState.Interrupted) },
    ScreenEntry("PRACTICE-15", "Luyện thêm, nói rõ hơn", "practice", false) { PronunciationResultScreen(it) },
    ScreenEntry("PRACTICE-16", "Chưa phân tích được", "practice", false) { AnalysisErrorScreen(it) },
    ScreenEntry("PRACTICE-17", "Tự nhìn lại bài luyện", "practice", false) { SelfAssessmentScreen(it) },
    ScreenEntry("PRACTICE-18", "Chơi vui, nhớ lâu", "practice", false) { GameResultScreen(it) },
    ScreenEntry("PRACTICE-19", "Đã tự luyện", "practice", false) { PracticeSavedScreen(it) },
)

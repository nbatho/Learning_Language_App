package com.example.languagelearning.feature.lesson.navigation

import com.example.languagelearning.core.ui.navigation.ScreenEntry
import com.example.languagelearning.feature.lesson.screens.*

val lessonScreens = listOf(
    ScreenEntry("LESSON-01", "Lộ trình của bạn", "lesson", true) { LessonRoadmapScreen(it) },
    ScreenEntry("LESSON-02", "Chào hỏi mỗi ngày", "lesson", false) { LessonOverviewScreen(it) },
    ScreenEntry("LESSON-03", "Nghe và chọn nghĩa", "lesson", false) { ListeningQuestionScreen(it, state = ListeningAnswerState.Unselected) },
    ScreenEntry("LESSON-04", "Câu trả lời đã chọn", "lesson", false) { ListeningQuestionScreen(it, state = ListeningAnswerState.Selected) },
    ScreenEntry("LESSON-05", "Bạn đã làm tốt!", "lesson", false) { LessonResultScreen(it) },
    ScreenEntry("LESSON-06", "Hiểu thêm một chút", "lesson", false) { GrammarExplanationScreen(it) },
    ScreenEntry("LESSON-07", "Everyday conversations", "lesson", false) { EnglishLessonScreen(it) },
    ScreenEntry("LESSON-08", "Học tiếp mỗi ngày", "lesson", true) { NextLessonsScreen(it) },
    ScreenEntry("LESSON-09", "Tạm rời bài học?", "lesson", false) { LeaveLessonScreen(it) },
    ScreenEntry("LESSON-10", "Complete the notes", "lesson", false) { NoteCompletionScreen(it) },
)

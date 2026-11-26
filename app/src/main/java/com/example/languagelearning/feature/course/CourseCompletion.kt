package com.example.languagelearning.feature.course

import androidx.compose.runtime.Composable
import com.example.languagelearning.core.ui.components.StudyProgress
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.domain.model.CourseProgress

@Composable
internal fun CourseCompletion(progress: CourseProgress) {
    StudyText("${progress.completedLessons}/${progress.totalLessons} bài đã hoàn thành", color = StudyColor.Muted)
    StudyProgress((progress.percent / 100.0).toFloat().coerceIn(0f, 1f))
}

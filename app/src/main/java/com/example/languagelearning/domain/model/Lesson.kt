package com.example.languagelearning.domain.model

data class Lesson(val id: String, val courseId: String, val unitId: String, val title: String,
    val contentVersion: Int, val status: String, val content: LessonContent?)
data class LessonContent(val stimuli: List<LessonStimulus>?)
data class LessonStimulus(val type: String, val text: String?, val mediaUrl: String?)
data class LessonProgress(val lessonId: String, val completedAt: String?, val attemptCount: Int,
    val bestScore: Double?, val status: String)

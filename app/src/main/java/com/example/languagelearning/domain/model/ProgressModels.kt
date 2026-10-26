package com.example.languagelearning.domain.model

data class CourseProgress(
    val courseId: String,
    val completedLessons: Int,
    val totalLessons: Int,
    val percent: Double,
)

data class HeartbeatStudySessionCommand(
    val activeSeconds: Int,
)

data class LessonProgress(val lessonId: String, val completedAt: String?, val attemptCount: Int,
    val bestScore: Double?, val status: String)

data class PersonalStats(
    val from: String, val to: String, val timezone: String,
    val activeSeconds: Int, val completedLessons: Int, val reviewedLexemes: Int,
    val accuracy: Double?,
)

data class StartStudySessionCommand(
    val courseId: String,
    val resourceKind: String? = null,
    val clientRequestId: String,
)

data class StudySession(
    val id: String,
    val courseId: String,
    val status: String,
    val startedAt: String,
    val activeSeconds: Int,
)

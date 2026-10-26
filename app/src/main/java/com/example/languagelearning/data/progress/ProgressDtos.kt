package com.example.languagelearning.data.progress

/** Response shape from the backend contract. */
data class CourseProgressDto(
    val courseId: String? = null,
    val completedLessons: Int? = null,
    val totalLessons: Int? = null,
    val percent: Double? = null,
)

/** Request shape from the backend contract. */
data class HeartbeatStudySessionRequest(
    val activeSeconds: Int,
)

/** Response shape from the backend contract. */
data class LessonProgressDto(
    val lessonId: String? = null,
    val completedAt: String? = null,
    val attemptCount: Int? = null,
    val bestScore: Double? = null,
    val status: String? = null,
)

/** Response shape from the backend contract. */
data class PersonalStatsDto(
    val from: String? = null,
    val to: String? = null,
    val timezone: String? = null,
    val activeSeconds: Int? = null,
    val completedLessons: Int? = null,
    val reviewedLexemes: Int? = null,
    val accuracy: Double? = null,
)

/** Request shape from the backend contract. */
data class StartStudySessionRequest(
    val courseId: String,
    val resourceKind: String? = null,
    val clientRequestId: String,
)

/** Response shape from the backend contract. */
data class StudySessionDto(
    val id: String? = null,
    val courseId: String? = null,
    val status: String? = null,
    val startedAt: String? = null,
    val activeSeconds: Int? = null,
)

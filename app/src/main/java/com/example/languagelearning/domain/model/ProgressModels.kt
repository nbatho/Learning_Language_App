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
    val breakdown: ProgressBreakdown? = null,
)

data class DailyStudy(val date: String, val activeSeconds: Int)

data class ProgressBreakdown(
    val days: List<DailyStudy>,
    val gradedAssessments: Int,
    val averageAssessmentScore: Double?,
)

/** What the learner is doing in a study session (resourceKind of POST /progress/study-sessions). */
enum class StudyResourceKind(val code: String) {
    LESSON("lesson"), REVIEW("review"), PRONUNCIATION("pronunciation"), GAME("game"),
    ASSESSMENT("assessment"), SELF_PRACTICE("self_practice"),
}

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
) {
    /** The backend closes a session silent for 120 s; it then accepts no more heartbeats. */
    val ended: Boolean get() = status == "ended"
}

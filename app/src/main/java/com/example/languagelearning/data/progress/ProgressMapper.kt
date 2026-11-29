package com.example.languagelearning.data.progress

import com.example.languagelearning.core.network.*
import com.example.languagelearning.domain.model.*

fun CourseProgressDto.toDomain() = CourseProgress(
    courseId.requireField("CourseProgress.courseId"),
    completedLessons.requireField("CourseProgress.completedLessons"),
    totalLessons.requireField("CourseProgress.totalLessons"),
    percent.requireField("CourseProgress.percent"),
)

fun HeartbeatStudySessionCommand.toRequest(): HeartbeatStudySessionRequest = HeartbeatStudySessionRequest(activeSeconds = activeSeconds)

fun LessonProgressDto.toDomain(): LessonProgress = LessonProgress(
    lessonId = lessonId.requireField("LessonProgress.lessonId"),
    completedAt = completedAt,
    attemptCount = attemptCount.requireField("LessonProgress.attemptCount"),
    bestScore = bestScore,
    status = status.requireField("LessonProgress.status"),
)

fun PersonalStatsDto.toDomain(): PersonalStats = PersonalStats(
    from = from.requireField("PersonalStats.from"),
    to = to.requireField("PersonalStats.to"),
    timezone = timezone.requireField("PersonalStats.timezone"),
    activeSeconds = activeSeconds.requireField("PersonalStats.activeSeconds"),
    completedLessons = completedLessons.requireField("PersonalStats.completedLessons"),
    reviewedLexemes = reviewedLexemes.requireField("PersonalStats.reviewedLexemes"),
    accuracy = accuracy,
    breakdown = breakdown?.let { detail ->
        ProgressBreakdown(
            detail.days.requireField("ProgressBreakdown.days").mapRequired {
                DailyStudy(it.date.requireField("DailyStudy.date"), it.activeSeconds.requireField("DailyStudy.activeSeconds"))
            },
            detail.gradedAssessments.requireField("ProgressBreakdown.gradedAssessments"),
            detail.averageAssessmentScore,
        )
    },
)

fun StartStudySessionCommand.toRequest(): StartStudySessionRequest =
    StartStudySessionRequest(courseId = courseId, resourceKind = resourceKind, clientRequestId = clientRequestId)

fun StudySessionDto.toDomain(): StudySession = StudySession(
    id = id.requireField("StudySession.id"),
    courseId = courseId.requireField("StudySession.courseId"),
    status = status.requireField("StudySession.status"),
    startedAt = startedAt.requireField("StudySession.startedAt").requireInstant("StudySession.startedAt"),
    activeSeconds = activeSeconds.requireField("StudySession.activeSeconds"),
)

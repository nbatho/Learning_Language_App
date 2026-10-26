package com.example.languagelearning.data.progress

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*

fun CourseProgressDto.toDomain(): CourseProgress = pendingIntegration("mapper:progress.CourseProgress")

fun HeartbeatStudySessionCommand.toRequest(): HeartbeatStudySessionRequest = pendingIntegration("mapper:progress.HeartbeatStudySessionCommand")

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
)

fun StartStudySessionCommand.toRequest(): StartStudySessionRequest = pendingIntegration("mapper:progress.StartStudySessionCommand")

fun StudySessionDto.toDomain(): StudySession = pendingIntegration("mapper:progress.StudySession")

package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.model.PersonalStats

interface ProgressRepository {
    suspend fun stats(monthly: Boolean, from: String, timezone: String): PersonalStats

    suspend fun detailedStats(monthly: Boolean, from: String, timezone: String): PersonalStats = stats(monthly, from, timezone)

    suspend fun getCourseProgress(courseId: String): CourseProgress
    suspend fun startStudySession(command: StartStudySessionCommand): StudySession
    suspend fun heartbeatStudySession(sessionId: String, command: HeartbeatStudySessionCommand): StudySession
    suspend fun endStudySession(sessionId: String): StudySession
}

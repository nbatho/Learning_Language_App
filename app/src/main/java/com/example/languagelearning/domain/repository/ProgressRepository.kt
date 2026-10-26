package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.model.PersonalStats

interface ProgressRepository {
    suspend fun stats(monthly: Boolean, from: String, timezone: String): PersonalStats

    suspend fun getCourseProgress(courseId: String): CourseProgress
    suspend fun getLessonProgress(lessonId: String): LessonProgress
    suspend fun startStudySession(command: StartStudySessionCommand): StudySession
    suspend fun heartbeatStudySession(sessionId: String, command: HeartbeatStudySessionCommand): StudySession
    suspend fun endStudySession(sessionId: String): StudySession
}

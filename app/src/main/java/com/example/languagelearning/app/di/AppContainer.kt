package com.example.languagelearning.app.di

import com.example.languagelearning.core.files.LocalUserData
import com.example.languagelearning.core.notification.ReminderScheduler
import com.example.languagelearning.core.preferences.AppSettings
import com.example.languagelearning.core.security.SessionManager
import com.example.languagelearning.domain.repository.*

interface AppContainer {
    val auth: AuthRepository
    val profile: ProfileRepository
    val progress: ProgressRepository
    val course: CourseRepository
    val lesson: LessonRepository
    val exercise: ExerciseRepository
    val practice: PracticeRepository
    val exerciseDrafts: ExerciseDraftStore
    val session: SessionManager
    val settings: AppSettings
    val localData: LocalUserData
    val reminders: ReminderScheduler
}

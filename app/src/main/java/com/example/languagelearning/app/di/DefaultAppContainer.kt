package com.example.languagelearning.app.di

import android.content.Context
import com.example.languagelearning.BuildConfig
import com.example.languagelearning.core.files.LocalUserData
import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.notification.ReminderScheduler
import com.example.languagelearning.core.preferences.AppSettings
import com.example.languagelearning.core.security.*
import com.example.languagelearning.data.auth.AuthApi
import com.example.languagelearning.data.auth.DefaultAuthRepository
import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.course.CourseApi
import com.example.languagelearning.data.course.DefaultCourseRepository
import com.example.languagelearning.data.exercise.DefaultExerciseRepository
import com.example.languagelearning.data.exercise.ExerciseApi
import com.example.languagelearning.data.exercise.FileExerciseDraftStore
import com.example.languagelearning.data.lesson.DefaultLessonRepository
import com.example.languagelearning.data.lesson.LessonApi
import com.example.languagelearning.data.practice.DefaultPracticeRepository
import com.example.languagelearning.data.practice.PracticeApi
import com.example.languagelearning.data.profile.DefaultProfileRepository
import com.example.languagelearning.data.profile.UserApi
import com.example.languagelearning.data.progress.DefaultProgressRepository
import com.example.languagelearning.data.progress.ProgressApi

class DefaultAppContainer(context: Context) : AppContainer {
    private val retrofit = createRetrofit(BuildConfig.API_BASE_URL)
    private val authApi = retrofit.create(AuthApi::class.java)
    private val userApi = retrofit.create(UserApi::class.java)
    override val settings = AppSettings(context)
    override val localData = LocalUserData(context)
    override val reminders = ReminderScheduler(context)
    override val exerciseDrafts = FileExerciseDraftStore(context)
    private val sessionManager = SessionManager(authApi, userApi, SecureTokenStore(context)) { userId ->
        exerciseDrafts.useAccount(null)
        reminders.cancel(userId)
        settings.removeReminder(userId)
        localData.clear(userId)
    }
    override val session: com.example.languagelearning.domain.repository.SessionRepository = sessionManager
    override val auth = DefaultAuthRepository(authApi, sessionManager)
    override val profile = DefaultProfileRepository(userApi, authApi, sessionManager)
    override val progress = DefaultProgressRepository(retrofit.create(ProgressApi::class.java), sessionManager)
    override val course = DefaultCourseRepository(retrofit.create(CourseApi::class.java), sessionManager)
    override val lesson = DefaultLessonRepository(retrofit.create(LessonApi::class.java), sessionManager)
    override val exercise = DefaultExerciseRepository(retrofit.create(ExerciseApi::class.java), sessionManager)
    override val practice = DefaultPracticeRepository(retrofit.create(PracticeApi::class.java), sessionManager)
}

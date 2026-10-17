package com.example.languagelearning.app.di

import android.content.Context
import com.example.languagelearning.BuildConfig
import com.example.languagelearning.core.files.LocalUserData
import com.example.languagelearning.core.network.AuthApi
import com.example.languagelearning.core.network.UserApi
import com.example.languagelearning.core.network.createRetrofit
import com.example.languagelearning.core.notification.ReminderScheduler
import com.example.languagelearning.core.preferences.AppSettings
import com.example.languagelearning.core.security.*
import com.example.languagelearning.data.auth.ApiAuthRepository
import com.example.languagelearning.data.profile.ApiProfileRepository
import com.example.languagelearning.data.profile.ApiProgressRepository
import com.example.languagelearning.data.profile.ProgressApi
import com.example.languagelearning.data.course.DefaultCourseRepository
import com.example.languagelearning.data.course.remote.CourseApi
import com.example.languagelearning.data.lesson.DefaultLessonRepository
import com.example.languagelearning.data.lesson.remote.LessonApi
import com.example.languagelearning.data.exercise.DefaultExerciseRepository
import com.example.languagelearning.data.exercise.FileExerciseDraftStore
import com.example.languagelearning.data.exercise.remote.ExerciseApi
import com.example.languagelearning.data.practice.DefaultPracticeRepository
import com.example.languagelearning.data.practice.remote.PracticeApi

class DefaultAppContainer(context: Context) : AppContainer {
    private val retrofit = createRetrofit(BuildConfig.API_BASE_URL)
    private val authApi = retrofit.create(AuthApi::class.java)
    private val userApi = retrofit.create(UserApi::class.java)
    override val settings = AppSettings(context)
    override val localData = LocalUserData(context)
    override val reminders = ReminderScheduler(context)
    override val exerciseDrafts = FileExerciseDraftStore(context)
    override val session = SessionManager(authApi, userApi, SecureTokenStore(context)) { userId ->
        exerciseDrafts.useAccount(null)
        reminders.cancel(userId)
        settings.removeReminder(userId)
        localData.clear(userId)
    }
    override val auth = ApiAuthRepository(authApi, session)
    override val profile = ApiProfileRepository(userApi, authApi, session)
    override val progress = ApiProgressRepository(retrofit.create(ProgressApi::class.java), session)
    override val course = DefaultCourseRepository(retrofit.create(CourseApi::class.java), session)
    override val lesson = DefaultLessonRepository(retrofit.create(LessonApi::class.java), session)
    override val exercise = DefaultExerciseRepository(retrofit.create(ExerciseApi::class.java), session)
    override val practice = DefaultPracticeRepository(retrofit.create(PracticeApi::class.java), session)
}

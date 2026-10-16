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

class DefaultAppContainer(context: Context) : AppContainer {
    private val retrofit = createRetrofit(BuildConfig.API_BASE_URL)
    private val authApi = retrofit.create(AuthApi::class.java)
    private val userApi = retrofit.create(UserApi::class.java)
    override val settings = AppSettings(context)
    override val localData = LocalUserData(context)
    override val reminders = ReminderScheduler(context)
    override val session = SessionManager(authApi, userApi, SecureTokenStore(context)) { userId ->
        reminders.cancel(userId)
        settings.removeReminder(userId)
        localData.clear(userId)
    }
    override val auth = ApiAuthRepository(authApi, session)
    override val profile = ApiProfileRepository(userApi, authApi, session)
}

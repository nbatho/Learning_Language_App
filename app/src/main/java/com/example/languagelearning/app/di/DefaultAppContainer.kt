package com.example.languagelearning.app.di

import android.content.Context
import com.example.languagelearning.BuildConfig
import com.example.languagelearning.core.files.LocalUserData
import com.example.languagelearning.core.network.LearningApi
import com.example.languagelearning.core.notification.ReminderScheduler
import com.example.languagelearning.core.preferences.AppSettings
import com.example.languagelearning.core.security.*
import com.example.languagelearning.data.auth.ApiAuthRepository
import com.example.languagelearning.data.profile.ApiProfileRepository
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class DefaultAppContainer(context: Context) : AppContainer {
    private val api = Retrofit.Builder().baseUrl(BuildConfig.API_BASE_URL)
        .client(OkHttpClient.Builder().connectTimeout(15, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false).build())
        .addConverterFactory(GsonConverterFactory.create()).build().create(LearningApi::class.java)
    override val settings = AppSettings(context)
    override val localData = LocalUserData(context)
    override val reminders = ReminderScheduler(context)
    override val session = SessionManager(api, SecureTokenStore(context)) { userId ->
        reminders.cancel(userId)
        settings.removeReminder(userId)
        localData.clear(userId)
    }
    override val auth = ApiAuthRepository(api, session)
    override val profile = ApiProfileRepository(api, session)
}

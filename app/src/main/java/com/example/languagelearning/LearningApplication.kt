package com.example.languagelearning

import android.app.Application
import com.example.languagelearning.app.di.AppContainer
import com.example.languagelearning.app.di.DefaultAppContainer
import com.example.languagelearning.data.pronunciation.MediaUploadHost
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import com.example.languagelearning.data.pronunciation.WorkManagerMediaUploads

class LearningApplication : Application(), MediaUploadHost {
    private val defaultContainer by lazy { DefaultAppContainer(this) }
    val container: AppContainer get() = defaultContainer
    internal val pushNotifications get() = defaultContainer.pushNotifications

    override fun onCreate() {
        super.onCreate()
        pushNotifications.initialize()
        CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate).launch {
            container.session.state.map { it.user?.id }.distinctUntilChanged().collect { user ->
                if (user != null) {
                    pushNotifications.enqueue()
                    defaultContainer.scheduleWrites(user)
                }
            }
        }
    }

    internal suspend fun flushWrites(user: String) = defaultContainer.flushWrites(user)

    /** Reached by MediaUploadWorker, which may run in a process started only for it. */
    override val mediaUploads: WorkManagerMediaUploads
        get() = defaultContainer.mediaUploads
}

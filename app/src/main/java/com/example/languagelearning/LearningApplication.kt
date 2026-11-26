package com.example.languagelearning

import android.app.Application
import com.example.languagelearning.app.di.AppContainer
import com.example.languagelearning.app.di.DefaultAppContainer
import com.example.languagelearning.data.pronunciation.MediaUploadHost
import com.example.languagelearning.data.pronunciation.WorkManagerMediaUploads

class LearningApplication : Application(), MediaUploadHost {
    val container: AppContainer by lazy { DefaultAppContainer(this) }

    /** Reached by MediaUploadWorker, which may run in a process started only for it. */
    override val mediaUploads: WorkManagerMediaUploads
        get() = (container as DefaultAppContainer).mediaUploads
}

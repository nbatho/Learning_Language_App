package com.example.languagelearning

import android.app.Application
import com.example.languagelearning.app.di.AppContainer
import com.example.languagelearning.app.di.DefaultAppContainer

class LearningApplication : Application() {
    val container: AppContainer by lazy { DefaultAppContainer(this) }
}

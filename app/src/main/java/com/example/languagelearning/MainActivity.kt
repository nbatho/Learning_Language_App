package com.example.languagelearning

import android.os.Bundle
import android.content.Intent
import androidx.compose.runtime.mutableStateOf
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.languagelearning.app.navigation.AccountApp
import com.example.languagelearning.app.navigation.ResetRequest
import com.example.languagelearning.core.notification.PushTaskAlert

class MainActivity : ComponentActivity() {
    private val resetRequest = mutableStateOf<ResetRequest?>(null)
    private val pushAlert = mutableStateOf<PushTaskAlert?>(null)
    private val app get() = application as LearningApplication
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        readLink(intent)
        setContent {
            AccountApp(app.container, resetRequest.value, pushAlert.value, { pushAlert.value = null },
                app.pushNotifications.configured, app.pushNotifications::hasPermission) { resetRequest.value = null }
        }
    }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent); readLink(intent) }
    private fun readLink(intent: Intent) {
        val uri = intent.data ?: return
        app.pushNotifications.open(uri)?.let { alert ->
            pushAlert.value = alert
            intent.data = null
            return
        }
        if (uri.scheme == "learninglanguage" && uri.encodedAuthority == "auth" && uri.path == "/reset-password") {
            resetRequest.value = ResetRequest(uri.getQueryParameter("token"))
            intent.data = null // Do not retain the reset token in the activity intent.
        }
    }
}

package com.example.languagelearning

import android.os.Bundle
import android.content.Intent
import androidx.compose.runtime.mutableStateOf
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.languagelearning.app.navigation.AccountApp
import com.example.languagelearning.app.navigation.ResetRequest

class MainActivity : ComponentActivity() {
    private val resetRequest = mutableStateOf<ResetRequest?>(null)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        readResetLink(intent)
        setContent { AccountApp((application as LearningApplication).container, resetRequest.value) { resetRequest.value = null } }
    }
    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); setIntent(intent); readResetLink(intent) }
    private fun readResetLink(intent: Intent) {
        val uri = intent.data ?: return
        if (uri.scheme == "learninglanguage" && uri.encodedAuthority == "auth" && uri.path == "/reset-password") {
            resetRequest.value = ResetRequest(uri.getQueryParameter("token"))
            intent.data = null // Do not retain the reset token in the activity intent.
        }
    }
}

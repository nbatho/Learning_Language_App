package com.example.languagelearning

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.languagelearning.app.navigation.StudyChineseApp
import com.example.languagelearning.core.ui.theme.StudyChineseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { StudyChineseTheme { StudyChineseApp() } }
        // TO-DO: Restore the authenticated session when the data layer is implemented.
    }
}

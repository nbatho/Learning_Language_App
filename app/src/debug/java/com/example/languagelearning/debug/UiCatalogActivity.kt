package com.example.languagelearning.debug

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.languagelearning.app.navigation.StudyChineseApp
import com.example.languagelearning.app.navigation.studyScreens
import com.example.languagelearning.core.ui.theme.StudyChineseTheme

/** Launch from Android Studio or adb. A route extra opens one Figma screen for visual QA. */
class UiCatalogActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val requestedRoute = intent.getStringExtra("route")?.takeIf { route -> studyScreens.any { it.route == route } }
        setContent {
            StudyChineseTheme {
                var route by rememberSaveable { mutableStateOf(requestedRoute) }
                if (route != null) {
                    androidx.activity.compose.BackHandler { route = null }
                    StudyChineseApp(startRoute = route!!)
                } else {
                    Surface(Modifier.fillMaxSize()) {
                        LazyColumn(Modifier.safeDrawingPadding(), contentPadding = PaddingValues(16.dp)) {
                            item {
                                Text("Study Chinese · UI catalog", style = MaterialTheme.typography.headlineSmall)
                                Text("${studyScreens.size} màn mẫu · nghiệp vụ chưa triển khai", Modifier.padding(vertical = 16.dp))
                            }
                            items(studyScreens, key = { it.route }) { screen ->
                                ListItem(headlineContent = { Text(screen.title) },
                                    supportingContent = { Text("${screen.route} · ${screen.feature}") },
                                    modifier = Modifier.clickable { route = screen.route })
                            }
                        }
                    }
                }
            }
        }
    }
}

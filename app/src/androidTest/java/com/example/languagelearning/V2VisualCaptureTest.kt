package com.example.languagelearning

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.platform.app.InstrumentationRegistry
import com.example.languagelearning.app.navigation.studyScreens
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.io.File

/** Reproducible visual review of every V2 route at the Figma artboard width. */
class V2VisualCaptureTest {
    @get:Rule val compose = createComposeRule()

    @Test fun captureEntireCatalog() {
        assertEquals(162, studyScreens.size) // 161 Figma frames plus the existing secure password-reset form.
        val requested = InstrumentationRegistry.getArguments().getString("visualRoutes")?.split(",")?.toSet()
        val screens = if (requested == null) studyScreens else studyScreens.filter { it.route in requested }
        require(screens.isNotEmpty()) { "No matching visualRoutes" }
        var index by mutableIntStateOf(0)
        compose.setContent {
            StudyChineseTheme(darkTheme = false) {
                Surface { Box(Modifier.size(390.dp, 776.dp)) {
                    key(index) { screens[index].content(ScreenActions.Preview) }
                } }
            }
        }
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(context.getExternalFilesDir(null), "figma-v2").apply { mkdirs() }
        screens.indices.forEach { next ->
            compose.runOnIdle { index = next }
            compose.waitForIdle()
            compose.onRoot().captureToImage().asAndroidBitmap().let { bitmap ->
                File(directory, screens[next].route + ".png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
        }
    }
}

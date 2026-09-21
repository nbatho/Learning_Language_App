package com.example.languagelearning.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
fun StudyChineseTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val p = if (darkTheme) DarkPalette else LightPalette
    val base = if (darkTheme) darkColorScheme() else lightColorScheme()
    val colors = base.copy(
        primary = p.primary, onPrimary = p.onPrimary, background = p.background,
        onBackground = p.text, surface = p.surface, onSurface = p.text,
        surfaceVariant = p.subtle, onSurfaceVariant = p.muted, outline = p.border, error = p.error,
    )
    CompositionLocalProvider(LocalStudyPalette provides p) {
        MaterialTheme(colorScheme = colors, typography = StudyTypography, content = content)
    }
}

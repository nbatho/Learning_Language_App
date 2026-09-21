package com.example.languagelearning.feature.course.screens

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*

/**
 * COURSE-04 / Khóa học của bạn / Light / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=10-597
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun MyCoursesScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyScreen(gap = 16) {
        StudyPanel(color = StudyColor.Background, radius = 16, gap = 12, horizontalPadding = 0, verticalPadding = 0) {
            StudyText(stringResource(R.string.course_04_001), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.course_04_002), modifier = Modifier.fillMaxWidth(), size = 28, lineHeight = 36, weight = FontWeight.Bold)
            StudyText(stringResource(R.string.course_04_003), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 16, gap = 8, horizontalPadding = 16, verticalPadding = 16, onClick = { actions.navigate("LESSON-01") }) {
            StudyText(stringResource(R.string.course_04_004), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.course_04_005), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.course_04_006), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 16, gap = 8, horizontalPadding = 16, verticalPadding = 16, onClick = { actions.navigate("COURSE-05") }) {
            StudyText(stringResource(R.string.course_04_007), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.course_04_008), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.course_04_009), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyPanel(color = StudyColor.Surface, radius = 16, gap = 8, horizontalPadding = 16, verticalPadding = 16, onClick = { actions.navigate("PRACTICE-01") }) {
            StudyText(stringResource(R.string.course_04_010), modifier = Modifier.fillMaxWidth(), size = 12, lineHeight = 16, weight = FontWeight.Medium, color = StudyColor.Primary)
            StudyText(stringResource(R.string.course_04_011), modifier = Modifier.fillMaxWidth(), size = 20, lineHeight = 28, weight = FontWeight.SemiBold)
            StudyText(stringResource(R.string.course_04_012), modifier = Modifier.fillMaxWidth(), color = StudyColor.Muted)
        }
        StudyButton(stringResource(R.string.course_04_013), onClick = { actions.navigate("PRACTICE-10") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
        StudyButton(stringResource(R.string.course_04_014), onClick = { actions.navigate("TEST-01") }, background = StudyColor.Surface, foreground = StudyColor.Primary)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun MyCoursesScreenPreview() {
    StudyChineseTheme { MyCoursesScreen() }
}

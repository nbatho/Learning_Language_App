package com.example.languagelearning.feature.course.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.feature.course.components.StudyHub

/** Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-14688 */
@Composable
fun IeltsMyCoursesScreen(actions: ScreenActions = ScreenActions.Preview) {
    StudyHub(ielts = true, actions = actions)
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun IeltsMyCoursesScreenPreview() {
    StudyChineseTheme { IeltsMyCoursesScreen() }
}

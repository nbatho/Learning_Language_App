package com.example.languagelearning.feature.course.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.feature.course.components.StudyHub

/** Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=173-14661 */
@Composable
fun MyCoursesScreen(actions: ScreenActions = ScreenActions.Preview, ielts: Boolean = false) {
    StudyHub(ielts = ielts, actions = actions)
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun MyCoursesScreenPreview() {
    StudyChineseTheme { MyCoursesScreen() }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun MyCoursesScreenIeltsPreview() {
    StudyChineseTheme { MyCoursesScreen(ielts = true) }
}

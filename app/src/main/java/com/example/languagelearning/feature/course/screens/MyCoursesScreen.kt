package com.example.languagelearning.feature.course.screens

import com.example.languagelearning.core.ui.v2.V2Screen

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyChineseTheme

/** Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=287-4600 */
@Composable
fun MyCoursesScreen(actions: ScreenActions = ScreenActions.Preview, ielts: Boolean = false) {
    V2Screen(if (ielts) "COURSE-06" else "COURSE-04", actions)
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

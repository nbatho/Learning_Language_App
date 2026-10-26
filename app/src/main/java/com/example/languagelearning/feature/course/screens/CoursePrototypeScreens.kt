package com.example.languagelearning.feature.course.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.course.navigation.CourseRoutes

/**
 * COURSE-01 / Bạn muốn học gì? / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=287-4328
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun ChooseCourseScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(CourseRoutes.ChooseCourse, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ChooseCourseScreenPreview() {
    StudyChineseTheme { ChooseCourseScreen() }
}

/**
 * COURSE-02 / HSK 3.0 Nền tảng cấp 1 / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=287-4377
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun HskCourseDetailScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(CourseRoutes.HskCourseDetail, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun HskCourseDetailScreenPreview() {
    StudyChineseTheme { HskCourseDetailScreen() }
}

/**
 * COURSE-03 / IELTS Academic / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=287-4459
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun IeltsCourseDetailScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(CourseRoutes.IeltsCourseDetail, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun IeltsCourseDetailScreenPreview() {
    StudyChineseTheme { IeltsCourseDetailScreen() }
}

/** Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=287-4600 */
@Composable
fun MyCoursesScreen(actions: ScreenActions = ScreenActions.Preview, ielts: Boolean = false) {
    V2Screen(if (ielts) CourseRoutes.MyCoursesIelts else CourseRoutes.MyCourses, actions)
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

/**
 * COURSE-05 / Chuyển khóa học / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=287-4543
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun SwitchCourseScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(CourseRoutes.SwitchCourse, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SwitchCourseScreenPreview() {
    StudyChineseTheme { SwitchCourseScreen() }
}

/**
 * COURSE-07 / Lộ trình IELTS / V2 / 390
 * Figma: https://www.figma.com/design/CoOS7KoauC0FwK2zPpzHxr?node-id=287-4734
 * Static presentation data. TO-DO: Supply real feature UiState after the UI handoff.
 */
@Composable
fun IeltsRoadmapScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(CourseRoutes.IeltsRoadmap, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun IeltsRoadmapScreenPreview() {
    StudyChineseTheme { IeltsRoadmapScreen() }
}

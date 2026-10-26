package com.example.languagelearning.feature.course.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.core.ui.theme.StudyChineseTheme
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.feature.course.navigation.CourseRoutes

/** Bạn muốn học gì? */
@Composable
fun ChooseCourseScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(CourseRoutes.ChooseCourse, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ChooseCourseScreenPreview() {
    StudyChineseTheme { ChooseCourseScreen() }
}

/** HSK 3.0 Nền tảng cấp 1 */
@Composable
fun HskCourseDetailScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(CourseRoutes.HskCourseDetail, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun HskCourseDetailScreenPreview() {
    StudyChineseTheme { HskCourseDetailScreen() }
}

/** IELTS Academic */
@Composable
fun IeltsCourseDetailScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(CourseRoutes.IeltsCourseDetail, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun IeltsCourseDetailScreenPreview() {
    StudyChineseTheme { IeltsCourseDetailScreen() }
}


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

/** Chuyển khóa học */
@Composable
fun SwitchCourseScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(CourseRoutes.SwitchCourse, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SwitchCourseScreenPreview() {
    StudyChineseTheme { SwitchCourseScreen() }
}

/** Lộ trình IELTS */
@Composable
fun IeltsRoadmapScreen(actions: ScreenActions = ScreenActions.Preview) {
    V2Screen(CourseRoutes.IeltsRoadmap, actions)
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun IeltsRoadmapScreenPreview() {
    StudyChineseTheme { IeltsRoadmapScreen() }
}

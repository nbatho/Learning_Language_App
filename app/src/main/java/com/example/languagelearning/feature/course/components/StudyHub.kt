package com.example.languagelearning.feature.course.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes

@Composable
fun StudyHub(ielts: Boolean, actions: ScreenActions) {
    StudyScreen(gap = 12) {
        StudyHeader(stringResource(if (ielts) R.string.course_06_001 else R.string.course_04_001),
            stringResource(R.string.redesign_study_title), stringResource(R.string.redesign_study_subtitle), boldSubtitle = true)
        StudyPanel(color = StudyColor.Surface, onClick = { actions.navigate(if (ielts) CourseRoutes.IeltsRoadmap else LessonRoutes.LessonRoadmap) }) {
            StudyText(stringResource(if (ielts) R.string.course_06_004 else R.string.course_04_004),
                size = 12, lineHeight = 17, weight = FontWeight.Medium, color = StudyColor.Heading)
            StudyText(stringResource(if (ielts) R.string.course_06_005 else R.string.course_04_005),
                size = 20, lineHeight = 28, weight = FontWeight.ExtraBold)
            StudyText(stringResource(if (ielts) R.string.course_06_006 else R.string.course_04_006), color = StudyColor.Muted)
        }
        StudyNavigationRow(stringResource(if (ielts) R.string.redesign_ielts_practice_title else R.string.redesign_practice_title),
            stringResource(if (ielts) R.string.redesign_ielts_practice_description else R.string.redesign_practice_description),
            onClick = { actions.navigate(if (ielts) PracticeRoutes.IeltsPractice else PracticeRoutes.PracticeHome) })
        StudyNavigationRow(stringResource(R.string.redesign_assessment_title), stringResource(R.string.redesign_assessment_description),
            onClick = { actions.navigate(AssessmentRoutes.AssessmentHome) })
        StudyNavigationRow(stringResource(R.string.redesign_courses_title), stringResource(R.string.redesign_courses_description),
            onClick = { actions.navigate(CourseRoutes.SwitchCourse) })
    }
}

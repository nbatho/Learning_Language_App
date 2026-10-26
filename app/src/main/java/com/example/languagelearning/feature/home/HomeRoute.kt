package com.example.languagelearning.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.StudyText
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.course.StudyAccess
import com.example.languagelearning.feature.course.lessonsRoute
import com.example.languagelearning.feature.course.navigation.CourseRoutes

@Composable
internal fun HomeRoute(route: String, courseId: String?, authenticated: Boolean, userName: String,
    viewModel: CourseViewModel, actions: ScreenActions, onChooseCourse: (Course) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(viewModel, authenticated, courseId) {
        if (authenticated) {
            viewModel.load()
            courseId?.let { viewModel.select(it) }
        }
    }
    StudyAccess(authenticated, actions) {
        V2Screen(route, actions, V2Bindings(
            texts = mapOf("Chào buổi sáng, An" to stringResource(R.string.remote_greeting, userName)),
            slots = mapOf(
                "Course switch" to {
                    StudyText(state.selected?.title ?: stringResource(R.string.remote_my_courses),
                        modifier = Modifier.heightIn(min = 48.dp).clickable(role = Role.Button) { actions.navigate(CourseRoutes.SwitchCourse) },
                        size = 13, lineHeight = 18, color = StudyColor.Muted)
                },
                "link:LESSON-02 / Hero" to {
                    val selected = state.enrollments.firstOrNull { it.id == courseId }
                    V2ActionRow(selected?.title ?: stringResource(R.string.remote_my_courses),
                        selected?.level ?: stringResource(R.string.remote_course_subtitle), "87bd7.svg", {
                            if (selected != null) {
                                onChooseCourse(selected)
                                actions.navigate("${lessonsRoute(selected)}?courseId=${selected.id}")
                            } else actions.navigate(CourseRoutes.MyCourses)
                        })
                }
            ), handlers = mapOf("Course switch" to { actions.navigate(CourseRoutes.SwitchCourse) })))
    }
}

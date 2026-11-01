package com.example.languagelearning.feature.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.StudyColor
import com.example.languagelearning.core.ui.v2.*
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.course.StudyAccess
import com.example.languagelearning.feature.course.lessonsRoute
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.home.navigation.HomeRoutes

@Composable
internal fun HomeRoute(route: String, courseId: String?, authenticated: Boolean, userName: String,
    viewModel: CourseViewModel, actions: ScreenActions, onChooseCourse: (Course) -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val language = if (route == HomeRoutes.HomeIelts) "en" else "zh"
    val selected = state.homeCourse(language, courseId)
    val languageName = stringResource(if (language == "en") R.string.personal_en else R.string.personal_zh)
    LaunchedEffect(viewModel, authenticated) {
        if (authenticated) {
            viewModel.load()
        }
    }
    StudyAccess(authenticated, actions) {
        V2Screen(route, actions, V2Bindings(
            texts = mapOf("Chào buổi sáng, An" to stringResource(R.string.remote_greeting, userName)),
            slots = mapOf(
                "Course switch" to {
                    StudyText(selected?.title ?: languageName,
                        modifier = Modifier.heightIn(min = 48.dp).clickable(role = Role.Button) { actions.navigate(CourseRoutes.SwitchCourse) },
                        size = 13, lineHeight = 18, color = StudyColor.Muted)
                },
                "link:LESSON-02 / Hero" to {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        RequestStatus(state.loading, state.error, stringResource(R.string.remote_retry), { viewModel.load(true) },
                            loadingMessage = stringResource(R.string.remote_loading_courses))
                        if (state.loaded && !state.loading && state.error == null) {
                            if (selected != null) V2ActionRow(selected.title, selected.level, "87bd7.svg", {
                                onChooseCourse(selected)
                                actions.navigate("${lessonsRoute(selected)}?courseId=${selected.id}")
                            }) else {
                                StudyText(stringResource(R.string.personal_no_language_courses, languageName))
                                StudyButton(stringResource(R.string.remote_find_courses), { actions.navigate(CourseRoutes.ChooseCourse) })
                            }
                        }
                    }
                }
            ), handlers = mapOf("Course switch" to { actions.navigate(CourseRoutes.SwitchCourse) })))
    }
}

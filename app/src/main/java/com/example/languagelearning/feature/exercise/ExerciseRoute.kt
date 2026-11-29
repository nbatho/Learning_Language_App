package com.example.languagelearning.feature.exercise

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.domain.model.Lesson
import com.example.languagelearning.feature.lesson.LessonViewModel
import com.example.languagelearning.feature.exercise.screens.ExerciseScreen

@Composable
internal fun ExerciseRoute(lessonId: String, viewModel: ExerciseViewModel, actions: ScreenActions,
    lessonViewModel: LessonViewModel, exerciseId: String?, exerciseType: String?, onNextLesson: (Lesson) -> Unit) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    val lifecycleOwner = LocalLifecycleOwner.current
    val catalog = lessonViewModel.state.collectAsStateWithLifecycle().value
    val courseId = state.lesson?.takeIf { it.id == lessonId }?.courseId
    LaunchedEffect(state.finished, courseId) {
        if (state.finished && courseId != null) lessonViewModel.list(courseId)
    }
    LaunchedEffect(lifecycleOwner, viewModel, lessonId, exerciseId, exerciseType) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) { viewModel.resume(lessonId, exerciseId, exerciseType) }
    }
    val next = if (courseId != null && catalog.courseId == courseId && catalog.unitId == null) {
        val index = catalog.lessons.indexOfFirst { it.id == lessonId }
        catalog.lessons.getOrNull(index + 1).takeIf { index >= 0 }
    } else null
    ExerciseScreen(state.takeIf { it.lesson?.id == lessonId || it.lesson == null }
        ?: ExerciseUiState(loading = true), viewModel::select, viewModel::submit, viewModel::next,
        viewModel::retryQuestion, viewModel::synchronize, viewModel::restart, viewModel::togglePinyin, actions.back,
        onNextLesson = next?.let { { onNextLesson(it) } })
}

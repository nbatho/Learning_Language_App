package com.example.languagelearning.feature.exercise

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.feature.exercise.screens.ExerciseScreen

@Composable
internal fun ExerciseRoute(lessonId: String, viewModel: ExerciseViewModel, actions: ScreenActions) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    LaunchedEffect(viewModel, lessonId) { viewModel.open(lessonId) }
    ExerciseScreen(state, viewModel::select, viewModel::submit, viewModel::next,
        viewModel::retryQuestion, viewModel::synchronize, viewModel::restart, viewModel::togglePinyin, actions.back)
}

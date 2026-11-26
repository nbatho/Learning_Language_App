package com.example.languagelearning.feature.exercise

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.feature.exercise.screens.ExerciseScreen

@Composable
internal fun ExerciseRoute(lessonId: String, viewModel: ExerciseViewModel, actions: ScreenActions) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner, viewModel, lessonId) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) { viewModel.resume(lessonId) }
    }
    ExerciseScreen(state, viewModel::select, viewModel::submit, viewModel::next,
        viewModel::retryQuestion, viewModel::synchronize, viewModel::restart, viewModel::togglePinyin, actions.back)
}

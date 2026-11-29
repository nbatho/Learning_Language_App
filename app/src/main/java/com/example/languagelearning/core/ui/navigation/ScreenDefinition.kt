package com.example.languagelearning.core.ui.navigation

import androidx.compose.runtime.Composable

/** Route metadata. Features bind [destination] when the route can be opened. */
data class ScreenDefinition(
    val route: String,
    val feature: String,
    val showBottomBar: Boolean,
    val destination: (@Composable (ScreenActions, ScreenArguments) -> Unit)? = null,
)

/** Navigation inputs only; ViewModels and repositories remain owned by their feature/DI scope. */
data class ScreenArguments(
    val courseId: String? = null,
    val lessonId: String? = null,
    val unitId: String? = null,
    val taskId: String? = null,
    val scheduledAt: String? = null,
    val exerciseId: String? = null,
    val lexemeId: String? = null,
    val character: String? = null,
    val assessmentId: String? = null,
    val pronunciationTaskId: String? = null,
    val rubricSource: String? = null,
)

@Composable
fun ScreenDefinition.Render(actions: ScreenActions, arguments: ScreenArguments = ScreenArguments()) {
    requireNotNull(destination).invoke(actions, arguments)
}

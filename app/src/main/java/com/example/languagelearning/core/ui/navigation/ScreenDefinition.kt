package com.example.languagelearning.core.ui.navigation

import androidx.compose.runtime.Composable

/** Catalog content is dependency-free. Features explicitly bind [destination] for the running app. */
data class ScreenDefinition(
    val route: String,
    val title: String,
    val feature: String,
    val showBottomBar: Boolean,
    val destination: (@Composable (ScreenActions, ScreenArguments) -> Unit)? = null,
    val content: @Composable (ScreenActions) -> Unit,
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
    destination?.invoke(actions, arguments) ?: content(actions)
}

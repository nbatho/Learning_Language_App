package com.example.languagelearning.feature.progress

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.feature.progress.navigation.ProgressRoutes

enum class ProgressPeriod(val route: String) {
    Week(ProgressRoutes.Weekly), Month(ProgressRoutes.Monthly);

    val monthly: Boolean get() = this == Month
}

@Composable
internal fun ProgressRoute(
    period: ProgressPeriod,
    viewModel: PersonalProgressViewModel,
    userId: String?,
    timezone: String,
    actions: ScreenActions,
) {
    val state = viewModel.state.collectAsStateWithLifecycle().value
    LaunchedEffect(viewModel, userId, timezone, period) {
        viewModel.initialize(userId, timezone)
        viewModel.load(monthly = period.monthly)
    }
    PersonalProgressScreen(state, period, actions,
        onRetry = { viewModel.load(period.monthly) },
        onMove = { viewModel.move(period.monthly, it) })
}

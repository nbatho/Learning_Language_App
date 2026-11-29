package com.example.languagelearning.feature.progress.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.feature.progress.PersonalProgressViewModel
import com.example.languagelearning.feature.progress.ProgressPeriod
import com.example.languagelearning.feature.progress.ProgressRoute

object ProgressRoutes {
    const val Weekly = "PROGRESS-01"
    const val Monthly = "PROGRESS-02"

    fun isPeriodSwitch(from: String?, to: String): Boolean =
        from in setOf(Weekly, Monthly) && to in setOf(Weekly, Monthly) && from != to
}

val progressScreens = listOf(
    ScreenDefinition(route = ProgressRoutes.Weekly,
        feature = "progress", showBottomBar = true),
    ScreenDefinition(route = ProgressRoutes.Monthly,
        feature = "progress", showBottomBar = true),
)

fun progressDestinations(viewModel: PersonalProgressViewModel, userId: String?, timezone: String) =
    progressScreens.map { screen ->
        screen.copy(destination = { actions, _ ->
            ProgressRoute(if (screen.route == ProgressRoutes.Monthly) ProgressPeriod.Month else ProgressPeriod.Week,
                viewModel, userId, timezone, actions)
        })
    }

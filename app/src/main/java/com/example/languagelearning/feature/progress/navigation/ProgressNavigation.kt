package com.example.languagelearning.feature.progress.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.core.ui.v2.V2Screen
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
    ScreenDefinition(route = ProgressRoutes.Weekly, title = "Nhìn lại một tuần",
        feature = "progress", showBottomBar = true) { V2Screen(ProgressRoutes.Weekly, it) },
    ScreenDefinition(route = ProgressRoutes.Monthly, title = "Nhìn lại tháng này",
        feature = "progress", showBottomBar = true) { V2Screen(ProgressRoutes.Monthly, it) },
)

fun progressDestinations(viewModel: PersonalProgressViewModel, userId: String?, timezone: String) =
    progressScreens.map { screen ->
        screen.copy(destination = { actions, _ ->
            ProgressRoute(if (screen.route == ProgressRoutes.Monthly) ProgressPeriod.Month else ProgressPeriod.Week,
                viewModel, userId, timezone, actions)
        })
    }

package com.example.languagelearning.feature.planner

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.v2.V2TopBar
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes

/** Planner is still a prototype. Keep its real-app availability message distinct from catalog frames. */
@Composable
internal fun PlannerRoute(actions: ScreenActions) {
    StudyScreen {
        V2TopBar(stringResource(R.string.tab_profile), stringResource(R.string.personal_plan_unavailable), actions.back)
        StudyText(stringResource(R.string.personal_plan_explanation))
        StudyButton(stringResource(R.string.personal_learn), { actions.navigate(CourseRoutes.MyCourses) })
        StudyButton(stringResource(R.string.v2_profile_reminder), { actions.navigate(ProfileRoutes.Notifications) })
    }
}

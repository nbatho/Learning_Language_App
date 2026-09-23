package com.example.languagelearning.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*

private data class MainTab(val route: String, val label: Int, val icon: Int)
private val tabs = listOf(
    MainTab("HOME-01", R.string.tab_home, R.drawable.ic_home),
    MainTab("COURSE-04", R.string.tab_course, R.drawable.ic_course),
    MainTab("REVIEW-01", R.string.tab_review, R.drawable.ic_review),
    MainTab("LOOKUP-01", R.string.tab_lookup, R.drawable.ic_lookup),
    MainTab("PROFILE-01", R.string.tab_profile, R.drawable.ic_profile),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudyChineseApp(startRoute: String = "HOME-01") {
    val controller = rememberNavController()
    var activeCourse by rememberSaveable { mutableStateOf(courseForRoute(startRoute) ?: StudyCourse.HSK) }
    val entry by controller.currentBackStackEntryAsState()
    val current = studyScreens.firstOrNull { it.route == entry?.destination?.route }
    val keyboardVisible = WindowInsets.isImeVisible
    LaunchedEffect(current?.route) {
        current?.route?.let(::courseForRoute)?.let { activeCourse = it }
    }
    val actions = remember(controller) {
        ScreenActions(
            navigate = { route ->
                if (studyScreens.any { it.route == route }) {
                    courseForRoute(route)?.let { activeCourse = it }
                    controller.navigate(route) { launchSingleTop = true }
                }
            },
            back = { if (!controller.popBackStack()) controller.navigate(tabRoute("HOME-01", activeCourse)) { launchSingleTop = true } },
            perform = { _ ->
                // TO-DO: Route operations to feature ViewModels. No auth, grading, storage or network side effects yet.
            },
        )
    }
    Scaffold(modifier = Modifier.fillMaxSize().imePadding(),
        containerColor = StudyColor.Background.resolve(), contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (current?.showTabs == true && !keyboardVisible) {
                Surface(color = StudyColor.Surface.resolve()) {
                    Column(Modifier.fillMaxWidth().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
                        HorizontalDivider(color = StudyColor.Border.resolve())
                        Row(Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            tabs.forEach { tab ->
                                val selected = tab.route == selectedTabForFeature(current.feature)
                                Column(Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                                    .background((if (selected) StudyColor.Highlight else StudyColor.Surface).resolve())
                                    .semantics { this.selected = selected }
                                    .clickable(role = Role.Tab) {
                                        controller.navigate(tabRoute(tab.route, activeCourse)) {
                                            popUpTo(controller.graph.findStartDestination().id) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }.heightIn(min = 60.dp).padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(painterResource(tab.icon), null, Modifier.size(24.dp), tint = (if (selected) StudyColor.Heading else StudyColor.Muted).resolve())
                                    Text(stringResource(tab.label), style = StudyTypography.labelSmall, textAlign = TextAlign.Center,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                        color = (if (selected) StudyColor.Heading else StudyColor.Muted).resolve())
                                }
                            }
                        }
                    }
                }
            }
        }) { padding ->
        NavHost(controller, startDestination = startRoute, modifier = Modifier.fillMaxSize()
            .padding(padding).consumeWindowInsets(padding)) {
            studyScreens.forEach { screen ->
                composable(screen.route) { screen.content(actions) }
            }
        }
    }
}

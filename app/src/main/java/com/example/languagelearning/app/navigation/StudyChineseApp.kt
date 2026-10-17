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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.languagelearning.R
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.app.di.AppContainer
import com.example.languagelearning.feature.auth.AuthViewModel
import com.example.languagelearning.feature.profile.ProfileViewModel
import com.example.languagelearning.feature.profile.PersonalProgressViewModel
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.lesson.LessonViewModel
import com.example.languagelearning.feature.exercise.ExerciseViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.languagelearning.core.ui.components.*
import kotlinx.coroutines.launch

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
fun StudyChineseApp(startRoute: String = "HOME-01", container: AppContainer? = null,
    auth: AuthViewModel? = null, profile: ProfileViewModel? = null) {
    val controller = rememberNavController()
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    var activeCourse by rememberSaveable { mutableStateOf(courseForRoute(startRoute) ?: StudyCourse.HSK) }
    val entry by controller.currentBackStackEntryAsState()
    val current = studyScreens.firstOrNull { it.route == entry?.destination?.route?.substringBefore('?') }
    val keyboardVisible = WindowInsets.isImeVisible
    val session = container?.session?.state?.collectAsStateWithLifecycle()?.value
    val authState = auth?.state?.collectAsStateWithLifecycle()?.value
    val profileState = profile?.state?.collectAsStateWithLifecycle()?.value
    val personalProgress: PersonalProgressViewModel? = if (container != null) viewModel(factory = viewModelFactory {
        initializer { PersonalProgressViewModel(container.progress) }
    }) else null
    val course: CourseViewModel? = if (container != null) viewModel(factory = viewModelFactory { initializer { CourseViewModel(container.course) } }) else null
    val lesson: LessonViewModel? = if (container != null) viewModel(factory = viewModelFactory { initializer { LessonViewModel(container.lesson) } }) else null
    val exercise: ExerciseViewModel? = if (container != null) viewModel(factory = viewModelFactory {
        initializer { ExerciseViewModel(container.exercise, container.practice, container.lesson, container.exerciseDrafts) }
    }) else null
    val courseState = course?.state?.collectAsStateWithLifecycle()?.value
    var selectedCourseId by rememberSaveable(session?.user?.id) { mutableStateOf<String?>(null) }
    var selectedLessonId by rememberSaveable(session?.user?.id) { mutableStateOf<String?>(null) }
    val snackbar = remember { androidx.compose.material3.SnackbarHostState() }
    val messages = rememberCoroutineScope()
    val unavailableLabel = stringResource(R.string.v2_feature_unavailable)
    var previousUserId by rememberSaveable { mutableStateOf(session?.user?.id) }
    fun navigate(route: String, clear: Boolean = false) {
        val baseRoute = route.substringBefore('?')
        val allowed = if (container != null) guestDestination(baseRoute, session?.user != null) else baseRoute
        val target = if (allowed == baseRoute) route else allowed
        if (studyScreens.any { it.route == allowed }) {
            focus.clearFocus(force = true)
            keyboard?.hide()
            courseForRoute(allowed)?.let { activeCourse = it }
            controller.navigate(target) {
                if (clear) popUpTo(controller.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        } else {
            messages.launch { snackbar.showSnackbar(unavailableLabel) }
        }
    }
    LaunchedEffect(session?.user?.id) {
        if (container != null) {
            val user = session?.user
            profile?.initialize(user?.id)
            course?.initialize(user?.id)
            lesson?.initialize(user?.id)
            exercise?.initialize(user?.id)
            if (previousUserId != user?.id && user != null) {
                auth?.clearSecrets()
                activeCourse = if (user.preferredLanguage == "en") StudyCourse.IELTS else StudyCourse.HSK
                navigate(tabRoute("HOME-01", activeCourse), clear = true)
            } else if (previousUserId != user?.id) navigate(authState?.destination ?: if (current?.route == "AUTH-09") "AUTH-09" else "AUTH-01", clear = true)
            previousUserId = user?.id
        }
    }
    LaunchedEffect(session?.user?.id, session?.user?.timezone, current?.route) {
        personalProgress?.initialize(session?.user?.id, session?.user?.timezone ?: "Asia/Ho_Chi_Minh")
        when (current?.route) {
            "PROFILE-01" -> personalProgress?.load(current = true)
            "PROGRESS-01" -> personalProgress?.load()
            "PROGRESS-02" -> personalProgress?.load(monthly = true)
        }
    }
    LaunchedEffect(session?.user?.preferredLanguage) {
        session?.user?.preferredLanguage?.let { activeCourse = if (it == "en") StudyCourse.IELTS else StudyCourse.HSK }
    }
    LaunchedEffect(authState?.destination) {
        authState?.destination?.let { navigate(it, clear = it == "AUTH-05"); auth?.navigated() }
    }
    LaunchedEffect(courseState?.destination) {
        courseState?.destination?.let { navigate(it); course?.navigated() }
    }
    LaunchedEffect(profileState?.destination) {
        profileState?.destination?.let { navigate(it); profile?.navigated() }
    }
    LaunchedEffect(profileState?.message) {
        if (profileState?.message != null && session?.user == null) snackbar.showSnackbar(profileState.message)
    }
    LaunchedEffect(current?.route) {
        if (current?.route in setOf("PROFILE-01", "PROFILE-02", "PROFILE-10")) profile?.load()
        if (current?.feature == "profile") profile?.refreshData()
    }
    LaunchedEffect(current?.route) {
        current?.route?.let(::courseForRoute)?.let { activeCourse = it }
    }
    val actions = ScreenActions(
        navigate = { navigate(it) },
        back = { if (!controller.popBackStack()) navigate(if (container != null && session?.user == null) "AUTH-01" else tabRoute("HOME-01", activeCourse)) },
        perform = { if (container != null && session?.user == null) navigate("AUTH-05") },
    )
    Scaffold(modifier = Modifier.fillMaxSize().imePadding(),
        containerColor = StudyColor.Background.resolve(), contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { androidx.compose.material3.SnackbarHost(snackbar) },
        bottomBar = {
            if (current?.showTabs == true && !keyboardVisible && (container == null || session?.user != null)) {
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
                val learning = screen.feature in setOf("course", "lesson") || isObjectivePracticeRoute(screen.route)
                val pattern = if (learning) "${screen.route}?courseId={courseId}&lessonId={lessonId}&unitId={unitId}" else screen.route
                composable(pattern, arguments = if (learning) listOf("courseId", "lessonId", "unitId").map { name ->
                    navArgument(name) { type = NavType.StringType; nullable = true; defaultValue = null }
                } else emptyList()) { backStack ->
                    if (container != null && course != null && lesson != null && exercise != null &&
                        (learning || screen.feature == "home" || screen.route == "AUTH-02")) {
                        LearningScreen(screen.route, backStack.arguments?.getString("courseId") ?: selectedCourseId,
                            backStack.arguments?.getString("lessonId") ?: selectedLessonId.takeIf { isObjectivePracticeRoute(screen.route) },
                            backStack.arguments?.getString("unitId"),
                            session?.user != null, session?.user?.displayName.orEmpty(), course, lesson, exercise, actions,
                            onChooseCourse = { item ->
                                if (selectedCourseId != item.id) selectedLessonId = null
                                selectedCourseId = item.id
                                activeCourse = if (item.languageCode == "en") StudyCourse.IELTS else StudyCourse.HSK },
                            onChooseLesson = { item -> selectedLessonId = item.id })
                    } else if (container != null && auth != null && profile != null) AccountScreen(screen.route, actions, container, auth, profile, personalProgress)
                    else screen.content(actions)
                }
            }
        }
    }
}

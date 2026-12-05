package com.example.languagelearning.app.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.languagelearning.R
import com.example.languagelearning.app.di.AppContainer
import com.example.languagelearning.domain.model.learningLanguageCode
import com.example.languagelearning.core.ui.components.*
import com.example.languagelearning.core.ui.navigation.Render
import com.example.languagelearning.core.ui.navigation.ScreenActions
import com.example.languagelearning.core.ui.navigation.ScreenArguments
import com.example.languagelearning.core.ui.theme.*
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.domain.model.Lesson
import com.example.languagelearning.feature.auth.AuthViewModel
import com.example.languagelearning.feature.auth.navigation.AuthRoutes
import com.example.languagelearning.core.ui.error.featureLockedMessage
import com.example.languagelearning.core.notification.PushTaskAlert
import com.example.languagelearning.feature.planner.navigation.PlannerRoutes
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.CancellationException
import com.example.languagelearning.domain.model.StudyResourceKind
import com.example.languagelearning.domain.model.LearningFeature
import com.example.languagelearning.feature.home.HomeDashboardLoader
import com.example.languagelearning.feature.home.HomeDashboardViewModel
import com.example.languagelearning.feature.course.CourseFeaturesViewModel
import com.example.languagelearning.core.audio.rememberVoiceRecorder
import com.example.languagelearning.feature.assessment.AssessmentViewModel
import com.example.languagelearning.feature.assessment.AttemptViewModel
import com.example.languagelearning.feature.assessment.ResultViewModel
import com.example.languagelearning.feature.practice.PronunciationViewModel
import com.example.languagelearning.feature.practice.SelfPracticeViewModel
import com.example.languagelearning.feature.practice.GameViewModel
import com.example.languagelearning.feature.practice.games.vocabularyGameRoutes
import com.example.languagelearning.feature.practice.navigation.PronunciationHost
import com.example.languagelearning.feature.progress.StudyActivity
import com.example.languagelearning.feature.progress.TrackStudySession
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.exercise.ExerciseViewModel
import com.example.languagelearning.feature.exercise.isObjectivePracticeRoute
import com.example.languagelearning.feature.home.navigation.HomeRoutes
import com.example.languagelearning.feature.grammar.GrammarViewModel
import com.example.languagelearning.feature.hanzi.RadicalGuideViewModel
import com.example.languagelearning.feature.lesson.LessonViewModel
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes
import com.example.languagelearning.feature.lookup.LookupViewModel
import com.example.languagelearning.feature.review.ReviewCardsViewModel
import com.example.languagelearning.feature.review.ReviewViewModel
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes
import com.example.languagelearning.feature.profile.ProfileViewModel
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes
import com.example.languagelearning.feature.progress.PersonalProgressViewModel
import com.example.languagelearning.feature.progress.navigation.ProgressRoutes
import com.example.languagelearning.feature.review.navigation.ReviewRoutes
import kotlinx.coroutines.launch

private data class MainTab(val route: String, val label: Int, val icon: Int)
private val tabs = listOf(
    MainTab(HomeRoutes.Home, R.string.tab_home, R.drawable.ic_home),
    MainTab(CourseRoutes.MyCourses, R.string.tab_course, R.drawable.ic_course),
    MainTab(ReviewRoutes.ReviewHome, R.string.tab_review, R.drawable.ic_review),
    MainTab(LookupRoutes.LookupHomeChinese, R.string.tab_lookup, R.drawable.ic_lookup),
    MainTab(ProfileRoutes.ProfileHome, R.string.tab_profile, R.drawable.ic_profile),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun StudyChineseApp(startRoute: String, container: AppContainer,
    auth: AuthViewModel? = null, profile: ProfileViewModel? = null,
    pushAlert: PushTaskAlert? = null, onPushHandled: () -> Unit = {}, pushConfigured: Boolean = false,
    hasPushPermission: () -> Boolean = { false },
    resumeRoute: String? = null, onResumeHandled: () -> Unit = {},
    onLearningRoute: (String) -> Unit = {},
    passwordResetActive: Boolean = false, onPasswordResetDismissed: () -> Unit = {},
) {
    val session = container.session.state.collectAsStateWithLifecycle().value
    val learningLanguage = learningLanguageCode(session?.user?.preferredLanguage)
    // Drop saved tab stacks when the account or saved learning language changes.
    val controller = key(session?.user?.id, learningLanguage) { rememberNavController() }
    val focus = LocalFocusManager.current
    val keyboard = LocalSoftwareKeyboardController.current
    val activeCourse = studyCourseForLanguage(learningLanguage)
    val entry by controller.currentBackStackEntryAsState()
    val current = studyScreens.firstOrNull { it.route == entry?.destination?.route?.substringBefore('?') }
    // Measure the IME inset instead of asking WindowInsets.isImeVisible: the visibility flag
    // reads true with a zero-height inset on some devices (and in any host that has not opted
    // into edge-to-edge), which would hide the bottom bar while no keyboard is on screen.
    val keyboardVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    val authState = auth?.state?.collectAsStateWithLifecycle()?.value
    val profileState = profile?.state?.collectAsStateWithLifecycle()?.value
    val personalProgress: PersonalProgressViewModel = viewModel(factory = viewModelFactory {
        initializer { PersonalProgressViewModel(container.progress, snapshots = container.snapshots) }
    })
    val course: CourseViewModel = viewModel(factory = viewModelFactory { initializer { CourseViewModel(container.course, container.progress, container.snapshots) } })
    val lesson: LessonViewModel = viewModel(factory = viewModelFactory {
        initializer { LessonViewModel(container.lesson, vocabulary = container.vocabulary, snapshots = container.snapshots) }
    })
    val lookup: LookupViewModel = viewModel(factory = viewModelFactory {
        initializer { LookupViewModel(container.vocabulary, container.lookupHistory, container.review) }
    })
    val review: ReviewViewModel = viewModel(factory = viewModelFactory {
        initializer { ReviewViewModel(container.review, container.vocabulary, container.pendingReviews, container.snapshots) }
    })
    val reviewCards: ReviewCardsViewModel = viewModel(factory = viewModelFactory {
        initializer { ReviewCardsViewModel(container.review) }
    })
    val grammar: GrammarViewModel = viewModel(factory = viewModelFactory { initializer { GrammarViewModel(container.grammar) } })
    val radicals: RadicalGuideViewModel = viewModel(factory = viewModelFactory {
        initializer { RadicalGuideViewModel(container.handwriting) }
    })
    val exercise: ExerciseViewModel = viewModel(factory = viewModelFactory {
        initializer { ExerciseViewModel(container.exercise, container.practice, container.lesson, container.exerciseDrafts, container.features) }
    })
    val selfPractice: SelfPracticeViewModel = viewModel(factory = viewModelFactory {
        initializer { SelfPracticeViewModel(container.practice, container.requestIds) }
    })
    val pronunciationModel: PronunciationViewModel = viewModel(factory = viewModelFactory {
        initializer { PronunciationViewModel(container.pronunciation, container.lesson, container.mediaUploads, container.requestIds) }
    })
    val games: GameViewModel = viewModel(
        key = "games:${session?.user?.id}:$learningLanguage", factory = viewModelFactory {
            initializer { GameViewModel(container.game, container.requestIds, saved = createSavedStateHandle()) }
        })
    val assessmentModel: AssessmentViewModel = viewModel(factory = viewModelFactory {
        initializer { AssessmentViewModel(container.assessment, container.assessmentAttempts) }
    })
    val attemptModel: AttemptViewModel = viewModel(factory = viewModelFactory {
        initializer { AttemptViewModel(container.assessment, container.mediaUploads, container.requestIds, container.assessmentAttempts) }
    })
    // Keyed by account: a result must never be shown to the next learner who signs in on this device.
    val resultModel: ResultViewModel = viewModel(key = "assessmentResult:${session?.user?.id}", factory = viewModelFactory {
        initializer { ResultViewModel(container.assessment) }
    })
    // One recorder for the whole app window: a take must survive moving between PRACTICE-04, 05 and 06.
    val voice = rememberVoiceRecorder()
    val courseState = course.state.collectAsStateWithLifecycle().value
    val features: CourseFeaturesViewModel = viewModel(factory = viewModelFactory {
        initializer { CourseFeaturesViewModel(container.features) }
    })
    val featureState = features.state.collectAsStateWithLifecycle().value
    val homeDashboard: HomeDashboardViewModel = viewModel(factory = viewModelFactory {
        initializer { HomeDashboardViewModel(HomeDashboardLoader(container.progress, container.review, container.planner,
            lessons = container.lesson)::load, container.snapshots) }
    })
    val chatModel: com.example.languagelearning.feature.chat.ChatViewModel = viewModel(factory = viewModelFactory {
        initializer { com.example.languagelearning.feature.chat.ChatViewModel(container.chat) }
    })
    var selectedCourseId by rememberSaveable(session?.user?.id) { mutableStateOf<String?>(null) }
    // Flags follow the course being studied in the current language: the chosen one, else the first enrollment.
    val studiedCourseId = courseState.homeCourse(learningLanguage, selectedCourseId)?.id
    fun lockedFeature(route: String) = requiredFeature(route.substringBefore('?'))?.takeIf { featureState.isLocked(it) }
    // Study time: one backend session per activity on screen, credited only while the app is visible.
    var studyKind by remember(session?.user?.id) { mutableStateOf<StudyResourceKind?>(null) }
    LaunchedEffect(current?.route) { studyKind = current?.route?.let { studyResourceKind(it, studyKind) } }
    val studyCourseId = entry?.arguments?.getString("courseId") ?: studiedCourseId
    TrackStudySession(container.studySessions, if (session?.user != null && studyCourseId != null)
        studyKind?.let { StudyActivity(studyCourseId, it) } else null)
    var selectedLessonId by rememberSaveable(session?.user?.id, learningLanguage) { mutableStateOf<String?>(null) }
    val snackbar = remember { androidx.compose.material3.SnackbarHostState() }
    val messages = rememberCoroutineScope()
    val unavailableLabel = stringResource(R.string.v2_feature_unavailable)
    val lockedLabel = stringResource(R.string.tab_locked)
    val expiredLabel = stringResource(R.string.session_expired)
    var previousUserId by rememberSaveable { mutableStateOf(session?.user?.id) }
    lateinit var availableRoutes: Set<String>
    fun navigate(route: String, clear: Boolean = false, replace: Boolean = false) {
        val requestedBase = route.substringBefore('?')
        val baseRoute = tabRoute(requestedBase, activeCourse)
        val allowed = guestDestination(baseRoute, session?.user != null)
        val target = if (allowed == baseRoute) baseRoute + route.removePrefix(requestedBase) else allowed
        if (replace && target == controller.currentBackStackEntry?.destination?.route) return
        val requestedCourse = android.net.Uri.parse(target).getQueryParameter("courseId")
        val locked = lockedFeature(allowed).takeIf { requestedCourse == null || requestedCourse == studiedCourseId }
        // Radicals and Hanzi writing exist only for Chinese.
        if (learningLanguage == "en" && allowed.startsWith("HANZI-")) {
            messages.launch { snackbar.showSnackbar(unavailableLabel) }
        } else if (locked != null) {
            messages.launch { snackbar.showSnackbar(featureLockedMessage(locked)) }
        } else if (allowed in availableRoutes) {
            focus.clearFocus(force = true)
            keyboard?.hide()
            controller.navigate(target) {
                if (clear) popUpTo(controller.graph.id) { inclusive = true }
                else if (replace || ProgressRoutes.isPeriodSwitch(current?.route, allowed)) {
                    controller.currentBackStackEntry?.destination?.id?.let { id -> popUpTo(id) { inclusive = true } }
                }
                launchSingleTop = true
            }
        } else {
            messages.launch { snackbar.showSnackbar(unavailableLabel) }
        }
    }
    LaunchedEffect(session?.user?.id, learningLanguage) {
        val user = session?.user
        profile?.initialize(user?.id)
        course.initialize(user?.id)
        course.useLanguage(learningLanguage)
        if (user != null) course.load()
        lesson.initialize(user?.id)
        lookup.initialize(user?.id, learningLanguage)
        grammar.initialize(user?.id, learningLanguage)
        radicals.initialize(user?.id)
        exercise.initialize(user?.id)
        personalProgress.initialize(user?.id, user?.timezone ?: "Asia/Ho_Chi_Minh")
        // The previous account's token is gone; forget its session instead of calling the backend.
        if (previousUserId != user?.id) container.studySessions.reset()
        if (previousUserId != user?.id && user != null) {
            auth?.clearSecrets()
            // Sign-in replaces the controller. Its home start entry is already visible.
            if (startRoute !in setOf(HomeRoutes.Home, HomeRoutes.HomeIelts)) navigate(tabRoute(HomeRoutes.Home, activeCourse), clear = true)
        }
        previousUserId = user?.id
    }
    // Self-practice prompts belong to the course being studied; a new account or course starts over.
    LaunchedEffect(session?.user?.id, studiedCourseId) { selfPractice.initialize(session?.user?.id, studiedCourseId) }
    LaunchedEffect(session?.user?.id) { chatModel.initialize(session?.user?.id) }
    // A restored game route also needs enrollments to resolve its course. Wait for that list before
    // initializing so a transient null course cannot discard the saved game ID.
    LaunchedEffect(current?.route, session?.user?.id) {
        if (current?.route in vocabularyGameRoutes && session?.user != null) course.load()
    }
    LaunchedEffect(session?.user?.id, learningLanguage, studiedCourseId, courseState.loaded) {
        if (courseState.loaded && courseState.learningLanguage == learningLanguage)
            games.initialize(session?.user?.id, studiedCourseId)
    }
    // Pronunciation follows the lesson being studied, else the first lessons of the course.
    LaunchedEffect(session?.user?.id, studiedCourseId, selectedLessonId) { pronunciationModel.initialize(session?.user?.id, studiedCourseId, selectedLessonId) }
    // Preload: the catalog and the Home dashboard load right after sign-in, whichever tab is open,
    // so Home shows data at once. Home itself refreshes silently each time it is shown.
    LaunchedEffect(session?.user?.id) { if (session?.user != null) course.load() }
    val srsEnabled = !featureState.isLocked(LearningFeature.SRS)
    val plannerEnabled = !featureState.isLocked(LearningFeature.PLANNER)
    LaunchedEffect(session?.user?.id, learningLanguage, studiedCourseId, courseState.loaded, srsEnabled, plannerEnabled) {
        val user = session?.user
        if (user != null && courseState.loaded && courseState.learningLanguage == learningLanguage)
            homeDashboard.load(courseState.homeCourse(learningLanguage, selectedCourseId), user, srsEnabled, plannerEnabled)
    }
    // Review cards belong to the learner and language, not to a course: a course ID makes the backend
    // keep only words taught in that course's lessons, hiding words added from lookup or topics.
    LaunchedEffect(session?.user?.id, learningLanguage) {
        review.initialize(session?.user?.id, learningLanguage, null)
        reviewCards.initialize(session?.user?.id, learningLanguage, null)
    }
    // A new course or language, and every finished catalog/detail reload, refetches the flags.
    LaunchedEffect(studiedCourseId, courseState.loading, courseState.detailLoading) {
        if (courseState.loading == false && !courseState.detailLoading) features.use(studiedCourseId, refresh = true)
    }
    LaunchedEffect(featureState.flags, current?.route) {
        val route = current?.route ?: return@LaunchedEffect
        if (route == PlannerRoutes.CurrentPlan && entry?.arguments?.getString("taskId") != null) return@LaunchedEffect
        if (entry?.arguments?.getString("courseId")?.let { it != studiedCourseId } == true) return@LaunchedEffect
        val locked = lockedFeature(route) ?: return@LaunchedEffect
        navigate(tabRoute(HomeRoutes.Home, activeCourse), clear = true)
        snackbar.showSnackbar(featureLockedMessage(locked))
    }
    LaunchedEffect(pushAlert, session?.user?.id, courseState.loaded, courseState.error) {
        val alert = pushAlert ?: return@LaunchedEffect
        if (session?.user?.id != alert.userId) { onPushHandled(); return@LaunchedEffect }
        if (courseState.loaded != true) {
            if (courseState.error != null) { onPushHandled(); snackbar.showSnackbar("Chưa tải được khóa học từ thông báo.") }
            else course.load()
            return@LaunchedEffect
        }
        // Current data-only payloads omit courseId. The time window spans every IANA date
        // that could contain the task (reminders are sent shortly before the task starts).
        val utc = runCatching { Instant.parse(alert.scheduledAt).atZone(ZoneOffset.UTC).toLocalDate() }.getOrNull()
        if (utc == null) {
            onPushHandled()
            snackbar.showSnackbar(unavailableLabel)
            return@LaunchedEffect
        }
        val target = courseState.enrollments.firstOrNull { item ->
            try {
                container.planner.listTasks(item.id, utc.minusDays(1).toString(), utc.plusDays(1).toString()).any { it.id == alert.taskId }
            } catch (error: CancellationException) { throw error }
            catch (_: Exception) { false }
        }
        onPushHandled()
        if (target != null) controller.navigate(PlannerRoutes.task(target.id, alert.taskId, alert.scheduledAt)) { launchSingleTop = true }
        else snackbar.showSnackbar("Không tìm thấy buổi học trong thông báo.")
    }
    LaunchedEffect(authState?.destination) {
        authState?.destination?.let { navigate(it, clear = it == AuthRoutes.Login); auth?.navigated() }
    }
    LaunchedEffect(controller, passwordResetActive) {
        if (passwordResetActive && auth?.state?.value?.destination != AuthRoutes.Login) {
            navigate(AuthRoutes.NewPassword)
        }
    }
    LaunchedEffect(session?.expiredUserId) {
        if (session?.expiredUserId != null) snackbar.showSnackbar(expiredLabel)
    }
    LaunchedEffect(resumeRoute) {
        if (resumeRoute != null) {
            navigate(resumeRoute)
            onResumeHandled()
        }
    }
    LaunchedEffect(entry, resumeRoute) {
        val active = entry ?: return@LaunchedEffect
        val route = current?.takeUnless { it.feature == "auth" }?.route ?: return@LaunchedEffect
        if (resumeRoute == null && session?.user != null) {
            val args = destinationParameters(requireNotNull(current)).mapNotNull { key ->
                active.arguments?.getString(key)?.let { "$key=${android.net.Uri.encode(it)}" }
            }
            onLearningRoute(route + if (args.isEmpty()) "" else args.joinToString("&", prefix = "?"))
        }
    }
    LaunchedEffect(courseState.destination) {
        courseState.destination?.let { navigate(it); course.navigated() }
    }
    LaunchedEffect(profileState?.destination) {
        profileState?.destination?.let { navigate(it); profile?.navigated() }
    }
    LaunchedEffect(profileState?.message) {
        if (profileState?.message != null && session?.user == null) snackbar.showSnackbar(profileState.message)
    }
    val actions = ScreenActions(
        navigate = {
            if (passwordResetActive && current?.route == AuthRoutes.NewPassword && it != AuthRoutes.NewPassword) onPasswordResetDismissed()
            navigate(it)
        },
        replace = { navigate(it, replace = true) },
        back = {
            if (passwordResetActive && current?.route == AuthRoutes.NewPassword) onPasswordResetDismissed()
            if (controller.previousBackStackEntry != null) controller.popBackStack()
            else if (session?.user == null && current?.route != AuthRoutes.Welcome) {
                navigate(AuthRoutes.Welcome, clear = true)
            }
        },
        perform = { if (session?.user == null) navigate(AuthRoutes.Login) },
    )
    // Routed through the latest value so the remembered lambdas below need not be rebuilt
    // whenever navigate() closes over newer state.
    val latestNavigate = rememberUpdatedState<(String) -> Unit> { route -> navigate(route) }
    val onChooseCourse = remember(session?.user?.id, learningLanguage) {
        { item: Course ->
            if (selectedCourseId != item.id) selectedLessonId = null
            selectedCourseId = item.id
        }
    }
    val onChooseLesson = remember(session?.user?.id, learningLanguage) { { item: Lesson -> selectedLessonId = item.id } }
    val pronunciation = remember(pronunciationModel, voice, session?.user?.id) {
        PronunciationHost(pronunciationModel, voice, session?.user?.id)
    }
    val tools = remember(lookup, review, grammar, radicals, studiedCourseId, learningLanguage, featureState, reviewCards) {
        LearningTools(
            lookup, review, grammar, radicals, studiedCourseId, learningLanguage,
            enabled = { feature -> !featureState.isLocked(feature) },
            // Grammar answers are graded in the practice session of the exercise's lesson.
            onGrammarExercise = { item ->
                latestNavigate.value("${if (learningLanguage == "en") LessonRoutes.NoteCompletion else LessonRoutes.ListeningQuestionUnselected}?lessonId=${item.lessonId}&exerciseId=${item.id}")
            }, cards = reviewCards)
    }
    // Rebuilt only when something a destination captures changes. Rebuilding it on every
    // recomposition would hand each screen a new Render lambda, recomposing the whole screen
    // whenever any app-level state ticked. hasPushPermission is deliberately not a key: it only
    // reads a permission at call time, and the host hands us a fresh lambda each recomposition.
    val destinations = remember(container, auth, profile, personalProgress, course, lesson, exercise,
        session?.user, tools, onChooseCourse, onChooseLesson, selfPractice, games, pronunciation,
        assessmentModel, attemptModel, voice, resultModel, pushConfigured, homeDashboard, chatModel) {
        studyDestinations(container, auth, profile, personalProgress, course, lesson, exercise,
            session?.user, tools = tools, onChooseCourse = onChooseCourse,
            onChooseLesson = onChooseLesson, selfPractice = selfPractice, games = games,
            pronunciation = pronunciation,
            assessment = assessmentModel, attempt = attemptModel, voice = voice, result = resultModel,
            pushConfigured = pushConfigured, hasPushPermission = hasPushPermission, home = homeDashboard, chat = chatModel)
    }
    // Keep the graph stable when repositories publish state. Render from the latest destinations
    // so a tab retains its lifecycle and still receives current account, course and feature flags.
    val registered = remember(destinations) { registeredDestinations(destinations) }
    availableRoutes = remember(registered) { registered.mapTo(mutableSetOf()) { it.route } }
    val availableScreens = remember(availableRoutes) { studyScreens.filter { it.route in availableRoutes } }
    val latestDestinations = rememberUpdatedState(remember(registered) { registered.associateBy { it.route } })
    val latestActions = rememberUpdatedState(actions)
    val latestCourseId = rememberUpdatedState(selectedCourseId)
    val latestStudiedCourseId = rememberUpdatedState(studiedCourseId)
    val graphBuilder: NavGraphBuilder.() -> Unit = remember(availableScreens) {
        {
            availableScreens.forEach { screen ->
                val params = destinationParameters(screen)
                val pattern = screen.route + params.joinToString("&", prefix = if (params.isEmpty()) "" else "?") { "$it={$it}" }
                composable(pattern, arguments = params.map { name ->
                    navArgument(name) { type = NavType.StringType; nullable = true; defaultValue = null }
                }) { backStack ->
                    val arguments = ScreenArguments(
                        courseId = backStack.arguments?.getString("courseId") ?: when {
                            screen.feature in setOf("home", "planner") || isObjectivePracticeRoute(screen.route) -> latestStudiedCourseId.value
                            screen.feature in setOf("course", "lesson") -> latestCourseId.value
                            else -> null
                        },
                        lessonId = backStack.arguments?.getString("lessonId"),
                        exerciseId = backStack.arguments?.getString("exerciseId"),
                        lexemeId = backStack.arguments?.getString("lexemeId"),
                        character = backStack.arguments?.getString("character"),
                        assessmentId = backStack.arguments?.getString("assessmentId"),
                        rubricSource = backStack.arguments?.getString("rubricSource"),
                        pronunciationTaskId = backStack.arguments?.getString("pronunciationTaskId"),
                        unitId = backStack.arguments?.getString("unitId"),
                        taskId = backStack.arguments?.getString("taskId"),
                        scheduledAt = backStack.arguments?.getString("scheduledAt"),
                    )
                    val definition = latestDestinations.value[screen.route]
                    definition?.Render(latestActions.value, arguments)
                }
            }
        }
    }
    var plannerEditor by remember(controller) { mutableStateOf(false) }
    val setPlannerEditor: (Boolean) -> Unit = remember(controller) { { plannerEditor = it } }
    Scaffold(modifier = Modifier.fillMaxSize().imePadding(),
        containerColor = StudyColor.Background.resolve(), contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { androidx.compose.material3.SnackbarHost(snackbar) },
        bottomBar = {
            if (current?.showBottomBar == true && !(current.feature == "planner" && plannerEditor) && !keyboardVisible && session?.user != null) {
                Surface(color = StudyColor.Surface.resolve()) {
                    Column(Modifier.fillMaxWidth().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
                        HorizontalDivider(color = StudyColor.Border.resolve())
                        Row(Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            tabs.forEach { tab ->
                                val selected = tab.route == selectedTabForFeature(current.feature)
                                val target = tabRoute(tab.route, activeCourse)
                                val locked = lockedFeature(target)
                                Column(Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                                    .alpha(if (locked != null) 0.4f else 1f)
                                    .background((if (selected) StudyColor.Highlight else StudyColor.Surface).resolve())
                                    .semantics { this.selected = selected; if (locked != null) stateDescription = lockedLabel }
                                    .clickable(role = Role.Tab) {
                                        if (locked != null) {
                                            messages.launch { snackbar.showSnackbar(featureLockedMessage(locked)) }
                                            return@clickable
                                        }
                                        val start = controller.graph.findStartDestination()
                                        controller.navigate(target) {
                                            popUpTo(start.id) { saveState = !selected }
                                            launchSingleTop = true
                                            // The root tab must reveal home, rather than restore the stack just popped above it.
                                            restoreState = !selected && target != start.route
                                        }
                                    }.heightIn(min = 60.dp).padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(painterResource(if (locked != null) android.R.drawable.ic_lock_lock else tab.icon), null,
                                        Modifier.size(24.dp), tint = (if (selected) StudyColor.Heading else StudyColor.Muted).resolve())
                                    Text(stringResource(tab.label), style = StudyTypography.labelSmall, textAlign = TextAlign.Center,
                                        maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                        color = (if (selected) StudyColor.Heading else StudyColor.Muted).resolve())
                                }
                            }
                        }
                    }
                }
            }
        }) { padding ->
        key(session?.user?.id, learningLanguage) {
            val requested = tabRoute(startRoute, activeCourse)
            val start = requested.takeIf { it in availableRoutes } ?: if (session?.user != null)
                tabRoute(HomeRoutes.Home, activeCourse) else AuthRoutes.Welcome
            CompositionLocalProvider(com.example.languagelearning.feature.planner.LocalPlannerEditor provides setPlannerEditor) {
                // Navigation-compose defaults to a 700ms crossfade, which reads as the app lagging.
                NavHost(controller, startDestination = start,
                    enterTransition = { fadeIn(tween(120)) }, exitTransition = { fadeOut(tween(120)) },
                    popEnterTransition = { fadeIn(tween(120)) }, popExitTransition = { fadeOut(tween(120)) },
                    modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding), builder = graphBuilder)
            }
        }
    }
}

package com.example.languagelearning.app.navigation

import com.example.languagelearning.BuildConfig
import com.example.languagelearning.feature.lookup.navigation.prototypeOcrRoutes
import com.example.languagelearning.feature.hanzi.navigation.HanziRoutes

import com.example.languagelearning.app.di.AppContainer
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.domain.model.Exercise
import com.example.languagelearning.domain.model.LearningFeature
import com.example.languagelearning.feature.grammar.GrammarViewModel
import com.example.languagelearning.feature.hanzi.RadicalGuideViewModel
import com.example.languagelearning.feature.hanzi.navigation.hanziDestinations
import com.example.languagelearning.feature.lookup.LookupViewModel
import com.example.languagelearning.feature.lookup.navigation.lookupDestinations
import com.example.languagelearning.feature.review.ReviewCardsViewModel
import com.example.languagelearning.feature.review.ReviewViewModel
import com.example.languagelearning.domain.model.Lesson
import com.example.languagelearning.domain.model.User
import com.example.languagelearning.feature.assessment.navigation.assessmentScreens
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes
import com.example.languagelearning.feature.assessment.navigation.assessmentDestinations
import com.example.languagelearning.feature.assessment.AssessmentViewModel
import com.example.languagelearning.feature.assessment.AttemptViewModel
import com.example.languagelearning.feature.assessment.ResultViewModel
import com.example.languagelearning.core.audio.VoiceRecorder
import com.example.languagelearning.feature.auth.AuthViewModel
import com.example.languagelearning.feature.auth.navigation.authDestinations
import com.example.languagelearning.feature.auth.navigation.authScreens
import com.example.languagelearning.feature.chat.navigation.chatScreens
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.course.navigation.courseDestinations
import com.example.languagelearning.feature.course.navigation.courseScreens
import com.example.languagelearning.feature.exercise.ExerciseViewModel
import com.example.languagelearning.feature.hanzi.navigation.hanziScreens
import com.example.languagelearning.feature.home.HomeDashboardViewModel
import com.example.languagelearning.feature.home.navigation.homeDestinations
import com.example.languagelearning.feature.home.navigation.homeScreens
import com.example.languagelearning.feature.lesson.LessonViewModel
import com.example.languagelearning.feature.lesson.navigation.lessonDestinations
import com.example.languagelearning.feature.lesson.navigation.lessonScreens
import com.example.languagelearning.feature.lookup.navigation.lookupScreens
import com.example.languagelearning.feature.planner.navigation.plannerDestinations
import com.example.languagelearning.feature.planner.navigation.plannerScreens
import com.example.languagelearning.feature.practice.navigation.practiceDestinations
import com.example.languagelearning.feature.practice.navigation.practiceScreens
import com.example.languagelearning.feature.practice.SelfPracticeViewModel
import com.example.languagelearning.feature.practice.GameViewModel
import com.example.languagelearning.feature.practice.navigation.PronunciationHost
import com.example.languagelearning.feature.profile.ProfileViewModel
import com.example.languagelearning.feature.profile.navigation.profileDestinations
import com.example.languagelearning.feature.profile.navigation.profileScreens
import com.example.languagelearning.feature.progress.PersonalProgressViewModel
import com.example.languagelearning.feature.progress.navigation.progressDestinations
import com.example.languagelearning.feature.progress.navigation.progressScreens
import com.example.languagelearning.feature.review.navigation.reviewDestinations
import com.example.languagelearning.feature.review.navigation.reviewScreens
import com.example.languagelearning.feature.state.navigation.stateScreens

/** Tổng hợp các màn theo tính năng. */
val studyScreens = authScreens + courseScreens + homeScreens + lessonScreens + reviewScreens + lookupScreens + practiceScreens + assessmentScreens + plannerScreens + progressScreens + profileScreens + stateScreens + chatScreens + hanziScreens

internal val liveStudyScreens = studyScreens.filterNot { screen ->
    screen.route in prototypeOcrRoutes ||
        screen.route in setOf(HanziRoutes.Correct, HanziRoutes.WrongDirection, HanziRoutes.Result) ||
        screen.route in setOf(AssessmentRoutes.TestOffline, AssessmentRoutes.WeeklyTest, AssessmentRoutes.WeeklyTestResult) ||
        (!BuildConfig.DEBUG && (screen in stateScreens || screen in chatScreens))
}

/** Dictionary, review, grammar and radical screens share these app-scoped ViewModels and inputs. */
internal class LearningTools(
    val lookup: LookupViewModel, val review: ReviewViewModel, val grammar: GrammarViewModel, val radicals: RadicalGuideViewModel,
    val courseId: String?, val languageCode: String, val enabled: (LearningFeature) -> Boolean,
    val onGrammarExercise: (Exercise) -> Unit,
    /** REVIEW-05/07 card management; null keeps those design screens. */
    val cards: ReviewCardsViewModel? = null,
)

/** Compose feature-owned registrations. App dependencies never enter a feature as AppContainer. */
internal fun studyDestinations(container: AppContainer?, auth: AuthViewModel?, profile: ProfileViewModel?,
    progress: PersonalProgressViewModel?, course: CourseViewModel?, lesson: LessonViewModel?,
    exercise: ExerciseViewModel?, user: User?, onChooseCourse: (Course) -> Unit, onChooseLesson: (Lesson) -> Unit,
    selfPractice: SelfPracticeViewModel? = null,
    pronunciation: PronunciationHost? = null,
    games: GameViewModel? = null,
    assessment: AssessmentViewModel? = null,
    attempt: AttemptViewModel? = null,
    voice: VoiceRecorder? = null,
    result: ResultViewModel? = null,
    tools: LearningTools? = null,
    pushConfigured: Boolean = false,
    hasPushPermission: () -> Boolean = { false },
    home: HomeDashboardViewModel? = null,
) = if (container == null || course == null || lesson == null || exercise == null || progress == null || tools == null || home == null) studyScreens
else authDestinations(auth, course, user != null, onChooseCourse) +
    courseDestinations(course, lesson, exercise, user != null, onChooseCourse, onChooseLesson, home) { language ->
        val account = requireNotNull(user)
        container.profile.savePreferences(com.example.languagelearning.domain.model.LearningPreferences(
            language, account.timezone, account.uiLocale, account.explanationLocale,
        ))
    } +
    homeDestinations(course, user, home,
        tools.enabled(LearningFeature.SRS), tools.enabled(LearningFeature.PLANNER), onChooseCourse, onChooseLesson) +
    lessonDestinations(course, lesson, exercise, user != null, onChooseCourse, onChooseLesson) +
    reviewDestinations(tools.review, tools.enabled(LearningFeature.GRAMMAR), tools.enabled(LearningFeature.VOCABULARY), tools.onGrammarExercise,
        tools.cards, gamesEnabled = tools.enabled(LearningFeature.GAMES)) +
    lookupDestinations(tools.lookup, tools.courseId, tools.enabled(LearningFeature.SRS)) +
    practiceDestinations(course, lesson, exercise, user != null, onChooseCourse, onChooseLesson, selfPractice, pronunciation, games,
        tools.lookup, tools.grammar, tools.courseId, tools.enabled(LearningFeature.SRS), tools.onGrammarExercise) +
    (assessment?.let { assessmentDestinations(it, attempt, voice, user?.id, result) } ?: assessmentScreens) + plannerDestinations(container.planner, course, user, tools.languageCode) +
    progressDestinations(progress, user?.id, user?.timezone ?: "Asia/Ho_Chi_Minh") +
    (if (profile != null) profileDestinations(profile, user, container.settings, progress, container.profile, container.notification,
        pushConfigured, hasPushPermission) else profileScreens) +
    stateScreens + chatScreens + hanziDestinations(tools.radicals, tools.languageCode == "zh")

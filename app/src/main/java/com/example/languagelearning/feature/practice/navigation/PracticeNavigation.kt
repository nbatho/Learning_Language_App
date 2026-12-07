package com.example.languagelearning.feature.practice.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.domain.model.Exercise
import com.example.languagelearning.domain.model.LearningFeature
import com.example.languagelearning.feature.grammar.GrammarRetryRoute
import com.example.languagelearning.feature.grammar.GrammarRoute
import com.example.languagelearning.feature.grammar.GrammarViewModel
import com.example.languagelearning.feature.lookup.LookupViewModel
import com.example.languagelearning.feature.lookup.TopicVocabularyRoute
import com.example.languagelearning.domain.model.Lesson
import com.example.languagelearning.feature.course.CourseViewModel
import com.example.languagelearning.feature.exercise.ExerciseViewModel
import com.example.languagelearning.feature.exercise.isObjectivePracticeRoute
import com.example.languagelearning.feature.lesson.LessonRoute
import com.example.languagelearning.feature.lesson.LessonViewModel
import com.example.languagelearning.core.audio.VoiceRecorder
import com.example.languagelearning.feature.practice.PronunciationRoute
import com.example.languagelearning.feature.practice.PronunciationViewModel
import com.example.languagelearning.feature.practice.pronunciationRoutes
import com.example.languagelearning.feature.practice.recordingRoutes
import com.example.languagelearning.feature.practice.SelfPracticeRoute
import com.example.languagelearning.feature.practice.SelfPracticeViewModel
import com.example.languagelearning.feature.practice.GameViewModel
import com.example.languagelearning.feature.practice.games.GameRoute
import com.example.languagelearning.feature.practice.games.vocabularyGameRoutes
import com.example.languagelearning.feature.practice.selfPracticeRoutes


object PracticeRoutes {
    const val MatchingInstructions = "PRACTICE-11A"
    const val GameNotEnough = "GAME-NOT-ENOUGH"
    const val GameTimeUp = "GAME-TIME-UP"
    const val GameInterrupted = "GAME-INTERRUPTED"
    const val TopicVocabulary = "PRACTICE-02"
    const val GrammarLevels = "PRACTICE-03"
    const val Pronunciation = "PRACTICE-04"
    const val RecordingRecording = "PRACTICE-05"
    const val RecordingPreview = "PRACTICE-06"
    const val IeltsPractice = "PRACTICE-07"
    const val WritingArrangeEnglish = "PRACTICE-08"
    const val WritingGapEnglish = "PRACTICE-20"
    const val WritingArrangeChinese = "PRACTICE-21"
    const val WritingGapChinese = "PRACTICE-22"
    const val SpeakingPractice = "PRACTICE-09"
    const val VocabularyGames = "PRACTICE-10"
    const val MatchingGame = "PRACTICE-11"
    const val QuickChoiceGame = "PRACTICE-12"
    const val MicrophonePermission = "PRACTICE-13"
    const val RecordingInterrupted = "PRACTICE-14"
    const val PronunciationResult = "PRACTICE-15"
    const val AnalysisError = "PRACTICE-16"
    const val SelfAssessment = "PRACTICE-17"
    const val GameResult = "PRACTICE-18"
    const val PracticeSaved = "PRACTICE-19"
    /** Native prompt list for Writing/Speaking self-practice; no Figma frame. */
    const val SelfPractice = "PRACTICE-23"
    /** Native list of grammar sentences answered wrong; no Figma frame. */
    const val GrammarRetry = "PRACTICE-24"
}

val practiceScreens = listOf(
    ScreenDefinition(route = PracticeRoutes.TopicVocabulary, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.GrammarLevels, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.Pronunciation, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.RecordingRecording, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.RecordingPreview, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.IeltsPractice, feature = "practice", showBottomBar = true),
    ScreenDefinition(route = PracticeRoutes.WritingArrangeEnglish, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.WritingGapEnglish, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.WritingArrangeChinese, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.WritingGapChinese, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.SpeakingPractice, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.VocabularyGames, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.MatchingGame, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.QuickChoiceGame, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.MicrophonePermission, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.RecordingInterrupted, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.PronunciationResult, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.AnalysisError, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.SelfAssessment, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.GameResult, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.PracticeSaved, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.MatchingInstructions, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.GameNotEnough, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.GameTimeUp, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.GameInterrupted, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.SelfPractice, feature = "practice", showBottomBar = false),
    ScreenDefinition(route = PracticeRoutes.GrammarRetry, feature = "practice", showBottomBar = false),
)

fun practiceDestinations(course: CourseViewModel, lesson: LessonViewModel, exercise: ExerciseViewModel,
    authenticated: Boolean, onChooseCourse: (Course) -> Unit, onChooseLesson: (Lesson) -> Unit,
    selfPractice: SelfPracticeViewModel? = null, pronunciation: PronunciationHost? = null,
    games: GameViewModel? = null,
    lookup: LookupViewModel? = null, grammar: GrammarViewModel? = null, courseId: String? = null,
    reviewEnabled: Boolean = true, onGrammarExercise: (Exercise) -> Unit = {},
    enabled: (LearningFeature) -> Boolean = { true }) = practiceScreens.map { screen ->
    when {
        games != null && screen.route in vocabularyGameRoutes -> screen.copy(destination = { actions, _ ->
            GameRoute(screen.route, actions, games)
        })
        selfPractice != null && screen.route in selfPracticeRoutes -> screen.copy(destination = { actions, _ ->
            SelfPracticeRoute(
                route = screen.route,
                actions = actions,
                viewModel = selfPractice,
                enabled = enabled,
                voice = pronunciation?.voice,
                userId = pronunciation?.userId,
            )
        })
        pronunciation != null && (screen.route in pronunciationRoutes || screen.route in recordingRoutes) -> screen.copy(destination = { actions, arguments ->
            PronunciationRoute(screen.route, actions, pronunciation.viewModel, pronunciation.voice, pronunciation.userId, arguments.pronunciationTaskId)
        })
        isObjectivePracticeRoute(screen.route) -> screen.copy(destination = { actions, arguments ->
            LessonRoute(screen.route, arguments, authenticated, course, lesson, exercise, actions,
                onChooseCourse, onChooseLesson, objectivePractice = true)
        })
        screen.route == PracticeRoutes.TopicVocabulary && lookup != null -> screen.copy(destination = { actions, _ ->
            TopicVocabularyRoute(lookup, courseId, reviewEnabled, actions)
        })
        screen.route == PracticeRoutes.GrammarLevels && grammar != null -> screen.copy(destination = { actions, _ ->
            GrammarRoute(grammar, actions, onGrammarExercise)
        })
        screen.route == PracticeRoutes.GrammarRetry && grammar != null -> screen.copy(destination = { actions, _ ->
            GrammarRetryRoute(grammar, actions, onGrammarExercise)
        })
        else -> screen
    }
}

/** What the pronunciation screens need from the app: one recorder kept across PRACTICE-04 → 05 → 06. */
class PronunciationHost(val viewModel: PronunciationViewModel, val voice: VoiceRecorder, val userId: String?)

package com.example.languagelearning.feature.practice.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.core.ui.v2.V2Screen
import com.example.languagelearning.domain.model.Course
import com.example.languagelearning.domain.model.Exercise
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
import com.example.languagelearning.feature.practice.games.*
import com.example.languagelearning.feature.practice.screens.*
import com.example.languagelearning.feature.practice.speaking.*
import com.example.languagelearning.feature.practice.writing.*
import com.example.languagelearning.feature.practice.writing.WritingLanguage
import com.example.languagelearning.feature.practice.writing.WritingMode
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import com.example.languagelearning.core.audio.VoiceRecorder
import com.example.languagelearning.feature.practice.PronunciationRoute
import com.example.languagelearning.feature.practice.PronunciationViewModel
import com.example.languagelearning.feature.practice.RecordingFlow
import com.example.languagelearning.feature.practice.pronunciationRoutes
import com.example.languagelearning.feature.practice.recordingRoutes
import com.example.languagelearning.feature.practice.SelfPracticeRoute
import com.example.languagelearning.feature.practice.SelfPracticeViewModel
import com.example.languagelearning.feature.practice.GameViewModel
import com.example.languagelearning.feature.practice.selfPracticeRoutes


object PracticeRoutes {
    const val MatchingInstructions = "PRACTICE-11A"
    const val GameNotEnough = "GAME-NOT-ENOUGH"
    const val GameTimeUp = "GAME-TIME-UP"
    const val GameInterrupted = "GAME-INTERRUPTED"
    const val WritingEnArranged = "WRITING-EN-ARRANGED"
    const val WritingChecking = "WRITING-CHECKING"
    const val WritingEnCorrect = "WRITING-EN-CORRECT"
    const val WritingEnSelected = "WRITING-EN-SELECTED"
    const val WritingEnWrong = "WRITING-EN-WRONG"
    const val WritingEnQ3 = "WRITING-EN-Q3"
    const val WritingResultEn = "WRITING-RESULT-EN"
    const val WritingRetryEn = "WRITING-RETRY-EN"
    const val WritingEnRetryCorrect = "WRITING-EN-RETRY-CORRECT"
    const val WritingZhPinyinOff = "WRITING-ZH-PINYIN-OFF"
    const val WritingZhArranged = "WRITING-ZH-ARRANGED"
    const val WritingOffline = "WRITING-OFFLINE"
    const val WritingZhCorrect = "WRITING-ZH-CORRECT"
    const val WritingZhSelected = "WRITING-ZH-SELECTED"
    const val WritingZhWrong = "WRITING-ZH-WRONG"
    const val WritingZhQ3 = "WRITING-ZH-Q3"
    const val WritingResultZh = "WRITING-RESULT-ZH"
    const val WritingRetryZhCorrect = "WRITING-RETRY-ZH-CORRECT"
    const val WritingResume = "WRITING-RESUME"
    const val PracticeHome = "PRACTICE-01"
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
}

val practiceScreens = listOf(
    ScreenDefinition(route = PracticeRoutes.PracticeHome, title = "Luyện theo cách bạn thích", feature = "practice", showBottomBar = true) { PracticeHomeScreen(it) },
    ScreenDefinition(route = PracticeRoutes.TopicVocabulary, title = "Từ vựng · Chào hỏi", feature = "practice", showBottomBar = false) { TopicVocabularyScreen(it) },
    ScreenDefinition(route = PracticeRoutes.GrammarLevels, title = "Ngữ pháp theo mức", feature = "practice", showBottomBar = false) { GrammarLevelsScreen(it) },
    ScreenDefinition(route = PracticeRoutes.Pronunciation, title = "Nói lời chào đầu tiên", feature = "practice", showBottomBar = false) { PronunciationScreen(it) },
    ScreenDefinition(route = PracticeRoutes.RecordingRecording, title = "Đang lắng nghe…", feature = "practice", showBottomBar = false) { RecordingScreen(it, state = RecordingState.Recording) },
    ScreenDefinition(route = PracticeRoutes.RecordingPreview, title = "Nghe lại trước khi gửi", feature = "practice", showBottomBar = false) { RecordingPreviewScreen(it) },
    ScreenDefinition(route = PracticeRoutes.IeltsPractice, title = "Tự luyện IELTS", feature = "practice", showBottomBar = true) { IeltsPracticeScreen(it) },
    ScreenDefinition(route = PracticeRoutes.WritingArrangeEnglish, title = "Sắp xếp câu tiếng Anh", feature = "practice", showBottomBar = false) { WritingPracticeScreen(it) },
    ScreenDefinition(route = PracticeRoutes.WritingGapEnglish, title = "Chọn từ tiếng Anh", feature = "practice", showBottomBar = false) { WritingPracticeScreen(it, mode = WritingMode.GAP) },
    ScreenDefinition(route = PracticeRoutes.WritingArrangeChinese, title = "Sắp xếp câu tiếng Trung", feature = "practice", showBottomBar = false) { WritingPracticeScreen(it, WritingLanguage.ZH) },
    ScreenDefinition(route = PracticeRoutes.WritingGapChinese, title = "Chọn từ tiếng Trung", feature = "practice", showBottomBar = false) { WritingPracticeScreen(it, WritingLanguage.ZH, WritingMode.GAP) },
    ScreenDefinition(route = PracticeRoutes.SpeakingPractice, title = "Talk about your day", feature = "practice", showBottomBar = false) { SpeakingPracticeScreen(it) },
    ScreenDefinition(route = PracticeRoutes.VocabularyGames, title = "Chơi cùng từ vựng", feature = "practice", showBottomBar = false) { VocabularyGamesScreen(it) },
    ScreenDefinition(route = PracticeRoutes.MatchingGame, title = "Tìm cặp phù hợp", feature = "practice", showBottomBar = false) { MatchingGameScreen(it) },
    ScreenDefinition(route = PracticeRoutes.QuickChoiceGame, title = "Chọn thật nhanh", feature = "practice", showBottomBar = false) { QuickChoiceGameScreen(it) },
    ScreenDefinition(route = PracticeRoutes.MicrophonePermission, title = "Micro chưa được cho phép", feature = "practice", showBottomBar = false) { MicrophonePermissionScreen(it) },
    ScreenDefinition(route = PracticeRoutes.RecordingInterrupted, title = "Bản ghi bị gián đoạn", feature = "practice", showBottomBar = false) { RecordingScreen(it, state = RecordingState.Interrupted) },
    ScreenDefinition(route = PracticeRoutes.PronunciationResult, title = "Luyện thêm, nói rõ hơn", feature = "practice", showBottomBar = false) { PronunciationResultScreen(it) },
    ScreenDefinition(route = PracticeRoutes.AnalysisError, title = "Chưa phân tích được", feature = "practice", showBottomBar = false) { AnalysisErrorScreen(it) },
    ScreenDefinition(route = PracticeRoutes.SelfAssessment, title = "Tự nhìn lại bài luyện", feature = "practice", showBottomBar = false) { SelfAssessmentScreen(it) },
    ScreenDefinition(route = PracticeRoutes.GameResult, title = "Chơi vui, nhớ lâu", feature = "practice", showBottomBar = false) { GameResultScreen(it) },
    ScreenDefinition(route = PracticeRoutes.PracticeSaved, title = "Đã tự luyện", feature = "practice", showBottomBar = false) { PracticeSavedScreen(it) },
    ScreenDefinition(route = PracticeRoutes.MatchingInstructions, title = "Ghép cặp · Cách chơi", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.MatchingInstructions, it) },
    ScreenDefinition(route = PracticeRoutes.GameNotEnough, title = "Bộ từ chưa đủ", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.GameNotEnough, it) },
    ScreenDefinition(route = PracticeRoutes.GameTimeUp, title = "Ghép cặp · Hết giờ", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.GameTimeUp, it) },
    ScreenDefinition(route = PracticeRoutes.GameInterrupted, title = "Lượt bị gián đoạn", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.GameInterrupted, it) },
    ScreenDefinition(route = PracticeRoutes.WritingEnArranged, title = "EN · Đã xếp câu", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingEnArranged, it) },
    ScreenDefinition(route = PracticeRoutes.WritingChecking, title = "EN · Đang kiểm tra", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingChecking, it) },
    ScreenDefinition(route = PracticeRoutes.WritingEnCorrect, title = "EN · Chính xác", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingEnCorrect, it) },
    ScreenDefinition(route = PracticeRoutes.WritingEnSelected, title = "EN · Đã chọn từ", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingEnSelected, it) },
    ScreenDefinition(route = PracticeRoutes.WritingEnWrong, title = "EN · Chưa đúng", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingEnWrong, it) },
    ScreenDefinition(route = PracticeRoutes.WritingEnQ3, title = "EN · Câu 3", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingEnQ3, it) },
    ScreenDefinition(route = PracticeRoutes.WritingResultEn, title = "EN · Kết quả · 2/3", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingResultEn, it) },
    ScreenDefinition(route = PracticeRoutes.WritingRetryEn, title = "EN · Luyện lại câu sai", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingRetryEn, it) },
    ScreenDefinition(route = PracticeRoutes.WritingEnRetryCorrect, title = "EN · Luyện lại đúng", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingEnRetryCorrect, it) },
    ScreenDefinition(route = PracticeRoutes.WritingZhPinyinOff, title = "ZH · Tắt pinyin", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingZhPinyinOff, it) },
    ScreenDefinition(route = PracticeRoutes.WritingZhArranged, title = "ZH · Đã xếp câu", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingZhArranged, it) },
    ScreenDefinition(route = PracticeRoutes.WritingOffline, title = "ZH · Mất kết nối", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingOffline, it) },
    ScreenDefinition(route = PracticeRoutes.WritingZhCorrect, title = "ZH · Chính xác", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingZhCorrect, it) },
    ScreenDefinition(route = PracticeRoutes.WritingZhSelected, title = "ZH · Đã chọn từ", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingZhSelected, it) },
    ScreenDefinition(route = PracticeRoutes.WritingZhWrong, title = "ZH · Chưa đúng", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingZhWrong, it) },
    ScreenDefinition(route = PracticeRoutes.WritingZhQ3, title = "ZH · Câu 3", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingZhQ3, it) },
    ScreenDefinition(route = PracticeRoutes.WritingResultZh, title = "ZH · Kết quả · 2/3", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingResultZh, it) },
    ScreenDefinition(route = PracticeRoutes.WritingRetryZhCorrect, title = "ZH · Luyện lại câu sai", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingRetryZhCorrect, it) },
    ScreenDefinition(route = PracticeRoutes.WritingResume, title = "Tiếp tục lượt đang làm", feature = "practice", showBottomBar = false) { V2Screen(PracticeRoutes.WritingResume, it) },
    ScreenDefinition(route = PracticeRoutes.SelfPractice, title = "Tự luyện", feature = "practice", showBottomBar = false) { actions ->
        SelfPracticeScreen(com.example.languagelearning.feature.practice.SelfPracticeUiState(), actions, {}, {}, {}, {}, {}, {}, {})
    },
)

fun practiceDestinations(course: CourseViewModel, lesson: LessonViewModel, exercise: ExerciseViewModel,
    authenticated: Boolean, onChooseCourse: (Course) -> Unit, onChooseLesson: (Lesson) -> Unit,
    selfPractice: SelfPracticeViewModel? = null, pronunciation: PronunciationHost? = null,
    games: GameViewModel? = null,
    lookup: LookupViewModel? = null, grammar: GrammarViewModel? = null, courseId: String? = null,
    reviewEnabled: Boolean = true, onGrammarExercise: (Exercise) -> Unit = {}) = practiceScreens.map { screen ->
    when {
        games != null && screen.route in vocabularyGameRoutes -> screen.copy(destination = { actions, _ ->
            GameRoute(screen.route, actions, games)
        })
        selfPractice != null && screen.route in selfPracticeRoutes -> screen.copy(destination = { actions, _ ->
            if (screen.route == PracticeRoutes.SpeakingPractice) pronunciation?.flow?.let { flow -> LaunchedEffect(Unit) { flow.value = RecordingFlow.SELF_PRACTICE } }
            SelfPracticeRoute(screen.route, actions, selfPractice)
        })
        pronunciation != null && (screen.route in pronunciationRoutes || screen.route in recordingRoutes) -> screen.copy(destination = { actions, _ ->
            // Recording steps shared with self-practice stay design placeholders there.
            if (screen.route in recordingRoutes && pronunciation.flow.value != RecordingFlow.PRONUNCIATION) screen.content(actions)
            else PronunciationRoute(screen.route, actions, pronunciation.viewModel, pronunciation.voice, pronunciation.userId, pronunciation.flow)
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
        else -> screen
    }
}

/** What the pronunciation screens need from the app: one recorder kept across PRACTICE-04 → 05 → 06. */
class PronunciationHost(val viewModel: PronunciationViewModel, val voice: VoiceRecorder, val userId: String?,
    val flow: MutableState<RecordingFlow>)

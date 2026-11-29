package com.example.languagelearning.app.navigation

import com.example.languagelearning.core.ui.navigation.ScreenDefinition
import com.example.languagelearning.feature.auth.navigation.AuthRoutes
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.home.navigation.HomeRoutes
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes
import com.example.languagelearning.feature.review.navigation.ReviewRoutes
import com.example.languagelearning.domain.model.learningLanguageCode
import com.example.languagelearning.domain.model.LearningFeature
import com.example.languagelearning.domain.model.StudyResourceKind
import com.example.languagelearning.feature.assessment.navigation.AssessmentRoutes
import com.example.languagelearning.feature.exercise.isObjectivePracticeRoute

// Hubs and lists are browsing, not studying.
private val studyHubs = setOf(LessonRoutes.LessonRoadmap, LessonRoutes.NextLessons, ReviewRoutes.ReviewHome,
    ReviewRoutes.AcademicReview, AssessmentRoutes.AssessmentHome, PracticeRoutes.VocabularyGames)
private val pronunciationRoutes = setOf(PracticeRoutes.Pronunciation, PracticeRoutes.PronunciationResult, PracticeRoutes.AnalysisError)
private val selfPracticeRoutes = setOf(PracticeRoutes.SelfPractice, PracticeRoutes.SpeakingPractice, PracticeRoutes.SelfAssessment, PracticeRoutes.PracticeSaved)
// Recording steps serve both pronunciation and speaking practice.
private val sharedRecordingRoutes = setOf(PracticeRoutes.RecordingRecording, PracticeRoutes.RecordingPreview,
    PracticeRoutes.MicrophonePermission, PracticeRoutes.RecordingInterrupted)

/**
 * Study-session kind of a route; [previous] is the kind of the screen before it, which shared steps
 * keep so that recording inside a pronunciation task stays one pronunciation session.
 */
fun studyResourceKind(route: String, previous: StudyResourceKind?): StudyResourceKind? = when {
    route in studyHubs -> null
    route in sharedRecordingRoutes -> previous?.takeIf { it == StudyResourceKind.PRONUNCIATION || it == StudyResourceKind.SELF_PRACTICE }
    route.startsWith("LESSON-") || isObjectivePracticeRoute(route) -> StudyResourceKind.LESSON
    route.startsWith("REVIEW-") -> StudyResourceKind.REVIEW
    route in pronunciationRoutes -> StudyResourceKind.PRONUNCIATION
    route in gameRoutes -> StudyResourceKind.GAME
    route.startsWith("TEST-") -> StudyResourceKind.ASSESSMENT
    route in selfPracticeRoutes -> StudyResourceKind.SELF_PRACTICE
    else -> null
}

private val ocrRoutes = setOf(LookupRoutes.CameraScan, LookupRoutes.ChooseImage, LookupRoutes.OcrConfirmation, LookupRoutes.CameraPermission)
private val gameRoutes = setOf(PracticeRoutes.VocabularyGames, PracticeRoutes.MatchingInstructions, PracticeRoutes.MatchingGame,
    PracticeRoutes.QuickChoiceGame, PracticeRoutes.GameResult, PracticeRoutes.GameNotEnough, PracticeRoutes.GameTimeUp, PracticeRoutes.GameInterrupted)

/**
 * Course feature flag an entry route needs. Only entries are listed: shared steps such as recording
 * are reached through a gated entry, and lesson exercises (WRITING-*, PRACTICE-08/20/21/22) are gated
 * by the backend per exercise skill.
 */
fun requiredFeature(route: String): LearningFeature? = when {
    route.startsWith("REVIEW-") -> LearningFeature.SRS
    route in ocrRoutes -> LearningFeature.OCR
    route.startsWith("LOOKUP-") || route == PracticeRoutes.TopicVocabulary -> LearningFeature.VOCABULARY
    route == PracticeRoutes.GrammarLevels -> LearningFeature.GRAMMAR
    route == PracticeRoutes.Pronunciation || route == PracticeRoutes.PronunciationResult -> LearningFeature.PRONUNCIATION
    route == PracticeRoutes.SpeakingPractice -> LearningFeature.SPEAKING
    route in gameRoutes -> LearningFeature.GAMES
    route.startsWith("TEST-") -> LearningFeature.ASSESSMENT
    route.startsWith("PLAN-") -> LearningFeature.PLANNER
    else -> null
}

/** Language selection for shared tabs. Actual course and lesson IDs travel in navigation arguments. */
enum class StudyCourse { HSK, IELTS }

fun studyCourseForLanguage(preferredLanguage: String?): StudyCourse =
    if (learningLanguageCode(preferredLanguage) == "en") StudyCourse.IELTS else StudyCourse.HSK

fun guestDestination(route: String, authenticated: Boolean): String =
    if (authenticated || route.startsWith("AUTH-")) route else AuthRoutes.Login

fun courseForRoute(route: String): StudyCourse? = when (route) {
    HomeRoutes.Home, CourseRoutes.HskCourseDetail, CourseRoutes.MyCourses, LessonRoutes.LessonRoadmap, LessonRoutes.LessonOverview, LessonRoutes.ListeningQuestionUnselected, LessonRoutes.ListeningQuestionSelected,
    ReviewRoutes.ReviewHome, ReviewRoutes.FlashcardFrontChinese, ReviewRoutes.FlashcardBackChinese, LookupRoutes.LookupHomeChinese, LookupRoutes.LookupResults, LookupRoutes.WordChinese, PracticeRoutes.WritingArrangeChinese, PracticeRoutes.WritingGapChinese -> StudyCourse.HSK
    HomeRoutes.HomeIelts, CourseRoutes.IeltsCourseDetail, CourseRoutes.MyCoursesIelts, CourseRoutes.IeltsRoadmap, LessonRoutes.EnglishLesson, LessonRoutes.NoteCompletion,
    ReviewRoutes.FlashcardFrontEnglish, ReviewRoutes.FlashcardBackEnglish, ReviewRoutes.AcademicReview, LookupRoutes.LookupHomeEnglish, LookupRoutes.WordEnglish, LookupRoutes.CardAddedEnglish,
    PracticeRoutes.IeltsPractice, PracticeRoutes.WritingArrangeEnglish, PracticeRoutes.SpeakingPractice, PracticeRoutes.WritingGapEnglish -> StudyCourse.IELTS
    else -> null // Profile, plans, tests and other shared screens keep the user's course.
}

fun tabRoute(baseRoute: String, course: StudyCourse): String = when (baseRoute) {
    HomeRoutes.Home, HomeRoutes.HomeIelts -> if (course == StudyCourse.IELTS) HomeRoutes.HomeIelts else HomeRoutes.Home
    CourseRoutes.MyCourses, CourseRoutes.MyCoursesIelts -> if (course == StudyCourse.IELTS) CourseRoutes.MyCoursesIelts else CourseRoutes.MyCourses
    ReviewRoutes.ReviewHome, ReviewRoutes.AcademicReview -> if (course == StudyCourse.IELTS) ReviewRoutes.AcademicReview else ReviewRoutes.ReviewHome
    LookupRoutes.LookupHomeChinese, LookupRoutes.LookupHomeEnglish -> if (course == StudyCourse.IELTS) LookupRoutes.LookupHomeEnglish else LookupRoutes.LookupHomeChinese
    else -> baseRoute
}

fun selectedTabForFeature(feature: String): String = when (feature) {
    "course", "lesson", "practice", "assessment", "chat" -> CourseRoutes.MyCourses
    "review" -> ReviewRoutes.ReviewHome
    "lookup" -> LookupRoutes.LookupHomeChinese
    "profile", "progress" -> ProfileRoutes.ProfileHome
    else -> HomeRoutes.Home
}

internal fun destinationParameters(screen: ScreenDefinition): List<String> = when {
    screen.feature in setOf("course", "lesson") || isObjectivePracticeRoute(screen.route) ->
        listOf("courseId", "lessonId", "unitId", "exerciseId")
    screen.feature == "planner" -> listOf("courseId", "taskId", "scheduledAt")
    screen.feature == "hanzi" -> listOf("character")
    screen.route in setOf(LookupRoutes.WordChinese, LookupRoutes.WordEnglish) -> listOf("lexemeId")
    screen.route == AssessmentRoutes.AssessmentHome -> listOf("courseId", "assessmentId")
    screen.route == AssessmentRoutes.ScoringCriteria -> listOf("rubricSource")
    screen.route == PracticeRoutes.Pronunciation -> listOf("courseId", "pronunciationTaskId")
    else -> emptyList()
}

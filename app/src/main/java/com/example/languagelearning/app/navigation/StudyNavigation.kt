package com.example.languagelearning.app.navigation

import com.example.languagelearning.feature.auth.navigation.AuthRoutes
import com.example.languagelearning.feature.course.navigation.CourseRoutes
import com.example.languagelearning.feature.home.navigation.HomeRoutes
import com.example.languagelearning.feature.lesson.navigation.LessonRoutes
import com.example.languagelearning.feature.lookup.navigation.LookupRoutes
import com.example.languagelearning.feature.practice.navigation.PracticeRoutes
import com.example.languagelearning.feature.profile.navigation.ProfileRoutes
import com.example.languagelearning.feature.review.navigation.ReviewRoutes

/** Language selection for shared tabs. Actual course and lesson IDs travel in navigation arguments. */
enum class StudyCourse { HSK, IELTS }

fun guestDestination(route: String, authenticated: Boolean): String =
    if (authenticated || route.startsWith("AUTH-")) route else AuthRoutes.Login

fun courseForRoute(route: String): StudyCourse? = when (route) {
    HomeRoutes.Home, CourseRoutes.HskCourseDetail, CourseRoutes.MyCourses, LessonRoutes.LessonRoadmap, LessonRoutes.LessonOverview, LessonRoutes.ListeningQuestionUnselected, LessonRoutes.ListeningQuestionSelected,
    ReviewRoutes.ReviewHome, ReviewRoutes.FlashcardFrontChinese, ReviewRoutes.FlashcardBackChinese, LookupRoutes.LookupHomeChinese, LookupRoutes.LookupResults, LookupRoutes.WordChinese, PracticeRoutes.PracticeHome, PracticeRoutes.WritingArrangeChinese, PracticeRoutes.WritingGapChinese -> StudyCourse.HSK
    HomeRoutes.HomeIelts, CourseRoutes.IeltsCourseDetail, CourseRoutes.MyCoursesIelts, CourseRoutes.IeltsRoadmap, LessonRoutes.EnglishLesson, LessonRoutes.NoteCompletion,
    ReviewRoutes.FlashcardFrontEnglish, ReviewRoutes.FlashcardBackEnglish, ReviewRoutes.AcademicReview, LookupRoutes.LookupHomeEnglish, LookupRoutes.WordEnglish, LookupRoutes.CardAddedEnglish,
    PracticeRoutes.IeltsPractice, PracticeRoutes.WritingArrangeEnglish, PracticeRoutes.SpeakingPractice, PracticeRoutes.WritingGapEnglish -> StudyCourse.IELTS
    else -> null // Profile, plans, tests and other shared screens keep the user's course.
}

fun tabRoute(baseRoute: String, course: StudyCourse): String = if (course == StudyCourse.IELTS) {
    when (baseRoute) {
        HomeRoutes.Home -> HomeRoutes.HomeIelts
        CourseRoutes.MyCourses -> CourseRoutes.MyCoursesIelts
        ReviewRoutes.ReviewHome -> ReviewRoutes.AcademicReview
        LookupRoutes.LookupHomeChinese -> LookupRoutes.LookupHomeEnglish
        else -> baseRoute
    }
} else baseRoute

fun selectedTabForFeature(feature: String): String = when (feature) {
    "course", "lesson", "practice", "assessment", "chat" -> CourseRoutes.MyCourses
    "review" -> ReviewRoutes.ReviewHome
    "lookup" -> LookupRoutes.LookupHomeChinese
    "profile", "planner", "progress" -> ProfileRoutes.ProfileHome
    else -> HomeRoutes.Home
}

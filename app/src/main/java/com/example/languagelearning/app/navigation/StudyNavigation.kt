package com.example.languagelearning.app.navigation

/** Language selection for shared tabs. Actual course and lesson IDs travel in navigation arguments. */
enum class StudyCourse { HSK, IELTS }

fun isObjectivePracticeRoute(route: String): Boolean = route.startsWith("WRITING-") ||
    route in setOf("PRACTICE-08", "PRACTICE-20", "PRACTICE-21", "PRACTICE-22")

fun guestDestination(route: String, authenticated: Boolean): String =
    if (authenticated || route.startsWith("AUTH-")) route else "AUTH-05"

fun courseForRoute(route: String): StudyCourse? = when (route) {
    "HOME-01", "COURSE-02", "COURSE-04", "LESSON-01", "LESSON-02", "LESSON-03", "LESSON-04",
    "REVIEW-01", "REVIEW-02", "REVIEW-03", "LOOKUP-01", "LOOKUP-02", "LOOKUP-03", "PRACTICE-01", "PRACTICE-21", "PRACTICE-22" -> StudyCourse.HSK
    "HOME-02", "COURSE-03", "COURSE-06", "COURSE-07", "LESSON-07", "LESSON-10",
    "REVIEW-06", "REVIEW-08", "REVIEW-09", "LOOKUP-11", "LOOKUP-12", "LOOKUP-13",
    "PRACTICE-07", "PRACTICE-08", "PRACTICE-09", "PRACTICE-20" -> StudyCourse.IELTS
    else -> null // Profile, plans, tests and other shared screens keep the user's course.
}

fun tabRoute(baseRoute: String, course: StudyCourse): String = if (course == StudyCourse.IELTS) {
    when (baseRoute) {
        "HOME-01" -> "HOME-02"
        "COURSE-04" -> "COURSE-06"
        "REVIEW-01" -> "REVIEW-09"
        "LOOKUP-01" -> "LOOKUP-11"
        else -> baseRoute
    }
} else baseRoute

fun selectedTabForFeature(feature: String): String = when (feature) {
    "course", "lesson", "practice", "assessment", "chat" -> "COURSE-04"
    "review" -> "REVIEW-01"
    "lookup" -> "LOOKUP-01"
    "profile", "planner", "progress" -> "PROFILE-01"
    else -> "HOME-01"
}

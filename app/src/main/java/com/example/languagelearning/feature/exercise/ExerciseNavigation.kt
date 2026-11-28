package com.example.languagelearning.feature.exercise

import com.example.languagelearning.feature.practice.navigation.PracticeRoutes

/** Routes that can open the shared objective exercise session with a lesson ID. */
fun isObjectivePracticeRoute(route: String): Boolean = route.startsWith("WRITING-") ||
    route in setOf(PracticeRoutes.WritingArrangeEnglish, PracticeRoutes.WritingGapEnglish, PracticeRoutes.WritingArrangeChinese, PracticeRoutes.WritingGapChinese)

internal fun objectiveExerciseType(route: String): String? = when (route) {
    PracticeRoutes.WritingArrangeEnglish, PracticeRoutes.WritingArrangeChinese -> "ordering"
    PracticeRoutes.WritingGapEnglish, PracticeRoutes.WritingGapChinese -> "multiple_choice"
    else -> null
}

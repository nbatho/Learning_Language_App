package com.example.languagelearning.domain.model

/** The 12 feature codes the backend gates per course (GET /features/courses/:courseId). */
enum class LearningFeature(val code: String) {
    VOCABULARY("vocabulary"), SRS("srs"), GRAMMAR("grammar"), LISTENING("listening"), READING("reading"),
    WRITING("writing"), SPEAKING("speaking"), PRONUNCIATION("pronunciation"), OCR("ocr"),
    ASSESSMENT("assessment"), GAMES("games"), PLANNER("planner");

    companion object {
        /** Exercise skills share these codes; other values (e.g. "mixed") have no flag. */
        fun of(code: String?): LearningFeature? = entries.firstOrNull { it.code == code }
    }
}

/** Effective flags of one course: the language capability combined with the course override. */
data class FeatureFlags(val courseId: String, val enabled: Set<LearningFeature>) {
    fun isEnabled(feature: LearningFeature): Boolean = feature in enabled
}

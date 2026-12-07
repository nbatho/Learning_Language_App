package com.example.languagelearning.domain.model

data class Assessment(
    val id: String,
    val courseId: String,
    val title: String,
    val type: String,
    val durationMinutes: Int,
    val sectionCount: Int,
    val status: String,
)

/** status in_progress while it can be answered; any other status means it was submitted or closed. */
data class AssessmentAttempt(
    val id: String,
    val assignmentId: String,
    val status: String,
    val expiresAt: String,
    val version: Int,
    val responses: List<AssessmentResponse>? = null,
) {
    val inProgress: Boolean get() = status == "in_progress"
}

/**
 * The start request remembered for an assignment. Replaying [clientRequestId] recovers a lost response.
 * [expiresAt] keeps the deadline available before the assignment list refreshes.
 */
/** [status] is the attempt status last seen from the backend, so the list knows whether to resume or show results. */
data class StoredAttempt(
    val clientRequestId: String,
    val attemptId: String? = null,
    val status: String? = null,
    val expiresAt: String? = null,
)

/** A saved answer: [value] for choice/ordering/writing items, [mediaId] for speaking. */
data class AssessmentResponse(
    val itemId: String,
    val value: com.example.languagelearning.domain.model.AnswerValue? = null,
    val mediaId: String? = null,
)

data class AssessmentResponseSaved(
    val attemptId: String,
    val itemId: String,
    val version: Int,
    val savedAt: String,
)

/**
 * status: in_progress | pending_review | graded | expired | cancelled. A section score is null until that
 * section is graded; [totalScore] and [passed] only once the whole attempt is graded.
 */
data class AssessmentResult(
    val attemptId: String,
    val status: String,
    val totalScore: Double? = null,
    val passed: Boolean? = null,
    val sections: List<AssessmentSectionResult>,
    val assignmentId: String? = null,
    /** Module final before its final result: section scores are withheld, not missing. */
    val scoresHidden: Boolean = false,
    val canRetake: Boolean = false,
    val rubrics: List<AssessmentRubric> = emptyList(),
)

data class AssessmentRubric(val skill: String, val criteria: List<AssessmentCriterion>)

data class AssessmentCriterion(val title: String, val description: String?, val levels: List<String>)

data class AssessmentCriterionScore(
    val title: String,
    val score: Int,
    val maxScore: Int = 5,
)

data class AssessmentSectionResult(
    val skill: String,
    val score: Double? = null,
    val criteriaScores: List<AssessmentCriterionScore> = emptyList(),
    val feedback: String? = null,
    val gradedBy: String? = null,
) {
    /** Not graded yet (essays and recordings wait for grading). */
    val pending: Boolean get() = score == null
}

data class Assignment(
    val id: String,
    val assessmentId: String,
    val opensAt: String,
    val dueAt: String,
    val status: String,
    val kind: String = "periodic",
    val attemptCount: Int = 0,
    val maxAttempts: Int = 1,
    /** The attempt to resume or whose result to show; known from any device. */
    val latestAttemptId: String? = null,
    val latestAttemptStatus: String? = null,
    /** The latest attempt failed, attempts are left and the assignment is still open. */
    val canRetake: Boolean = false,
    val latestScore: Double? = null,
    val comparisonKey: String? = null,
    val latestAttemptExpiresAt: String? = null,
    val latestAttemptTimedOut: Boolean = false,
)

data class RequestReviewCommand(
    val reason: String,
)

/** Exactly one of [value] (choice, ordering, writing) and [mediaId] (speaking). */
data class SaveResponseCommand(
    val value: com.example.languagelearning.domain.model.AnswerValue? = null,
    val mediaId: String? = null,
    val expectedVersion: Int,
    val clientRequestId: String,
)

/** The test as the learner sees it while answering: no answer keys, transcripts or guidance. */
data class AssessmentContent(
    val attemptId: String,
    val assessmentId: String,
    val expiresAt: String,
    /** How many times each listening stimulus may be played; enforced by the app. Null: no limit. */
    val listeningMaxPlays: Int?,
    val sections: List<ContentSection>,
    val rubrics: List<AssessmentRubric> = emptyList(),
) {
    val items: List<ContentItem> get() = sections.flatMap { it.items }
}

data class ContentSection(val id: String, val skill: String, val durationMinutes: Int, val items: List<ContentItem>)

/**
 * type: multiple_choice | true_false_not_given | ordering | matching | short_answer | writing | speaking.
 * [answerable] is false only for a type the backend cannot take answers for; it is shown but locked.
 */
data class ContentItem(
    val id: String,
    val type: String,
    val skill: String,
    val points: Double,
    val answerable: Boolean,
    val prompt: String,
    val options: List<ContentOption>,
    val stimulus: ContentStimulus?,
    /** The saved answer; its [SavedResponse.version] is the next expectedVersion. Null: never saved (version 0). */
    val response: SavedResponse?,
    /** matching: the prompts to match with [options]. */
    val prompts: List<ContentOption> = emptyList(),
)

data class ContentOption(val id: String, val text: String, val pinyin: String? = null)

/** type e.g. text | audio | image; audio and image come with [mediaUrl]. */
data class ContentStimulus(val type: String, val text: String?, val mediaUrl: String?)

data class SavedResponse(val value: AnswerValue?, val mediaId: String?, val version: Int)

data class StartAttemptCommand(
    val clientRequestId: String,
)

data class SubmitAttemptCommand(
    val clientRequestId: String,
)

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
 * The start request remembered for an assignment. The backend has no "attempt of this assignment"
 * lookup and allows one attempt: replaying the same [clientRequestId] is the only way back to it.
 */
/** [status] is the attempt status last seen from the backend, so the list knows whether to resume or show results. */
data class StoredAttempt(val clientRequestId: String, val attemptId: String? = null, val status: String? = null)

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

data class AssessmentResult(
    val attemptId: String,
    val status: String,
    val totalScore: Double? = null,
    val passed: Boolean? = null,
    val sections: List<AssessmentSectionResult>,
)

data class AssessmentSectionResult(
    val skill: String,
    val score: Double? = null,
)

data class AssignReviewerCommand(
    val reviewerId: String,
    val sectionId: String,
)

data class Assignment(
    val id: String,
    val assessmentId: String,
    val opensAt: String,
    val dueAt: String,
    val status: String,
)

data class RequestReviewCommand(
    val reason: String,
)

data class RubricCriterionScore(
    val criterionId: String,
    val score: Int,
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
) {
    val items: List<ContentItem> get() = sections.flatMap { it.items }
}

data class ContentSection(val id: String, val skill: String, val durationMinutes: Int, val items: List<ContentItem>)

/**
 * type: multiple_choice | ordering | writing | speaking | true_false_not_given | matching | short_answer.
 * [answerable] is false for the types without an answer format yet; they are shown but locked.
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

data class SubmitRubricScoreCommand(
    val sectionId: String,
    val criteria: List<RubricCriterionScore>,
    val expectedVersion: Int,
    val changeReason: String? = null,
)

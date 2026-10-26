package com.example.languagelearning.data.assessment

import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*

fun AssessmentAttemptDto.toDomain(): AssessmentAttempt = pendingIntegration("mapper:assessment.AssessmentAttempt")

fun AssessmentDto.toDomain(): Assessment = pendingIntegration("mapper:assessment.Assessment")

fun AssessmentResponseDto.toDomain(): AssessmentResponse = pendingIntegration("mapper:assessment.AssessmentResponse")

fun AssessmentResponseSavedDto.toDomain(): AssessmentResponseSaved = pendingIntegration("mapper:assessment.AssessmentResponseSaved")

fun AssessmentResultDto.toDomain(): AssessmentResult = pendingIntegration("mapper:assessment.AssessmentResult")

fun AssessmentSectionResultDto.toDomain(): AssessmentSectionResult = pendingIntegration("mapper:assessment.AssessmentSectionResult")

fun AssignReviewerCommand.toRequest(): AssignReviewerRequest = pendingIntegration("mapper:assessment.AssignReviewerCommand")

fun AssignmentDto.toDomain(): Assignment = pendingIntegration("mapper:assessment.Assignment")

fun RequestReviewCommand.toRequest(): RequestReviewRequest = pendingIntegration("mapper:assessment.RequestReviewCommand")

fun com.example.languagelearning.domain.model.RubricCriterionScore.toRequest(): com.example.languagelearning.data.assessment.RubricCriterionScore = pendingIntegration("mapper:assessment.RubricCriterionScore")

fun SaveResponseCommand.toRequest(): SaveResponseRequest = pendingIntegration("mapper:assessment.SaveResponseCommand")

fun StartAttemptCommand.toRequest(): StartAttemptRequest = pendingIntegration("mapper:assessment.StartAttemptCommand")

fun SubmitAttemptCommand.toRequest(): SubmitAttemptRequest = pendingIntegration("mapper:assessment.SubmitAttemptCommand")

fun SubmitRubricScoreCommand.toRequest(): SubmitRubricScoreRequest = pendingIntegration("mapper:assessment.SubmitRubricScoreCommand")

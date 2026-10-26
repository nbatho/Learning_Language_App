package com.example.languagelearning.data.practice

import com.example.languagelearning.core.network.*
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*

fun PracticePromptDto.toDomain(): PracticePrompt = pendingIntegration("mapper:practice.PracticePrompt")

fun PracticeSessionDto.toDomain(): PracticeSession = PracticeSession(
    id = id.requireField("PracticeSession.id"),
    lessonId = lessonId.requireField("PracticeSession.lessonId"),
    contentVersion = contentVersion.requireField("PracticeSession.contentVersion"),
    status = status.requireField("PracticeSession.status"),
    exerciseIds = exerciseIds.requireField("PracticeSession.exerciseIds").mapRequired { it },
    answeredExerciseIds = answeredExerciseIds.requireField("PracticeSession.answeredExerciseIds").mapRequired { it },
    correctCount = correctCount.requireField("PracticeSession.correctCount"),
    totalCount = totalCount.requireField("PracticeSession.totalCount"),
)

fun RecordSelfPracticeCommand.toRequest(): RecordSelfPracticeRequest = pendingIntegration("mapper:practice.RecordSelfPracticeCommand")

fun StartPracticeCommand.toRequest(): StartPracticeRequest = StartPracticeRequest(lessonId = lessonId, contentVersion = contentVersion, clientRequestId = clientRequestId)

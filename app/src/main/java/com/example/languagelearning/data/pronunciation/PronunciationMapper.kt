package com.example.languagelearning.data.pronunciation

import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*

fun CreateAttemptCommand.toRequest(): CreateAttemptRequest = pendingIntegration("mapper:pronunciation.CreateAttemptCommand")

fun PronunciationAttemptDto.toDomain(): PronunciationAttempt = pendingIntegration("mapper:pronunciation.PronunciationAttempt")

fun PronunciationTaskDto.toDomain(): PronunciationTask = pendingIntegration("mapper:pronunciation.PronunciationTask")

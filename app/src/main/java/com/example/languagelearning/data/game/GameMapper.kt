package com.example.languagelearning.data.game

import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*

fun GameOptionDto.toDomain(): GameOption = pendingIntegration("mapper:game.GameOption")

fun GameQuestionDto.toDomain(): GameQuestion = pendingIntegration("mapper:game.GameQuestion")

fun GameSessionDto.toDomain(): GameSession = pendingIntegration("mapper:game.GameSession")

fun StartSessionCommand.toRequest(): StartSessionRequest = pendingIntegration("mapper:game.StartSessionCommand")

fun SubmitGameAnswerCommand.toRequest(): SubmitAnswerRequest = pendingIntegration("mapper:game.SubmitGameAnswerCommand")

fun SubmitAnswerResultDto.toDomain(): SubmitAnswerResult = pendingIntegration("mapper:game.SubmitAnswerResult")

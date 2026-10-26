package com.example.languagelearning.data.handwriting

import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*

fun CoordinateSystemDto.toDomain(): CoordinateSystem = pendingIntegration("mapper:handwriting.CoordinateSystem")

fun RadicalGuideDto.toDomain(): RadicalGuide = pendingIntegration("mapper:handwriting.RadicalGuide")

fun RadicalStrokeDto.toDomain(): RadicalStroke = pendingIntegration("mapper:handwriting.RadicalStroke")

fun RadicalSummaryDto.toDomain(): RadicalSummary = pendingIntegration("mapper:handwriting.RadicalSummary")

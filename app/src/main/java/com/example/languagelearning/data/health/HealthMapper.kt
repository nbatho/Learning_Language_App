package com.example.languagelearning.data.health

import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*

fun LivenessDto.toDomain(): Liveness = pendingIntegration("mapper:health.Liveness")

fun ReadinessDto.toDomain(): Readiness = pendingIntegration("mapper:health.Readiness")

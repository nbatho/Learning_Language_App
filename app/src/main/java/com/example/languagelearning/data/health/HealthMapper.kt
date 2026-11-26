package com.example.languagelearning.data.health

import com.example.languagelearning.core.network.requireField
import com.example.languagelearning.domain.model.Liveness
import com.example.languagelearning.domain.model.Readiness

fun LivenessDto.toDomain() = Liveness(status.requireField("Liveness.status"))

fun ReadinessDto.toDomain() = Readiness(status.requireField("Readiness.status"), database.requireField("Readiness.database"))

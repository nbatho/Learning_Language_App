package com.example.languagelearning.domain.repository

import com.example.languagelearning.domain.model.*

interface HealthRepository {
    suspend fun live(): Liveness
    suspend fun ready(): Readiness
}

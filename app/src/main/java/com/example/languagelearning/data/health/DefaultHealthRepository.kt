package com.example.languagelearning.data.health

import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.HealthRepository

/** Registered in AppContainer; methods throw API_NOT_INTEGRATED until the feature is integrated. */
class DefaultHealthRepository(
    private val api: HealthApi,
    private val session: SessionManager,
) : HealthRepository {
    override suspend fun live(): Liveness =
        pendingIntegration("/health")

    override suspend fun ready(): Readiness =
        pendingIntegration("/health/ready")
}

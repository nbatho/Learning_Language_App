package com.example.languagelearning.data.health

import com.example.languagelearning.data.auth.SessionManager
import com.example.languagelearning.data.pendingIntegration
import com.example.languagelearning.domain.model.*
import com.example.languagelearning.domain.repository.HealthRepository

/** Contract scaffold only; not registered in AppContainer. */
class DefaultHealthRepository(
    private val api: HealthApi,
    private val session: SessionManager,
) : HealthRepository {
    override suspend fun live(): Liveness =
        pendingIntegration("/health")

    override suspend fun ready(): Readiness =
        pendingIntegration("/health/ready")
}

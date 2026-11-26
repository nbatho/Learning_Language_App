package com.example.languagelearning.data.health

import com.example.languagelearning.core.network.apiCall
import com.example.languagelearning.core.network.mapData
import com.example.languagelearning.domain.repository.HealthRepository

class DefaultHealthRepository(private val api: HealthApi) : HealthRepository {
    override suspend fun live() = apiCall { api.live().mapData(LivenessDto::toDomain) }

    override suspend fun ready() = apiCall { api.ready().mapData(ReadinessDto::toDomain) }
}
